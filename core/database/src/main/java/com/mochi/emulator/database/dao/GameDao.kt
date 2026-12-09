package com.mochi.emulator.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.mochi.emulator.database.entity.Folder
import com.mochi.emulator.database.entity.Game
import com.mochi.emulator.database.entity.PlaySession
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(game: Game): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(games: List<Game>): List<Long>

    @Update
    suspend fun update(game: Game): Int

    @Delete
    suspend fun delete(game: Game): Int

    @Query("DELETE FROM games WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("DELETE FROM games WHERE consoleType = :consoleType")
    suspend fun deleteByConsoleType(consoleType: String): Int

    @Query("SELECT * FROM games WHERE id = :id")
    suspend fun getById(id: Long): Game?

    @Query("SELECT * FROM games WHERE filePath = :path")
    suspend fun getByPath(path: String): Game?

    @Query("SELECT * FROM games WHERE consoleType = :consoleType ORDER BY title ASC")
    fun getByConsoleType(consoleType: String): Flow<List<Game>>

    @Query("SELECT * FROM games WHERE consoleType = :consoleType ORDER BY title ASC")
    suspend fun getByConsoleTypeSync(consoleType: String): List<Game>

    @Query("SELECT * FROM games ORDER BY lastPlayed DESC LIMIT :limit")
    fun getRecentlyPlayed(limit: Int): Flow<List<Game>>

    @Query("SELECT * FROM games WHERE isFavorite = 1 ORDER BY lastPlayed DESC")
    fun getFavorites(): Flow<List<Game>>

    @Query("SELECT * FROM games ORDER BY playTime DESC LIMIT :limit")
    fun getMostPlayed(limit: Int): Flow<List<Game>>

    @Query("SELECT * FROM games WHERE title LIKE :query OR fileName LIKE :query ORDER BY lastPlayed DESC")
    fun searchGames(query: String): Flow<List<Game>>

    @Query("SELECT * FROM games ORDER BY dateAdded DESC")
    fun getAllGames(): Flow<List<Game>>

    @Query("SELECT * FROM games ORDER BY dateAdded DESC")
    suspend fun getAllGamesSync(): List<Game>

    @Query("SELECT COUNT(*) FROM games")
    suspend fun getTotalCount(): Int

    @Query("SELECT COUNT(*) FROM games WHERE consoleType = :consoleType")
    suspend fun getCountByConsole(consoleType: String): Int

    @Query("SELECT SUM(playTime) FROM games")
    suspend fun getTotalPlayTime(): Long

    @Query("SELECT SUM(playTime) FROM games WHERE consoleType = :consoleType")
    suspend fun getTotalPlayTimeByConsole(consoleType: String): Long

    @Query("SELECT * FROM games WHERE coverPath IS NOT NULL AND coverPath != ''")
    fun getGamesWithCovers(): Flow<List<Game>>

    @Transaction
    @Query("SELECT * FROM games WHERE id IN (:ids)")
    suspend fun getByIds(ids: List<Long>): List<Game>

    // Folder operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFolder(folder: Folder): Long

    @Update
    suspend fun updateFolder(folder: Folder): Int

    @Delete
    suspend fun deleteFolder(folder: Folder): Int

    @Query("SELECT * FROM folders WHERE isEnabled = 1")
    fun getEnabledFolders(): Flow<List<Folder>>

    @Query("SELECT * FROM folders WHERE path = :path")
    suspend fun getFolderByPath(path: String): Folder?

    @Query("DELETE FROM folders WHERE id = :id")
    suspend fun deleteFolderById(id: Long): Int

    // Play sessions
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: PlaySession): Long

    @Update
    suspend fun updateSession(session: PlaySession): Int

    @Query("SELECT * FROM play_sessions WHERE gameId = :gameId ORDER BY startTime DESC")
    fun getSessionsForGame(gameId: Long): Flow<List<PlaySession>>

    @Query("SELECT * FROM play_sessions WHERE gameId = :gameId ORDER BY startTime DESC LIMIT :limit")
    suspend fun getRecentSessionsForGame(gameId: Long, limit: Int): List<PlaySession>

    @Query("SELECT * FROM play_sessions WHERE endTime IS NULL")
    suspend fun getActiveSession(): PlaySession?
}