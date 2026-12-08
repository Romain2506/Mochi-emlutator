package com.mochi.emulator.features.gamedetails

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
import androidx.compose.material3.Chip
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.mochi.emulator.features.gamedetails.ui.InfoRow
import com.mochi.emulator.features.gamedetails.ui.MetadataSection
import com.mochi.emulator.features.gamedetails.ui.SaveStatesSection

@Composable
fun GameDetailsScreen(
    game: Game,
    modifier: Modifier = Modifier,
    onPlayClick: () -> Unit = {},
    onSaveStatesClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onFavoriteClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {},
) {
    val colors = mochiColors()
    val consoleColor = getConsoleColor(game.consoleType, colors)

    Surface(
        modifier = modifier.fillMaxSize(),
        color = colors.background,
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Top App Bar
            TopAppBar(
                title = {
                    Text(
                        text = game.title ?: game.fileName,
                        fontWeight = FontWeight.W700,
                        fontSize = 22.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    androidx.compose.material3.IconButton(onClick = { /* Navigate back */ }) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = colors.onSurface
                        )
                    }
                },
                actions = {
                    // Favorite
                    IconButton(onClick = onFavoriteClick) {
                        Icon(
                            imageVector = if (game.isFavorite)
                                androidx.compose.material.icons.Icons.Default.Favorite
                            else
                                androidx.compose.material.icons.Icons.Default.FavoriteBorder,
                            contentDescription = if (game.isFavorite) stringResource(R.string.game_details_unfavorite) else stringResource(R.string.game_details_favorite),
                            tint = if (game.isFavorite) colors.error else colors.onSurfaceVariant
                        )
                    }

                    // More options
                    androidx.compose.material3.IconButton(onClick = { /* Show menu */ }) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.MoreVert,
                            contentDescription = "More options",
                            tint = colors.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.surfaceContainer.copy(alpha = 0.9f),
                    titleContentColor = colors.onSurface,
                )
            )

            // Content
            androidx.compose.foundation.lazy.LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = androidx.compose.foundation.lazy.layout.ContentPadding(horizontal = 16.dp, vertical = 16.dp),
            ) {
                // Cover and play button
                item {
                    GameHeader(
                        game = game,
                        consoleColor = consoleColor,
                        onPlayClick = onPlayClick,
                        colors = colors
                    )
                }

                // Console badge and favorite
                item {
                    GameBadges(
                        game = game,
                        consoleColor = consoleColor,
                        onFavoriteClick = onFavoriteClick,
                        colors = colors
                    )
                }

                // Description
                if (game.description != null && game.description!!.isNotBlank()) {
                    item {
                        DescriptionSection(
                            description = game.description!!,
                            colors = colors
                        )
                    }
                }

                // Metadata
                item {
                    MetadataSection(
                        game = game,
                        consoleColor = consoleColor,
                        colors = colors
                    )
                }

                // Save states
                item {
                    SaveStatesSection(
                        game = game,
                        onClick = onSaveStatesClick,
                        colors = colors
                    )
                }

                // Actions
                item {
                    ActionsSection(
                        game = game,
                        onSettingsClick = onSettingsClick,
                        onDeleteClick = onDeleteClick,
                        colors = colors
                    )
                }
            }
        }
    }
}

@Composable
fun GameHeader(
    game: Game,
    consoleColor: Color,
    onPlayClick: () -> Unit,
    colors: MochiColors,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.Top,
    ) {
        // Cover image
        Box(
            modifier = Modifier
                .width(140.dp)
                .height(180.dp)
                .clip(RoundedCornerShape(12.dp))
        ) {
            if (game.coverPath != null && game.coverPath!!.isNotBlank()) {
                androidx.compose.foundation.Image(
                    painter = coil3.compose.rememberAsyncImagePainter(
                        game.coverPath!!,
                        placeholder = { /* placeholder */ },
                        error = { /* error */ },
                    ),
                    contentDescription = game.title ?: game.fileName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(consoleColor.copy(alpha = 0.2f))
                        .clip(RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = getConsoleIcon(game.consoleType),
                        contentDescription = getConsoleDisplayName(game.consoleType),
                        tint = consoleColor,
                        modifier = Modifier.size(64.dp)
                    )
                }
            }
        }

        // Play button and info
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Play/Resume button
            androidx.compose.material3.FilledButton(
                onClick = onPlayClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = androidx.compose.material3.ButtonDefaults.filledButtonColors(
                    containerColor = consoleColor,
                    contentColor = colors.onPrimary,
                ),
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.PlayArrow,
                        contentDescription = stringResource(R.string.play),
                        tint = colors.onPrimary,
                        modifier = Modifier.size(24.dp).padding(end = 8.dp)
                    )
                    Text(
                        text = if (game.lastPlayed > 0) stringResource(R.string.game_details_resume) else stringResource(R.string.game_details_play),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.W600,
                    )
                }
            }

            // Quick stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                InfoRow(
                    icon = androidx.compose.material.icons.Icons.Default.Timer,
                    label = "Play Time",
                    value = formatPlayTime(game.playTime),
                    color = colors.primary,
                    colors = colors
                )
                InfoRow(
                    icon = androidx.compose.material.icons.Icons.Default.CalendarToday,
                    label = "Last Played",
                    value = if (game.lastPlayed > 0) formatRelativeTime(game.lastPlayed) else "Never",
                    color = colors.secondary,
                    colors = colors
                )
                InfoRow(
                    icon = androidx.compose.material.icons.Icons.Default.Star,
                    label = "Rating",
                    value = "★★★★☆",
                    color = colors.tertiary,
                    colors = colors
                )
            }
        }
    }
}

@Composable
fun GameBadges(
    game: Game,
    consoleColor: Color,
    onFavoriteClick: () -> Unit,
    colors: MochiColors,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Console badge
        Chip(
            onClick = { /* Filter by console */ },
            label = { Text(text = getConsoleDisplayName(game.consoleType)) },
            leadingIcon = {
                Icon(
                    imageVector = getConsoleIcon(game.consoleType),
                    contentDescription = getConsoleDisplayName(game.consoleType),
                    tint = consoleColor,
                )
            },
            colors = androidx.compose.material3.ChipDefaults.chipColors(
                containerColor = consoleColor.copy(alpha = 0.15f),
                labelColor = consoleColor,
                leadingIconColor = consoleColor,
            ),
            shape = RoundedCornerShape(16.dp),
        )

        // Region
        if (game.region != null) {
            Chip(
                onClick = { /* Filter by region */ },
                label = { Text(text = game.region!!) },
                colors = androidx.compose.material3.ChipDefaults.chipColors(
                    containerColor = colors.surfaceContainerHigh,
                    labelColor = colors.onSurfaceVariant,
                ),
                shape = RoundedCornerShape(16.dp),
            )
        }

        // Genre
        if (game.genre != null) {
            Chip(
                onClick = { /* Filter by genre */ },
                label = { Text(text = game.genre!!) },
                colors = androidx.compose.material3.ChipDefaults.chipColors(
                    containerColor = colors.surfaceContainerHigh,
                    labelColor = colors.onSurfaceVariant,
                ),
                shape = RoundedCornerShape(16.dp),
            )
        }

        // Favorite
        Chip(
            onClick = onFavoriteClick,
            label = { Text(text = if (game.isFavorite) "Favorite" else "Not Favorite") },
            leadingIcon = {
                Icon(
                    imageVector = if (game.isFavorite)
                        androidx.compose.material.icons.Icons.Default.Favorite
                    else
                        androidx.compose.material.icons.Icons.Default.FavoriteBorder,
                    contentDescription = if (game.isFavorite) "Favorite" else "Not Favorite",
                    tint = if (game.isFavorite) colors.error else colors.onSurfaceVariant,
                )
            },
            colors = androidx.compose.material3.ChipDefaults.chipColors(
                containerColor = if (game.isFavorite) colors.error.copy(alpha = 0.15f) else colors.surfaceContainerHigh,
                labelColor = if (game.isFavorite) colors.error else colors.onSurfaceVariant,
                leadingIconColor = if (game.isFavorite) colors.error else colors.onSurfaceVariant,
            ),
            shape = RoundedCornerShape(16.dp),
        )
    }
}

@Composable
fun DescriptionSection(
    description: String,
    colors: MochiColors,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = colors.surfaceContainer,
            contentColor = colors.onSurface,
        ),
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Description",
                fontSize = 16.sp,
                fontWeight = FontWeight.W600,
                color = colors.onSurface,
            )

            Text(
                text = description,
                fontSize = 14.sp,
                color = colors.onSurfaceVariant,
                maxLines = 5,
            )
        }
    }
}

@Composable
fun ActionsSection(
    game: Game,
    onSettingsClick: () -> Unit,
    onDeleteClick: () -> Unit,
    colors: MochiColors,
) {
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
            ActionRow(
                icon = androidx.compose.material.icons.Icons.Default.Save,
                title = stringResource(R.string.game_details_save_states),
                subtitle = "Manage save states",
                onClick = { /* Save states */ },
                colors = colors
            )

            Divider(
                color = colors.outlineVariant,
                modifier = Modifier.padding(start = 72.dp, end = 16.dp)
            )

            ActionRow(
                icon = androidx.compose.material.icons.Icons.Default.Storage,
                title = stringResource(R.string.game_details_saves),
                subtitle = "Manage battery saves",
                onClick = { /* Saves */ },
                colors = colors
            )

            Divider(
                color = colors.outlineVariant,
                modifier = Modifier.padding(start = 72.dp, end = 16.dp)
            )

            ActionRow(
                icon = androidx.compose.material.icons.Icons.Default.Tune,
                title = stringResource(R.string.game_details_settings),
                subtitle = "Game-specific settings",
                onClick = onSettingsClick,
                colors = colors
            )

            Divider(
                color = colors.outlineVariant,
                modifier = Modifier.padding(start = 72.dp, end = 16.dp)
            )

            ActionRow(
                icon = androidx.compose.material.icons.Icons.Default.Image,
                title = stringResource(R.string.game_details_change_cover),
                subtitle = "Change cover art",
                onClick = { /* Change cover */ },
                colors = colors
            )

            Divider(
                color = colors.outlineVariant,
                modifier = Modifier.padding(start = 72.dp, end = 16.dp)
            )

            ActionRow(
                icon = androidx.compose.material.icons.Icons.Default.Delete,
                title = stringResource(R.string.game_details_delete),
                subtitle = "Remove from library",
                isDestructive = true,
                onClick = onDeleteClick,
                colors = colors
            )
        }
    }
}

@Composable
fun ActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    isDestructive: Boolean = false,
    modifier: Modifier = Modifier,
    colors: MochiColors,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .fillMaxSize()
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
            .pointerInput(Unit) {
                androidx.compose.foundation.gestures.detectTapGestures(onTap = onClick)
            },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(
                    if (isDestructive) colors.error.copy(alpha = 0.15f) else colors.surfaceContainerHigh,
                    RoundedCornerShape(20.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isDestructive) colors.error else colors.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.W500,
                color = if (isDestructive) colors.error else colors.onSurface,
                maxLines = 1,
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = colors.onSurfaceVariant,
                maxLines = 1,
            )
        }

        Icon(
            imageVector = androidx.compose.material.icons.Icons.Default.ChevronRight,
            contentDescription = "Navigate",
            tint = colors.outline,
            modifier = Modifier.size(20.dp)
        )
    }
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

fun getConsoleIcon(consoleType: String): androidx.compose.ui.graphics.vector.ImageVector = when (consoleType) {
    ConsoleType.GAME_BOY.id -> androidx.compose.material.icons.Icons.Default.VideogameAsset
    ConsoleType.GAME_BOY_COLOR.id -> androidx.compose.material.icons.Icons.Default.ColorLens
    ConsoleType.GAME_BOY_ADVANCE.id -> androidx.compose.material.icons.Icons.Default.SportsEsports
    ConsoleType.NINTENDO_DS.id -> androidx.compose.material.icons.Icons.Default.TabletMac
    else -> androidx.compose.material.icons.Icons.Default.VideogameAsset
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