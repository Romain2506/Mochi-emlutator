package com.mochi.emulator.preferences

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesKeys
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.rxjava3.RxPreferenceDataStoreBuilder
import androidx.datastore.rxjava3.RxDataStore
import com.mochi.emulator.designsystem.theme.ThemeMode
import io.reactivex.rxjava3.core.Completable
import io.reactivex.rxjava3.core.Flowable
import io.reactivex.rxjava3.core.Single
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.rx3.asFlow
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferencesManager @Inject constructor(
    private val context: Context
) {
    private val dataStore: RxDataStore<Preferences> = RxPreferenceDataStoreBuilder(context, "mochi_preferences").build()

    // Keys
    private val KEY_THEME_MODE = PreferencesKeys.stringKey("theme_mode")
    private val KEY_ACCENT_COLOR = PreferencesKeys.intKey("accent_color")
    private val KEY_LANGUAGE = PreferencesKeys.stringKey("language")
    private val KEY_AUTO_SAVE = PreferencesKeys.booleanKey("auto_save")
    private val KEY_AUTO_SAVE_INTERVAL = PreferencesKeys.longKey("auto_save_interval")
    private val KEY_FAST_FORWARD_SPEED = PreferencesKeys.floatKey("fast_forward_speed")
    private val KEY_REWIND_ENABLED = PreferencesKeys.booleanKey("rewind_enabled")
    private val KEY_REWIND_BUFFER_SIZE = PreferencesKeys.intKey("rewind_buffer_size")
    private val KEY_HAPTIC_FEEDBACK = PreferencesKeys.booleanKey("haptic_feedback")
    private val KEY_SCREEN_ORIENTATION = PreferencesKeys.stringKey("screen_orientation")
    private val KEY_KEEP_SCREEN_ON = PreferencesKeys.booleanKey("keep_screen_on")
    private val KEY_VOLUME = PreferencesKeys.floatKey("volume")
    private val KEY_AUDIO_LATENCY = PreferencesKeys.intKey("audio_latency")
    private val KEY_SHOW_FPS = PreferencesKeys.booleanKey("show_fps")
    private val KEY_SHOW_BATTERY = PreferencesKeys.booleanKey("show_battery")
    private val KEY_CONFIRM_EXIT = PreferencesKeys.booleanKey("confirm_exit")
    private val KEY_AUTO_HIDE_CONTROLS = PreferencesKeys.booleanKey("auto_hide_controls")
    private val KEY_CONTROLS_HIDE_DELAY = PreferencesKeys.intKey("controls_hide_delay")
    private val KEY_GAME_BOY_FILTER = PreferencesKeys.stringKey("gameboy_filter")
    private val KEY_GBA_FILTER = PreferencesKeys.stringKey("gba_filter")
    private val KEY_DS_FILTER = PreferencesKeys.stringKey("ds_filter")
    private val KEY_DS_SCREEN_LAYOUT = PreferencesKeys.stringKey("ds_screen_layout")
    private val KEY_DS_SWAP_SCREENS = PreferencesKeys.booleanKey("ds_swap_screens")
    private val KEY_DS_GAP_SIZE = PreferencesKeys.intKey("ds_gap_size")
    private val KEY_CONTROLLER_PROFILE_GB = PreferencesKeys.stringKey("controller_profile_gb")
    private val KEY_CONTROLLER_PROFILE_GBC = PreferencesKeys.stringKey("controller_profile_gbc")
    private val KEY_CONTROLLER_PROFILE_GBA = PreferencesKeys.stringKey("controller_profile_gba")
    private val KEY_CONTROLLER_PROFILE_NDS = PreferencesKeys.stringKey("controller_profile_nds")
    private val KEY_LAST_OPENED_FOLDER = PreferencesKeys.stringKey("last_opened_folder")
    private val KEY_GRID_VIEW = PreferencesKeys.booleanKey("grid_view")
    private val KEY_SORT_ORDER = PreferencesKeys.stringKey("sort_order")
    private val KEY_SHOW_CLOCK = PreferencesKeys.booleanKey("show_clock")
    private val KEY_ANIMATIONS_ENABLED = PreferencesKeys.booleanKey("animations_enabled")
    private val KEY_REDUCE_MOTION = PreferencesKeys.booleanKey("reduce_motion")
    private val KEY_BIOMETRIC_LOCK = PreferencesKeys.booleanKey("biometric_lock")
    private val KEY_CLOUD_SYNC_ENABLED = PreferencesKeys.booleanKey("cloud_sync_enabled")
    private val KEY_CLOUD_PROVIDER = PreferencesKeys.stringKey("cloud_provider")
    private val KEY_MULTIPLAYER_PORT = PreferencesKeys.intKey("multiplayer_port")
    private val KEY_MULTIPLAYER_DISCOVERY = PreferencesKeys.booleanKey("multiplayer_discovery")

    // Theme
    val themeMode: Flow<ThemeMode> = dataStore.data
        .asFlow()
        .map { prefs ->
            val modeString = prefs[KEY_THEME_MODE] ?: ThemeMode.SYSTEM.name
            ThemeMode.valueOf(modeString)
        }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it[KEY_THEME_MODE] = mode.name }
        }.await()
    }

    // Accent color
    val accentColor: Flow<Int?> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_ACCENT_COLOR] }

    suspend fun setAccentColor(color: Int?) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit {
                if (color != null) it[KEY_ACCENT_COLOR] = color
                else it.remove(KEY_ACCENT_COLOR)
            }
        }.await()
    }

    // Language
    val language: Flow<String> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_LANGUAGE] ?: "system" }

    suspend fun setLanguage(lang: String) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it[KEY_LANGUAGE] = lang }
        }.await()
    }

    // Auto-save
    val autoSave: Flow<Boolean> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_AUTO_SAVE] ?: true }

    suspend fun setAutoSave(enabled: Boolean) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it[KEY_AUTO_SAVE] = enabled }
        }.await()
    }

    val autoSaveInterval: Flow<Long> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_AUTO_SAVE_INTERVAL] ?: 300000L } // 5 minutes

    suspend fun setAutoSaveInterval(interval: Long) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it[KEY_AUTO_SAVE_INTERVAL] = interval }
        }.await()
    }

    // Fast forward
    val fastForwardSpeed: Flow<Float> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_FAST_FORWARD_SPEED] ?: 2.0f }

    suspend fun setFastForwardSpeed(speed: Float) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it[KEY_FAST_FORWARD_SPEED] = speed }
        }.await()
    }

    // Rewind
    val rewindEnabled: Flow<Boolean> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_REWIND_ENABLED] ?: false }

    suspend fun setRewindEnabled(enabled: Boolean) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it[KEY_REWIND_ENABLED] = enabled }
        }.await()
    }

    val rewindBufferSize: Flow<Int> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_REWIND_BUFFER_SIZE] ?: 60 } // 60 seconds

    suspend fun setRewindBufferSize(size: Int) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it[KEY_REWIND_BUFFER_SIZE] = size }
        }.await()
    }

    // Haptic feedback
    val hapticFeedback: Flow<Boolean> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_HAPTIC_FEEDBACK] ?: true }

    suspend fun setHapticFeedback(enabled: Boolean) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it[KEY_HAPTIC_FEEDBACK] = enabled }
        }.await()
    }

    // Screen orientation
    val screenOrientation: Flow<String> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_SCREEN_ORIENTATION] ?: "sensor" }

    suspend fun setScreenOrientation(orientation: String) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it[KEY_SCREEN_ORIENTATION] = orientation }
        }.await()
    }

    // Keep screen on
    val keepScreenOn: Flow<Boolean> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_KEEP_SCREEN_ON] ?: true }

    suspend fun setKeepScreenOn(enabled: Boolean) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it[KEY_KEEP_SCREEN_ON] = enabled }
        }.await()
    }

    // Volume
    val volume: Flow<Float> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_VOLUME] ?: 1.0f }

    suspend fun setVolume(vol: Float) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it[KEY_VOLUME] = vol.coerceIn(0.0f, 1.0f) }
        }.await()
    }

    // Audio latency
    val audioLatency: Flow<Int> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_AUDIO_LATENCY] ?: 100 }

    suspend fun setAudioLatency(latency: Int) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it[KEY_AUDIO_LATENCY] = latency.coerceIn(10, 500) }
        }.await()
    }

    // Show FPS
    val showFps: Flow<Boolean> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_SHOW_FPS] ?: false }

    suspend fun setShowFps(show: Boolean) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it[KEY_SHOW_FPS] = show }
        }.await()
    }

    // Show battery
    val showBattery: Flow<Boolean> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_SHOW_BATTERY] ?: true }

    suspend fun setShowBattery(show: Boolean) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it[KEY_SHOW_BATTERY] = show }
        }.await()
    }

    // Confirm exit
    val confirmExit: Flow<Boolean> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_CONFIRM_EXIT] ?: true }

    suspend fun setConfirmExit(confirm: Boolean) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it[KEY_CONFIRM_EXIT] = confirm }
        }.await()
    }

    // Auto-hide controls
    val autoHideControls: Flow<Boolean> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_AUTO_HIDE_CONTROLS] ?: true }

    suspend fun setAutoHideControls(enabled: Boolean) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it[KEY_AUTO_HIDE_CONTROLS] = enabled }
        }.await()
    }

    val controlsHideDelay: Flow<Int> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_CONTROLS_HIDE_DELAY] ?: 3000 }

    suspend fun setControlsHideDelay(delay: Int) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it[KEY_CONTROLS_HIDE_DELAY] = delay.coerceIn(1000, 30000) }
        }.await()
    }

    // Filters
    val gameBoyFilter: Flow<String> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_GAME_BOY_FILTER] ?: "LCD_GRID" }

    suspend fun setGameBoyFilter(filter: String) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it[KEY_GAME_BOY_FILTER] = filter }
        }.await()
    }

    val gbaFilter: Flow<String> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_GBA_FILTER] ?: "BILINEAR" }

    suspend fun setGbaFilter(filter: String) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it[KEY_GBA_FILTER] = filter }
        }.await()
    }

    val dsFilter: Flow<String> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_DS_FILTER] ?: "BILINEAR" }

    suspend fun setDsFilter(filter: String) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it[KEY_DS_FILTER] = filter }
        }.await()
    }

    // DS Screen layout
    val dsScreenLayout: Flow<String> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_DS_SCREEN_LAYOUT] ?: "AUTO" }

    suspend fun setDsScreenLayout(layout: String) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it[KEY_DS_SCREEN_LAYOUT] = layout }
        }.await()
    }

    val dsSwapScreens: Flow<Boolean> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_DS_SWAP_SCREENS] ?: false }

    suspend fun setDsSwapScreens(swap: Boolean) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it[KEY_DS_SWAP_SCREENS] = swap }
        }.await()
    }

    val dsGapSize: Flow<Int> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_DS_GAP_SIZE] ?: 0 }

    suspend fun setDsGapSize(gap: Int) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it[KEY_DS_GAP_SIZE] = gap.coerceIn(0, 100) }
        }.await()
    }

    // Controller profiles
    val controllerProfileGb: Flow<String?> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_CONTROLLER_PROFILE_GB] }

    suspend fun setControllerProfileGb(profile: String?) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit {
                if (profile != null) it[KEY_CONTROLLER_PROFILE_GB] = profile
                else it.remove(KEY_CONTROLLER_PROFILE_GB)
            }
        }.await()
    }

    val controllerProfileGbc: Flow<String?> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_CONTROLLER_PROFILE_GBC] }

    suspend fun setControllerProfileGbc(profile: String?) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit {
                if (profile != null) it[KEY_CONTROLLER_PROFILE_GBC] = profile
                else it.remove(KEY_CONTROLLER_PROFILE_GBC)
            }
        }.await()
    }

    val controllerProfileGba: Flow<String?> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_CONTROLLER_PROFILE_GBA] }

    suspend fun setControllerProfileGba(profile: String?) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit {
                if (profile != null) it[KEY_CONTROLLER_PROFILE_GBA] = profile
                else it.remove(KEY_CONTROLLER_PROFILE_GBA)
            }
        }.await()
    }

    val controllerProfileNds: Flow<String?> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_CONTROLLER_PROFILE_NDS] }

    suspend fun setControllerProfileNds(profile: String?) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit {
                if (profile != null) it[KEY_CONTROLLER_PROFILE_NDS] = profile
                else it.remove(KEY_CONTROLLER_PROFILE_NDS)
            }
        }.await()
    }

    // Last opened folder
    val lastOpenedFolder: Flow<String?> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_LAST_OPENED_FOLDER] }

    suspend fun setLastOpenedFolder(folder: String?) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit {
                if (folder != null) it[KEY_LAST_OPENED_FOLDER] = folder
                else it.remove(KEY_LAST_OPENED_FOLDER)
            }
        }.await()
    }

    // Grid view
    val gridView: Flow<Boolean> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_GRID_VIEW] ?: true }

    suspend fun setGridView(grid: Boolean) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it[KEY_GRID_VIEW] = grid }
        }.await()
    }

    // Sort order
    val sortOrder: Flow<String> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_SORT_ORDER] ?: "alpha" }

    suspend fun setSortOrder(order: String) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it[KEY_SORT_ORDER] = order }
        }.await()
    }

    // Show clock
    val showClock: Flow<Boolean> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_SHOW_CLOCK] ?: true }

    suspend fun setShowClock(show: Boolean) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it[KEY_SHOW_CLOCK] = show }
        }.await()
    }

    // Animations
    val animationsEnabled: Flow<Boolean> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_ANIMATIONS_ENABLED] ?: true }

    suspend fun setAnimationsEnabled(enabled: Boolean) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it[KEY_ANIMATIONS_ENABLED] = enabled }
        }.await()
    }

    val reduceMotion: Flow<Boolean> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_REDUCE_MOTION] ?: false }

    suspend fun setReduceMotion(reduce: Boolean) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it[KEY_REDUCE_MOTION] = reduce }
        }.await()
    }

    // Biometric lock
    val biometricLock: Flow<Boolean> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_BIOMETRIC_LOCK] ?: false }

    suspend fun setBiometricLock(enabled: Boolean) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it[KEY_BIOMETRIC_LOCK] = enabled }
        }.await()
    }

    // Cloud sync
    val cloudSyncEnabled: Flow<Boolean> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_CLOUD_SYNC_ENABLED] ?: false }

    suspend fun setCloudSyncEnabled(enabled: Boolean) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it[KEY_CLOUD_SYNC_ENABLED] = enabled }
        }.await()
    }

    val cloudProvider: Flow<String?> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_CLOUD_PROVIDER] }

    suspend fun setCloudProvider(provider: String?) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit {
                if (provider != null) it[KEY_CLOUD_PROVIDER] = provider
                else it.remove(KEY_CLOUD_PROVIDER)
            }
        }.await()
    }

    // Multiplayer
    val multiplayerPort: Flow<Int> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_MULTIPLAYER_PORT] ?: 6502 }

    suspend fun setMultiplayerPort(port: Int) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it[KEY_MULTIPLAYER_PORT] = port.coerceIn(1024, 65535) }
        }.await()
    }

    val multiplayerDiscovery: Flow<Boolean> = dataStore.data
        .asFlow()
        .map { prefs -> prefs[KEY_MULTIPLAYER_DISCOVERY] ?: true }

    suspend fun setMultiplayerDiscovery(enabled: Boolean) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it[KEY_MULTIPLAYER_DISCOVERY] = enabled }
        }.await()
    }

    // Reset all preferences
    suspend fun resetAll() {
        dataStore.updateDataAsync { prefs ->
            prefs.edit { it.clear() }
        }.await()
    }
}