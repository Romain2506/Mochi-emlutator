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
fun BackgroundSettings(
    opacity: Float,
    onOpacityChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    colors: MochiColors,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // Opacity slider
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = "Background Opacity",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.W500,
                    color = colors.onSurface,
                )
                Text(
                    text = "Adjust the transparency of the background",
                    fontSize = 12.sp,
                    color = colors.onSurfaceVariant,
                )
            }

            Text(
                text = "${(opacity * 100).toInt()}%",
                fontSize = 14.sp,
                fontWeight = FontWeight.W500,
                color = colors.primary,
            )
        }

        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))

        Slider(
            modifier = Modifier.fillMaxWidth(),
            value = opacity,
            onValueChange = onOpacityChange,
            valueRange = 0.0f..1.0f,
            steps = 10,
            colors = androidx.compose.material3.SliderDefaults.colors(
                thumbColor = colors.primary,
                trackColor = colors.outlineVariant,
                activeTrackColor = colors.primary,
                inactiveTrackColor = colors.outlineVariant,
            ),
        )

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
                .height(80.dp)
                .background(Color.Black.copy(alpha = opacity))
                .clip(RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Background Preview",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.8f),
                )
                Text(
                    text = "Opacity: ${(opacity * 100).toInt()}%",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.6f),
                )
            }
        }
    }
}