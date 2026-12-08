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
import com.mochi.emulator.common.model.ConsoleType
import com.mochi.emulator.designsystem.theme.MochiColors

@Composable
fun ControllerPreview(
    consoleType: ConsoleType,
    modifier: Modifier = Modifier,
    colors: MochiColors,
) {
    val consoleColor = getConsoleColor(consoleType, colors)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(
            containerColor = consoleColor.copy(alpha = 0.1f),
            contentColor = colors.onSurface,
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = androidx.compose.ui.graphics.Outline.BorderStroke(1.dp, consoleColor.copy(alpha = 0.3f)),
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            when (consoleType) {
                ConsoleType.GAME_BOY, ConsoleType.GAME_BOY_COLOR -> GameBoyControllerPreview(
                    color = consoleColor,
                    colors = colors
                )
                ConsoleType.GAME_BOY_ADVANCE -> GBAControllerPreview(
                    color = consoleColor,
                    colors = colors
                )
                ConsoleType.NINTENDO_DS -> NDSControllerPreview(
                    color = consoleColor,
                    colors = colors
                )
            }
        }
    }
}

@Composable
fun GameBoyControllerPreview(
    color: Color,
    colors: MochiColors,
) {
    Box(
        modifier = Modifier
            .width(280.dp)
            .height(160.dp)
            .background(Color.Black.copy(alpha = 0.3f))
            .clip(RoundedCornerShape(12.dp))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        // Screen
        Box(
            modifier = Modifier
                .width(200.dp)
                .height(140.dp)
                .background(Color.Black)
                .clip(RoundedCornerShape(4.dp))
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "GAME BOY",
                fontSize = 24.sp,
                fontWeight = FontWeight.W700,
                color = color,
            )
        }

        // Buttons overlay (simplified)
        Box(
            modifier = Modifier
                .fillMaxSize(),
                contentAlignment = Alignment.BottomCenter
            ) {
                // A/B buttons
                Row(
                    modifier = Modifier.padding(bottom = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    ButtonPreview(label = "B", color = Color.Red, size = 36.dp)
                    ButtonPreview(label = "A", color = Color.Red, size = 36.dp)
                }

                // D-pad
                Box(
                    modifier = Modifier
                        .padding(bottom = 40.dp)
                        .padding(start = 80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column {
                        ButtonPreview(label = "", color = color, size = 24.dp, isRound = false)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            ButtonPreview(label = "", color = color, size = 24.dp, isRound = false)
                            Box(modifier = Modifier.size(24.dp))
                            ButtonPreview(label = "", color = color, size = 24.dp, isRound = false)
                        }
                        ButtonPreview(label = "", color = color, size = 24.dp, isRound = false)
                    }
                }

                // Start/Select
                Row(
                    modifier = Modifier
                        .padding(bottom = 20.dp)
                        .padding(start = 60.dp),
                    horizontalArrangement = Arrangement.spacedBy(32.dp),
                ) {
                    ButtonPreview(label = "SELECT", color = color, size = 16.dp, isRound = false)
                    ButtonPreview(label = "START", color = color, size = 16.dp, isRound = false)
                }
            }
        }
    }

@Composable
fun GBAControllerPreview(
    color: Color,
    colors: MochiColors,
) {
    Box(
        modifier = Modifier
            .width(320.dp)
            .height(160.dp)
            .background(Color.Black.copy(alpha = 0.3f))
            .clip(RoundedCornerShape(12.dp))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        // Screen
        Box(
            modifier = Modifier
                .width(240.dp)
                .height(120.dp)
                .background(Color.Black)
                .clip(RoundedCornerShape(4.dp))
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "GAME BOY ADVANCE",
                fontSize = 20.sp,
                fontWeight = FontWeight.W700,
                color = color,
            )
        }

        // Buttons overlay
        Box(
            modifier = Modifier
                .fillMaxSize(),
                contentAlignment = Alignment.BottomCenter
            ) {
                // L/R shoulders
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    ButtonPreview(label = "L", color = color, size = 32.dp, isRound = true)
                    ButtonPreview(label = "R", color = color, size = 32.dp, isRound = true)
                }

                // A/B buttons
                Row(
                    modifier = Modifier.padding(bottom = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    ButtonPreview(label = "B", color = Color.Red, size = 36.dp)
                    ButtonPreview(label = "A", color = Color.Red, size = 36.dp)
                }

                // D-pad
                Box(
                    modifier = Modifier
                        .padding(bottom = 40.dp)
                        .padding(start = 80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column {
                        ButtonPreview(label = "", color = color, size = 24.dp, isRound = false)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            ButtonPreview(label = "", color = color, size = 24.dp, isRound = false)
                            Box(modifier = Modifier.size(24.dp))
                            ButtonPreview(label = "", color = color, size = 24.dp, isRound = false)
                        }
                        ButtonPreview(label = "", color = color, size = 24.dp, isRound = false)
                    }
                }

                // Start/Select
                Row(
                    modifier = Modifier
                        .padding(bottom = 20.dp)
                        .padding(start = 60.dp),
                    horizontalArrangement = Arrangement.spacedBy(32.dp),
                ) {
                    ButtonPreview(label = "SELECT", color = color, size = 16.dp, isRound = false)
                    ButtonPreview(label = "START", color = color, size = 16.dp, isRound = false)
                }
            }
        }
    }

@Composable
fun NDSControllerPreview(
    color: Color,
    colors: MochiColors,
) {
    Box(
        modifier = Modifier
            .width(320.dp)
            .height(160.dp)
            .background(Color.Black.copy(alpha = 0.3f))
            .clip(RoundedCornerShape(12.dp))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        // Dual screens
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Top screen
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(120.dp)
                    .background(Color.Black)
                    .clip(RoundedCornerShape(4.dp))
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "TOP SCREEN",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.W700,
                    color = color,
                )
            }

            // Bottom screen (touch)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(120.dp)
                    .background(Color.White)
                    .clip(RoundedCornerShape(4.dp))
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "TOUCH SCREEN",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.W700,
                    color = color,
                )
            }
        }

        // Buttons
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 130.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Left side - D-pad
                Box(
                    modifier = Modifier
                        .padding(start = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column {
                        ButtonPreview(label = "", color = color, size = 20.dp, isRound = false)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            ButtonPreview(label = "", color = color, size = 20.dp, isRound = false)
                            Box(modifier = Modifier.size(20.dp))
                            ButtonPreview(label = "", color = color, size = 20.dp, isRound = false)
                        }
                        ButtonPreview(label = "", color = color, size = 20.dp, isRound = false)
                    }
                }

                // Center - Start/Select
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ButtonPreview(label = "START", color = color, size = 20.dp, isRound = false)
                    ButtonPreview(label = "SELECT", color = color, size = 20.dp, isRound = false)
                }

                // Right side - A/B/X/Y
                Column(
                    modifier = Modifier.padding(end = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ButtonPreview(label = "Y", color = Color.Cyan, size = 28.dp)
                        ButtonPreview(label = "X", color = Color.Cyan, size = 28.dp)
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ButtonPreview(label = "B", color = Color.Red, size = 28.dp)
                        ButtonPreview(label = "A", color = Color.Red, size = 28.dp)
                    }
                }

                // Shoulders
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ButtonPreview(label = "L", color = color, size = 24.dp, isRound = true)
                    ButtonPreview(label = "R", color = color, size = 24.dp, isRound = true)
                }
            }
        }
    }
}

@Composable
fun ButtonPreview(
    label: String,
    color: Color,
    size: androidx.compose.ui.unit.Dp,
    isRound: Boolean = true,
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(if (isRound) RoundedCornerShape(size / 2) else RoundedCornerShape(4.dp))
            .background(color)
            .border(1.dp, color.copy(alpha = 0.8f), if (isRound) RoundedCornerShape(size / 2) else RoundedCornerShape(4.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (label.isNotBlank()) {
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.W700,
                color = Color.White,
            )
        }
    }
}

fun getConsoleColor(consoleType: ConsoleType, colors: MochiColors): Color = when (consoleType) {
    ConsoleType.GAME_BOY -> colors.gameBoyGreen
    ConsoleType.GAME_BOY_COLOR -> colors.gameBoyLightGreen
    ConsoleType.GAME_BOY_ADVANCE -> colors.gbaPurple
    ConsoleType.NINTENDO_DS -> colors.dsBlue
}