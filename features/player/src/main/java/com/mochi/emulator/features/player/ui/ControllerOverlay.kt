package com.mochi.emulator.features.player.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mochi.emulator.R
import com.mochi.emulator.common.model.ConsoleType
import com.mochi.emulator.designsystem.theme.MochiColors

@Composable
fun ControllerOverlay(
    game: com.mochi.emulator.database.entity.Game,
    consoleType: String,
    consoleColor: Color,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    colors: MochiColors,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, bottom = 16.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(20.dp)),
            colors = CardDefaults.cardColors(
                containerColor = colors.surfaceContainer.copy(alpha = 0.95f),
                contentColor = colors.onSurface,
            ),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                // Handle bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(4.dp)
                            .background(colors.outlineVariant)
                            .clip(RoundedCornerShape(2.dp))
                    )
                }

                // Controller title
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${getConsoleDisplayName(consoleType)} Controls",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.W700,
                        color = colors.onSurface,
                    )

                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Close,
                            contentDescription = stringResource(R.string.close),
                            tint = colors.onSurfaceVariant,
                        )
                    }
                }

                // Controller layout
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    when (consoleType) {
                        "gb", "gbc" -> GameBoyControllerOverlay(color = consoleColor, colors = colors)
                        "gba" -> GBAControllerOverlay(color = consoleColor, colors = colors)
                        "nds" -> NDSControllerOverlay(color = consoleColor, colors = colors)
                    }
                }
            }
        }
    }
}

@Composable
fun GameBoyControllerOverlay(
    color: Color,
    colors: MochiColors,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // D-pad
        Box(
            contentAlignment = Alignment.Center
        ) {
            Column {
                ControllerButton(label = "", color = color, size = 40.dp, isRound = false)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ControllerButton(label = "", color = color, size = 40.dp, isRound = false)
                    Box(modifier = Modifier.size(40.dp))
                    ControllerButton(label = "", color = color, size = 40.dp, isRound = false)
                }
                ControllerButton(label = "", color = color, size = 40.dp, isRound = false)
            }
        }

        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

        // A/B buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            ControllerButton(label = "B", color = Color.Red, size = 56.dp)
            ControllerButton(label = "A", color = Color.Red, size = 56.dp)
        }

        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

        // Start/Select
        Row(
            horizontalArrangement = Arrangement.spacedBy(48.dp),
        ) {
            ControllerButton(label = "SELECT", color = color, size = 32.dp, isRound = false, isSmall = true)
            ControllerButton(label = "START", color = color, size = 32.dp, isRound = false, isSmall = true)
        }
    }
}

@Composable
fun GBAControllerOverlay(
    color: Color,
    colors: MochiColors,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // L/R Shoulders
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            ControllerButton(label = "L", color = color, size = 48.dp, isRound = true)
            ControllerButton(label = "R", color = color, size = 48.dp, isRound = true)
        }

        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

        // D-pad
        Box(
            contentAlignment = Alignment.Center
        ) {
            Column {
                ControllerButton(label = "", color = color, size = 40.dp, isRound = false)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ControllerButton(label = "", color = color, size = 40.dp, isRound = false)
                    Box(modifier = Modifier.size(40.dp))
                    ControllerButton(label = "", color = color, size = 40.dp, isRound = false)
                }
                ControllerButton(label = "", color = color, size = 40.dp, isRound = false)
            }
        }

        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

        // A/B buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            ControllerButton(label = "B", color = Color.Red, size = 56.dp)
            ControllerButton(label = "A", color = Color.Red, size = 56.dp)
        }

        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

        // Start/Select
        Row(
            horizontalArrangement = Arrangement.spacedBy(48.dp),
        ) {
            ControllerButton(label = "SELECT", color = color, size = 32.dp, isRound = false, isSmall = true)
            ControllerButton(label = "START", color = color, size = 32.dp, isRound = false, isSmall = true)
        }
    }
}

@Composable
fun NDSControllerOverlay(
    color: Color,
    colors: MochiColors,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // L/R Shoulders
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            ControllerButton(label = "L", color = color, size = 44.dp, isRound = true)
            ControllerButton(label = "R", color = color, size = 44.dp, isRound = true)
        }

        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

        // Main buttons row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // D-pad (left)
            Box(
                modifier = Modifier.padding(start = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column {
                    ControllerButton(label = "", color = color, size = 36.dp, isRound = false)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        ControllerButton(label = "", color = color, size = 36.dp, isRound = false)
                        Box(modifier = Modifier.size(36.dp))
                        ControllerButton(label = "", color = color, size = 36.dp, isRound = false)
                    }
                    ControllerButton(label = "", color = color, size = 36.dp, isRound = false)
                }
            }

            // Center buttons
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ControllerButton(label = "START", color = color, size = 32.dp, isRound = false, isSmall = true)
                ControllerButton(label = "SELECT", color = color, size = 32.dp, isRound = false, isSmall = true)
            }

            // A/B/X/Y (right)
            Column(
                modifier = Modifier.padding(end = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ControllerButton(label = "Y", color = Color.Cyan, size = 44.dp)
                    ControllerButton(label = "X", color = Color.Cyan, size = 44.dp)
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ControllerButton(label = "B", color = Color.Red, size = 44.dp)
                    ControllerButton(label = "A", color = Color.Red, size = 44.dp)
                }
            }
        }
    }
}

@Composable
fun ControllerButton(
    label: String,
    color: Color,
    size: androidx.compose.ui.unit.Dp,
    isRound: Boolean = true,
    isSmall: Boolean = false,
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(if (isRound) RoundedCornerShape(size / 2) else RoundedCornerShape(8.dp))
            .background(color)
            .border(1.dp, color.copy(alpha = 0.8f), if (isRound) RoundedCornerShape(size / 2) else RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (label.isNotBlank()) {
            Text(
                text = label,
                fontSize = if (isSmall) 10.sp else 14.sp,
                fontWeight = FontWeight.W700,
                color = Color.White,
            )
        }
    }
}

fun getConsoleDisplayName(consoleType: String): String = when (consoleType) {
    "gb" -> "Game Boy"
    "gbc" -> "Game Boy Color"
    "gba" -> "Game Boy Advance"
    "nds" -> "Nintendo DS"
    else -> "Unknown"
}