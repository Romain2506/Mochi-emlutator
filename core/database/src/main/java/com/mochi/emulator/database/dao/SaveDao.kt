package com.mochi.emulator.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.mochi.emulator.database.entity.SaveState
import com.mochi.emulator.database.entity.SaveRam
import com.mochi.emulator.database.entity.ControllerProfile
import com.mochi.emulator.database.entity.ThemeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SaveStateDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(saveState: SaveState): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(saveStates: List<SaveState>): List<Long>

    @Update
    suspend fun update(saveState: SaveState): Int

    @Delete
    suspend fun delete(saveState: SaveState): Int

    @Query("DELETE FROM save_states WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("DELETE FROM save_states WHERE gameId = :gameId AND slot = :slot")
    suspend fun deleteByGameAndSlot(gameId: Long, slot: Int): Int

    @Query("SELECT * FROM save_states WHERE id = :id")
    suspend fun getById(id: Long): SaveState?

    @Query("SELECT * FROM save_states WHERE gameId = :gameId AND slot = :slot")
    suspend fun getByGameAndSlot(gameId: Long, slot: Int): SaveState?

    @Query("SELECT * FROM save_states WHERE gameId = :gameId ORDER BY slot ASC")
    fun getByGameId(gameId: Long): Flow<List<SaveState>>

    @Query("SELECT * FROM save_states WHERE gameId = :gameId ORDER BY slot ASC")
    suspend fun getByGameIdSync(gameId: Long): List<SaveState>

    @Query("SELECT * FROM save_states WHERE gameId = :gameId AND isAutoSave = 1 ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestAutoSave(gameId: Long): SaveState?

    @Query("SELECT * FROM save_states WHERE gameId = :gameId AND isQuickSave = 1 ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestQuickSave(gameId: Long): SaveState?

    @Query("SELECT COUNT(*) FROM save_states WHERE gameId = :gameId")
    suspend fun getCountForGame(gameId: Long): Int

    @Query("DELETE FROM save_states WHERE gameId = :gameId")
    suspend fun deleteAllForGame(gameId: Long): Int
}

@Dao
interface SaveRamDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(saveRam: SaveRam): Long

    @Update
    suspend fun update(saveRam: SaveRam): Int

    @Delete
    suspend fun delete(saveRam: SaveRam): Int

    @Query("SELECT * FROM save_rams WHERE gameId = :gameId")
    suspend fun getByGameId(gameId: Long): SaveRam?

    @Query("DELETE FROM save_rams WHERE gameId = :gameId")
    suspend fun deleteByGameId(gameId: Long): Int
}

@Dao
interface ControllerProfileDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: ControllerProfile): Long

    @Update
    suspend fun update(profile: ControllerProfile): Int

    @Delete
    suspend fun delete(profile: ControllerProfile): Int

    @Query("SELECT * FROM controller_profiles WHERE id = :id")
    suspend fun getById(id: Long): ControllerProfile?

    @Query("SELECT * FROM controller_profiles WHERE consoleType = :consoleType ORDER BY isDefault DESC, name ASC")
    fun getByConsoleType(consoleType: String): Flow<List<ControllerProfile>>

    @Query("SELECT * FROM controller_profiles WHERE consoleType = :consoleType AND isDefault = 1")
    suspend fun getDefaultForConsole(consoleType: String): ControllerProfile?

    @Query("SELECT * FROM controller_profiles WHERE isSystem = 1 ORDER BY consoleType, name")
    suspend fun getSystemProfiles(): List<ControllerProfile>

    @Query("SELECT * FROM controller_profiles ORDER BY consoleType, isDefault DESC, name ASC")
    fun getAllProfiles(): Flow<List<ControllerProfile>>

    @Query("DELETE FROM controller_profiles WHERE id = :id AND isSystem = 0")
    suspend fun deleteUserProfile(id: Long): Int

    @Transaction
    @Query("UPDATE controller_profiles SET isDefault = 0 WHERE consoleType = :consoleType AND id != :profileId")
    suspend fun setAsDefault(consoleType: String, profileId: Long): Int
}

@Dao
interface ThemeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(theme: ThemeEntity): Long

    @Update
    suspend fun update(theme: ThemeEntity): Int

    @Delete
    suspend fun delete(theme: ThemeEntity): Int

    @Query("SELECT * FROM themes WHERE id = :id")
    suspend fun getById(id: Long): ThemeEntity?

    @Query("SELECT * FROM themes WHERE isActive = 1")
    suspend fun getActiveTheme(): ThemeEntity?

    @Query("SELECT * FROM themes ORDER BY isSystem DESC, name ASC")
    fun getAllThemes(): Flow<List<ThemeEntity>>

    @Query("SELECT * FROM themes WHERE isSystem = 0 ORDER BY name ASC")
    fun getUserThemes(): Flow<List<ThemeEntity>>

    @Query("UPDATE themes SET isActive = 0")
    suspend fun deactivateAll(): Int

    @Query("UPDATE themes SET isActive = 1 WHERE id = :id")
    suspend fun setActive(id: Long): Int

    @Query("DELETE FROM themes WHERE id = :id AND isSystem = 0")
    suspend fun deleteUserTheme(id: Long): Int
}