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
import com.mochi.emulator.designsystem.theme.MochiColors

@Composable
fun AnimationsSettings(
    animationsEnabled: Boolean,
    onAnimationsEnabledChange: (Boolean) -> Unit,
    reduceMotion: Boolean,
    onReduceMotionChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    colors: MochiColors,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Animations enabled toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "Animations",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.W500,
                    color = colors.onSurface,
                )
                Text(
                    text = "Enable UI transitions and animations",
                    fontSize = 12.sp,
                    color = colors.onSurfaceVariant,
                )
            }

            Switch(
                checked = animationsEnabled,
                onCheckedChange = onAnimationsEnabledChange,
                colors = androidx.compose.material3.SwitchDefaults.colors(
                    thumbColor = colors.primary,
                    trackColor = colors.outlineVariant,
                    checkedThumbColor = colors.primary,
                    checkedTrackColor = colors.primaryContainer,
                ),
            )
        }

        Divider(
            color = colors.outlineVariant,
            modifier = Modifier.fillMaxWidth()
        )

        // Reduce motion toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "Reduce Motion",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.W500,
                    color = colors.onSurface,
                )
                Text(
                    text = "Minimize animations for accessibility",
                    fontSize = 12.sp,
                    color = colors.onSurfaceVariant,
                )
            }

            Switch(
                checked = reduceMotion,
                onCheckedChange = onReduceMotionChange,
                enabled = animationsEnabled,
                colors = androidx.compose.material3.SwitchDefaults.colors(
                    thumbColor = colors.primary,
                    trackColor = colors.outlineVariant,
                    checkedThumbColor = colors.primary,
                    checkedTrackColor = colors.primaryContainer,
                    disabledThumbColor = colors.outline,
                    disabledTrackColor = colors.outlineVariant.copy(alpha = 0.5f),
                ),
            )
        }

        // Animation speed (if enabled)
        if (animationsEnabled) {
            Divider(
                color = colors.outlineVariant,
                modifier = Modifier.fillMaxWidth()
            )

            AnimationSpeedSelector(colors = colors)
        }
    }
}

@Composable
fun AnimationSpeedSelector(
    modifier: Modifier = Modifier,
    colors: MochiColors,
) {
    val speeds = listOf(
        0.5f to "Slow",
        1.0f to "Normal",
        1.5f to "Fast",
        2.0f to "Instant",
    )

    var selectedSpeed by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(1.0f) }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "Animation Speed",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.W500,
                    color = colors.onSurface,
                )
                Text(
                    text = "Adjust the speed of UI animations",
                    fontSize = 12.sp,
                    color = colors.onSurfaceVariant,
                )
            }
        }

        androidx.compose.foundation.lazy.LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(speeds) { (speed, label) ->
                val isSelected = selectedSpeed == speed

                androidx.compose.material3.Chip(
                    onClick = { selectedSpeed = speed },
                    label = { Text(text = label) },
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
}