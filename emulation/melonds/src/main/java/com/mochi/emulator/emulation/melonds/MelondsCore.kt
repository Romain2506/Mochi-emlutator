package com.mochi.emulator.emulation.melonds

import android.content.Context
import com.mochi.emulator.common.model.ConsoleType
import com.mochi.emulator.common.model.CoreFeatures
import com.mochi.emulator.common.model.CoreInfo
import com.mochi.emulator.common.model.EmulatorConfig
import com.mochi.emulator.common.model.ScreenLayout
import com.mochi.emulator.emulatorapi.ControllerInput
import com.mochi.emulator.emulatorapi.CoreOption
import com.mochi.emulator.emulatorapi.EmulatorCore
import com.mochi.emulator.emulatorapi.FrameData
import com.mochi.emulator.emulatorapi.FrameFormat
import com.mochi.emulator.emulatorapi.MemoryDomain
import com.mochi.emulator.emulatorapi.Result
import com.mochi.emulator.emulatorapi.SaveStateData
import com.mochi.emulator.emulatorapi.SaveStateInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * melonDS Core Implementation for Nintendo DS
 * Wraps the native melonDS JNI library
 */
class MelondsCore(
    private val context: Context
) : EmulatorCore {

    companion object {
        private var isLibraryLoaded = false
        private val loadLock = Any()

        fun loadLibrary() {
            synchronized(loadLock) {
                if (!isLibraryLoaded) {
                    System.loadLibrary("melonds-jni")
                    isLibraryLoaded = true
                }
            }
        }
    }

    // Native method declarations (must match JNI function names in melonds_jni.cpp)
    external fun nativeInitialize(assetManager: android.content.res.AssetManager, biosPath: String, firmwarePath: String): Boolean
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
    external fun nativeSetInput(player: Int, buttons: Int, touchX: Int, touchY: Int, touchPressure: Int): Unit
    external fun nativeSetCoreOption(key: String, value: String): Unit
    external fun nativeGetCoreOption(key: String): String
    external fun nativeReset(): Unit
    external fun nativeHardReset(): Unit
    external fun nativeTakeScreenshot(): ByteArray?
    external fun nativeSetFastForward(enabled: Boolean, speed: Float): Unit
    external fun nativeSetRewind(enabled: Boolean): Unit
    external fun nativeRewindStep(): Unit
    // JNI uses nativeGetFrames with two buffers instead of separate top/bottom
    external fun nativeGetFrames(topBuffer: ByteBuffer, bottomBuffer: ByteBuffer, width: Int, height: Int): Unit
    external fun nativeSetCheats(codes: Array<String>, descriptions: Array<String>, enabled: BooleanArray): Unit
    external fun nativeIsRunning(): Boolean
    external fun nativeIsGameLoaded(): Boolean
    external fun nativeSetScreenLayout(layout: Int): Unit
    external fun nativeSwapScreens(swap: Boolean): Unit
    external fun nativeSetGapSize(gap: Int): Unit
    external fun nativeSetMicrophoneInput(enabled: Boolean, data: ByteArray): Unit
    external fun nativeSetMotionData(x: Float, y: Float, z: Float): Unit
    external fun nativeSetWiFiEnabled(enabled: Boolean): Unit
    external fun nativeRelease(): Unit

    // Core properties
    override val coreId = "melonds"
    override val coreName = "melonDS"
    override val coreVersion = "0.9.5"
    override val coreAuthor = "StapleButter, contributors"
    override val coreLicense = "GPL-3.0-or-later"
    override val consoleType = ConsoleType.NINTENDO_DS
    override val features = CoreFeatures(
        saveStates = true,
        saveRam = true,
        rewind = true,
        fastForward = true,
        cheats = true,
        multiplayer = true,
        linkCable = false,
        netplay = false,
        customResolution = true,
        shaders = true,
        filters = true,
        touchControls = true,
        controllerSupport = true,
        microphone = true,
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
    private var frameWidth = 256
    private var frameHeight = 192
    private var screenLayout = ScreenLayout.VERTICAL
    private var screensSwapped = false
    private var biosPath = ""
    private var firmwarePath = ""

    init {
        MelondsCore.loadLibrary()
        // Default paths for BIOS and firmware
        biosPath = context.filesDir.absolutePath + "/bios"
        firmwarePath = context.filesDir.absolutePath + "/firmware"
        File(biosPath).mkdirs()
        File(firmwarePath).mkdirs()
    }

    override suspend fun initialize(config: EmulatorConfig): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            saveDirectory = context.filesDir.absolutePath + "/saves"
            File(saveDirectory).mkdirs()

            val assetManager = context.assets
            val success = nativeInitialize(assetManager, biosPath, firmwarePath)
            if (success) {
                _isRunning.value = false
                _isGameLoaded.value = false
                Result.success(Unit)
            } else {
                Result.failure("Failed to initialize melonDS core. Make sure BIOS and firmware files are present.")
            }
        } catch (e: Exception) {
            Result.failure("melonDS initialization failed: ${e.message}", e)
        }
    }

    override suspend fun loadGame(path: String, type: ConsoleType? = null): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            currentRomPath = path
            val success = nativeLoadGame(path)
            if (success) {
                _isGameLoaded.value = true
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
        // melonDS button mapping for DS:
        // A=0, B=1, SELECT=2, START=3, RIGHT=4, LEFT=5, UP=6, DOWN=7, R=8, L=9, X=10, Y=11
        var buttons = 0
        if (input.buttons and 0x01 != 0) buttons = buttons or (1 shl 0)    // A
        if (input.buttons and 0x02 != 0) buttons = buttons or (1 shl 1)    // B
        if (input.buttons and 0x04 != 0) buttons = buttons or (1 shl 2)    // Select
        if (input.buttons and 0x08 != 0) buttons = buttons or (1 shl 3)    // Start
        if (input.buttons and 0x10 != 0) buttons = buttons or (1 shl 4)    // Right
        if (input.buttons and 0x20 != 0) buttons = buttons or (1 shl 5)    // Left
        if (input.buttons and 0x40 != 0) buttons = buttons or (1 shl 6)    // Up
        if (input.buttons and 0x80 != 0) buttons = buttons or (1 shl 7)    // Down
        if (input.buttons and 0x100 != 0) buttons = buttons or (1 shl 8)   // R
        if (input.buttons and 0x200 != 0) buttons = buttons or (1 shl 9)   // L
        if (input.buttons and 0x400 != 0) buttons = buttons or (1 shl 10)  // X
        if (input.buttons and 0x800 != 0) buttons = buttons or (1 shl 11)  // Y

        // Touch coordinates (0-255 for x, 0-191 for y)
        val touchX = if (input.touchX >= 0) (input.touchX * 255).toInt() else -1
        val touchY = if (input.touchY >= 0) (input.touchY * 191).toInt() else -1
        val touchPressure = (input.touchPressure * 255).toInt()

        nativeSetInput(player, buttons, touchX, touchY, touchPressure)
    }

    override suspend fun setCoreOption(key: String, value: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            nativeSetCoreOption(key, value)
            when (key) {
                "screen_layout" -> screenLayout = ScreenLayout.valueOf(value.uppercase())
                "swap_screens" -> screensSwapped = value.toBoolean()
                "gap_size" -> nativeSetGapSize(value.toInt())
                "wifi_enabled" -> nativeSetWiFiEnabled(value.toBoolean())
            }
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
            CoreOption("bios_path", "BIOS Path", "Path to DS BIOS files (bios7.bin, bios9.bin, firmware.bin)", CoreOption.OptionType.STRING, ""),
            CoreOption("screen_layout", "Screen Layout", "How to display dual screens", CoreOption.OptionType.ENUM, "VERTICAL",
                listOf("AUTO", "VERTICAL", "HORIZONTAL", "SIDE_BY_SIDE", "TOP_LARGE", "BOTTOM_LARGE", "SINGLE_TOP", "SINGLE_BOTTOM")),
            CoreOption("swap_screens", "Swap Screens", "Swap top and bottom screens", CoreOption.OptionType.BOOLEAN, "false"),
            CoreOption("gap_size", "Screen Gap", "Gap between screens in pixels", CoreOption.OptionType.INTEGER, "0", minValue = 0f, maxValue = 50f),
            CoreOption("cpu_mode", "CPU Mode", "CPU emulation mode", CoreOption.OptionType.ENUM, "INTERPRETER", listOf("INTERPRETER", "JIT")),
            CoreOption("frameskip", "Frame Skip", "Number of frames to skip", CoreOption.OptionType.INTEGER, "0", listOf("0", "1", "2", "3", "4", "5"), 0f, 5f),
            CoreOption("vsync", "VSync", "Enable vertical sync", CoreOption.OptionType.BOOLEAN, "true"),
            CoreOption("linear_filter", "Linear Filter", "Enable linear texture filtering", CoreOption.OptionType.BOOLEAN, "true"),
            CoreOption("audio_sync", "Audio Sync", "Synchronize emulation to audio", CoreOption.OptionType.BOOLEAN, "true"),
            CoreOption("mic_enabled", "Microphone", "Enable microphone input", CoreOption.OptionType.BOOLEAN, "false"),
            CoreOption("mic_noise", "Microphone Noise", "Add noise to microphone input", CoreOption.OptionType.BOOLEAN, "false"),
            CoreOption("cheats", "Cheats", "Enable cheat support", CoreOption.OptionType.BOOLEAN, "true"),
            CoreOption("wifi_enabled", "WiFi", "Enable WiFi emulation", CoreOption.OptionType.BOOLEAN, "false"),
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
                // Fallback: capture current frames
                val frames = getCurrentFrames().getOrNull()
                if (frames != null) {
                    // Would need to combine frames into single image
                    Result.success(frames.first.data)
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
            // For single screen mode, return top screen
            val topBuffer = ByteBuffer.allocateDirect(frameWidth * frameHeight * 4).order(ByteOrder.nativeOrder())
            val bottomBuffer = ByteBuffer.allocateDirect(frameWidth * frameHeight * 4).order(ByteOrder.nativeOrder())

            // JNI uses single function with two buffers
            nativeGetFrames(topBuffer, bottomBuffer, frameWidth, frameHeight)

            val data = ByteArray(topBuffer.remaining())
            topBuffer.get(data)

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
        try {
            val topBuffer = ByteBuffer.allocateDirect(frameWidth * frameHeight * 4).order(ByteOrder.nativeOrder())
            val bottomBuffer = ByteBuffer.allocateDirect(frameWidth * frameHeight * 4).order(ByteOrder.nativeOrder())

            // JNI uses single function with two buffers
            nativeGetFrames(topBuffer, bottomBuffer, frameWidth, frameHeight)

            val topData = ByteArray(topBuffer.remaining())
            topBuffer.get(topData)

            val bottomData = ByteArray(bottomBuffer.remaining())
            bottomBuffer.get(bottomData)

            val topFrame = FrameData(
                width = frameWidth,
                height = frameHeight,
                format = FrameFormat.RGBA8888,
                data = topData,
                stride = frameWidth * 4
            )

            val bottomFrame = FrameData(
                width = frameWidth,
                height = frameHeight,
                format = FrameFormat.RGBA8888,
                data = bottomData,
                stride = frameWidth * 4
            )

            // Apply screen swap if needed
            if (screensSwapped) {
                Result.success(bottomFrame to topFrame)
            } else {
                Result.success(topFrame to bottomFrame)
            }
        } catch (e: Exception) {
            Result.failure("Failed to get frames: ${e.message}", e)
        }
    }

    override suspend fun setScreenLayout(layout: ScreenLayout): Result<Unit> = withContext(Dispatchers.IO) {
        screenLayout = layout
        nativeSetScreenLayout(layout.ordinal)
        Result.success(Unit)
    }

    override suspend fun swapScreens(swap: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        screensSwapped = swap
        nativeSwapScreens(swap)
        Result.success(Unit)
    }

    override suspend fun setMicrophoneInput(enabled: Boolean, data: ByteArray?): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val micData = data ?: ByteArray(0)
            nativeSetMicrophoneInput(enabled, micData)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure("Failed to set microphone input: ${e.message}", e)
        }
    }

    override suspend fun setMotionData(x: Float, y: Float, z: Float): Result<Unit> = withContext(Dispatchers.IO) {
        // Not applicable for DS (no gyroscope)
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
            MemoryDomain("BIOS7 (ARM7)", 0x4000, "cpu", true, false, false),
            MemoryDomain("BIOS9 (ARM9)", 0x8000, "cpu", true, false, false),
            MemoryDomain("WRAM (ARM9)", 0x40000, "cpu", true, true, true),
            MemoryDomain("IRAM (ARM9)", 0x8000, "cpu", true, true, true),
            MemoryDomain("VRAM (ARM9)", 0x80000, "ppu", true, true, true),
            MemoryDomain("OAM", 0x400, "ppu", true, true, true),
            MemoryDomain("PALRAM", 0x400, "ppu", true, true, true),
            MemoryDomain("SRAM", 0x20000, "cpu", true, true, true),
            MemoryDomain("ROM (ARM9)", 0x2000000, "cpu", true, false, false),
            MemoryDomain("WRAM (ARM7)", 0x8000, "cpu", true, true, true),
            MemoryDomain("IRAM (ARM7)", 0x8000, "cpu", true, true, true),
            MemoryDomain("ROM (ARM7)", 0x20000, "cpu", true, false, false)
        )
        Result.success(domains)
    }

    override suspend fun readMemory(domain: String, address: Long, size: Int): Result<ByteArray> = withContext(Dispatchers.IO) {
        Result.failure("Memory reading not implemented for melonDS")
    }

    override suspend fun writeMemory(domain: String, address: Long, data: ByteArray): Result<Unit> = withContext(Dispatchers.IO) {
        Result.failure("Memory writing not implemented for melonDS")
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

    fun setBiosPath(path: String) {
        biosPath = path
    }

    fun setFirmwarePath(path: String) {
        firmwarePath = path
    }
}