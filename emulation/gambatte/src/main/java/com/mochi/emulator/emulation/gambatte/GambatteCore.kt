package com.mochi.emulator.emulation.gambatte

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
 * Gambatte Core Implementation for Game Boy / Game Boy Color
 * Wraps the native Gambatte JNI library
 */
class GambatteCore(
    private val context: Context
) : EmulatorCore {

    companion object {
        private var isLibraryLoaded = false
        private val loadLock = Any()

        fun loadLibrary() {
            synchronized(loadLock) {
                if (!isLibraryLoaded) {
                    System.loadLibrary("gambatte-jni")
                    isLibraryLoaded = true
                }
            }
        }
    }

    // Native method declarations
    external fun nativeInitialize(assetManager: android.content.res.AssetManager): Boolean
    external fun nativeLoadGame(path: String): Boolean
    external fun nativeLoadGameFromBytes(data: ByteArray, fileName: String): Boolean
    external fun nativeStart(): Unit
    external fun nativePause(): Unit
    external fun nativeResume(): Unit
    external fun nativeStop(): Unit
    external fun nativeSaveState(slot: Int): ByteArray?
    external fun nativeLoadState(slot: Int, data: ByteArray): Boolean
    external fun nativeSaveRam(): ByteArray?
    external fun nativeLoadRam(data: ByteArray): Boolean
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
    external fun nativeSetCheats(codes: Array<String>, descriptions: Array<String>, enabled: BooleanArray): Unit
    external fun nativeIsRunning(): Boolean
    external fun nativeIsGameLoaded(): Boolean
    external fun nativeRelease(): Unit

    // Core properties
    override val coreId = "gambatte"
    override val coreName = "Gambatte"
    override val coreVersion = "0.5.0"
    override val coreAuthor = "Sinamas, contributors"
    override val coreLicense = "GPL-2.0-or-later"
    override val consoleType = ConsoleType.GAME_BOY
    override val features = CoreFeatures(
        saveStates = true,
        saveRam = true,
        rewind = false,
        fastForward = true,
        cheats = true,
        multiplayer = false,
        linkCable = false,
        netplay = false,
        customResolution = false,
        shaders = false,
        filters = true,
        touchControls = true,
        controllerSupport = true,
        microphone = false,
        gyroscope = false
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
    private var frameCallback: ((FrameData?) -> Unit)? = null
    private var frameWidth = 160
    private var frameHeight = 144
    private var isDualScreen = false

    init {
        GambatteCore.loadLibrary()
    }

    override suspend fun initialize(config: EmulatorConfig): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            saveDirectory = config.graphicsOptions.screenLayout.toString() // Using as placeholder for save dir
            // Get asset manager from context
            val assetManager = context.assets
            val success = nativeInitialize(assetManager)
            if (success) {
                _isRunning.value = false
                _isGameLoaded.value = false
                Result.success(Unit)
            } else {
                Result.failure("Failed to initialize Gambatte core")
            }
        } catch (e: Exception) {
            Result.failure("Gambatte initialization failed: ${e.message}", e)
        }
    }

    override suspend fun loadGame(path: String, type: ConsoleType? = null): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            currentRomPath = path
            val success = nativeLoadGame(path)
            if (success) {
                _isGameLoaded.value = true
                // Detect if it's GBC
                val console = type ?: detectConsoleType(path)
                // Update console type if needed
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
            val success = nativeLoadGameFromBytes(data, fileName)
            if (success) {
                _isGameLoaded.value = true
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
                val savePath = File(saveDirectory, "save_${slot}_${timestamp}.state").absolutePath
                File(savePath).writeBytes(data)

                val screenshot = takeScreenshot().getOrNull()

                Result.success(SaveStateData(
                    slot = slot,
                    name = name,
                    timestamp = timestamp,
                    screenshot = screenshot,
                    playTime = 0, // TODO: Track play time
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
            val savePath = File(saveDirectory, "save_${slot}").let { dir ->
                dir.listFiles()?.find { it.name.startsWith("save_${slot}_") && it.name.endsWith(".state") }
            }?.absolutePath

            if (savePath != null) {
                val data = File(savePath).readBytes()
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

            val saves = dir.listFiles()?.filter { it.name.endsWith(".state") }?.map { file ->
                val parts = file.nameWithoutExtension.split("_")
                val slot = parts.getOrNull(1)?.toIntOrNull() ?: 0
                val timestamp = parts.getOrNull(2)?.toLongOrNull() ?: file.lastModified()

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
            val file = dir.listFiles()?.find { it.name.startsWith("save_${slot}_") && it.name.endsWith(".state") }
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
        // Map ControllerInput to Gambatte button bitfield
        // Gambatte uses: A=1, B=2, Select=4, Start=8, Right=16, Left=32, Up=64, Down=128
        var buttons = 0
        if (input.buttons and 0x01 != 0) buttons = buttons or 0x01  // A
        if (input.buttons and 0x02 != 0) buttons = buttons or 0x02  // B
        if (input.buttons and 0x04 != 0) buttons = buttons or 0x04  // Select
        if (input.buttons and 0x08 != 0) buttons = buttons or 0x08  // Start
        if (input.buttons and 0x10 != 0) buttons = buttons or 0x10  // Right
        if (input.buttons and 0x20 != 0) buttons = buttons or 0x20  // Left
        if (input.buttons and 0x40 != 0) buttons = buttons or 0x40  // Up
        if (input.buttons and 0x80 != 0) buttons = buttons or 0x80  // Down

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
            CoreOption("color_correction", "Color Correction", "Enable Game Boy Color color correction", CoreOption.OptionType.BOOLEAN, "true"),
            CoreOption("color_correction_mode", "Color Correction Mode", "Color correction algorithm", CoreOption.OptionType.INTEGER, "0", listOf("0", "1", "2", "3"), 0f, 3f),
            CoreOption("dark_filter", "Dark Filter", "LCD dark filter level", CoreOption.OptionType.INTEGER, "0", listOf("0", "1", "2", "3"), 0f, 3f),
            CoreOption("game_genie", "Game Genie Codes", "Game Genie cheat codes (semicolon separated)", CoreOption.OptionType.STRING, ""),
            CoreOption("game_shark", "Game Shark Codes", "Game Shark cheat codes (semicolon separated)", CoreOption.OptionType.STRING, ""),
            CoreOption("clear_cheats", "Clear All Cheats", "Clear all active cheat codes", CoreOption.OptionType.BOOLEAN, "false"),
            CoreOption("force_dmg", "Force DMG Mode", "Force Game Boy mode even for GBC games", CoreOption.OptionType.BOOLEAN, "false"),
            CoreOption("gba_cgb", "GBA CGB Mode", "Emulate as GBA running CGB game", CoreOption.OptionType.BOOLEAN, "false")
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
                // Fallback: capture current frame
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
        // Not applicable for GB/GBC
        Result.success(Unit)
    }

    override suspend fun swapScreens(swap: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        // Not applicable for GB/GBC
        Result.success(Unit)
    }

    override suspend fun setMicrophoneInput(enabled: Boolean, data: ByteArray?): Result<Unit> = withContext(Dispatchers.IO) {
        // Not applicable for GB/GBC
        Result.success(Unit)
    }

    override suspend fun setMotionData(x: Float, y: Float, z: Float): Result<Unit> = withContext(Dispatchers.IO) {
        // Not applicable for GB/GBC
        Result.success(Unit)
    }

    override suspend fun setCheats(cheats: List<com.mochi.emulator.emulatorapi.CheatCode>): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val enabledCheats = cheats.filter { it.enabled }
            val codes = enabledCheats.map { it.code }.toTypedArray()
            val descriptions = enabledCheats.map { it.description }.toTypedArray()
            val enabled = enabledCheats.map { it.enabled }.toBooleanArray()
            nativeSetCheats(codes, descriptions, enabled)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure("Failed to set cheats: ${e.message}", e)
        }
    }

    override suspend fun getMemoryDomains(): Result<List<MemoryDomain>> = withContext(Dispatchers.IO) {
        val domains = listOf(
            MemoryDomain("ROM", 0x8000, "cpu", true, false, false),
            MemoryDomain("VRAM", 0x2000, "ppu", true, true, true),
            MemoryDomain("WRAM", 0x2000, "cpu", true, true, true),
            MemoryDomain("SRAM", 0x2000, "cpu", true, true, true),
            MemoryDomain("OAM", 0xA0, "ppu", true, true, true),
            MemoryDomain("HRAM", 0x80, "cpu", true, true, true),
            MemoryDomain("IE", 0x1, "cpu", true, true, true)
        )
        Result.success(domains)
    }

    override suspend fun readMemory(domain: String, address: Long, size: Int): Result<ByteArray> = withContext(Dispatchers.IO) {
        // Would need native implementation
        Result.failure("Memory reading not implemented for Gambatte")
    }

    override suspend fun writeMemory(domain: String, address: Long, data: ByteArray): Result<Unit> = withContext(Dispatchers.IO) {
        // Would need native implementation
        Result.failure("Memory writing not implemented for Gambatte")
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
            else -> ConsoleType.GAME_BOY
        }
    }

    fun setFrameCallback(callback: (FrameData?) -> Unit) {
        frameCallback = callback
    }

    fun setFrameDimensions(width: Int, height: Int) {
        frameWidth = width
        frameHeight = height
    }
}