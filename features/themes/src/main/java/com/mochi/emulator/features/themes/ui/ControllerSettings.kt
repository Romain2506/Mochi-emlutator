package com.mochi.emulator.features.themes.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mochi.emulator.R
import com.mochi.emulator.common.model.ConsoleType
import com.mochi.emulator.designsystem.theme.MochiColors

@Composable
fun ControllerSettings(
    consoleType: ConsoleType,
    modifier: Modifier = Modifier,
    colors: MochiColors,
) {
    var buttonSize by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(1.0f) }
    var buttonTransparency by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(1.0f) }
    var hapticFeedback by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(true) }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Button size
        SettingRow(
            title = stringResource(R.string.themes_button_size),
            subtitle = "Adjust on-screen button size",
            icon = androidx.compose.material.icons.Icons.Default.CropFree,
            content = {
                Slider(
                    modifier = Modifier.fillMaxWidth(),
                    value = buttonSize,
                    onValueChange = { buttonSize = it },
                    valueRange = 0.5f..2.0f,
                    steps = 15,
                    colors = androidx.compose.material3.SliderDefaults.colors(
                        thumbColor = colors.primary,
                        trackColor = colors.outlineVariant,
                        activeTrackColor = colors.primary,
                    ),
                )
            },
            colors = colors
        )

        // Button transparency
        SettingRow(
            title = stringResource(R.string.themes_button_transparency),
            subtitle = "Adjust button opacity",
            icon = androidx.compose.material.icons.Icons.Default.Opacity,
            content = {
                Slider(
                    modifier = Modifier.fillMaxWidth(),
                    value = buttonTransparency,
                    onValueChange = { buttonTransparency = it },
                    valueRange = 0.3f..1.0f,
                    steps = 7,
                    colors = androidx.compose.material3.SliderDefaults.colors(
                        thumbColor = colors.primary,
                        trackColor = colors.outlineVariant,
                        activeTrackColor = colors.primary,
                    ),
                )
            },
            colors = colors
        )

        // Haptic feedback
        SettingRow(
            title = "Haptic Feedback",
            subtitle = "Vibrate on button press",
            icon = androidx.compose.material.icons.Icons.Default.Vibration,
            content = {
                Switch(
                    checked = hapticFeedback,
                    onCheckedChange = { hapticFeedback = it },
                    colors = androidx.compose.material3.SwitchDefaults.colors(
                        thumbColor = colors.primary,
                        trackColor = colors.outlineVariant,
                        checkedThumbColor = colors.primary,
                        checkedTrackColor = colors.primaryContainer,
                    ),
                )
            },
            colors = colors
        )

        // Layout options
        SettingRow(
            title = stringResource(R.string.themes_button_layout),
            subtitle = "Choose button layout preset",
            icon = androidx.compose.material.icons.Icons.Default.GridView,
            content = {
                LayoutPresetSelector(colors = colors)
            },
            colors = colors
        )

        // Reset to defaults
        androidx.compose.material3.TextButton(
            onClick = {
                buttonSize = 1.0f
                buttonTransparency = 1.0f
                hapticFeedback = true
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = "Reset to defaults",
                fontSize = 13.sp,
                fontWeight = FontWeight.W500,
                color = colors.primary,
            )
        }
    }
}

@Composable
fun SettingRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    colors: MochiColors,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(colors.primaryContainer, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = colors.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.W500,
                    color = colors.onSurface,
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = colors.onSurfaceVariant,
                )
            }
        }

        content()
    }
}

@Composable
fun LayoutPresetSelector(
    modifier: Modifier = Modifier,
    colors: MochiColors,
) {
    val presets = listOf(
        "Classic" to "Original layout",
        "Modern" to "Optimized for large screens",
        "Compact" to "For small screens",
        "Left-handed" to "Mirrored layout",
        "Custom" to "Custom positions",
    )

    androidx.compose.foundation.lazy.LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(presets) { (name, description) ->
            val isSelected = false // TODO: track selection

            androidx.compose.material3.Chip(
                onClick = { /* Select preset */ },
                label = { Text(text = name) },
                selected = isSelected,
                onCloseRequest = null,
                colors = androidx.compose.material3.ChipDefaults.chipColors(
                    containerColor = if (isSelected) colors.primaryContainer else colors.surfaceContainerHigh,
                    selectedContainerColor = colors.primaryContainer,
                    labelColor = if (isSelected) colors.primary else colors.onSurfaceVariant,
                    selectedLabelColor = colors.primary,
                ),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
            )
        }
    }
}