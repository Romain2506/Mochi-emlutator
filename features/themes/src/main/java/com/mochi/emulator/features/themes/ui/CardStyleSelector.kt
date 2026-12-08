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
fun CardStyleSelector(
    currentStyle: Int,
    onStyleChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    colors: MochiColors,
) {
    val styles = listOf(
        0 to "Default" to "Standard elevated cards",
        1 to "Rounded" to "Extra rounded corners",
        2 to "Sharp" to "Sharp angular corners",
        3 to "Outlined" to "Border outline style",
        4 to "Elevated" to "High elevation shadow",
        5 to "Flat" to "Minimal flat design",
    )

    androidx.compose.foundation.lazy.LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(styles) { (id, name, description) ->
            val isSelected = currentStyle == id

            Card(
                modifier = Modifier
                    .width(120.dp)
                    .height(100.dp)
                    .clip(RoundedCornerShape(12.dp)),
                onClick = { onStyleChange(id) },
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) colors.primaryContainer else colors.surfaceContainer,
                    contentColor = if (isSelected) colors.primary else colors.onSurface,
                ),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp),
                border = if (isSelected)
                    androidx.compose.ui.graphics.Outline.BorderStroke(2.dp, colors.primary)
                else
                    null,
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        // Preview card shape
                        Box(
                            modifier = Modifier
                                .width(60.dp)
                                .height(40.dp)
                                .clip(getShapeForStyle(id))
                                .background(getBackgroundForStyle(id, colors), getShapeForStyle(id)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (id == 3) { // Outlined
                                Box(modifier = Modifier
                                    .fillMaxSize()
                                    .border(2.dp, colors.primary, getShapeForStyle(id))
                                )
                            }
                        }

                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = name,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.W600,
                            color = if (isSelected) colors.primary else colors.onSurface,
                            textAlign = TextAlign.Center,
                        )

                        Text(
                            text = description,
                            fontSize = 9.sp,
                            color = if (isSelected) colors.primary.copy(alpha = 0.8f) else colors.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

private fun getShapeForStyle(style: Int): androidx.compose.foundation.shape.CornerBasedShape = when (style) {
    0 -> RoundedCornerShape(12.dp) // Default
    1 -> RoundedCornerShape(24.dp) // Rounded
    2 -> RoundedCornerShape(0.dp)  // Sharp
    3 -> RoundedCornerShape(8.dp)  // Outlined
    4 -> RoundedCornerShape(12.dp) // Elevated
    5 -> RoundedCornerShape(4.dp)  // Flat
    else -> RoundedCornerShape(12.dp)
}

private fun getBackgroundForStyle(style: Int, colors: MochiColors): Color = when (style) {
    0 -> colors.surfaceContainerHigh // Default
    1 -> colors.surfaceContainerHigh // Rounded
    2 -> colors.surfaceContainerHigh // Sharp
    3 -> Color.Transparent           // Outlined
    4 -> colors.surfaceContainerHigh // Elevated
    5 -> colors.surfaceContainer     // Flat
    else -> colors.surfaceContainerHigh
}