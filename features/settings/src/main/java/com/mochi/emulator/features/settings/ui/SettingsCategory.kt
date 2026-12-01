package com.mochi.emulator.features.settings.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class SettingsCategory(
    val id: String,
    val title: String,
    val icon: ImageVector,
    val color: Color,
    val itemCount: Int = 0,
)

object SettingsCategories {
    val ALL = listOf(
        SettingsCategory("general", "General", androidx.compose.material.icons.Icons.Default.Settings, Color(0xFF6C8EBF), 9),
        SettingsCategory("emulation", "Emulation", androidx.compose.material.icons.Icons.Default.Speed, Color(0xFF8FA3BF), 8),
        SettingsCategory("graphics", "Graphics", androidx.compose.material.icons.Icons.Default.DisplaySettings, Color(0xFFA8C0D8), 9),
        SettingsCategory("audio", "Audio", androidx.compose.material.icons.Icons.Default.VolumeUp, Color(0xFFF5D58A), 4),
        SettingsCategory("controls", "Controls", androidx.compose.material.icons.Icons.Default.Gamepad, Color(0xFF8BAC0F), 7),
        SettingsCategory("saves", "Saves", androidx.compose.material.icons.Icons.Default.Save, Color(0xFF7A5AA3), 8),
        SettingsCategory("multiplayer", "Multiplayer", androidx.compose.material.icons.Icons.Default.Group, Color(0xFF4A7ABC), 7),
        SettingsCategory("storage", "Storage", androidx.compose.material.icons.Icons.Default.Storage, Color(0xFFC84A4A), 6),
        SettingsCategory("about", "About", androidx.compose.material.icons.Icons.Default.Info, Color(0xFF3A4A5A), 7),
    )
}