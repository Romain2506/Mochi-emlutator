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
fun DensitySlider(
    density: Float,
    onDensityChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    colors: MochiColors,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // Density slider
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = "Display Density",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.W500,
                    color = colors.onSurface,
                )
                Text(
                    text = "Adjust UI element size and spacing",
                    fontSize = 12.sp,
                    color = colors.onSurfaceVariant,
                )
            }

            Text(
                text = "${(density * 100).toInt()}%",
                fontSize = 14.sp,
                fontWeight = FontWeight.W500,
                color = colors.primary,
            )
        }

        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))

        Slider(
            modifier = Modifier.fillMaxWidth(),
            value = density,
            onValueChange = onDensityChange,
            valueRange = 0.75f..1.5f,
            steps = 15,
            colors = androidx.compose.material3.SliderDefaults.colors(
                thumbColor = colors.primary,
                trackColor = colors.outlineVariant,
                activeTrackColor = colors.primary,
                inactiveTrackColor = colors.outlineVariant,
            ),
        )

        // Preset buttons
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(0.85f, 1.0f, 1.15f, 1.3f).forEach { preset ->
                val isSelected = (density - preset).absoluteValue < 0.05f

                androidx.compose.material3.Chip(
                    onClick = { onDensityChange(preset) },
                    label = { Text(text = "${(preset * 100).toInt()}%") },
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

        // Preview
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Preview",
            fontSize = 13.sp,
            fontWeight = FontWeight.W500,
            color = colors.onSurfaceVariant,
        )

        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .background(colors.surfaceContainerHigh)
                .clip(RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp * density),
            ) {
                repeat(3) { i ->
                    Box(
                        modifier = Modifier
                            .width(120.dp * density)
                            .height(32.dp * density)
                            .background(colors.primary.copy(alpha = 0.3f))
                            .clip(RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "UI Element ${i + 1}",
                            fontSize = (14.sp * density),
                            color = colors.onSurface,
                        )
                    }
                }
            }
        }
    }
}