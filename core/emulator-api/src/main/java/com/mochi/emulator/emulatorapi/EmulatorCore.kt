package com.mochi.emulator.emulatorapi

import com.mochi.emulator.common.model.ConsoleType
import com.mochi.emulator.common.model.CoreFeatures
import com.mochi.emulator.common.model.CoreInfo
import com.mochi.emulator.common.model.EmulatorConfig
import com.mochi.emulator.common.model.GraphicsOptions
import com.mochi.emulator.common.model.ScreenLayout
import kotlinx.coroutines.flow.Flow

/**
 * Base interface for all emulator cores.
 * Each core implementation must provide this interface.
 */
interface EmulatorCore {
    /** Unique identifier for this core */
    val coreId: String

    /** Human-readable name */
    val coreName: String

    /** Core version */
    val coreVersion: String

    /** Author of the core */
    val coreAuthor: String

    /** License of the core */
    val coreLicense: String

    /** Console type this core emulates */
    val consoleType: ConsoleType

    /** Features supported by this core */
    val features: CoreFeatures

    /**
     * Initialize the core with the given configuration.
     * Must be called before any other method.
     */
    suspend fun initialize(config: EmulatorConfig): Result<Unit>

    /**
     * Load a game from the given file path.
     * @param path Path to the ROM file
     * @param type Console type (for multi-console cores)
     */
    suspend fun loadGame(path: String, type: ConsoleType? = null): Result<Unit>

    /**
     * Load a game from a byte array (for ZIP archives).
     */
    suspend fun loadGameFromBytes(data: ByteArray, fileName: String, type: ConsoleType? = null): Result<Unit>

    /** Start or resume emulation */
    suspend fun start(): Result<Unit>

    /** Pause emulation */
    suspend fun pause(): Result<Unit>

    /** Resume from pause */
    suspend fun resume(): Result<Unit>

    /** Stop emulation and release resources */
    suspend fun stop(): Result<Unit>

    /**
     * Save state to a slot.
     * @param slot Slot number (0-9 for quick saves, 10+ for named saves)
     * @param name Optional name for the save state
     */
    suspend fun saveState(slot: Int, name: String? = null): Result<SaveStateData>

    /**
     * Load state from a slot.
     * @param slot Slot number
     */
    suspend fun loadState(slot: Int): Result<Unit>

    /**
     * Get list of available save states.
     */
    suspend fun listSaveStates(): Result<List<SaveStateInfo>>

    /**
     * Delete a save state.
     */
    suspend fun deleteSaveState(slot: Int): Result<Unit>

    /**
     * Save battery/ SRAM data.
     */
    suspend fun saveRam(): Result<ByteArray>

    /**
     * Load battery/ SRAM data.
     */
    suspend fun loadRam(data: ByteArray): Result<Unit>

    /**
     * Set controller input state.
     * @param player Player index (0-based)
     * @param input Input state as bitfield or structured data
     */
    fun setControllerInput(player: Int, input: ControllerInput)

    /**
     * Set a core option.
     * @param key Option key
     * @param value Option value
     */
    suspend fun setCoreOption(key: String, value: String): Result<Unit>

    /**
     * Get a core option value.
     */
    suspend fun getCoreOption(key: String): Result<String?>

    /**
     * Get list of available core options.
     */
    suspend fun getCoreOptions(): Result<List<CoreOption>>

    /**
     * Reset the emulation (soft reset).
     */
    suspend fun reset(): Result<Unit>

    /**
     * Hard reset (power cycle).
     */
    suspend fun hardReset(): Result<Unit>

    /**
     * Take a screenshot.
     * @return Bitmap data as byte array (PNG)
     */
    suspend fun takeScreenshot(): Result<ByteArray>

    /**
     * Enable/disable fast forward.
     */
    suspend fun setFastForward(enabled: Boolean, speed: Float): Result<Unit>

    /**
     * Enable/disable rewind.
     */
    suspend fun setRewind(enabled: Boolean): Result<Unit>

    /**
     * Step back one frame (for rewind).
     */
    suspend fun rewindStep(): Result<Unit>

    /**
     * Get current frame bitmap for rendering.
     * @return Frame data
     */
    suspend fun getCurrentFrame(): Result<FrameData>

    /**
     * Get current frame for dual-screen systems (DS).
     * @return Pair of top and bottom screen frames
     */
    suspend fun getCurrentFrames(): Result<Pair<FrameData, FrameData?>>

    /**
     * Set screen layout for dual-screen systems.
     */
    suspend fun setScreenLayout(layout: ScreenLayout): Result<Unit>

    /**
     * Swap screens for dual-screen systems.
     */
    suspend fun swapScreens(swap: Boolean): Result<Unit>

    /**
     * Set microphone input (for DS).
     */
    suspend fun setMicrophoneInput(enabled: Boolean, data: ByteArray?): Result<Unit>

    /**
     * Set gyroscope/accelerometer data (for GBA/DS).
     */
    suspend fun setMotionData(x: Float, y: Float, z: Float): Result<Unit>

    /**
     * Apply cheat codes.
     */
    suspend fun setCheats(cheats: List<CheatCode>): Result<Unit>

    /**
     * Get memory domains for debugging.
     */
    suspend fun getMemoryDomains(): Result<List<MemoryDomain>>

    /**
     * Read memory from a domain.
     */
    suspend fun readMemory(domain: String, address: Long, size: Int): Result<ByteArray>

    /**
     * Write memory to a domain.
     */
    suspend fun writeMemory(domain: String, address: Long, data: ByteArray): Result<Unit>

    /**
     * Get the current emulation speed (1.0 = normal).
     */
    val emulationSpeed: Flow<Float>

    /**
     * Get current FPS.
     */
    val currentFps: Flow<Int>

    /**
     * Check if core is currently running.
     */
    val isRunning: Flow<Boolean>

    /**
     * Check if a game is loaded.
     */
    val isGameLoaded: Flow<Boolean>

    /**
     * Release all native resources.
     */
    suspend fun release(): Result<Unit>
}

/**
 * Result wrapper for emulator operations.
 */
sealed interface Result<out T> {
    data class Success<out T>(val value: T) : Result<T>
    data class Failure(val error: String, val cause: Throwable? = null) : Result<Nothing>

    companion object {
        fun <T> success(value: T): Result<T> = Success(value)
        fun <T> failure(error: String, cause: Throwable? = null): Result<T> = Failure(error, cause)
    }

    fun isSuccess(): Boolean = this is Success<*>
    fun isFailure(): Boolean = this is Failure

    fun getOrNull(): T? = when (this) {
        is Success -> value
        is Failure -> null
    }

    fun getOrThrow(): T = when (this) {
        is Success -> value
        is Failure -> throw RuntimeException(error, cause)
    }

    fun onSuccess(action: (T) -> Unit): Result<T> {
        if (this is Success) action(value)
        return this
    }

    fun onFailure(action: (String, Throwable?) -> Unit): Result<T> {
        if (this is Failure) action(error, cause)
        return this
    }

    fun <R> map(transform: (T) -> R): Result<R> = when (this) {
        is Success -> Success(transform(value))
        is Failure -> this
    }

    fun <R> flatMap(transform: (T) -> Result<R>): Result<R> = when (this) {
        is Success -> transform(value)
        is Failure -> this
    }
}

/**
 * Controller input state.
 */
data class ControllerInput(
    val buttons: Int = 0,           // Bitfield of button states
    val analogStickLeft: Pair<Float, Float> = 0.0f to 0.0f,  // -1.0 to 1.0
    val analogStickRight: Pair<Float, Float> = 0.0f to 0.0f,
    val triggerLeft: Float = 0.0f,   // 0.0 to 1.0
    val triggerRight: Float = 0.0f,
    val motionX: Float = 0.0f,
    val motionY: Float = 0.0f,
    val motionZ: Float = 0.0f,
    val touchX: Float = -1.0f,       // -1 = not touching
    val touchY: Float = -1.0f,
    val touchPressure: Float = 0.0f,
)

/**
 * Save state data returned after saving.
 */
data class SaveStateData(
    val slot: Int,
    val name: String?,
    val timestamp: Long = System.currentTimeMillis(),
    val screenshot: ByteArray? = null,
    val playTime: Long = 0,
    val dataPath: String,
    val size: Long,
)

/**
 * Save state info for listing.
 */
data class SaveStateInfo(
    val slot: Int,
    val name: String?,
    val timestamp: Long,
    val screenshot: ByteArray? = null,
    val playTime: Long,
    val coreVersion: String?,
)

/**
 * Core option definition.
 */
data class CoreOption(
    val key: String,
    val name: String,
    val description: String,
    val type: OptionType,
    val defaultValue: String,
    val values: List<String> = emptyList(), // For enum types
    val minValue: Float? = null,          // For numeric types
    val maxValue: Float? = null,
)

enum class OptionType {
    BOOLEAN,
    INTEGER,
    FLOAT,
    STRING,
    ENUM,
}

/**
 * Frame data for rendering.
 */
data class FrameData(
    val width: Int,
    val height: Int,
    val format: FrameFormat,
    val data: ByteArray,
    val stride: Int = 0,  // Bytes per row, 0 = packed
    val timestamp: Long = System.currentTimeMillis(),
)

enum class FrameFormat {
    RGBA8888,
    RGB565,
    BGRA8888,
    ABGR8888,
}

/**
 * Cheat code definition.
 */
data class CheatCode(
    val code: String,
    val description: String,
    val enabled: Boolean = true,
    val type: CheatType = CheatType.ACTION_REPLAY,
)

enum class CheatType {
    GAME_SHARK,
    ACTION_REPLAY,
    CODE_BREAKER,
    RAW,
}

/**
 * Memory domain for debugging.
 */
data class MemoryDomain(
    val name: String,
    val size: Long,
    val addressSpace: String,  // e.g., "cpu", "ppu", "spu"
    val isReadable: Boolean = true,
    val isWritable: Boolean = true,
    val isVolatile: Boolean = false,
)

/**
 * Emulator factory for creating core instances.
 */
interface EmulatorFactory {
    fun createCore(consoleType: ConsoleType): EmulatorCore?
    fun getSupportedConsoles(): List<ConsoleType>
    fun getCoreInfo(consoleType: ConsoleType): CoreInfo?
}

/**
 * Callback interface for emulator events.
 */
interface EmulatorCallback {
    fun onStateChanged(state: EmulatorState)
    fun onError(error: String)
    fun onSaveStateCompleted(slot: Int, success: Boolean)
    fun onLoadStateCompleted(slot: Int, success: Boolean)
    fun onScreenshotTaken(data: ByteArray?)
    fun onBatteryLow()
    fun onCheatToggled(cheat: CheatCode, enabled: Boolean)
}

enum class EmulatorState {
    UNINITIALIZED,
    INITIALIZED,
    LOADING,
    RUNNING,
    PAUSED,
    STOPPED,
    ERROR,
}

/**
 * Configuration for creating an emulator instance.
 */
data class EmulatorInstanceConfig(
    val consoleType: ConsoleType,
    val coreId: String,
    val romPath: String,
    val saveDirectory: String,
    val config: EmulatorConfig,
    val callback: EmulatorCallback? = null,
)