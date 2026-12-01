package com.mochi.emulator.database.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.mochi.emulator.database.AppDatabase
import com.mochi.emulator.database.entity.Game
import com.mochi.emulator.database.entity.Folder
import com.mochi.emulator.database.entity.PlaySession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GameRepository @Inject constructor(
    private val database: AppDatabase
) {
    private val gameDao = database.gameDao()

    // Game operations
    suspend fun insertGame(game: Game): Long = gameDao.insert(game)

    suspend fun insertGames(games: List<Game>): List<Long> = gameDao.insertAll(games)

    suspend fun updateGame(game: Game): Int = gameDao.update(game)

    suspend fun deleteGame(game: Game): Int = gameDao.delete(game)

    suspend fun deleteGameById(id: Long): Int = gameDao.deleteById(id)

    suspend fun deleteGamesByConsole(consoleType: String): Int = gameDao.deleteByConsoleType(consoleType)

    fun getGameById(id: Long): Flow<Game?> = gameDao.getById(id)

    suspend fun getGameByIdSync(id: Long): Game? = gameDao.getById(id)

    fun getGameByPath(path: String): Flow<Game?> = gameDao.getByPath(path)

    suspend fun getGameByPathSync(path: String): Game? = gameDao.getByPath(path)

    fun getGamesByConsole(consoleType: String): Flow<List<Game>> = gameDao.getByConsoleType(consoleType)

    suspend fun getGamesByConsoleSync(consoleType: String): List<Game> = gameDao.getByConsoleTypeSync(consoleType)

    fun getRecentlyPlayed(limit: Int = 10): Flow<List<Game>> = gameDao.getRecentlyPlayed(limit)

    fun getFavorites(): Flow<List<Game>> = gameDao.getFavorites()

    fun getMostPlayed(limit: Int = 10): Flow<List<Game>> = gameDao.getMostPlayed(limit)

    fun searchGames(query: String): Flow<List<Game>> = gameDao.searchGames("%$query%")

    fun getAllGames(): Flow<List<Game>> = gameDao.getAllGames()

    suspend fun getAllGamesSync(): List<Game> = gameDao.getAllGamesSync()

    suspend fun getTotalGameCount(): Int = gameDao.getTotalCount()

    suspend fun getGameCountByConsole(consoleType: String): Int = gameDao.getCountByConsole(consoleType)

    suspend fun getTotalPlayTime(): Long = gameDao.getTotalPlayTime()

    suspend fun getTotalPlayTimeByConsole(consoleType: String): Long = gameDao.getTotalPlayTimeByConsole(consoleType)

    fun getGamesWithCovers(): Flow<List<Game>> = gameDao.getGamesWithCovers()

    suspend fun getGamesByIds(ids: List<Long>): List<Game> = gameDao.getByIds(ids)

    // Play time update
    suspend fun updatePlayTime(gameId: Long, additionalTime: Long) {
        gameDao.getById(gameId)?.let { game ->
            val updatedGame = game.copy(
                playTime = game.playTime + additionalTime,
                lastPlayed = System.currentTimeMillis()
            )
            gameDao.update(updatedGame)
        }
    }

    suspend fun updateLastPlayed(gameId: Long) {
        gameDao.getById(gameId)?.let { game ->
            val updatedGame = game.copy(lastPlayed = System.currentTimeMillis())
            gameDao.update(updatedGame)
        }
    }

    suspend fun toggleFavorite(gameId: Long) {
        gameDao.getById(gameId)?.let { game ->
            val updatedGame = game.copy(isFavorite = !game.isFavorite)
            gameDao.update(updatedGame)
        }
    }

    // Folder operations
    suspend fun insertFolder(folder: Folder): Long = gameDao.insertFolder(folder)

    suspend fun updateFolder(folder: Folder): Int = gameDao.updateFolder(folder)

    suspend fun deleteFolder(folder: Folder): Int = gameDao.deleteFolder(folder)

    suspend fun deleteFolderById(id: Long): Int = gameDao.deleteFolderById(id)

    fun getEnabledFolders(): Flow<List<Folder>> = gameDao.getEnabledFolders()

    suspend fun getFolderByPath(path: String): Folder? = gameDao.getFolderByPath(path)

    // Play sessions
    suspend fun insertSession(session: PlaySession): Long = gameDao.insertSession(session)

    suspend fun updateSession(session: PlaySession): Int = gameDao.updateSession(session)

    fun getSessionsForGame(gameId: Long): Flow<List<PlaySession>> = gameDao.getSessionsForGame(gameId)

    suspend fun getRecentSessionsForGame(gameId: Long, limit: Int): List<PlaySession> =
        gameDao.getRecentSessionsForGame(gameId, limit)

    suspend fun getActiveSession(): PlaySession? = gameDao.getActiveSession()

    // Statistics
    data class GameStats(
        val totalGames: Int,
        val totalPlayTime: Long,
        val gamesByConsole: Map<String, Int>,
        val playTimeByConsole: Map<String, Long>,
        val favoriteCount: Int,
    )

    suspend fun getStats(): GameStats {
        val totalGames = getTotalGameCount()
        val totalPlayTime = getTotalPlayTime()
        val favorites = getFavorites().first()
        val favoriteCount = favorites.size

        val consoles = listOf("gb", "gbc", "gba", "nds")
        val gamesByConsole = mutableMapOf<String, Int>()
        val playTimeByConsole = mutableMapOf<String, Long>()

        for (console in consoles) {
            gamesByConsole[console] = getGameCountByConsole(console)
            playTimeByConsole[console] = getTotalPlayTimeByConsole(console)
        }

        return GameStats(
            totalGames = totalGames,
            totalPlayTime = totalPlayTime,
            gamesByConsole = gamesByConsole,
            playTimeByConsole = playTimeByConsole,
            favoriteCount = favoriteCount
        )
    }
}