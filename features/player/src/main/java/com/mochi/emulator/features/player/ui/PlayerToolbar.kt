package com.mochi.emulator.features.player.ui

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
import com.mochi.emulator.database.entity.Game
import com.mochi.emulator.designsystem.theme.MochiColors

@Composable
fun PlayerToolbar(
    game: Game,
    consoleColor: Color,
    isPaused: Boolean,
    onClose: () -> Unit,
    onPause: () -> Unit,
    onMenu: () -> Unit,
    onScreenshot: () -> Unit,
    modifier: Modifier = Modifier,
    colors: MochiColors,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = colors.surfaceContainer.copy(alpha = 0.9f),
                contentColor = colors.onSurface,
            ),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Game info
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Console indicator
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(consoleColor.copy(alpha = 0.15f), RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.material3.Icon(
                            imageVector = getConsoleIcon(game.consoleType),
                            contentDescription = getConsoleDisplayName(game.consoleType),
                            tint = consoleColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = game.title ?: game.fileName,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.W600,
                            color = colors.onSurface,
                            maxLines = 1,
                        )

                        Text(
                            text = getConsoleDisplayName(game.consoleType),
                            fontSize = 11.sp,
                            color = consoleColor,
                        )
                    }
                }

                // Action buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    // Screenshot
                    IconButton(onClick = onScreenshot) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Camera,
                            contentDescription = stringResource(R.string.player_screenshot),
                            tint = colors.onSurface,
                        )
                    }

                    // Pause/Resume
                    IconButton(onClick = onPause) {
                        Icon(
                            imageVector = if (isPaused)
                                androidx.compose.material.icons.Icons.Default.PlayArrow
                            else
                                androidx.compose.material.icons.Icons.Default.Pause,
                            contentDescription = if (isPaused) stringResource(R.string.player_resume) else stringResource(R.string.player_pause),
                            tint = colors.onSurface,
                        )
                    }

                    // Menu
                    IconButton(onClick = onMenu) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Menu,
                            contentDescription = "Menu",
                            tint = colors.onSurface,
                        )
                    }

                    // Close
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Close,
                            contentDescription = stringResource(R.string.player_close),
                            tint = colors.error,
                        )
                    }
                }
            }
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

fun getConsoleIcon(consoleType: String): androidx.compose.ui.graphics.vector.ImageVector = when (consoleType) {
    "gb" -> androidx.compose.material.icons.Icons.Default.VideogameAsset
    "gbc" -> androidx.compose.material.icons.Icons.Default.ColorLens
    "gba" -> androidx.compose.material.icons.Icons.Default.SportsEsports
    "nds" -> androidx.compose.material.icons.Icons.Default.TabletMac
    else -> androidx.compose.material.icons.Icons.Default.VideogameAsset
}