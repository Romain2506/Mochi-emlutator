package com.mochi.emulator.features.home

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.layout.ContentPadding
import androidx.compose.foundation.lazy.layout.contentPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.TextUnitExtensions
import com.mochi.emulator.R
import com.mochi.emulator.common.model.ConsoleType
import com.mochi.emulator.database.entity.Game
import com.mochi.emulator.designsystem.theme.LocalMochiColors
import com.mochi.emulator.designsystem.theme.MochiColors
import com.mochi.emulator.designsystem.theme.mochiColors
import com.mochi.emulator.designsystem.theme.themeMode
import com.mochi.emulator.features.home.ui.ConsoleCard
import com.mochi.emulator.features.home.ui.GameCard
import com.mochi.emulator.features.home.ui.QuickActionCard
import com.mochi.emulator.features.home.ui.SectionHeader
import com.mochi.emulator.features.home.ui.StatisticsCard

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onGameClick: (Game) -> Unit = {},
    onQuickActionClick: (QuickAction) -> Unit = {},
) {
    val colors = mochiColors()
    val scrollState = rememberScrollState()
    val showTopAppBar by remember { mutableStateOf(true) }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = colors.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            // Top App Bar
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        fontWeight = FontWeight.W700,
                        fontSize = 22.sp,
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.surfaceContainer.copy(alpha = 0.9f),
                    titleContentColor = colors.onSurface,
                ),
                scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(
                    scrollState = scrollState,
                    threshold = 56.dp
                )
            ) {
                // Search action
                IconButton(onClick = { /* TODO: Navigate to search */ }) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Search,
                        contentDescription = stringResource(R.string.search),
                        tint = colors.onSurface
                    )
                }
                // Settings action
                IconButton(onClick = { /* TODO: Navigate to settings */ }) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Settings,
                        contentDescription = stringResource(R.string.settings),
                        tint = colors.onSurface
                    )
                }
            }

            // Content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Continue Playing Section
                ContinuePlayingSection(
                    modifier = Modifier.fillMaxWidth(),
                    onGameClick = onGameClick,
                    colors = colors
                )

                // Recently Played Section
                RecentlyPlayedSection(
                    modifier = Modifier.fillMaxWidth(),
                    onGameClick = onGameClick,
                    colors = colors
                )

                // Favorites Section
                FavoritesSection(
                    modifier = Modifier.fillMaxWidth(),
                    onGameClick = onGameClick,
                    colors = colors
                )

                // Quick Actions Section
                QuickActionsSection(
                    modifier = Modifier.fillMaxWidth(),
                    onActionClick = onQuickActionClick,
                    colors = colors
                )

                // Statistics Section
                StatisticsSection(
                    modifier = Modifier.fillMaxWidth(),
                    colors = colors
                )

                // Console Collection Section
                ConsoleCollectionSection(
                    modifier = Modifier.fillMaxWidth(),
                    colors = colors
                )

                // Bottom padding for navigation bar
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}

// Demo data for preview and testing
object HomeDemoData {
    val demoGames = listOf(
        Game(
            id = 1,
            filePath = "/storage/emulated/0/ROMs/GB/Pokemon Red.gb",
            fileName = "Pokemon Red.gb",
            consoleType = ConsoleType.GAME_BOY.id,
            title = "Pokémon Red Version",
            region = "USA",
            developer = "Game Freak",
            publisher = "Nintendo",
            releaseDate = "1998-09-28",
            genre = "RPG",
            players = 1,
            serial = "DMG-APAE-USA",
            coverPath = null,
            isFavorite = true,
            playTime = 45 * 60 * 60 * 1000, // 45 hours
            lastPlayed = System.currentTimeMillis() - 2 * 60 * 60 * 1000, // 2 hours ago
            dateAdded = System.currentTimeMillis() - 30 * 24 * 60 * 60 * 1000,
            fileSize = 1024 * 1024, // 1 MB
        ),
        Game(
            id = 2,
            filePath = "/storage/emulated/0/ROMs/GBC/Pokemon Crystal.gbc",
            fileName = "Pokemon Crystal.gbc",
            consoleType = ConsoleType.GAME_BOY_COLOR.id,
            title = "Pokémon Crystal Version",
            region = "USA",
            developer = "Game Freak",
            publisher = "Nintendo",
            releaseDate = "2001-07-29",
            genre = "RPG",
            players = 1,
            serial = "CGB-AXPE-USA",
            coverPath = null,
            isFavorite = true,
            playTime = 62 * 60 * 60 * 1000, // 62 hours
            lastPlayed = System.currentTimeMillis() - 24 * 60 * 60 * 1000, // 1 day ago
            dateAdded = System.currentTimeMillis() - 60 * 24 * 60 * 60 * 1000,
            fileSize = 2 * 1024 * 1024, // 2 MB
        ),
        Game(
            id = 3,
            filePath = "/storage/emulated/0/ROMs/GBA/Metroid Fusion.gba",
            fileName = "Metroid Fusion.gba",
            consoleType = ConsoleType.GAME_BOY_ADVANCE.id,
            title = "Metroid Fusion",
            region = "USA",
            developer = "Nintendo R&D1",
            publisher = "Nintendo",
            releaseDate = "2002-11-15",
            genre = "Action-Adventure",
            players = 1,
            serial = "AGB-AMFE-USA",
            coverPath = null,
            isFavorite = false,
            playTime = 12 * 60 * 60 * 1000, // 12 hours
            lastPlayed = System.currentTimeMillis() - 7 * 24 * 60 * 60 * 1000, // 1 week ago
            dateAdded = System.currentTimeMillis() - 90 * 24 * 60 * 60 * 1000,
            fileSize = 8 * 1024 * 1024, // 8 MB
        ),
        Game(
            id = 4,
            filePath = "/storage/emulated/0/ROMs/NDS/New Super Mario Bros.nds",
            fileName = "New Super Mario Bros.nds",
            consoleType = ConsoleType.NINTENDO_DS.id,
            title = "New Super Mario Bros.",
            region = "USA",
            developer = "Nintendo EAD",
            publisher = "Nintendo",
            releaseDate = "2006-05-15",
            genre = "Platformer",
            players = 1,
            serial = "NTR-ANMP-USA",
            coverPath = null,
            isFavorite = true,
            playTime = 28 * 60 * 60 * 1000, // 28 hours
            lastPlayed = System.currentTimeMillis() - 3 * 24 * 60 * 60 * 1000, // 3 days ago
            dateAdded = System.currentTimeMillis() - 120 * 24 * 60 * 60 * 1000,
            fileSize = 32 * 1024 * 1024, // 32 MB
        ),
        Game(
            id = 5,
            filePath = "/storage/emulated/0/ROMs/GB/Tetris.gb",
            fileName = "Tetris.gb",
            consoleType = ConsoleType.GAME_BOY.id,
            title = "Tetris",
            region = "World",
            developer = "Nintendo R&D1",
            publisher = "Nintendo",
            releaseDate = "1989-06-14",
            genre = "Puzzle",
            players = 1,
            serial = "DMG-TP-USA",
            coverPath = null,
            isFavorite = false,
            playTime = 8 * 60 * 60 * 1000, // 8 hours
            lastPlayed = System.currentTimeMillis() - 14 * 24 * 60 * 60 * 1000, // 2 weeks ago
            dateAdded = System.currentTimeMillis() - 150 * 24 * 60 * 60 * 1000,
            fileSize = 32 * 1024, // 32 KB
        ),
    )

    val continuePlayingGames = listOf(demoGames[0], demoGames[3])
    val recentlyPlayedGames = listOf(demoGames[0], demoGames[3], demoGames[2], demoGames[1])
    val favoriteGames = listOf(demoGames[0], demoGames[1], demoGames[3])
}

@Composable
fun ContinuePlayingSection(
    modifier: Modifier,
    onGameClick: (Game) -> Unit,
    colors: MochiColors,
) {
    val games = HomeDemoData.continuePlayingGames
    if (games.isEmpty()) return

    Column(modifier = modifier) {
        SectionHeader(
            title = stringResource(R.string.home_continue_playing),
            onShowAllClick = { /* TODO */ },
            colors = colors
        )

        androidx.compose.foundation.lazy.LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = ContentPadding(horizontal = 16.dp),
        ) {
            items(games) { game ->
                GameCard(
                    game = game,
                    onClick = { onGameClick(game) },
                    showPlayButton = true,
                    colors = colors
                )
            }
        }
    }
}

@Composable
fun RecentlyPlayedSection(
    modifier: Modifier,
    onGameClick: (Game) -> Unit,
    colors: MochiColors,
) {
    val games = HomeDemoData.recentlyPlayedGames
    if (games.isEmpty()) return

    Column(modifier = modifier.padding(top = 24.dp)) {
        SectionHeader(
            title = stringResource(R.string.home_recently_played),
            onShowAllClick = { /* TODO: Navigate to library with recent filter */ },
            colors = colors
        )

        androidx.compose.foundation.lazy.LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = ContentPadding(horizontal = 16.dp),
        ) {
            items(games) { game ->
                GameCard(
                    game = game,
                    onClick = { onGameClick(game) },
                    showPlayButton = false,
                    colors = colors
                )
            }
        }
    }
}

@Composable
fun FavoritesSection(
    modifier: Modifier,
    onGameClick: (Game) -> Unit,
    colors: MochiColors,
) {
    val games = HomeDemoData.favoriteGames
    if (games.isEmpty()) return

    Column(modifier = modifier.padding(top = 24.dp)) {
        SectionHeader(
            title = stringResource(R.string.home_favorites),
            onShowAllClick = { /* TODO: Navigate to library with favorite filter */ },
            colors = colors
        )

        androidx.compose.foundation.lazy.LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = ContentPadding(horizontal = 16.dp),
        ) {
            items(games) { game ->
                GameCard(
                    game = game,
                    onClick = { onGameClick(game) },
                    showPlayButton = false,
                    colors = colors
                )
            }
        }
    }
}

@Composable
fun QuickActionsSection(
    modifier: Modifier,
    onActionClick: (QuickAction) -> Unit,
    colors: MochiColors,
) {
    val actions = listOf(
        QuickAction(
            id = "scan",
            title = stringResource(R.string.home_scan_folders),
            subtitle = "Scan for new games",
            icon = androidx.compose.material.icons.Icons.Default.FolderSearch,
            color = colors.primary
        ),
        QuickAction(
            id = "import",
            title = "Import Saves",
            subtitle = "Import save states from files",
            icon = androidx.compose.material.icons.Icons.Default.FileDownload,
            color = colors.secondary
        ),
        QuickAction(
            id = "backup",
            title = "Backup Data",
            subtitle = "Backup saves and settings",
            icon = androidx.compose.material.icons.Icons.Default.Backup,
            color = colors.tertiary
        ),
        QuickAction(
            id = "settings",
            title = stringResource(R.string.settings_title),
            subtitle = "Configure emulator settings",
            icon = androidx.compose.material.icons.Icons.Default.Tune,
            color = colors.outline
        ),
    )

    Column(modifier = modifier.padding(top = 24.dp)) {
        SectionHeader(
            title = stringResource(R.string.home_quick_access),
            onShowAllClick = null,
            colors = colors
        )

        LazyHorizontalGrid(
            rows = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, top = 8.dp),
            contentPadding = ContentPadding(horizontal = 0.dp),
        ) {
            items(actions) { action ->
                QuickActionCard(
                    action = action,
                    onClick = { onActionClick(action) },
                    colors = colors
                )
            }
        }
    }
}

@Composable
fun StatisticsSection(
    modifier: Modifier,
    colors: MochiColors,
) {
    Column(modifier = modifier.padding(top = 24.dp)) {
        SectionHeader(
            title = stringResource(R.string.home_statistics),
            onShowAllClick = null,
            colors = colors
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StatisticsCard(
                title = stringResource(R.string.home_total_games),
                value = "24",
                icon = androidx.compose.material.icons.Icons.Default.VideogameAsset,
                color = colors.primary,
                colors = colors
            )
            StatisticsCard(
                title = stringResource(R.string.home_total_play_time),
                value = "155 hrs",
                icon = androidx.compose.material.icons.Icons.Default.Timer,
                color = colors.secondary,
                colors = colors
            )
            StatisticsCard(
                title = "Consoles",
                value = "4",
                icon = androidx.compose.material.icons.Icons.Default.Devices,
                color = colors.tertiary,
                colors = colors
            )
            StatisticsCard(
                title = "Favorites",
                value = "8",
                icon = androidx.compose.material.icons.Icons.Default.Favorite,
                color = colors.outline,
                colors = colors
            )
        }
    }
}

@Composable
fun ConsoleCollectionSection(
    modifier: Modifier,
    colors: MochiColors,
) {
    val consoles = listOf(
        ConsoleInfo(ConsoleType.GAME_BOY, "Game Boy", "12 games", colors.gameBoyGreen, colors.gameBoyDarkGreen),
        ConsoleInfo(ConsoleType.GAME_BOY_COLOR, "Game Boy Color", "8 games", colors.gameBoyLightGreen, colors.gameBoyDarkGreen),
        ConsoleInfo(ConsoleType.GAME_BOY_ADVANCE, "Game Boy Advance", "15 games", colors.gbaPurple, Color(0xFF2A1A3A)),
        ConsoleInfo(ConsoleType.NINTENDO_DS, "Nintendo DS", "22 games", colors.dsBlue, Color(0xFF1A2A3A)),
    )

    Column(modifier = modifier.padding(top = 24.dp)) {
        SectionHeader(
            title = "Console Collection",
            onShowAllClick = { /* TODO */ },
            colors = colors
        )

        LazyHorizontalGrid(
            rows = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, top = 8.dp),
            contentPadding = ContentPadding(horizontal = 0.dp),
        ) {
            items(consoles) { console ->
                ConsoleCard(
                    console = console,
                    onClick = { /* TODO: Navigate to library filtered by console */ },
                    colors = colors
                )
            }
        }
    }
}

data class QuickAction(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val color: Color,
)

data class ConsoleInfo(
    val consoleType: ConsoleType,
    val name: String,
    val gameCount: String,
    val accentColor: Color,
    val backgroundColor: Color,
)