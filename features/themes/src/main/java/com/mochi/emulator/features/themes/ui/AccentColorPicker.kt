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
fun AccentColorPicker(
    currentColor: Int?,
    onColorChange: (Int?) -> Unit,
    modifier: Modifier = Modifier,
    colors: MochiColors,
) {
    val accentColors = listOf(
        null to "Default",
        0xFF6C8EBF to "Mochi Blue",
        0xFF8BAC0F to "Game Boy Green",
        0xFF7A5AA3 to "GBA Purple",
        0xFF4A7ABC to "NDS Blue",
        0xFFC84A4A to "NDS Red",
        0xFF6AA84A to "NDS Green",
        0xFFF5D58A to "Warning Yellow",
        0xFF8FD9A8 to "Success Green",
        0xFFA8D0E6 to "Info Blue",
        0xFFCF6679 to "Error Red",
    )

    Column(modifier = modifier.fillMaxWidth()) {
        // Color grid
        androidx.compose.foundation.lazy.LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(accentColors) { (colorInt, name) ->
                val isSelected = currentColor == colorInt
                val color = colorInt?.let { Color(it) } ?: colors.primary

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (colorInt == null) {
                        // Default indicator
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Check,
                            contentDescription = "Default",
                            tint = if (isSelected) colors.onPrimary else colors.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                    .background(color, RoundedCornerShape(24.dp))
                    .border(
                        if (isSelected) androidx.compose.ui.graphics.Outline.BorderStroke(3.dp, color)
                        else androidx.compose.ui.graphics.Outline.BorderStroke(1.dp, colors.outlineVariant),
                        RoundedCornerShape(24.dp)
                    )
                    .padding(4.dp)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(24.dp))
                    .pointerInput(Unit) {
                        androidx.compose.foundation.gestures.detectTapGestures(onTap = { onColorChange(colorInt) })
                    }
            }
        }

        // Selected color name
        if (currentColor != null) {
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Selected: ${accentColors.first { it.first == currentColor }.second}",
                fontSize = 12.sp,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // Reset button
        if (currentColor != null) {
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
            androidx.compose.material3.TextButton(
                onClick = { onColorChange(null) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Reset to default",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.W500,
                    color = colors.primary,
                )
            }
        }
    }
}