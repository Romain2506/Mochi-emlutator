package com.mochi.emulator.storage

import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.channels.FileChannel

@Singleton
class StorageManager @Inject constructor(
    private val context: Context
) {

    // App-specific directories
    val appFilesDir: File = context.filesDir
    val appCacheDir: File = context.cacheDir
    val appExternalFilesDir: File? = context.getExternalFilesDir(null)
    val appExternalCacheDir: File? = context.getExternalCacheDir(null)

    // Custom directories
    val romsDir: File = File(appFilesDir, "roms").apply { mkdirs() }
    val savesDir: File = File(appFilesDir, "saves").apply { mkdirs() }
    val statesDir: File = File(appFilesDir, "states").apply { mkdirs() }
    val ramDir: File = File(appFilesDir, "ram").apply { mkdirs() }
    val screenshotsDir: File = File(appFilesDir, "screenshots").apply { mkdirs() }
    val coversDir: File = File(appFilesDir, "covers").apply { mkdirs() }
    val themesDir: File = File(appFilesDir, "themes").apply { mkdirs() }
    val shadersDir: File = File(appFilesDir, "shaders").apply { mkdirs() }
    val biosDir: File = File(appFilesDir, "bios").apply { mkdirs() }
    val logsDir: File = File(appFilesDir, "logs").apply { mkdirs() }
    val tempDir: File = File(appCacheDir, "temp").apply { mkdirs() }
    val downloadDir: File = File(appCacheDir, "downloads").apply { mkdirs() }

    // User-selected folders (persisted via SAF)
    private var userFolders: List<UserFolder> = emptyList()

    data class UserFolder(
        val uri: Uri,
        val name: String,
        val path: String,
        val isRecursive: Boolean = true,
    )

    fun addUserFolder(uri: Uri, name: String, isRecursive: Boolean = true): UserFolder {
        val folder = UserFolder(uri, name, getPathFromUri(uri) ?: "", isRecursive)
        userFolders += folder
        return folder
    }

    fun removeUserFolder(uri: Uri) {
        userFolders = userFolders.filter { it.uri != uri }
    }

    fun getUserFolders(): List<UserFolder> = userFolders

    // File operations
    suspend fun copyFile(source: File, destination: File): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            destination.parentFile?.mkdirs()
            FileInputStream(source).use { input ->
                FileOutputStream(destination).use { output ->
                    input.channel.transferTo(0, input.channel.size(), output.channel)
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure("Failed to copy file: ${e.message}", e)
        }
    }

    suspend fun moveFile(source: File, destination: File): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            destination.parentFile?.mkdirs()
            if (!source.renameTo(destination)) {
                // Fallback: copy then delete
                copyFile(source, destination).getOrThrow()
                source.delete()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure("Failed to move file: ${e.message}", e)
        }
    }

    suspend fun deleteFile(file: File): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (file.exists()) {
                file.delete()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure("Failed to delete file: ${e.message}", e)
        }
    }

    suspend fun readFile(file: File): Result<ByteArray> = withContext(Dispatchers.IO) {
        try {
            Result.success(file.readBytes())
        } catch (e: Exception) {
            Result.failure("Failed to read file: ${e.message}", e)
        }
    }

    suspend fun writeFile(file: File, data: ByteArray): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            file.parentFile?.mkdirs()
            file.writeBytes(data)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure("Failed to write file: ${e.message}", e)
        }
    }

    suspend fun listFiles(dir: File, recursive: Boolean = false, extensions: Set<String> = emptySet()): Result<List<File>> = withContext(Dispatchers.IO) {
        try {
            val files = mutableListOf<File>()
            if (dir.exists() && dir.isDirectory) {
                val walker = if (recursive) dir.walkTopDown() else dir.listFiles()?.asSequence() ?: emptySequence()
                walker.forEach { file ->
                    if (file.isFile && (extensions.isEmpty() || extensions.contains(file.extension.lowercase()))) {
                        files.add(file)
                    }
                }
            }
            Result.success(files)
        } catch (e: Exception) {
            Result.failure("Failed to list files: ${e.message}", e)
        }
    }

    // SAF operations for user-selected folders
    fun getDocumentFile(uri: Uri): DocumentFile? {
        return DocumentFile.fromTreeUri(context, uri)
    }

    fun listDocumentFiles(uri: Uri, recursive: Boolean = false): List<DocumentFile> {
        val doc = getDocumentFile(uri) ?: return emptyList()
        return if (recursive) {
            walkDocumentTree(doc)
        } else {
            doc.listFiles().toList()
        }
    }

    private fun walkDocumentTree(doc: DocumentFile): List<DocumentFile> {
        val files = mutableListOf<DocumentFile>()
        doc.listFiles().forEach { child ->
            files.add(child)
            if (child.isDirectory) {
                files.addAll(walkDocumentTree(child))
            }
        }
        return files
    }

    suspend fun readDocumentFile(uri: Uri): Result<ByteArray> = withContext(Dispatchers.IO) {
        try {
            context.contentResolver.openInputStream(uri).use { input ->
                Result.success(input?.readBytes() ?: ByteArray(0))
            }
        } catch (e: Exception) {
            Result.failure("Failed to read document file: ${e.message}", e)
        }
    }

    suspend fun writeDocumentFile(uri: Uri, data: ByteArray): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            context.contentResolver.openOutputStream(uri).use { output ->
                output?.write(data)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure("Failed to write document file: ${e.message}", e)
        }
    }

    // Path utilities
    fun getPathFromUri(uri: Uri): String? {
        return try {
            if (DocumentsContract.isDocumentUri(context, uri)) {
                val docId = DocumentsContract.getDocumentId(uri)
                val split = docId.split(":")
                if (split.size >= 2) {
                    val type = split[0]
                    val path = split[1]
                    when (type) {
                        "primary" -> Environment.getExternalStorageDirectory().absolutePath + "/" + path
                        else -> null
                    }
                } else null
            } else if ("file" == uri.scheme) {
                uri.path
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    fun getFileName(uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                    if (nameIndex >= 0) cursor.getString(nameIndex) else null
                } else null
            }
        } catch (e: Exception) {
            null
        }
    }

    // Storage stats
    data class StorageStats(
        val totalSpace: Long,
        val freeSpace: Long,
        val usedSpace: Long,
        val appSpace: Long,
        val cacheSpace: Long,
    )

    suspend fun getStorageStats(): Result<StorageStats> = withContext(Dispatchers.IO) {
        try {
            val totalSpace = appFilesDir.totalSpace
            val freeSpace = appFilesDir.freeSpace
            val usedSpace = totalSpace - freeSpace

            var appSpace = 0L
            appFilesDir.walkTopDown().forEach { file ->
                if (file.isFile) appSpace += file.length()
            }

            var cacheSpace = 0L
            appCacheDir.walkTopDown().forEach { file ->
                if (file.isFile) cacheSpace += file.length()
            }

            Result.success(StorageStats(
                totalSpace = totalSpace,
                freeSpace = freeSpace,
                usedSpace = usedSpace,
                appSpace = appSpace,
                cacheSpace = cacheSpace,
            ))
        } catch (e: Exception) {
            Result.failure("Failed to get storage stats: ${e.message}", e)
        }
    }

    // Cleanup
    suspend fun clearCache(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            appCacheDir.deleteRecursively()
            appCacheDir.mkdirs()
            tempDir.mkdirs()
            downloadDir.mkdirs()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure("Failed to clear cache: ${e.message}", e)
        }
    }

    suspend fun clearTemp(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            tempDir.deleteRecursively()
            tempDir.mkdirs()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure("Failed to clear temp: ${e.message}", e)
        }
    }

    // Backup/Restore
    suspend fun createBackup(destination: File): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            destination.parentFile?.mkdirs()

            // Create backup zip
            val zipFile = File(destination, "mochi_backup_${System.currentTimeMillis()}.zip")
            // TODO: Implement zip creation with all important directories

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure("Failed to create backup: ${e.message}", e)
        }
    }

    suspend fun restoreBackup(source: File): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            // TODO: Implement backup restoration
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure("Failed to restore backup: ${e.message}", e)
        }
    }

    sealed interface Result<out T> {
        data class Success<out T>(val value: T) : Result<T>
        data class Failure(val error: String, val cause: Throwable? = null) : Result<Nothing>

        companion object {
            fun <T> success(value: T): Result<T> = Success(value)
            fun <T> failure(error: String, cause: Throwable? = null): Result<T> = Failure(error, cause)
        }
    }
}