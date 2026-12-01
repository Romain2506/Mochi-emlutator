package com.mochi.emulator.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    tableName = "games",
    indices = [
        Index(value = ["consoleType"], name = "idx_games_console"),
        Index(value = ["lastPlayed"], name = "idx_games_last_played"),
        Index(value = ["playTime"], name = "idx_games_play_time"),
        Index(value = ["isFavorite"], name = "idx_games_favorite"),
        Index(value = ["filePath"], name = "idx_games_path", unique = true)
    ],
    foreignKeys = [
        ForeignKey(
            entity = ConsoleEntity::class,
            parentColumns = ["type"],
            childColumns = ["consoleType"],
            onDelete = ForeignKey.RESTRICT
        )
    ]
)
data class Game(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val filePath: String,
    val fileName: String,
    val consoleType: String,
    val title: String? = null,
    val region: String? = null,
    val developer: String? = null,
    val publisher: String? = null,
    val releaseDate: String? = null,
    val genre: String? = null,
    val description: String? = null,
    val players: Int = 1,
    val serial: String? = null,
    val crc32: String? = null,
    val md5: String? = null,
    val sha1: String? = null,
    val coverPath: String? = null,
    val isFavorite: Boolean = false,
    val playTime: Long = 0,
    val lastPlayed: Long = 0,
    val dateAdded: Long = System.currentTimeMillis(),
    val fileSize: Long = 0,
    val isArchive: Boolean = false,
    val archiveEntryPath: String? = null,
    val coreId: String? = null,
    val customCoreOptions: String? = null, // JSON
    val customGraphicsOptions: String? = null, // JSON
    val customAudioOptions: String? = null, // JSON
    val customControlOptions: String? = null, // JSON
)

@Serializable
@Entity(tableName = "consoles")
data class ConsoleEntity(
    @PrimaryKey val type: String,
    val displayName: String,
    val shortName: String,
    val supportedExtensions: String, // JSON array
    val coreId: String,
    val isEnabled: Boolean = true,
    val displayOrder: Int = 0,
)

@Serializable
@Entity(
    tableName = "save_states",
    indices = [
        Index(value = ["gameId"], name = "idx_save_states_game"),
        Index(value = ["slot"], name = "idx_save_states_slot"),
        Index(value = ["timestamp"], name = "idx_save_states_time"),
    ],
    foreignKeys = [
        ForeignKey(
            entity = Game::class,
            parentColumns = ["id"],
            childColumns = ["gameId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class SaveState(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val gameId: Long,
    val slot: Int = 0,
    val name: String? = null,
    val screenshotPath: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val playTimeAtSave: Long = 0,
    val coreVersion: String? = null,
    val dataPath: String, // Path to the actual save state file
    val isAutoSave: Boolean = false,
    val isQuickSave: Boolean = false,
)

@Serializable
@Entity(
    tableName = "save_rams",
    indices = [
        Index(value = ["gameId"], name = "idx_save_rams_game", unique = true),
    ],
    foreignKeys = [
        ForeignKey(
            entity = Game::class,
            parentColumns = ["id"],
            childColumns = ["gameId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class SaveRam(
    @PrimaryKey val gameId: Long,
    val dataPath: String,
    val timestamp: Long = System.currentTimeMillis(),
    val size: Long = 0,
)

@Serializable
@Entity(
    tableName = "controller_profiles",
    indices = [
        Index(value = ["consoleType"], name = "idx_profiles_console"),
        Index(value = ["isDefault"], name = "idx_profiles_default"),
    ]
)
data class ControllerProfile(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val consoleType: String,
    val mappingJson: String, // JSON serialized mapping
    val isDefault: Boolean = false,
    val isSystem: Boolean = false,
    val dateCreated: Long = System.currentTimeMillis(),
    val dateModified: Long = System.currentTimeMillis(),
)

@Serializable
@Entity(
    tableName = "themes",
    indices = [
        Index(value = ["isActive"], name = "idx_themes_active", unique = true),
    ]
)
data class ThemeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val author: String? = null,
    val version: String = "1.0",
    val themeJson: String, // JSON serialized theme
    val isActive: Boolean = false,
    val isSystem: Boolean = false,
    val dateCreated: Long = System.currentTimeMillis(),
    val dateModified: Long = System.currentTimeMillis(),
)

@Serializable
@Entity(
    tableName = "folders",
    indices = [
        Index(value = ["path"], name = "idx_folders_path", unique = true),
    ]
)
data class Folder(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val path: String,
    val name: String,
    val isRecursive: Boolean = true,
    val isEnabled: Boolean = true,
    val dateAdded: Long = System.currentTimeMillis(),
    val lastScanned: Long = 0,
    val gameCount: Int = 0,
)

@Serializable
@Entity(
    tableName = "play_sessions",
    indices = [
        Index(value = ["gameId"], name = "idx_sessions_game"),
        Index(value = ["startTime"], name = "idx_sessions_start"),
    ],
    foreignKeys = [
        ForeignKey(
            entity = Game::class,
            parentColumns = ["id"],
            childColumns = ["gameId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class PlaySession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val gameId: Long,
    val startTime: Long,
    val endTime: Long? = null,
    val duration: Long = 0,
    val coreId: String? = null,
)