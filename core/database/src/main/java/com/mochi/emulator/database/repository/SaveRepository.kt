package com.mochi.emulator.database.repository

import com.mochi.emulator.database.AppDatabase
import com.mochi.emulator.database.entity.ControllerProfile
import com.mochi.emulator.database.entity.SaveRam
import com.mochi.emulator.database.entity.SaveState
import com.mochi.emulator.database.entity.ThemeEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SaveRepository @Inject constructor(
    private val database: AppDatabase
) {
    private val saveStateDao = database.saveStateDao()
    private val saveRamDao = database.saveRamDao()
    private val controllerProfileDao = database.controllerProfileDao()
    private val themeDao = database.themeDao()

    // Save States
    suspend fun insertSaveState(saveState: SaveState): Long = saveStateDao.insert(saveState)

    suspend fun insertSaveStates(saveStates: List<SaveState>): List<Long> = saveStateDao.insertAll(saveStates)

    suspend fun updateSaveState(saveState: SaveState): Int = saveStateDao.update(saveState)

    suspend fun deleteSaveState(saveState: SaveState): Int = saveStateDao.delete(saveState)

    suspend fun deleteSaveStateById(id: Long): Int = saveStateDao.deleteById(id)

    suspend fun deleteSaveStateByGameAndSlot(gameId: Long, slot: Int): Int =
        saveStateDao.deleteByGameAndSlot(gameId, slot)

    fun getSaveStateById(id: Long): Flow<SaveState?> = saveStateDao.getById(id)

    suspend fun getSaveStateByIdSync(id: Long): SaveState? = saveStateDao.getById(id)

    suspend fun getSaveStateByGameAndSlot(gameId: Long, slot: Int): SaveState? =
        saveStateDao.getByGameAndSlot(gameId, slot)

    fun getSaveStatesForGame(gameId: Long): Flow<List<SaveState>> = saveStateDao.getByGameId(gameId)

    suspend fun getSaveStatesForGameSync(gameId: Long): List<SaveState> =
        saveStateDao.getByGameIdSync(gameId)

    suspend fun getLatestAutoSave(gameId: Long): SaveState? =
        saveStateDao.getLatestAutoSave(gameId)

    suspend fun getLatestQuickSave(gameId: Long): SaveState? =
        saveStateDao.getLatestQuickSave(gameId)

    suspend fun getSaveStateCountForGame(gameId: Long): Int =
        saveStateDao.getCountForGame(gameId)

    suspend fun deleteAllSaveStatesForGame(gameId: Long): Int =
        saveStateDao.deleteAllForGame(gameId)

    // Save RAM
    suspend fun insertSaveRam(saveRam: SaveRam): Long = saveRamDao.insert(saveRam)

    suspend fun updateSaveRam(saveRam: SaveRam): Int = saveRamDao.update(saveRam)

    suspend fun deleteSaveRam(saveRam: SaveRam): Int = saveRamDao.delete(saveRam)

    suspend fun getSaveRamForGame(gameId: Long): SaveRam? = saveRamDao.getByGameId(gameId)

    suspend fun deleteSaveRamForGame(gameId: Long): Int = saveRamDao.deleteByGameId(gameId)

    // Controller Profiles
    suspend fun insertControllerProfile(profile: ControllerProfile): Long =
        controllerProfileDao.insert(profile)

    suspend fun updateControllerProfile(profile: ControllerProfile): Int =
        controllerProfileDao.update(profile)

    suspend fun deleteControllerProfile(profile: ControllerProfile): Int =
        controllerProfileDao.delete(profile)

    suspend fun getControllerProfileById(id: Long): ControllerProfile? =
        controllerProfileDao.getById(id)

    fun getControllerProfilesForConsole(consoleType: String): Flow<List<ControllerProfile>> =
        controllerProfileDao.getByConsoleType(consoleType)

    suspend fun getDefaultProfileForConsole(consoleType: String): ControllerProfile? =
        controllerProfileDao.getDefaultForConsole(consoleType)

    suspend fun getSystemProfiles(): List<ControllerProfile> =
        controllerProfileDao.getSystemProfiles()

    fun getAllControllerProfiles(): Flow<List<ControllerProfile>> =
        controllerProfileDao.getAllProfiles()

    suspend fun deleteUserProfile(id: Long): Int =
        controllerProfileDao.deleteUserProfile(id)

    suspend fun setProfileAsDefault(consoleType: String, profileId: Long): Int =
        controllerProfileDao.setAsDefault(consoleType, profileId)

    // Themes
    suspend fun insertTheme(theme: ThemeEntity): Long = themeDao.insert(theme)

    suspend fun updateTheme(theme: ThemeEntity): Int = themeDao.update(theme)

    suspend fun deleteTheme(theme: ThemeEntity): Int = themeDao.delete(theme)

    suspend fun getThemeById(id: Long): ThemeEntity? = themeDao.getById(id)

    suspend fun getActiveTheme(): ThemeEntity? = themeDao.getActiveTheme()

    fun getAllThemes(): Flow<List<ThemeEntity>> = themeDao.getAllThemes()

    fun getUserThemes(): Flow<List<ThemeEntity>> = themeDao.getUserThemes()

    suspend fun deactivateAllThemes(): Int = themeDao.deactivateAll()

    suspend fun setActiveTheme(id: Long): Int = themeDao.setActive(id)

    suspend fun deleteUserTheme(id: Long): Int = themeDao.deleteUserTheme(id)
}