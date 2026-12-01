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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mochi.emulator.R
import com.mochi.emulator.common.model.ConsoleType
import com.mochi.emulator.designsystem.theme.MochiColors

@Composable
fun ConsoleSkinSelector(
    consoles: List<ConsoleType>,
    selectedConsole: ConsoleType,
    onConsoleChange: (ConsoleType) -> Unit,
    modifier: Modifier = Modifier,
    colors: MochiColors,
) {
    androidx.compose.foundation.lazy.LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(consoles) { console ->
            val isSelected = selectedConsole == console
            val consoleColor = getConsoleColor(console, colors)

            Card(
                modifier = Modifier
                    .width(100.dp)
                    .height(100.dp)
                    .clip(RoundedCornerShape(16.dp)),
                onClick = { onConsoleChange(console) },
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) consoleColor.copy(alpha = 0.15f) else colors.surfaceContainer,
                    contentColor = if (isSelected) consoleColor else colors.onSurface,
                ),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 2.dp),
                border = if (isSelected)
                    androidx.compose.ui.graphics.Outline.BorderStroke(2.dp, consoleColor)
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
                        // Console icon
                        Icon(
                            imageVector = getConsoleIcon(console),
                            contentDescription = console.displayName,
                            tint = consoleColor,
                            modifier = Modifier.size(32.dp)
                        )

                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = console.shortName,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.W700,
                            color = consoleColor,
                            textAlign = TextAlign.Center,
                        )

                        Text(
                            text = console.displayName,
                            fontSize = 10.sp,
                            color = if (isSelected) consoleColor.copy(alpha = 0.8f) else colors.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                        )

                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = -4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Default.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = consoleColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

fun getConsoleColor(consoleType: ConsoleType, colors: MochiColors): Color = when (consoleType) {
    ConsoleType.GAME_BOY -> colors.gameBoyGreen
    ConsoleType.GAME_BOY_COLOR -> colors.gameBoyLightGreen
    ConsoleType.GAME_BOY_ADVANCE -> colors.gbaPurple
    ConsoleType.NINTENDO_DS -> colors.dsBlue
}

fun getConsoleIcon(consoleType: ConsoleType): androidx.compose.ui.graphics.vector.ImageVector = when (consoleType) {
    ConsoleType.GAME_BOY -> androidx.compose.material.icons.Icons.Default.VideogameAsset
    ConsoleType.GAME_BOY_COLOR -> androidx.compose.material.icons.Icons.Default.ColorLens
    ConsoleType.GAME_BOY_ADVANCE -> androidx.compose.material.icons.Icons.Default.SportsEsports
    ConsoleType.NINTENDO_DS -> androidx.compose.material.icons.Icons.Default.TabletMac
}