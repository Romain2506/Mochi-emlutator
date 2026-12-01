package com.mochi.emulator.saves

import android.content.Context
import com.mochi.emulator.database.entity.Game
import com.mochi.emulator.database.entity.SaveRam
import com.mochi.emulator.database.entity.SaveState
import com.mochi.emulator.database.repository.SaveRepository
import com.mochi.emulator.emulatorapi.SaveStateData
import com.mochi.emulator.emulatorapi.SaveStateInfo
import com.mochi.emulator.storage.StorageManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SaveManager @Inject constructor(
    private val context: Context,
    private val repository: SaveRepository,
    private val storageManager: StorageManager,
    private val scope: CoroutineScope
) {

    private val savesDir = File(context.filesDir, "saves")
    private val statesDir = File(context.filesDir, "states")
    private val ramDir = File(context.filesDir, "ram")

    init {
        savesDir.mkdirs()
        statesDir.mkdirs()
        ramDir.mkdirs()
    }

    // Save States
    suspend fun createSaveState(
        game: Game,
        slot: Int,
        name: String?,
        data: ByteArray,
        screenshot: ByteArray?,
        playTime: Long,
        coreVersion: String
    ): Result<SaveState> {
        return try {
            val fileName = "save_${game.id}_$slot.state"
            val file = File(statesDir, fileName)

            // Compress save state data
            val compressedData = compressData(data)
            file.writeBytes(compressedData)

            val saveState = SaveState(
                gameId = game.id,
                slot = slot,
                name = name,
                screenshotPath = screenshot?.let { saveScreenshot(game.id, slot, it) },
                timestamp = System.currentTimeMillis(),
                playTimeAtSave = playTime,
                coreVersion = coreVersion,
                dataPath = file.absolutePath,
                isAutoSave = false,
                isQuickSave = slot < 10,
            )

            val id = repository.insertSaveState(saveState)
            Result.success(saveState.copy(id = id))
        } catch (e: Exception) {
            Result.failure("Failed to create save state: ${e.message}", e)
        }
    }

    suspend fun loadSaveState(saveState: SaveState): Result<ByteArray> {
        return try {
            val file = File(saveState.dataPath)
            if (!file.exists()) {
                return Result.failure("Save state file not found")
            }

            val compressedData = file.readBytes()
            val data = decompressData(compressedData)
            Result.success(data)
        } catch (e: Exception) {
            Result.failure("Failed to load save state: ${e.message}", e)
        }
    }

    suspend fun deleteSaveState(saveState: SaveState): Result<Unit> {
        return try {
            File(saveState.dataPath).delete()
            saveState.screenshotPath?.let { File(it).delete() }
            repository.deleteSaveState(saveState)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure("Failed to delete save state: ${e.message}", e)
        }
    }

    suspend fun getSaveStatesForGame(gameId: Long): Flow<List<SaveState>> {
        return repository.getSaveStatesForGame(gameId)
    }

    suspend fun getSaveState(gameId: Long, slot: Int): SaveState? {
        return repository.getSaveStateByGameAndSlot(gameId, slot)
    }

    suspend fun getLatestAutoSave(gameId: Long): SaveState? {
        return repository.getLatestAutoSave(gameId)
    }

    suspend fun getLatestQuickSave(gameId: Long): SaveState? {
        return repository.getLatestQuickSave(gameId)
    }

    // Auto-save
    suspend fun createAutoSave(
        game: Game,
        data: ByteArray,
        screenshot: ByteArray?,
        playTime: Long,
        coreVersion: String
    ): Result<SaveState> {
        return try {
            val fileName = "autosave_${game.id}.state"
            val file = File(statesDir, fileName)

            val compressedData = compressData(data)
            file.writeBytes(compressedData)

            val saveState = SaveState(
                gameId = game.id,
                slot = -1,
                name = "Auto Save",
                screenshotPath = screenshot?.let { saveScreenshot(game.id, -1, it) },
                timestamp = System.currentTimeMillis(),
                playTimeAtSave = playTime,
                coreVersion = coreVersion,
                dataPath = file.absolutePath,
                isAutoSave = true,
                isQuickSave = false,
            )

            val id = repository.insertSaveState(saveState)
            Result.success(saveState.copy(id = id))
        } catch (e: Exception) {
            Result.failure("Failed to create auto save: ${e.message}", e)
        }
    }

    suspend fun createQuickSave(
        game: Game,
        data: ByteArray,
        screenshot: ByteArray?,
        playTime: Long,
        coreVersion: String
    ): Result<SaveState> {
        return try {
            val fileName = "quicksave_${game.id}.state"
            val file = File(statesDir, fileName)

            val compressedData = compressData(data)
            file.writeBytes(compressedData)

            val saveState = SaveState(
                gameId = game.id,
                slot = 0,
                name = "Quick Save",
                screenshotPath = screenshot?.let { saveScreenshot(game.id, 0, it) },
                timestamp = System.currentTimeMillis(),
                playTimeAtSave = playTime,
                coreVersion = coreVersion,
                dataPath = file.absolutePath,
                isAutoSave = false,
                isQuickSave = true,
            )

            val id = repository.insertSaveState(saveState)
            Result.success(saveState.copy(id = id))
        } catch (e: Exception) {
            Result.failure("Failed to create quick save: ${e.message}", e)
        }
    }

    // Save RAM (Battery saves)
    suspend fun saveRam(game: Game, data: ByteArray): Result<SaveRam> {
        return try {
            val fileName = "ram_${game.id}.sav"
            val file = File(ramDir, fileName)
            file.writeBytes(data)

            val saveRam = SaveRam(
                gameId = game.id,
                dataPath = file.absolutePath,
                timestamp = System.currentTimeMillis(),
                size = data.size.toLong(),
            )

            repository.insertSaveRam(saveRam)
            Result.success(saveRam)
        } catch (e: Exception) {
            Result.failure("Failed to save RAM: ${e.message}", e)
        }
    }

    suspend fun loadRam(game: Game): Result<ByteArray> {
        return try {
            val saveRam = repository.getSaveRamForGame(game.id)
            if (saveRam == null) {
                return Result.failure("No save RAM found")
            }

            val file = File(saveRam.dataPath)
            if (!file.exists()) {
                return Result.failure("Save RAM file not found")
            }

            Result.success(file.readBytes())
        } catch (e: Exception) {
            Result.failure("Failed to load RAM: ${e.message}", e)
        }
    }

    suspend fun deleteRam(game: Game): Result<Unit> {
        return try {
            val saveRam = repository.getSaveRamForGame(game.id)
            saveRam?.let {
                File(it.dataPath).delete()
                repository.deleteSaveRamForGame(game.id)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure("Failed to delete RAM: ${e.message}", e)
        }
    }

    // Screenshots
    private fun saveScreenshot(gameId: Long, slot: Int, data: ByteArray): String {
        val fileName = "screenshot_${gameId}_$slot.png"
        val file = File(statesDir, fileName)
        file.writeBytes(data)
        return file.absolutePath
    }

    suspend fun exportSaveState(saveState: SaveState, destination: File): Result<Unit> {
        return try {
            val sourceFile = File(saveState.dataPath)
            if (!sourceFile.exists()) {
                return Result.failure("Source save state not found")
            }

            // Copy with metadata
            val exportData = SaveStateExport(
                saveState = saveState,
                gameTitle = "", // Will be filled by caller
                exportVersion = 1,
                exportDate = System.currentTimeMillis(),
            )

            // For now, just copy the file
            sourceFile.copyTo(destination)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure("Failed to export save state: ${e.message}", e)
        }
    }

    suspend fun importSaveState(game: Game, source: File, slot: Int): Result<SaveState> {
        return try {
            val data = source.readBytes()
            val decompressed = decompressData(data)

            val fileName = "save_${game.id}_$slot.state"
            val file = File(statesDir, fileName)
            file.writeBytes(compressData(decompressed))

            val saveState = SaveState(
                gameId = game.id,
                slot = slot,
                name = "Imported Save",
                timestamp = System.currentTimeMillis(),
                playTimeAtSave = 0,
                coreVersion = "unknown",
                dataPath = file.absolutePath,
            )

            val id = repository.insertSaveState(saveState)
            Result.success(saveState.copy(id = id))
        } catch (e: Exception) {
            Result.failure("Failed to import save state: ${e.message}", e)
        }
    }

    // Compression
    private fun compressData(data: ByteArray): ByteArray {
        val baos = java.io.ByteArrayOutputStream()
        val gzos = GZIPOutputStream(baos)
        gzos.write(data)
        gzos.finish()
        gzos.close()
        return baos.toByteArray()
    }

    private fun decompressData(data: ByteArray): ByteArray {
        val bais = java.io.ByteArrayInputStream(data)
        val gzis = GZIPInputStream(bais)
        val baos = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(1024)
        var len: Int
        while (gzis.read(buffer).also { len = it } != -1) {
            baos.write(buffer, 0, len)
        }
        gzis.close()
        return baos.toByteArray()
    }

    // Cleanup
    suspend fun cleanupOrphanedSaves() {
        // Remove save state files that don't have database entries
        statesDir.listFiles()?.forEach { file ->
            if (file.name.endsWith(".state") || file.name.endsWith(".png")) {
                // Check if referenced in database
                // For now, skip this check
            }
        }
    }

    suspend fun getSaveDirectorySize(): Long {
        var size = 0L
        savesDir.walkTopDown().forEach { file ->
            if (file.isFile) size += file.length()
        }
        statesDir.walkTopDown().forEach { file ->
            if (file.isFile) size += file.length()
        }
        ramDir.walkTopDown().forEach { file ->
            if (file.isFile) size += file.length()
        }
        return size
    }

    data class SaveStateExport(
        val saveState: SaveState,
        val gameTitle: String,
        val exportVersion: Int,
        val exportDate: Long,
    )

    sealed interface Result<out T> {
        data class Success<out T>(val value: T) : Result<T>
        data class Failure(val error: String, val cause: Throwable? = null) : Result<Nothing>

        companion object {
            fun <T> success(value: T): Result<T> = Success(value)
            fun <T> failure(error: String, cause: Throwable? = null): Result<T> = Failure(error, cause)
        }
    }
}