package com.mochi.emulator.preferences

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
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
    private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
    private val KEY_ACCENT_COLOR = intPreferencesKey("accent_color")
    private val KEY_LANGUAGE = stringPreferencesKey("language")
    private val KEY_AUTO_SAVE = booleanPreferencesKey("auto_save")
    private val KEY_AUTO_SAVE_INTERVAL = longPreferencesKey("auto_save_interval")
    private val KEY_FAST_FORWARD_SPEED = floatPreferencesKey("fast_forward_speed")
    private val KEY_REWIND_ENABLED = booleanPreferencesKey("rewind_enabled")
    private val KEY_REWIND_BUFFER_SIZE = intPreferencesKey("rewind_buffer_size")
    private val KEY_HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback")
    private val KEY_SCREEN_ORIENTATION = stringPreferencesKey("screen_orientation")
    private val KEY_KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
    private val KEY_VOLUME = floatPreferencesKey("volume")
    private val KEY_AUDIO_LATENCY = intPreferencesKey("audio_latency")
    private val KEY_SHOW_FPS = booleanPreferencesKey("show_fps")
    private val KEY_SHOW_BATTERY = booleanPreferencesKey("show_battery")
    private val KEY_CONFIRM_EXIT = booleanPreferencesKey("confirm_exit")
    private val KEY_AUTO_HIDE_CONTROLS = booleanPreferencesKey("auto_hide_controls")
    private val KEY_CONTROLS_HIDE_DELAY = intPreferencesKey("controls_hide_delay")
    private val KEY_GAME_BOY_FILTER = stringPreferencesKey("gameboy_filter")
    private val KEY_GBA_FILTER = stringPreferencesKey("gba_filter")
    private val KEY_DS_FILTER = stringPreferencesKey("ds_filter")
    private val KEY_DS_SCREEN_LAYOUT = stringPreferencesKey("ds_screen_layout")
    private val KEY_DS_SWAP_SCREENS = booleanPreferencesKey("ds_swap_screens")
    private val KEY_DS_GAP_SIZE = intPreferencesKey("ds_gap_size")
    private val KEY_CONTROLLER_PROFILE_GB = stringPreferencesKey("controller_profile_gb")
    private val KEY_CONTROLLER_PROFILE_GBC = stringPreferencesKey("controller_profile_gbc")
    private val KEY_CONTROLLER_PROFILE_GBA = stringPreferencesKey("controller_profile_gba")
    private val KEY_CONTROLLER_PROFILE_NDS = stringPreferencesKey("controller_profile_nds")
    private val KEY_LAST_OPENED_FOLDER = stringPreferencesKey("last_opened_folder")
    private val KEY_GRID_VIEW = booleanPreferencesKey("grid_view")
    private val KEY_SORT_ORDER = stringPreferencesKey("sort_order")
    private val KEY_SHOW_CLOCK = booleanPreferencesKey("show_clock")
    private val KEY_ANIMATIONS_ENABLED = booleanPreferencesKey("animations_enabled")
    private val KEY_REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
    private val KEY_BIOMETRIC_LOCK = booleanPreferencesKey("biometric_lock")
    private val KEY_CLOUD_SYNC_ENABLED = booleanPreferencesKey("cloud_sync_enabled")
    private val KEY_CLOUD_PROVIDER = stringPreferencesKey("cloud_provider")
    private val KEY_MULTIPLAYER_PORT = intPreferencesKey("multiplayer_port")
    private val KEY_MULTIPLAYER_DISCOVERY = booleanPreferencesKey("multiplayer_discovery")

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