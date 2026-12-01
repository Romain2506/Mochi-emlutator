package com.mochi.emulator.emulation.mgba

import android.content.Context
import android.net.Uri
import com.mochi.emulator.common.model.ConsoleType
import com.mochi.emulator.common.model.CoreFeatures
import com.mochi.emulator.common.model.CoreInfo
import com.mochi.emulator.common.model.EmulatorConfig
import com.mochi.emulator.emulatorapi.ControllerInput
import com.mochi.emulator.emulatorapi.CoreOption
import com.mochi.emulator.emulatorapi.EmulatorCore
import com.mochi.emulator.emulatorapi.FrameData
import com.mochi.emulator.emulatorapi.FrameFormat
import com.mochi.emulator.emulatorapi.MemoryDomain
import com.mochi.emulator.emulatorapi.Result
import com.mochi.emulator.emulatorapi.SaveStateData
import com.mochi.emulator.emulatorapi.SaveStateInfo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * mGBA Core Implementation for Game Boy Advance (and GB/GBC)
 * Wraps the native mGBA JNI library
 */
class MgbaCore(
    private val context: Context
) : EmulatorCore {

    companion object {
        private var isLibraryLoaded = false
        private val loadLock = Any()

        fun loadLibrary() {
            synchronized(loadLock) {
                if (!isLibraryLoaded) {
                    System.loadLibrary("mgba-jni")
                    isLibraryLoaded = true
                }
            }
        }
    }

    // Native method declarations (must match JNI function names in mgba_jni.cpp)
    external fun nativeInitialize(assetManager: android.content.res.AssetManager): Boolean
    external fun nativeLoadGame(path: String, consoleType: Int): Boolean
    external fun nativeLoadGameFromBytes(data: ByteArray, fileName: String, consoleType: Int): Boolean
    external fun nativeStart(): Unit
    external fun nativePause(): Unit
    external fun nativeResume(): Unit
    external fun nativeStop(): Unit
    external fun nativeSaveState(slot: Int): ByteArray?
    external fun nativeLoadState(slot: Int, data: ByteArray): Boolean
    external fun nativeSaveRam(): ByteArray?
    external fun nativeLoadRam(data: ByteArray): Boolean
    // JNI only takes player and buttons (no analog)
    external fun nativeSetInput(player: Int, buttons: Int): Unit
    external fun nativeSetCoreOption(key: String, value: String): Unit
    external fun nativeGetCoreOption(key: String): String
    external fun nativeReset(): Unit
    external fun nativeHardReset(): Unit
    external fun nativeTakeScreenshot(): ByteArray?
    external fun nativeSetFastForward(enabled: Boolean, speed: Float): Unit
    external fun nativeSetRewind(enabled: Boolean): Unit
    external fun nativeRewindStep(): Unit
    external fun nativeGetFrame(buffer: ByteBuffer, width: Int, height: Int): Unit
    external fun nativeSetCheats(codes: Array<String>, descriptions: Array<String>, types: IntArray, enabled: BooleanArray): Unit
    external fun nativeIsRunning(): Boolean
    external fun nativeIsGameLoaded(): Boolean
    external fun nativeSetRumble(enabled: Boolean): Unit
    external fun nativeSetMotionData(x: Float, y: Float, z: Float): Unit
    external fun nativeRelease(): Unit

    // Console type constants for native
    private companion object {
        const val CONSOLE_GBA = 0
        const val CONSOLE_GB = 1
        const val CONSOLE_GBC = 2
    }

    // Core properties
    override val coreId = "mgba"
    override val coreName = "mGBA"
    override val coreVersion = "0.10.3"
    override val coreAuthor = "endrift, contributors"
    override val coreLicense = "MPL-2.0"
    override val consoleType = ConsoleType.GAME_BOY_ADVANCE
    override val features = CoreFeatures(
        saveStates = true,
        saveRam = true,
        rewind = true,
        fastForward = true,
        cheats = true,
        multiplayer = true,
        linkCable = true,
        netplay = false,
        customResolution = true,
        shaders = true,
        filters = true,
        touchControls = true,
        controllerSupport = true,
        microphone = false,
        gyroscope = true
    )

    // State flows
    private val _emulationSpeed = MutableStateFlow(1.0f)
    override val emulationSpeed = _emulationSpeed.asStateFlow()

    private val _currentFps = MutableStateFlow(0)
    override val currentFps = _currentFps.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    override val isRunning = _isRunning.asStateFlow()

    private val _isGameLoaded = MutableStateFlow(false)
    override val isGameLoaded = _isGameLoaded.asStateFlow()

    private var saveDirectory: String = ""
    private var currentRomPath: String = ""
    private var currentConsoleType: ConsoleType = ConsoleType.GAME_BOY_ADVANCE
    private var frameWidth = 240
    private var frameHeight = 160
    private var isDualScreen = false

    init {
        MgbaCore.loadLibrary()
    }

    override suspend fun initialize(config: EmulatorConfig): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            saveDirectory = context.filesDir.absolutePath + "/saves"
            File(saveDirectory).mkdirs()

            val assetManager = context.assets
            val success = nativeInitialize(assetManager)
            if (success) {
                _isRunning.value = false
                _isGameLoaded.value = false
                Result.success(Unit)
            } else {
                Result.failure("Failed to initialize mGBA core")
            }
        } catch (e: Exception) {
            Result.failure("mGBA initialization failed: ${e.message}", e)
        }
    }

    override suspend fun loadGame(path: String, type: ConsoleType? = null): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            currentRomPath = path
            currentConsoleType = type ?: detectConsoleType(path)
            val nativeConsoleType = when (currentConsoleType) {
                ConsoleType.GAME_BOY -> CONSOLE_GB
                ConsoleType.GAME_BOY_COLOR -> CONSOLE_GBC
                else -> CONSOLE_GBA
            }

            val success = nativeLoadGame(path, nativeConsoleType)
            if (success) {
                _isGameLoaded.value = true
                // Set frame dimensions based on console
                when (currentConsoleType) {
                    ConsoleType.GAME_BOY, ConsoleType.GAME_BOY_COLOR -> {
                        frameWidth = 160
                        frameHeight = 144
                    }
                    else -> {
                        frameWidth = 240
                        frameHeight = 160
                    }
                }
                Result.success(Unit)
            } else {
                Result.failure("Failed to load game: $path")
            }
        } catch (e: Exception) {
            Result.failure("Failed to load game: ${e.message}", e)
        }
    }

    override suspend fun loadGameFromBytes(data: ByteArray, fileName: String, type: ConsoleType? = null): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            currentConsoleType = type ?: detectConsoleType(fileName)
            val nativeConsoleType = when (currentConsoleType) {
                ConsoleType.GAME_BOY -> CONSOLE_GB
                ConsoleType.GAME_BOY_COLOR -> CONSOLE_GBC
                else -> CONSOLE_GBA
            }

            val success = nativeLoadGameFromBytes(data, fileName, nativeConsoleType)
            if (success) {
                _isGameLoaded.value = true
                when (currentConsoleType) {
                    ConsoleType.GAME_BOY, ConsoleType.GAME_BOY_COLOR -> {
                        frameWidth = 160
                        frameHeight = 144
                    }
                    else -> {
                        frameWidth = 240
                        frameHeight = 160
                    }
                }
                Result.success(Unit)
            } else {
                Result.failure("Failed to load game from bytes: $fileName")
            }
        } catch (e: Exception) {
            Result.failure("Failed to load game from bytes: ${e.message}", e)
        }
    }

    override suspend fun start(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            nativeStart()
            _isRunning.value = true
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure("Failed to start: ${e.message}", e)
        }
    }

    override suspend fun pause(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            nativePause()
            _isRunning.value = false
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure("Failed to pause: ${e.message}", e)
        }
    }

    override suspend fun resume(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            nativeResume()
            _isRunning.value = true
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure("Failed to resume: ${e.message}", e)
        }
    }

    override suspend fun stop(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            nativeStop()
            _isRunning.value = false
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure("Failed to stop: ${e.message}", e)
        }
    }

    override suspend fun saveState(slot: Int, name: String? = null): Result<SaveStateData> = withContext(Dispatchers.IO) {
        try {
            val data = nativeSaveState(slot)
            if (data != null) {
                val timestamp = System.currentTimeMillis()
                val savePath = File(saveDirectory, "${coreId}_save_${slot}_${timestamp}.state").absolutePath
                File(savePath).writeBytes(data)

                val screenshot = takeScreenshot().getOrNull()

                Result.success(SaveStateData(
                    slot = slot,
                    name = name,
                    timestamp = timestamp,
                    screenshot = screenshot,
                    playTime = 0,
                    dataPath = savePath,
                    size = data.size.toLong()
                ))
            } else {
                Result.failure("Failed to save state")
            }
        } catch (e: Exception) {
            Result.failure("Failed to save state: ${e.message}", e)
        }
    }

    override suspend fun loadState(slot: Int): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val dir = File(saveDirectory)
            val file = dir.listFiles()?.find { it.name.startsWith("${coreId}_save_${slot}_") && it.name.endsWith(".state") }

            if (file != null) {
                val data = file.readBytes()
                val success = nativeLoadState(slot, data)
                if (success) {
                    Result.success(Unit)
                } else {
                    Result.failure("Failed to load state")
                }
            } else {
                Result.failure("Save state not found for slot $slot")
            }
        } catch (e: Exception) {
            Result.failure("Failed to load state: ${e.message}", e)
        }
    }

    override suspend fun listSaveStates(): Result<List<SaveStateInfo>> = withContext(Dispatchers.IO) {
        try {
            val dir = File(saveDirectory)
            if (!dir.exists()) return@withContext Result.success(emptyList())

            val saves = dir.listFiles()?.filter { it.name.startsWith("${coreId}_") && it.name.endsWith(".state") }?.map { file ->
                val parts = file.nameWithoutExtension.split("_")
                val slot = parts.getOrNull(2)?.toIntOrNull() ?: 0
                val timestamp = parts.getOrNull(3)?.toLongOrNull() ?: file.lastModified()

                SaveStateInfo(
                    slot = slot,
                    name = null,
                    timestamp = timestamp,
                    screenshot = null,
                    playTime = 0,
                    coreVersion = coreVersion
                )
            }?.sortedByDescending { it.timestamp } ?: emptyList()

            Result.success(saves)
        } catch (e: Exception) {
            Result.failure("Failed to list save states: ${e.message}", e)
        }
    }

    override suspend fun deleteSaveState(slot: Int): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val dir = File(saveDirectory)
            val file = dir.listFiles()?.find { it.name.startsWith("${coreId}_save_${slot}_") && it.name.endsWith(".state") }
            file?.delete()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure("Failed to delete save state: ${e.message}", e)
        }
    }

    override suspend fun saveRam(): Result<ByteArray> = withContext(Dispatchers.IO) {
        try {
            val data = nativeSaveRam()
            if (data != null) {
                Result.success(data)
            } else {
                Result.failure("No SRAM data to save")
            }
        } catch (e: Exception) {
            Result.failure("Failed to save RAM: ${e.message}", e)
        }
    }

    override suspend fun loadRam(data: ByteArray): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val success = nativeLoadRam(data)
            if (success) {
                Result.success(Unit)
            } else {
                Result.failure("Failed to load RAM")
            }
        } catch (e: Exception) {
            Result.failure("Failed to load RAM: ${e.message}", e)
        }
    }

    override fun setControllerInput(player: Int, input: ControllerInput) {
        // mGBA button mapping:
        // A=0, B=1, SELECT=2, START=3, RIGHT=4, LEFT=5, UP=6, DOWN=7, R=8, L=9
        var buttons = 0
        if (input.buttons and 0x01 != 0) buttons = buttons or (1 shl 0)   // A
        if (input.buttons and 0x02 != 0) buttons = buttons or (1 shl 1)   // B
        if (input.buttons and 0x04 != 0) buttons = buttons or (1 shl 2)   // Select
        if (input.buttons and 0x08 != 0) buttons = buttons or (1 shl 3)   // Start
        if (input.buttons and 0x10 != 0) buttons = buttons or (1 shl 4)   // Right
        if (input.buttons and 0x20 != 0) buttons = buttons or (1 shl 5)   // Left
        if (input.buttons and 0x40 != 0) buttons = buttons or (1 shl 6)   // Up
        if (input.buttons and 0x80 != 0) buttons = buttons or (1 shl 7)   // Down
        if (input.buttons and 0x100 != 0) buttons = buttons or (1 shl 8)  // R
        if (input.buttons and 0x200 != 0) buttons = buttons or (1 shl 9)  // L

        // JNI only takes player and buttons
        nativeSetInput(player, buttons)
    }

    override suspend fun setCoreOption(key: String, value: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            nativeSetCoreOption(key, value)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure("Failed to set core option: ${e.message}", e)
        }
    }

    override suspend fun getCoreOption(key: String): Result<String?> = withContext(Dispatchers.IO) {
        try {
            val value = nativeGetCoreOption(key)
            Result.success(if (value.isNotBlank()) value else null)
        } catch (e: Exception) {
            Result.failure("Failed to get core option: ${e.message}", e)
        }
    }

    override suspend fun getCoreOptions(): Result<List<CoreOption>> = withContext(Dispatchers.IO) {
        val options = listOf(
            CoreOption("gba_bios", "GBA BIOS", "Use GBA BIOS file (required for accurate emulation)", CoreOption.OptionType.BOOLEAN, "false"),
            CoreOption("gb_bios", "GB/GBC BIOS", "Use Game Boy BIOS file", CoreOption.OptionType.BOOLEAN, "false"),
            CoreOption("skip_bios", "Skip BIOS", "Skip BIOS intro animation", CoreOption.OptionType.BOOLEAN, "true"),
            CoreOption("rtc", "Real Time Clock", "Enable RTC for Pokemon games", CoreOption.OptionType.BOOLEAN, "true"),
            CoreOption("mirroring", "Screen Mirroring", "Enable screen mirroring mode", CoreOption.OptionType.BOOLEAN, "false"),
            CoreOption("frameskip", "Frame Skip", "Number of frames to skip", CoreOption.OptionType.INTEGER, "0", listOf("0", "1", "2", "3", "4", "5"), 0f, 5f),
            CoreOption("rewind", "Rewind", "Enable rewind feature", CoreOption.OptionType.BOOLEAN, "false"),
            CoreOption("cheats", "Cheats", "Enable cheat support", CoreOption.OptionType.BOOLEAN, "true"),
            CoreOption("solar_sensor", "Solar Sensor", "Emulate Boktai solar sensor", CoreOption.OptionType.INTEGER, "0", listOf("0", "1", "2", "3", "4"), 0f, 4f),
            CoreOption("gyroscope", "Gyroscope", "Enable gyroscope emulation", CoreOption.OptionType.BOOLEAN, "false"),
            CoreOption("link_cable", "Link Cable", "Enable link cable emulation", CoreOption.OptionType.BOOLEAN, "false"),
            CoreOption("rumble", "Rumble", "Enable rumble feedback", CoreOption.OptionType.BOOLEAN, "false"),
            CoreOption("fast_forward", "Fast Forward Speed", "Fast forward multiplier", CoreOption.OptionType.FLOAT, "2.0", minValue = 1.0f, maxValue = 10.0f)
        )
        Result.success(options)
    }

    override suspend fun reset(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            nativeReset()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure("Failed to reset: ${e.message}", e)
        }
    }

    override suspend fun hardReset(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            nativeHardReset()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure("Failed to hard reset: ${e.message}", e)
        }
    }

    override suspend fun takeScreenshot(): Result<ByteArray> = withContext(Dispatchers.IO) {
        try {
            val data = nativeTakeScreenshot()
            if (data != null) {
                Result.success(data)
            } else {
                val frame = getCurrentFrame().getOrNull()
                if (frame != null) {
                    Result.success(frame.data)
                } else {
                    Result.failure("No frame available for screenshot")
                }
            }
        } catch (e: Exception) {
            Result.failure("Failed to take screenshot: ${e.message}", e)
        }
    }

    override suspend fun setFastForward(enabled: Boolean, speed: Float): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            _emulationSpeed.value = if (enabled) speed else 1.0f
            nativeSetFastForward(enabled, speed)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure("Failed to set fast forward: ${e.message}", e)
        }
    }

    override suspend fun setRewind(enabled: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            nativeSetRewind(enabled)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure("Failed to set rewind: ${e.message}", e)
        }
    }

    override suspend fun rewindStep(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            nativeRewindStep()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure("Failed to rewind step: ${e.message}", e)
        }
    }

    override suspend fun getCurrentFrame(): Result<FrameData> = withContext(Dispatchers.IO) {
        try {
            val buffer = ByteBuffer.allocateDirect(frameWidth * frameHeight * 4).order(ByteOrder.nativeOrder())
            nativeGetFrame(buffer, frameWidth, frameHeight)
            val data = ByteArray(buffer.remaining())
            buffer.get(data)

            Result.success(FrameData(
                width = frameWidth,
                height = frameHeight,
                format = FrameFormat.RGBA8888,
                data = data,
                stride = frameWidth * 4
            ))
        } catch (e: Exception) {
            Result.failure("Failed to get frame: ${e.message}", e)
        }
    }

    override suspend fun getCurrentFrames(): Result<Pair<FrameData, FrameData?>> = withContext(Dispatchers.IO) {
        val frame = getCurrentFrame().getOrThrow()
        Result.success(frame to null)
    }

    override suspend fun setScreenLayout(layout: com.mochi.emulator.common.model.ScreenLayout): Result<Unit> = withContext(Dispatchers.IO) {
        // Not applicable for GBA
        Result.success(Unit)
    }

    override suspend fun swapScreens(swap: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        nativeSwapScreens(swap)
        Result.success(Unit)
    }

    override suspend fun setMicrophoneInput(enabled: Boolean, data: ByteArray?): Result<Unit> = withContext(Dispatchers.IO) {
        // Not applicable for GBA
        Result.success(Unit)
    }

    override suspend fun setMotionData(x: Float, y: Float, z: Float): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            nativeSetMotionData(x, y, z)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure("Failed to set motion data: ${e.message}", e)
        }
    }

    override suspend fun setCheats(cheats: List<com.mochi.emulator.emulatorapi.CheatCode>): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val enabledCheats = cheats.filter { it.enabled }
            val codes = enabledCheats.map { it.code }.toTypedArray()
            val descriptions = enabledCheats.map { it.description }.toTypedArray()
            val types = enabledCheats.map { when (it.type) {
                com.mochi.emulator.emulatorapi.CheatType.GAME_SHARK -> 0
                com.mochi.emulator.emulatorapi.CheatType.ACTION_REPLAY -> 1
                com.mochi.emulator.emulatorapi.CheatType.CODE_BREAKER -> 2
                else -> 3
            } }.toIntArray()
            val enabled = enabledCheats.map { it.enabled }.toBooleanArray()
            nativeSetCheats(codes, descriptions, types, enabled)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure("Failed to set cheats: ${e.message}", e)
        }
    }

    override suspend fun getMemoryDomains(): Result<List<MemoryDomain>> = withContext(Dispatchers.IO) {
        val domains = when (currentConsoleType) {
            ConsoleType.GAME_BOY, ConsoleType.GAME_BOY_COLOR -> listOf(
                MemoryDomain("ROM", 0x8000, "cpu", true, false, false),
                MemoryDomain("VRAM", 0x2000, "ppu", true, true, true),
                MemoryDomain("WRAM", 0x2000, "cpu", true, true, true),
                MemoryDomain("SRAM", 0x2000, "cpu", true, true, true),
                MemoryDomain("OAM", 0xA0, "ppu", true, true, true),
                MemoryDomain("HRAM", 0x80, "cpu", true, true, true)
            )
            else -> listOf(
                MemoryDomain("BIOS", 0x4000, "cpu", true, false, false),
                MemoryDomain("WRAM", 0x40000, "cpu", true, true, true),
                MemoryDomain("IRAM", 0x8000, "cpu", true, true, true),
                MemoryDomain("VRAM", 0x18000, "ppu", true, true, true),
                MemoryDomain("OAM", 0x400, "ppu", true, true, true),
                MemoryDomain("PALRAM", 0x400, "ppu", true, true, true),
                MemoryDomain("SRAM", 0x10000, "cpu", true, true, true),
                MemoryDomain("ROM", 0x2000000, "cpu", true, false, false)
            )
        }
        Result.success(domains)
    }

    override suspend fun readMemory(domain: String, address: Long, size: Int): Result<ByteArray> = withContext(Dispatchers.IO) {
        Result.failure("Memory reading not implemented for mGBA")
    }

    override suspend fun writeMemory(domain: String, address: Long, data: ByteArray): Result<Unit> = withContext(Dispatchers.IO) {
        Result.failure("Memory writing not implemented for mGBA")
    }

    override suspend fun release(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            nativeRelease()
            _isRunning.value = false
            _isGameLoaded.value = false
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure("Failed to release: ${e.message}", e)
        }
    }

    private fun detectConsoleType(path: String): ConsoleType {
        val extension = File(path).extension.lowercase()
        return when (extension) {
            "gbc" -> ConsoleType.GAME_BOY_COLOR
            "gb" -> ConsoleType.GAME_BOY
            else -> ConsoleType.GAME_BOY_ADVANCE
        }
    }
}