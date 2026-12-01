package com.mochi.emulator.themes

import com.mochi.emulator.core.designsystem.theme.MochiColors
import com.mochi.emulator.core.designsystem.theme.ThemeMode
import com.mochi.emulator.database.entity.ThemeEntity
import com.mochi.emulator.database.repository.SaveRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ThemeManager @Inject constructor(
    private val repository: SaveRepository
) {
    private val json = Json { ignoreUnknownKeys = true }

    // System themes
    private val systemThemes = mapOf(
        "default_dark" to ThemeData(
            id = "default_dark",
            name = "Mochi Dark",
            author = "Mochi Team",
            version = "1.0",
            mode = ThemeMode.DARK,
            colors = ThemeColors(
                primary = 0xFF6C8EBF,
                primaryContainer = 0xFF1E2D4A,
                secondary = 0xFF8FA3BF,
                secondaryContainer = 0xFF28384A,
                tertiary = 0xFFA8C0D8,
                tertiaryContainer = 0xFF1A2A3A,
                surface = 0xFF121212,
                surfaceContainer = 0xFF1A1A1A,
                surfaceContainerHigh = 0xFF222222,
                background = 0xFF0A0A0A,
                onPrimary = 0xFFFFFFFF,
                onPrimaryContainer = 0xFFE8EFF8,
                onSecondary = 0xFF1A1A2E,
                onSecondaryContainer = 0xFFE8EFF8,
                onTertiary = 0xFF1A1A2E,
                onTertiaryContainer = 0xFFE8EFF8,
                onSurface = 0xFFFFFFFF,
                onSurfaceVariant = 0xFFB8C8E0,
                onBackground = 0xFFFFFFFF,
                outline = 0xFF3A4A5A,
                outlineVariant = 0xFF2A3A4A,
            ),
            isSystem = true
        ),
        "default_light" to ThemeData(
            id = "default_light",
            name = "Mochi Light",
            author = "Mochi Team",
            version = "1.0",
            mode = ThemeMode.LIGHT,
            colors = ThemeColors(
                primary = 0xFF3A5A8C,
                primaryContainer = 0xFFD8E8F8,
                secondary = 0xFF5A6A8A,
                secondaryContainer = 0xFFE0E8F8,
                tertiary = 0xFF4A6A8A,
                tertiaryContainer = 0xFFE8F0F8,
                surface = 0xFFFFFFFF,
                surfaceContainer = 0xFFEFF4F8,
                surfaceContainerHigh = 0xFFE0E8F0,
                background = 0xFFFAFCFF,
                onPrimary = 0xFFFFFFFF,
                onPrimaryContainer = 0xFF0A1A2A,
                onSecondary = 0xFFFFFFFF,
                onSecondaryContainer = 0xFF0A1A2A,
                onTertiary = 0xFFFFFFFF,
                onTertiaryContainer = 0xFF0A1A2A,
                onSurface = 0xFF121212,
                onSurfaceVariant = 0xFF3A4A5A,
                onBackground = 0xFF121212,
                outline = 0xFF6A7A8A,
                outlineVariant = 0xFFB8C8D8,
            ),
            isSystem = true
        ),
        "amoled" to ThemeData(
            id = "amoled",
            name = "Mochi AMOLED",
            author = "Mochi Team",
            version = "1.0",
            mode = ThemeMode.AMOLED,
            colors = ThemeColors(
                primary = 0xFF6C8EBF,
                primaryContainer = 0xFF1A2A42,
                secondary = 0xFF8FA3BF,
                secondaryContainer = 0xFF1A2A3A,
                tertiary = 0xFFA8C0D8,
                tertiaryContainer = 0xFF1A2A3A,
                surface = 0xFF000000,
                surfaceContainer = 0xFF0A0A0A,
                surfaceContainerHigh = 0xFF121212,
                background = 0xFF000000,
                onPrimary = 0xFFFFFFFF,
                onPrimaryContainer = 0xFFE8EFF8,
                onSecondary = 0xFF1A1A2E,
                onSecondaryContainer = 0xFFE8EFF8,
                onTertiary = 0xFF1A1A2E,
                onTertiaryContainer = 0xFFE8EFF8,
                onSurface = 0xFFFFFFFF,
                onSurfaceVariant = 0xFFB8C8E0,
                onBackground = 0xFFFFFFFF,
                outline = 0xFF2A3A4A,
                outlineVariant = 0xFF1A2A3A,
            ),
            isSystem = true
        ),
        "gameboy" to ThemeData(
            id = "gameboy",
            name = "Game Boy Classic",
            author = "Mochi Team",
            version = "1.0",
            mode = ThemeMode.DARK,
            colors = ThemeColors(
                primary = 0xFF8BAC0F,
                primaryContainer = 0xFF0F380F,
                secondary = 0xFF9BBC0F,
                secondaryContainer = 0xFF1A2A0A,
                tertiary = 0xFFD8E8A0,
                tertiaryContainer = 0xFF0A1A0A,
                surface = 0xFF0F1A0F,
                surfaceContainer = 0xFF1A2A1A,
                surfaceContainerHigh = 0xFF223222,
                background = 0xFF0A140A,
                onPrimary = 0xFF0F380F,
                onPrimaryContainer = 0xFFD8E8A0,
                onSecondary = 0xFF0A1A0A,
                onSecondaryContainer = 0xFFD8E8A0,
                onTertiary = 0xFF0A1A0A,
                onTertiaryContainer = 0xFFD8E8A0,
                onSurface = 0xFFD8E8A0,
                onSurfaceVariant = 0xFF9BBC0F,
                onBackground = 0xFFD8E8A0,
                outline = 0xFF2A4A2A,
                outlineVariant = 0xFF1A2A1A,
            ),
            isSystem = true
        ),
        "gba" to ThemeData(
            id = "gba",
            name = "Game Boy Advance",
            author = "Mochi Team",
            version = "1.0",
            mode = ThemeMode.DARK,
            colors = ThemeColors(
                primary = 0xFF7A5AA3,
                primaryContainer = 0xFF2A1A3A,
                secondary = 0xFF9B7AD8,
                secondaryContainer = 0xFF3A2A4A,
                tertiary = 0xFFC8A8F0,
                tertiaryContainer = 0xFF1A1A2A,
                surface = 0xFF1A0A2A,
                surfaceContainer = 0xFF2A1A3A,
                surfaceContainerHigh = 0xFF3A2A4A,
                background = 0xFF0F0A1A,
                onPrimary = 0xFFFFFFFF,
                onPrimaryContainer = 0xFFE8D8F8,
                onSecondary = 0xFF1A1A2E,
                onSecondaryContainer = 0xFFE8D8F8,
                onTertiary = 0xFF1A1A2E,
                onTertiaryContainer = 0xFFE8D8F8,
                onSurface = 0xFFE8D8F8,
                onSurfaceVariant = 0xFFC8A8F0,
                onBackground = 0xFFE8D8F8,
                outline = 0xFF4A3A5A,
                outlineVariant = 0xFF3A2A4A,
            ),
            isSystem = true
        ),
        "nds" to ThemeData(
            id = "nds",
            name = "Nintendo DS",
            author = "Mochi Team",
            version = "1.0",
            mode = ThemeMode.DARK,
            colors = ThemeColors(
                primary = 0xFF4A7ABC,
                primaryContainer = 0xFF1A2A3A,
                secondary = 0xFFC84A4A,
                secondaryContainer = 0xFF3A1A1A,
                tertiary = 0xFF6AA84A,
                tertiaryContainer = 0xFF1A3A1A,
                surface = 0xFF0A1A2A,
                surfaceContainer = 0xFF1A2A3A,
                surfaceContainerHigh = 0xFF2A3A4A,
                background = 0xFF05101A,
                onPrimary = 0xFFFFFFFF,
                onPrimaryContainer = 0xFFD8E8F8,
                onSecondary = 0xFFFFFFFF,
                onSecondaryContainer = 0xFFF8D8D8,
                onTertiary = 0xFF1A1A2E,
                onTertiaryContainer = 0xFFD8F8D8,
                onSurface = 0xFFFFFFFF,
                onSurfaceVariant = 0xFFB8D8F8,
                onBackground = 0xFFFFFFFF,
                outline = 0xFF3A5A7A,
                outlineVariant = 0xFF2A3A4A,
            ),
            isSystem = true
        ),
    )

    // Current active theme
    private var activeThemeId: String = "default_dark"

    val activeTheme: Flow<ThemeData> = repository.getActiveTheme()
        .map { entity ->
            entity?.let { parseTheme(it) } ?: systemThemes[activeThemeId]!!
        }
        .distinctUntilChanged()

    fun getAllThemes(): List<ThemeData> {
        return systemThemes.values.toList()
    }

    fun getSystemThemes(): List<ThemeData> {
        return systemThemes.values.filter { it.isSystem }.toList()
    }

    fun getUserThemes(): Flow<List<ThemeData>> = repository.getUserThemes()
        .map { entities ->
            entities.map { parseTheme(it) }
        }

    fun getThemeById(id: String): ThemeData? {
        return systemThemes[id] ?: repository.getThemeById(id.hashCode().toLong())?.let { parseTheme(it) }
    }

    suspend fun setActiveTheme(id: String): Boolean {
        if (systemThemes.containsKey(id)) {
            activeThemeId = id
            repository.deactivateAllThemes()
            return true
        }

        val theme = repository.getThemeById(id.hashCode().toLong())
        if (theme != null) {
            repository.deactivateAllThemes()
            repository.setActiveTheme(theme.id)
            return true
        }
        return false
    }

    suspend fun createUserTheme(data: ThemeData): ThemeEntity {
        val entity = ThemeEntity(
            name = data.name,
            author = data.author,
            version = data.version,
            themeJson = json.encodeToString(ThemeData.serializer(), data),
            isActive = false,
            isSystem = false,
        )
        val id = repository.insertTheme(entity)
        return entity.copy(id = id)
    }

    suspend fun updateUserTheme(entity: ThemeEntity, data: ThemeData): ThemeEntity {
        val updated = entity.copy(
            name = data.name,
            author = data.author,
            version = data.version,
            themeJson = json.encodeToString(ThemeData.serializer(), data),
            dateModified = System.currentTimeMillis(),
        )
        repository.updateTheme(updated)
        return updated
    }

    suspend fun deleteUserTheme(id: Long) {
        repository.deleteUserTheme(id)
    }

    suspend fun exportTheme(data: ThemeData): String {
        return json.encodeToString(ThemeData.serializer(), data)
    }

    suspend fun importTheme(jsonString: String): Result<ThemeData> {
        return try {
            val data = json.decodeFromString(ThemeData.serializer(), jsonString)
            Result.success(data)
        } catch (e: Exception) {
            Result.failure("Failed to import theme: ${e.message}", e)
        }
    }

    private fun parseTheme(entity: ThemeEntity): ThemeData {
        return try {
            json.decodeFromString(ThemeData.serializer(), entity.themeJson).copy(
                isSystem = entity.isSystem
            )
        } catch (e: Exception) {
            systemThemes["default_dark"]!!
        }
    }

    data class ThemeColors(
        val primary: Int,
        val primaryContainer: Int,
        val secondary: Int,
        val secondaryContainer: Int,
        val tertiary: Int,
        val tertiaryContainer: Int,
        val surface: Int,
        val surfaceContainer: Int,
        val surfaceContainerHigh: Int,
        val background: Int,
        val onPrimary: Int,
        val onPrimaryContainer: Int,
        val onSecondary: Int,
        val onSecondaryContainer: Int,
        val onTertiary: Int,
        val onTertiaryContainer: Int,
        val onSurface: Int,
        val onSurfaceVariant: Int,
        val onBackground: Int,
        val outline: Int,
        val outlineVariant: Int,
    )

    @kotlinx.serialization.Serializable
    data class ThemeData(
        val id: String,
        val name: String,
        val author: String?,
        val version: String,
        val mode: ThemeMode,
        val colors: ThemeColors,
        val accentColor: Int? = null,
        val customFont: String? = null,
        val cardStyle: CardStyle = CardStyle.DEFAULT,
        val libraryStyle: LibraryStyle = LibraryStyle.GRID,
        val animationsEnabled: Boolean = true,
        val reduceMotion: Boolean = false,
        val isSystem: Boolean = false,
    ) {
        companion object {
            @kotlinx.serialization.Serializer
            val serializer: kotlinx.serialization.KSerializer<ThemeData> = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }.contextualSerializer()
        }
    }

    enum class CardStyle {
        DEFAULT,
        ROUNDED,
        SHARP,
        OUTLINED,
        ELEVATED,
        FLAT,
    }

    enum class LibraryStyle {
        GRID,
        LIST,
        COMPACT,
        COVER_FLOW,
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