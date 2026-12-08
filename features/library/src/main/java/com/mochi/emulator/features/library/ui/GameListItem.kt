package com.mochi.emulator.features.library.ui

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mochi.emulator.R
import com.mochi.emulator.common.model.ConsoleType
import com.mochi.emulator.database.entity.Game
import com.mochi.emulator.designsystem.theme.MochiColors
import com.mochi.emulator.designsystem.theme.mochiColors
import coil3.compose.AsyncImage
import coil3.compose.ContentScale
import coil3.request.ImageRequest
import coil3.transform.RoundedCornersTransformation
import androidx.compose.ui.platform.LocalContext

@Composable
fun GameListItem(
    game: Game,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    colors: MochiColors = mochiColors(),
) {
    val consoleColor = getConsoleColor(game.consoleType, colors)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .clip(RoundedCornerShape(8.dp)),
        onClick = onClick,
        onLongClick = onLongClick,
        colors = CardDefaults.cardColors(
            containerColor = colors.surfaceContainer,
            contentColor = colors.onSurface,
        ),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Cover thumbnail
            Box(
                modifier = Modifier
                    .width(56.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(6.dp))
            ) {
                if (game.coverPath != null && game.coverPath!!.isNotBlank()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(game.coverPath!!)
                            .crossfade(true)
                            .build(),
                        contentDescription = game.title ?: game.fileName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        placeholder = {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                ConsoleIcon(
                                    consoleType = game.consoleType,
                                    size = 24.dp,
                                    color = consoleColor
                                )
                            }
                        },
                        error = {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                ConsoleIcon(
                                    consoleType = game.consoleType,
                                    size = 24.dp,
                                    color = consoleColor
                                )
                            }
                        }
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(consoleColor.copy(alpha = 0.2f))
                            .clip(RoundedCornerShape(6.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        ConsoleIcon(
                            consoleType = game.consoleType,
                            size = 24.dp,
                            color = consoleColor
                        )
                    }
                }
            }

            // Game info
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = game.title ?: game.fileName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.W600,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    // Favorite indicator
                    if (game.isFavorite) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Favorite,
                            contentDescription = stringResource(R.string.favorite),
                            tint = colors.error,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Console badge
                    Text(
                        text = getConsoleDisplayName(game.consoleType),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.W500,
                        color = consoleColor,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(consoleColor.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    )

                    // Play time
                    if (game.playTime > 0) {
                        Text(
                            text = formatPlayTime(game.playTime),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.W400,
                            color = colors.onSurfaceVariant,
                        )
                    }

                    // Last played
                    if (game.lastPlayed > 0) {
                        Text(
                            text = "Last played ${formatRelativeTime(game.lastPlayed)}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.W400,
                            color = colors.outline,
                        )
                    }
                }
            }

            // Play button
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(colors.primaryContainer, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.PlayArrow,
                    contentDescription = stringResource(R.string.play),
                    tint = colors.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun ConsoleIcon(
    consoleType: String,
    size: androidx.compose.ui.unit.Dp = 32.dp,
    color: Color,
) {
    val icon = when (consoleType) {
        ConsoleType.GAME_BOY.id -> androidx.compose.material.icons.Icons.Default.VideogameAsset
        ConsoleType.GAME_BOY_COLOR.id -> androidx.compose.material.icons.Icons.Default.ColorLens
        ConsoleType.GAME_BOY_ADVANCE.id -> androidx.compose.material.icons.Icons.Default.SportsEsports
        ConsoleType.NINTENDO_DS.id -> androidx.compose.material.icons.Icons.Default.TabletMac
        else -> androidx.compose.material.icons.Icons.Default.VideogameAsset
    }

    Icon(
        imageVector = icon,
        contentDescription = getConsoleDisplayName(consoleType),
        tint = color,
        modifier = Modifier.size(size)
    )
}

fun getConsoleColor(consoleType: String, colors: MochiColors): Color = when (consoleType) {
    ConsoleType.GAME_BOY.id -> colors.gameBoyGreen
    ConsoleType.GAME_BOY_COLOR.id -> colors.gameBoyLightGreen
    ConsoleType.GAME_BOY_ADVANCE.id -> colors.gbaPurple
    ConsoleType.NINTENDO_DS.id -> colors.dsBlue
    else -> colors.primary
}

fun getConsoleDisplayName(consoleType: String): String = when (consoleType) {
    ConsoleType.GAME_BOY.id -> "Game Boy"
    ConsoleType.GAME_BOY_COLOR.id -> "Game Boy Color"
    ConsoleType.GAME_BOY_ADVANCE.id -> "Game Boy Advance"
    ConsoleType.NINTENDO_DS.id -> "Nintendo DS"
    else -> "Unknown"
}

fun getConsoleShortName(consoleType: String): String = when (consoleType) {
    ConsoleType.GAME_BOY.id -> "GB"
    ConsoleType.GAME_BOY_COLOR.id -> "GBC"
    ConsoleType.GAME_BOY_ADVANCE.id -> "GBA"
    ConsoleType.NINTENDO_DS.id -> "NDS"
    else -> "??"
}

fun formatPlayTime(millis: Long): String {
    val hours = millis / (1000 * 60 * 60)
    val minutes = (millis % (1000 * 60 * 60)) / (1000 * 60)
    if (hours > 0) {
        return "${hours}h ${minutes}m"
    } else {
        return "${minutes}m"
    }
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