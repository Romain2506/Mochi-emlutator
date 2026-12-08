package com.mochi.emulator.features.gamedetails.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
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
import com.mochi.emulator.database.entity.SaveState
import com.mochi.emulator.designsystem.theme.MochiColors

@Composable
fun SaveStatesSection(
    game: Game,
    onClick: () -> Unit,
    colors: MochiColors,
) {
    // Demo save states
    val saveStates = listOf(
        SaveState(1, game.id, 0, "Chapter 1", null, System.currentTimeMillis() - 86400000, 1200000, "1.0", "/saves/state_0.sav", false, false),
        SaveState(2, game.id, 1, "Before Boss", null, System.currentTimeMillis() - 43200000, 2400000, "1.0", "/saves/state_1.sav", false, false),
        SaveState(3, game.id, 2, "Auto Save", null, System.currentTimeMillis() - 3600000, 3000000, "1.0", "/saves/auto.sav", true, false),
        SaveState(4, game.id, 9, "Quick Save", null, System.currentTimeMillis() - 1800000, 3100000, "1.0", "/saves/quick.sav", false, true),
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = colors.surfaceContainer,
            contentColor = colors.onSurface,
        ),
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(colors.primaryContainer, RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Save,
                            contentDescription = stringResource(R.string.game_details_save_states),
                            tint = colors.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Text(
                        text = stringResource(R.string.game_details_save_states),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.W700,
                        color = colors.onSurface,
                    )
                }

                // View all
                Text(
                    text = "${saveStates.size} saves",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.W500,
                    color = colors.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.primaryContainer, RoundedCornerShape(16.dp))
                        .pointerInput(Unit) {
                            androidx.compose.foundation.gestures.detectTapGestures(onTap = onClick)
                        }
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                )
            }

            // Save state list
            saveStates.forEachIndexed { index, save ->
                if (index > 0) {
                    Divider(
                        color = colors.outlineVariant,
                        modifier = Modifier.padding(start = 72.dp, end = 16.dp)
                    )
                }

                SaveStateRow(
                    save = save,
                    slot = index,
                    onClick = { /* Load state */ },
                    onLongClick = { /* Show options */ },
                    colors = colors
                )
            }

            // Empty state
            if (saveStates.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.SaveAlt,
                            contentDescription = "No saves",
                            tint = colors.outlineVariant,
                            modifier = Modifier.size(48.dp)
                        )

                        Text(
                            text = stringResource(R.string.player_no_save_states),
                            fontSize = 14.sp,
                            color = colors.onSurfaceVariant,
                        )

                        androidx.compose.material3.TextButton(
                            onClick = { /* Create save */ },
                        ) {
                            Text(text = "Create save state")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SaveStateRow(
    save: SaveState,
    slot: Int,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    colors: MochiColors,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .fillMaxSize()
            .clip(RoundedCornerShape(8.dp))
            .pointerInput(Unit) {
                androidx.compose.foundation.gestures.detectTapGestures(
                    onTap = onClick,
                    onLongPress = { onLongClick() }
                )
            },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Slot indicator
        Box(
            modifier = Modifier
                .width(48.dp)
                .height(48.dp)
                .background(
                    if (save.isQuickSave) colors.tertiary
                    else if (save.isAutoSave) colors.secondary
                    else colors.primary,
                    RoundedCornerShape(24.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (save.isQuickSave) "Q" else if (save.isAutoSave) "A" else "${save.slot}",
                fontSize = 16.sp,
                fontWeight = FontWeight.W700,
                color = colors.onPrimary,
            )
        }

        // Save info
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = save.name ?: "Slot ${save.slot}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.W500,
                    color = colors.onSurface,
                    maxLines = 1,
                )

                // Badges
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (save.isAutoSave) {
                        Text(
                            text = "AUTO",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.W600,
                            color = colors.onSecondary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(colors.secondary, RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp, vertical = 1.dp),
                        )
                    }
                    if (save.isQuickSave) {
                        Text(
                            text = "QUICK",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.W600,
                            color = colors.onTertiary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(colors.tertiary, RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp, vertical = 1.dp),
                        )
                    }
                }
            }

            Text(
                text = "Play time: ${formatPlayTime(save.playTimeAtSave)} • ${formatRelativeTime(save.timestamp)}",
                fontSize = 12.sp,
                color = colors.onSurfaceVariant,
                maxLines = 1,
            )
        }

        // Load button
        androidx.compose.material3.IconButton(onClick = onClick) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.PlayArrow,
                contentDescription = "Load state",
                tint = colors.primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

fun formatPlayTime(millis: Long): String {
    val hours = millis / (1000 * 60 * 60)
    val minutes = (millis % (1000 * 60 * 60)) / (1000 * 60)
    val seconds = (millis % (1000 * 60)) / 1000
    return String.format("%02d:%02d:%02d", hours, minutes, seconds)
}

fun formatRelativeTime(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    val seconds = diff / 1000
    val minutes = seconds / 60
    val hours = minutes / 60
    val days = hours / 24

    return when {
        seconds < 60 -> "just now"
        minutes < 60 -> "${minutes}m ago"
        hours < 24 -> "${hours}h ago"
        days < 7 -> "${days}d ago"
        else -> "${days / 7}w ago"
    }
}