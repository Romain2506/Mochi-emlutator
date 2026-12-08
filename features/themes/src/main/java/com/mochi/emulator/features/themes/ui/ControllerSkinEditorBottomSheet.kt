package com.mochi.emulator.features.themes.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mochi.emulator.R
import com.mochi.emulator.common.model.ConsoleType
import com.mochi.emulator.designsystem.theme.MochiColors
import com.mochi.emulator.designsystem.theme.mochiColors

@Composable
fun ControllerSkinEditorBottomSheet(
    consoleType: ConsoleType,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = mochiColors()
    val consoleColor = getConsoleColor(consoleType, colors)

    androidx.compose.material3.ModalBottomSheetLayout(
        sheetContent = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                color = colors.surfaceContainer,
                tonalElevation = 8.dp,
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(0.dp),
                ) {
                    // Handle bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(32.dp)
                            .padding(top = 8.dp),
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

                    // Title
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${consoleType.displayName} Controller Editor",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.W700,
                            color = colors.onSurface,
                        )

                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Close,
                            contentDescription = stringResource(R.string.close),
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier
                                .size(24.dp)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp))
                                .pointerInput(Unit) {
                                    androidx.compose.foundation.gestures.detectTapGestures(onTap = onDismiss)
                                }
                        )
                    }

                    Divider(
                        color = colors.outlineVariant,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    )

                    // Editor content
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(24.dp),
                    ) {
                        Text(
                            text = "Controller Skin Editor",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.W600,
                            color = colors.onSurface,
                        )

                        Text(
                            text = "Customize button positions, sizes, and appearance for ${consoleType.displayName}",
                            fontSize = 14.sp,
                            color = colors.onSurfaceVariant,
                        )

                        // Preview area
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .background(colors.surface)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, colors.outlineVariant, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            when (consoleType) {
                                ConsoleType.GAME_BOY, ConsoleType.GAME_BOY_COLOR -> {
                                    Text(
                                        text = "Game Boy Controller Preview",
                                        fontSize = 16.sp,
                                        color = consoleColor,
                                    )
                                }
                                ConsoleType.GAME_BOY_ADVANCE -> {
                                    Text(
                                        text = "GBA Controller Preview",
                                        fontSize = 16.sp,
                                        color = consoleColor,
                                    )
                                }
                                ConsoleType.NINTENDO_DS -> {
                                    Text(
                                        text = "NDS Dual Screen Preview",
                                        fontSize = 16.sp,
                                        color = consoleColor,
                                    )
                                }
                            }
                        }

                        // Button list
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            getButtonsForConsole(consoleType).forEach { button ->
                                ButtonEditorRow(
                                    button = button,
                                    consoleColor = consoleColor,
                                    colors = colors
                                )
                            }
                        }

                        // Actions
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            androidx.compose.material3.OutlinedButton(
                                onClick = { /* Reset positions */ },
                                modifier = Modifier.weight(1f),
                                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                    contentColor = colors.primary,
                                    containerColor = colors.surfaceContainer,
                                )
                            ) {
                                Text(text = "Reset Positions")
                            }

                            androidx.compose.material3.FilledButton(
                                onClick = { /* Save and close */ onDismiss() },
                                modifier = Modifier.weight(1f),
                                colors = androidx.compose.material3.ButtonDefaults.filledButtonColors(
                                    containerColor = consoleColor,
                                    contentColor = colors.onPrimary,
                                )
                            ) {
                                Text(text = "Save")
                            }
                        }
                    }
                }
            }
        },
        sheetState = androidx.compose.material3.rememberModalBottomSheetState(
            initialValue = androidx.compose.material3.ModalBottomSheetValue.Expanded,
            confirmStateChange = { it == androidx.compose.material3.ModalBottomSheetValue.Hidden }
        ),
        sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        sheetBackgroundColor = colors.surfaceContainer,
    ) {
        // Empty content - the bottom sheet is shown via the sheetState
        Box(modifier = Modifier.fillMaxSize())
    }
}

@Composable
fun ButtonEditorRow(
    button: ControllerButton,
    consoleColor: Color,
    colors: MochiColors,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Button icon
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(consoleColor, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.material3.Text(
                text = button.label,
                fontSize = 12.sp,
                fontWeight = FontWeight.W700,
                color = Color.White,
            )
        }

        // Button info
        Column(
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = button.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.W500,
                color = colors.onSurface,
            )
            Text(
                text = "Position: (${button.x}, ${button.y}) Size: ${button.size}%",
                fontSize = 11.sp,
                color = colors.onSurfaceVariant,
            )
        }

        // Edit button
        Icon(
            imageVector = androidx.compose.material.icons.Icons.Default.Edit,
            contentDescription = "Edit ${button.name}",
            tint = colors.onSurfaceVariant,
            modifier = Modifier
                .size(24.dp)
                .fillMaxSize()
                .clip(RoundedCornerShape(12.dp))
        )
    }
}

data class ControllerButton(
    val id: String,
    val name: String,
    val label: String,
    val x: Float,
    val y: Float,
    val size: Float,
)

fun getButtonsForConsole(consoleType: ConsoleType): List<ControllerButton> = when (consoleType) {
    ConsoleType.GAME_BOY, ConsoleType.GAME_BOY_COLOR -> listOf(
        ControllerButton("a", "A Button", "A", 0.85f, 0.75f, 100f),
        ControllerButton("b", "B Button", "B", 0.7f, 0.6f, 100f),
        ControllerButton("up", "D-Pad Up", "▲", 0.2f, 0.5f, 80f),
        ControllerButton("down", "D-Pad Down", "▼", 0.2f, 0.7f, 80f),
        ControllerButton("left", "D-Pad Left", "◄", 0.1f, 0.6f, 80f),
        ControllerButton("right", "D-Pad Right", "►", 0.3f, 0.6f, 80f),
        ControllerButton("start", "Start", "START", 0.5f, 0.85f, 60f),
        ControllerButton("select", "Select", "SELECT", 0.5f, 0.95f, 60f),
    )
    ConsoleType.GAME_BOY_ADVANCE -> listOf(
        ControllerButton("a", "A Button", "A", 0.85f, 0.75f, 100f),
        ControllerButton("b", "B Button", "B", 0.7f, 0.6f, 100f),
        ControllerButton("l", "L Shoulder", "L", 0.1f, 0.15f, 80f),
        ControllerButton("r", "R Shoulder", "R", 0.9f, 0.15f, 80f),
        ControllerButton("up", "D-Pad Up", "▲", 0.2f, 0.5f, 80f),
        ControllerButton("down", "D-Pad Down", "▼", 0.2f, 0.7f, 80f),
        ControllerButton("left", "D-Pad Left", "◄", 0.1f, 0.6f, 80f),
        ControllerButton("right", "D-Pad Right", "►", 0.3f, 0.6f, 80f),
        ControllerButton("start", "Start", "START", 0.5f, 0.85f, 60f),
        ControllerButton("select", "Select", "SELECT", 0.5f, 0.95f, 60f),
    )
    ConsoleType.NINTENDO_DS -> listOf(
        ControllerButton("a", "A Button", "A", 0.85f, 0.75f, 100f),
        ControllerButton("b", "B Button", "B", 0.7f, 0.6f, 100f),
        ControllerButton("x", "X Button", "X", 0.85f, 0.45f, 100f),
        ControllerButton("y", "Y Button", "Y", 0.7f, 0.3f, 100f),
        ControllerButton("l", "L Shoulder", "L", 0.1f, 0.15f, 80f),
        ControllerButton("r", "R Shoulder", "R", 0.9f, 0.15f, 80f),
        ControllerButton("up", "D-Pad Up", "▲", 0.15f, 0.5f, 80f),
        ControllerButton("down", "D-Pad Down", "▼", 0.15f, 0.7f, 80f),
        ControllerButton("left", "D-Pad Left", "◄", 0.05f, 0.6f, 80f),
        ControllerButton("right", "D-Pad Right", "►", 0.25f, 0.6f, 80f),
        ControllerButton("start", "Start", "START", 0.4f, 0.85f, 60f),
        ControllerButton("select", "Select", "SELECT", 0.6f, 0.85f, 60f),
    )
}

fun getConsoleColor(consoleType: ConsoleType, colors: MochiColors): Color = when (consoleType) {
    ConsoleType.GAME_BOY -> colors.gameBoyGreen
    ConsoleType.GAME_BOY_COLOR -> colors.gameBoyLightGreen
    ConsoleType.GAME_BOY_ADVANCE -> colors.gbaPurple
    ConsoleType.NINTENDO_DS -> colors.dsBlue
}