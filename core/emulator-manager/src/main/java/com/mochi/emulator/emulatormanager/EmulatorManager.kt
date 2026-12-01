package com.mochi.emulator.emulatormanager

import com.mochi.emulator.common.model.ConsoleType
import com.mochi.emulator.common.model.CoreFeatures
import com.mochi.emulator.common.model.CoreInfo
import com.mochi.emulator.common.model.EmulatorConfig
import com.mochi.emulator.common.model.GameMetadata
import com.mochi.emulator.database.entity.Game
import com.mochi.emulator.emulatorapi.ControllerInput
import com.mochi.emulator.emulatorapi.EmulatorCallback
import com.mochi.emulator.emulatorapi.EmulatorCore
import com.mochi.emulator.emulatorapi.EmulatorFactory
import com.mochi.emulator.emulatorapi.EmulatorInstanceConfig
import com.mochi.emulator.emulatorapi.EmulatorState
import com.mochi.emulator.emulatorapi.FrameData
import com.mochi.emulator.emulatorapi.Result
import com.mochi.emulator.emulatorapi.SaveStateData
import com.mochi.emulator.emulatorapi.SaveStateInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EmulatorManager @Inject constructor(
    private val factories: List<EmulatorFactory>
) {
    private val activeEmulators = ConcurrentHashMap<Long, EmulatorInstance>()
    private val coreCache = ConcurrentHashMap<String, EmulatorCore>()

    private val _state = MutableStateFlow<EmulatorState>(EmulatorState.UNINITIALIZED)
    val state: Flow<EmulatorState> = _state.asStateFlow()

    private val _currentGame = MutableStateFlow<Game?>(null)
    val currentGame: Flow<Game?> = _currentGame.asStateFlow()

    private val _currentFrame = MutableStateFlow<FrameData?>(null)
    val currentFrame: Flow<FrameData?> = _currentFrame.asStateFlow()

    private val _currentFrames = MutableStateFlow<Pair<FrameData, FrameData?>?>(null)
    val currentFrames: Flow<Pair<FrameData, FrameData?>?> = _currentFrames.asStateFlow()

    private val _currentFps = MutableStateFlow<Int>(0)
    val currentFps: Flow<Int> = _currentFps.asStateFlow()

    private val _emulationSpeed = MutableStateFlow<Float>(1.0f)
    val emulationSpeed: Flow<Float> = _emulationSpeed.asStateFlow()

    private var currentInstance: EmulatorInstance? = null
    private var frameCallback: ((FrameData?) -> Unit)? = null
    private var dualFrameCallback: ((Pair<FrameData, FrameData?>?) -> Unit)? = null

    init {
        // Initialize default factories
    }

    fun getSupportedConsoles(): List<ConsoleType> {
        return factories.flatMap { it.getSupportedConsoles() }.distinct()
    }

    fun getCoreInfo(consoleType: ConsoleType): CoreInfo? {
        return factories.mapNotNull { it.getCoreInfo(consoleType) }.firstOrNull()
    }

    fun getAvailableCores(consoleType: ConsoleType): List<CoreInfo> {
        return factories.mapNotNull { it.getCoreInfo(consoleType) }
    }

    suspend fun createInstance(config: EmulatorInstanceConfig): Result<EmulatorInstance> {
        return try {
            val factory = factories.find { it.getCoreInfo(config.consoleType)?.coreId == config.coreId }
                ?: factories.find { config.consoleType in it.getSupportedConsoles() }

            val core = factory?.createCore(config.consoleType)
                ?: return Result.failure("No factory found for console: ${config.consoleType}")

            val instance = EmulatorInstance(core, config)
            val initResult = core.initialize(config.config)

            if (initResult.isFailure()) {
                return Result.failure("Failed to initialize core: ${initResult.getOrNull()?.error}")
            }

            val loadResult = core.loadGame(config.romPath)
            if (loadResult.isFailure()) {
                core.release()
                return Result.failure("Failed to load game: ${loadResult.getOrNull()?.error}")
            }

            activeEmulators[config.romPath.hashCode().toLong()] = instance
            currentInstance = instance
            _state.value = EmulatorState.RUNNING

            Result.success(instance)
        } catch (e: Exception) {
            Result.failure("Failed to create emulator instance: ${e.message}", e)
        }
    }

    suspend fun loadGame(game: Game, config: EmulatorConfig): Result<EmulatorInstance> {
        return createInstance(EmulatorInstanceConfig(
            consoleType = ConsoleType.valueOf(game.consoleType.uppercase()),
            coreId = config.coreId,
            romPath = game.filePath,
            saveDirectory = "", // TODO: Get from preferences
            config = config,
            callback = object : EmulatorCallback {
                override fun onStateChanged(state: EmulatorState) {
                    _state.value = state
                }

                override fun onError(error: String) {
                    _state.value = EmulatorState.ERROR
                }

                override fun onSaveStateCompleted(slot: Int, success: Boolean) {
                    // Handle save state completion
                }

                override fun onLoadStateCompleted(slot: Int, success: Boolean) {
                    // Handle load state completion
                }

                override fun onScreenshotTaken(data: ByteArray?) {
                    // Handle screenshot
                }

                override fun onBatteryLow() {
                    // Handle battery low
                }

                override fun onCheatToggled(cheat: com.mochi.emulator.emulatorapi.CheatCode, enabled: Boolean) {
                    // Handle cheat toggle
                }
            }
        ))
    }

    suspend fun start(): Result<Unit> {
        return currentInstance?.core?.start() ?: Result.failure("No active emulator instance")
    }

    suspend fun pause(): Result<Unit> {
        return currentInstance?.core?.pause() ?: Result.failure("No active emulator instance")
    }

    suspend fun resume(): Result<Unit> {
        return currentInstance?.core?.resume() ?: Result.failure("No active emulator instance")
    }

    suspend fun stop(): Result<Unit> {
        val result = currentInstance?.core?.stop() ?: Result.failure("No active emulator instance")
        currentInstance = null
        _state.value = EmulatorState.STOPPED
        _currentGame.value = null
        _currentFrame.value = null
        _currentFrames.value = null
        return result
    }

    suspend fun saveState(slot: Int, name: String? = null): Result<SaveStateData> {
        return currentInstance?.core?.saveState(slot, name) ?: Result.failure("No active emulator instance")
    }

    suspend fun loadState(slot: Int): Result<Unit> {
        return currentInstance?.core?.loadState(slot) ?: Result.failure("No active emulator instance")
    }

    suspend fun listSaveStates(): Result<List<SaveStateInfo>> {
        return currentInstance?.core?.listSaveStates() ?: Result.failure("No active emulator instance")
    }

    suspend fun saveRam(): Result<ByteArray> {
        return currentInstance?.core?.saveRam() ?: Result.failure("No active emulator instance")
    }

    suspend fun setControllerInput(player: Int, input: ControllerInput) {
        currentInstance?.core?.setControllerInput(player, input)
    }

    suspend fun setCoreOption(key: String, value: String): Result<Unit> {
        return currentInstance?.core?.setCoreOption(key, value) ?: Result.failure("No active emulator instance")
    }

    suspend fun getCoreOption(key: String): Result<String?> {
        return currentInstance?.core?.getCoreOption(key) ?: Result.failure("No active emulator instance")
    }

    suspend fun getCoreOptions(): Result<List<com.mochi.emulator.emulatorapi.CoreOption>> {
        return currentInstance?.core?.getCoreOptions() ?: Result.failure("No active emulator instance")
    }

    suspend fun reset(): Result<Unit> {
        return currentInstance?.core?.reset() ?: Result.failure("No active emulator instance")
    }

    suspend fun hardReset(): Result<Unit> {
        return currentInstance?.core?.hardReset() ?: Result.failure("No active emulator instance")
    }

    suspend fun takeScreenshot(): Result<ByteArray> {
        return currentInstance?.core?.takeScreenshot() ?: Result.failure("No active emulator instance")
    }

    suspend fun setFastForward(enabled: Boolean, speed: Float): Result<Unit> {
        _emulationSpeed.value = if (enabled) speed else 1.0f
        return currentInstance?.core?.setFastForward(enabled, speed) ?: Result.failure("No active emulator instance")
    }

    suspend fun setRewind(enabled: Boolean): Result<Unit> {
        return currentInstance?.core?.setRewind(enabled) ?: Result.failure("No active emulator instance")
    }

    suspend fun rewindStep(): Result<Unit> {
        return currentInstance?.core?.rewindStep() ?: Result.failure("No active emulator instance")
    }

    suspend fun setScreenLayout(layout: com.mochi.emulator.common.model.ScreenLayout): Result<Unit> {
        return currentInstance?.core?.setScreenLayout(layout) ?: Result.failure("No active emulator instance")
    }

    suspend fun swapScreens(swap: Boolean): Result<Unit> {
        return currentInstance?.core?.swapScreens(swap) ?: Result.failure("No active emulator instance")
    }

    suspend fun setMicrophoneInput(enabled: Boolean, data: ByteArray?): Result<Unit> {
        return currentInstance?.core?.setMicrophoneInput(enabled, data) ?: Result.failure("No active emulator instance")
    }

    suspend fun setMotionData(x: Float, y: Float, z: Float): Result<Unit> {
        return currentInstance?.core?.setMotionData(x, y, z) ?: Result.failure("No active emulator instance")
    }

    suspend fun setCheats(cheats: List<com.mochi.emulator.emulatorapi.CheatCode>): Result<Unit> {
        return currentInstance?.core?.setCheats(cheats) ?: Result.failure("No active emulator instance")
    }

    fun setFrameCallback(callback: (FrameData?) -> Unit) {
        frameCallback = callback
    }

    fun setDualFrameCallback(callback: (Pair<FrameData, FrameData?>?) -> Unit) {
        dualFrameCallback = callback
    }

    fun updateFrame(frame: FrameData?) {
        _currentFrame.value = frame
        frameCallback?.invoke(frame)
    }

    fun updateDualFrames(frames: Pair<FrameData, FrameData?>?) {
        _currentFrames.value = frames
        dualFrameCallback?.invoke(frames)
    }

    fun updateFps(fps: Int) {
        _currentFps.value = fps
    }

    fun updateEmulationSpeed(speed: Float) {
        _emulationSpeed.value = speed
    }

    fun getActiveInstance(): EmulatorInstance? = currentInstance

    fun isRunning(): Boolean = _state.value == EmulatorState.RUNNING

    fun isPaused(): Boolean = _state.value == EmulatorState.PAUSED

    suspend fun releaseAll() {
        activeEmulators.values.forEach { it.core.release() }
        activeEmulators.clear()
        coreCache.clear()
        currentInstance = null
        _state.value = EmulatorState.UNINITIALIZED
    }

    data class EmulatorInstance(
        val core: EmulatorCore,
        val config: EmulatorInstanceConfig
    )
}

interface EmulatorManagerCallback {
    fun onGameLoaded(game: Game)
    fun onGameUnloaded()
    fun onStateChanged(state: EmulatorState)
    fun onError(error: String)
    fun onSaveStateReady(slot: Int)
    fun onScreenshotReady(data: ByteArray)
}