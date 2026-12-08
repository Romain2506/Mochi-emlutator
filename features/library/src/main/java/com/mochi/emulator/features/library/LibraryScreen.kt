package com.mochi.emulator.features.library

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.layout.ContentPadding
import androidx.compose.foundation.lazy.layout.contentPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Chip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.keyboard.KeyboardActions
import androidx.compose.ui.input.keyboard.KeyboardOptions
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mochi.emulator.R
import com.mochi.emulator.common.model.ConsoleType
import com.mochi.emulator.database.entity.Game
import com.mochi.emulator.designsystem.theme.LocalMochiColors
import com.mochi.emulator.designsystem.theme.MochiColors
import com.mochi.emulator.designsystem.theme.mochiColors
import com.mochi.emulator.features.library.ui.ConsoleFilterChip
import com.mochi.emulator.features.library.ui.GameGridItem
import com.mochi.emulator.features.library.ui.GameListItem
import com.mochi.emulator.features.library.ui.SortOption
import com.mochi.emulator.features.library.ui.ViewMode

@Composable
fun LibraryScreen(
    modifier: Modifier = Modifier,
    onGameClick: (Game) -> Unit = {},
    onGameLongClick: (Game) -> Unit = {},
) {
    val colors = mochiColors()
    val scrollState = rememberScrollState()

    // State
    var searchQuery by remember { mutableStateOf("") }
    var selectedConsole by remember { mutableStateOf<String?>(null) }
    var sortOption by remember { mutableStateOf(SortOption.RECENT) }
    var viewMode by remember { mutableStateOf(ViewMode.GRID) }
    var showFilters by remember { mutableStateOf(false) }
    var expandedDropdown by remember { mutableStateOf(false) }

    // Demo data
    val allGames = remember { LibraryDemoData.demoGames }
    val filteredGames = remember(allGames, searchQuery, selectedConsole, sortOption) {
        derivedStateOf {
            allGames.filter { game ->
                val matchesSearch = searchQuery.isBlank() ||
                    (game.title ?: game.fileName).lowercase().contains(searchQuery.lowercase()) ||
                    game.fileName.lowercase().contains(searchQuery.lowercase())
                val matchesConsole = selectedConsole == null || game.consoleType == selectedConsole
                matchesSearch && matchesConsole
            }.sortedWith { a, b ->
                when (sortOption) {
                    SortOption.ALPHA -> (a.title ?: a.fileName).compareTo(b.title ?: b.fileName)
                    SortOption.RECENT -> Long.compare(b.lastPlayed, a.lastPlayed)
                    SortOption.PLAYTIME -> Long.compare(b.playTime, a.playTime)
                    SortOption.DATE_ADDED -> Long.compare(b.dateAdded, a.dateAdded)
                }
            }
        }.value
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = colors.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            // Top App Bar with Search
            TopAppBar(
                title = {
                    if (searchQuery.isNotBlank()) {
                        Text(
                            text = stringResource(R.string.library_title),
                            fontWeight = FontWeight.W700,
                            fontSize = 22.sp,
                        )
                    } else {
                        // Search field in app bar
                        androidx.compose.material3.TextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text(text = stringResource(R.string.library_search_hint)) },
                            leadingIcon = { Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.Search,
                                contentDescription = stringResource(R.string.search),
                                tint = colors.onSurfaceVariant
                            ) },
                            trailingIcon = {
                                if (searchQuery.isNotBlank()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(
                                            imageVector = androidx.compose.material.icons.Icons.Default.Close,
                                            contentDescription = stringResource(R.string.clear),
                                            tint = colors.onSurfaceVariant
                                        )
                                    }
                                }
                            },
                            colors = TextFieldDefaults.textFieldColors(
                                containerColor = colors.surfaceContainer,
                                focusedContainerColor = colors.surfaceContainerHigh,
                                unfocusedContainerColor = colors.surfaceContainer,
                            ),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions.Default.copy(imeAction = androidx.compose.ui.input.keyboard.ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { /* Search */ }),
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { /* Navigate up/back */ }) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = colors.onSurface
                        )
                    }
                },
                actions = {
                    // View mode toggle
                    IconButton(onClick = { viewMode = if (viewMode == ViewMode.GRID) ViewMode.LIST else ViewMode.GRID }) {
                        Icon(
                            imageVector = if (viewMode == ViewMode.GRID)
                                androidx.compose.material.icons.Icons.Default.ViewList
                            else
                                androidx.compose.material.icons.Icons.Default.GridView,
                            contentDescription = if (viewMode == ViewMode.GRID) "List view" else "Grid view",
                            tint = colors.onSurface
                        )
                    }

                    // Sort dropdown
                    ExposedDropdownMenuBox(
                        expanded = expandedDropdown,
                        onExpandedChange = { expandedDropdown = it },
                        modifier = Modifier.width(160.dp),
                    ) {
                        val sortText = sortOption.displayName
                        Text(
                            text = sortText,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            fontSize = 14.sp,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.ExpandMore,
                            contentDescription = stringResource(R.string.sort),
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.padding(end = 16.dp)
                        )
                        DropdownMenu(
                            expanded = expandedDropdown,
                            onDismissRequest = { expandedDropdown = false },
                        ) {
                            SortOption.values().forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(text = option.displayName) },
                                    onClick = {
                                        sortOption = option
                                        expandedDropdown = false
                                    },
                                )
                            }
                        }
                    }

                    // Filter toggle
                    IconButton(onClick = { showFilters = !showFilters }) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.FilterList,
                            contentDescription = stringResource(R.string.filter),
                            tint = if (showFilters || selectedConsole != null) colors.primary else colors.onSurfaceVariant
                        )
                    }

                    // Add folder
                    IconButton(onClick = { /* TODO: Add folder */ }) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Add,
                            contentDescription = stringResource(R.string.library_add_folder),
                            tint = colors.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.surfaceContainer.copy(alpha = 0.9f),
                    titleContentColor = colors.onSurface,
                ),
                scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(
                    scrollState = scrollState,
                    threshold = 56.dp
                )
            )

            // Active filters bar
            if (selectedConsole != null) {
                ActiveFiltersBar(
                    selectedConsole = selectedConsole!!,
                    onClear = { selectedConsole = null },
                    colors = colors
                )
            }

            // Filter chips row
            if (showFilters) {
                FilterChipsRow(
                    selectedConsole = selectedConsole,
                    onConsoleSelect = { selectedConsole = it },
                    colors = colors
                )
            }

            // Game count
            GameCountBar(
                count = filteredGames.size,
                totalCount = allGames.size,
                colors = colors
            )

            // Games list/grid
            if (filteredGames.isEmpty()) {
                EmptyState(
                    hasSearch = searchQuery.isNotBlank(),
                    hasFilter = selectedConsole != null,
                    onClearAll = {
                        searchQuery = ""
                        selectedConsole = null
                    },
                    colors = colors
                )
            } else {
                if (viewMode == ViewMode.GRID) {
                    GameGrid(
                        games = filteredGames,
                        onGameClick = onGameClick,
                        onGameLongClick = onGameLongClick,
                        colors = colors
                    )
                } else {
                    GameList(
                        games = filteredGames,
                        onGameClick = onGameClick,
                        onGameLongClick = onGameLongClick,
                        colors = colors
                    )
                }
            }

            // Bottom padding for navigation bar
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

// Demo data for Library
object LibraryDemoData {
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
            playTime = 45 * 60 * 60 * 1000,
            lastPlayed = System.currentTimeMillis() - 2 * 60 * 60 * 1000,
            dateAdded = System.currentTimeMillis() - 30 * 24 * 60 * 60 * 1000,
            fileSize = 1024 * 1024,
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
            playTime = 62 * 60 * 60 * 1000,
            lastPlayed = System.currentTimeMillis() - 24 * 60 * 60 * 1000,
            dateAdded = System.currentTimeMillis() - 60 * 24 * 60 * 60 * 1000,
            fileSize = 2 * 1024 * 1024,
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
            playTime = 12 * 60 * 60 * 1000,
            lastPlayed = System.currentTimeMillis() - 7 * 24 * 60 * 60 * 1000,
            dateAdded = System.currentTimeMillis() - 90 * 24 * 60 * 60 * 1000,
            fileSize = 8 * 1024 * 1024,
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
            playTime = 28 * 60 * 60 * 1000,
            lastPlayed = System.currentTimeMillis() - 3 * 24 * 60 * 60 * 1000,
            dateAdded = System.currentTimeMillis() - 120 * 24 * 60 * 60 * 1000,
            fileSize = 32 * 1024 * 1024,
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
            playTime = 8 * 60 * 60 * 1000,
            lastPlayed = System.currentTimeMillis() - 14 * 24 * 60 * 60 * 1000,
            dateAdded = System.currentTimeMillis() - 150 * 24 * 60 * 60 * 1000,
            fileSize = 32 * 1024,
        ),
        Game(
            id = 6,
            filePath = "/storage/emulated/0/ROMs/GBC/Zelda Oracle of Ages.gbc",
            fileName = "Zelda Oracle of Ages.gbc",
            consoleType = ConsoleType.GAME_BOY_COLOR.id,
            title = "The Legend of Zelda: Oracle of Ages",
            region = "USA",
            developer = "Flagship",
            publisher = "Nintendo",
            releaseDate = "2001-05-14",
            genre = "Action-Adventure",
            players = 1,
            serial = "CGB-AZLE-USA",
            coverPath = null,
            isFavorite = true,
            playTime = 35 * 60 * 60 * 1000,
            lastPlayed = System.currentTimeMillis() - 5 * 24 * 60 * 60 * 1000,
            dateAdded = System.currentTimeMillis() - 100 * 24 * 60 * 60 * 1000,
            fileSize = 2 * 1024 * 1024,
        ),
        Game(
            id = 7,
            filePath = "/storage/emulated/0/ROMs/GBA/Advance Wars.gba",
            fileName = "Advance Wars.gba",
            consoleType = ConsoleType.GAME_BOY_ADVANCE.id,
            title = "Advance Wars",
            region = "USA",
            developer = "Intelligent Systems",
            publisher = "Nintendo",
            releaseDate = "2001-09-10",
            genre = "Strategy",
            players = 1,
            serial = "AGB-AWWE-USA",
            coverPath = null,
            isFavorite = false,
            playTime = 22 * 60 * 60 * 1000,
            lastPlayed = System.currentTimeMillis() - 10 * 24 * 60 * 60 * 1000,
            dateAdded = System.currentTimeMillis() - 80 * 24 * 60 * 60 * 1000,
            fileSize = 6 * 1024 * 1024,
        ),
        Game(
            id = 8,
            filePath = "/storage/emulated/0/ROMs/NDS/Pokemon Diamond.nds",
            fileName = "Pokemon Diamond.nds",
            consoleType = ConsoleType.NINTENDO_DS.id,
            title = "Pokémon Diamond Version",
            region = "USA",
            developer = "Game Freak",
            publisher = "Nintendo",
            releaseDate = "2007-04-22",
            genre = "RPG",
            players = 1,
            serial = "NTR-ADPE-USA",
            coverPath = null,
            isFavorite = true,
            playTime = 89 * 60 * 60 * 1000,
            lastPlayed = System.currentTimeMillis() - 1 * 24 * 60 * 60 * 1000,
            dateAdded = System.currentTimeMillis() - 200 * 24 * 60 * 60 * 1000,
            fileSize = 64 * 1024 * 1024,
        ),
        Game(
            id = 9,
            filePath = "/storage/emulated/0/ROMs/GB/Super Mario Land.gb",
            fileName = "Super Mario Land.gb",
            consoleType = ConsoleType.GAME_BOY.id,
            title = "Super Mario Land",
            region = "USA",
            developer = "Nintendo R&D1",
            publisher = "Nintendo",
            releaseDate = "1989-04-21",
            genre = "Platformer",
            players = 1,
            serial = "DMG-SML-USA",
            coverPath = null,
            isFavorite = false,
            playTime = 4 * 60 * 60 * 1000,
            lastPlayed = System.currentTimeMillis() - 30 * 24 * 60 * 60 * 1000,
            dateAdded = System.currentTimeMillis() - 180 * 24 * 60 * 60 * 1000,
            fileSize = 256 * 1024,
        ),
        Game(
            id = 10,
            filePath = "/storage/emulated/0/ROMs/GBC/Shantae.gbc",
            fileName = "Shantae.gbc",
            consoleType = ConsoleType.GAME_BOY_COLOR.id,
            title = "Shantae",
            region = "USA",
            developer = "WayForward",
            publisher = "Capcom",
            releaseDate = "2002-06-04",
            genre = "Platformer",
            players = 1,
            serial = "CGB-ASTE-USA",
            coverPath = null,
            isFavorite = true,
            playTime = 6 * 60 * 60 * 1000,
            lastPlayed = System.currentTimeMillis() - 60 * 24 * 60 * 60 * 1000,
            dateAdded = System.currentTimeMillis() - 200 * 24 * 60 * 60 * 1000,
            fileSize = 2 * 1024 * 1024,
        ),
        Game(
            id = 11,
            filePath = "/storage/emulated/0/ROMs/GBA/Golden Sun.gba",
            fileName = "Golden Sun.gba",
            consoleType = ConsoleType.GAME_BOY_ADVANCE.id,
            title = "Golden Sun",
            region = "USA",
            developer = "Camelot",
            publisher = "Nintendo",
            releaseDate = "2001-11-12",
            genre = "RPG",
            players = 1,
            serial = "AGB-AGSE-USA",
            coverPath = null,
            isFavorite = true,
            playTime = 41 * 60 * 60 * 1000,
            lastPlayed = System.currentTimeMillis() - 14 * 24 * 60 * 60 * 1000,
            dateAdded = System.currentTimeMillis() - 150 * 24 * 60 * 60 * 1000,
            fileSize = 8 * 1024 * 1024,
        ),
        Game(
            id = 12,
            filePath = "/storage/emulated/0/ROMs/NDS/Mario Kart DS.nds",
            fileName = "Mario Kart DS.nds",
            consoleType = ConsoleType.NINTENDO_DS.id,
            title = "Mario Kart DS",
            region = "USA",
            developer = "Nintendo EAD",
            publisher = "Nintendo",
            releaseDate = "2005-11-14",
            genre = "Racing",
            players = 4,
            serial = "NTR-AMKE-USA",
            coverPath = null,
            isFavorite = false,
            playTime = 15 * 60 * 60 * 1000,
            lastPlayed = System.currentTimeMillis() - 20 * 24 * 60 * 60 * 1000,
            dateAdded = System.currentTimeMillis() - 180 * 24 * 60 * 60 * 1000,
            fileSize = 32 * 1024 * 1024,
        ),
    )
}

@Composable
fun ActiveFiltersBar(
    selectedConsole: String,
    onClear: () -> Unit,
    colors: MochiColors,
) {
    val consoleName = getConsoleDisplayName(selectedConsole)
    val consoleColor = getConsoleColor(selectedConsole, colors)

    androidx.compose.foundation.layout.Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Chip(
            onClick = onClear,
            label = { Text(text = "Filter: $consoleName") },
            leadingIcon = {
                Icon(
                    imageVector = getConsoleIcon(selectedConsole),
                    contentDescription = consoleName,
                    tint = consoleColor,
                )
            },
            colors = androidx.compose.material3.ChipDefaults.chipColors(
                containerColor = consoleColor.copy(alpha = 0.15f),
                contentColor = consoleColor,
            ),
        )
        androidx.compose.material3.IconButton(onClick = onClear) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.Close,
                contentDescription = "Clear filter",
                tint = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun FilterChipsRow(
    selectedConsole: String?,
    onConsoleSelect: (String?) -> Unit,
    colors: MochiColors,
) {
    val consoles = listOf(
        null to stringResource(R.string.library_filter_all),
        ConsoleType.GAME_BOY.id to stringResource(R.string.library_filter_gb),
        ConsoleType.GAME_BOY_COLOR.id to stringResource(R.string.library_filter_gbc),
        ConsoleType.GAME_BOY_ADVANCE.id to stringResource(R.string.library_filter_gba),
        ConsoleType.NINTENDO_DS.id to stringResource(R.string.library_filter_nds),
    )

    androidx.compose.foundation.lazy.LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(consoles) { (consoleId, label) ->
            val isSelected = selectedConsole == consoleId
            val consoleColor = consoleId?.let { getConsoleColor(it, colors) } ?: colors.primary

            ConsoleFilterChip(
                label = label,
                isSelected = isSelected,
                color = consoleColor,
                onClick = { onConsoleSelect(consoleId) },
                colors = colors,
            )
        }
    }
}

@Composable
fun GameCountBar(
    count: Int,
    totalCount: Int,
    colors: MochiColors,
) {
    if (count == totalCount) return

    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            text = "$count of $totalCount games",
            fontSize = 12.sp,
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
fun GameGrid(
    games: List<Game>,
    onGameClick: (Game) -> Unit,
    onGameLongClick: (Game) -> Unit,
    colors: MochiColors,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentPadding = ContentPadding(horizontal = 0.dp, vertical = 0.dp),
    ) {
        items(games) { game ->
            GameGridItem(
                game = game,
                onClick = { onGameClick(game) },
                onLongClick = { onGameLongClick(game) },
                colors = colors,
            )
        }
    }
}

@Composable
fun GameList(
    games: List<Game>,
    onGameClick: (Game) -> Unit,
    onGameLongClick: (Game) -> Unit,
    colors: MochiColors,
) {
    androidx.compose.foundation.lazy.LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(1.dp),
        contentPadding = ContentPadding(horizontal = 16.dp, vertical = 0.dp),
    ) {
        items(games) { game ->
            GameListItem(
                game = game,
                onClick = { onGameClick(game) },
                onLongClick = { onGameLongClick(game) },
                colors = colors,
            )
        }
    }
}

@Composable
fun EmptyState(
    hasSearch: Boolean,
    hasFilter: Boolean,
    onClearAll: () -> Unit,
    colors: MochiColors,
) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.VideogameAssetOff,
                contentDescription = "No games",
                tint = colors.outlineVariant,
                modifier = Modifier.size(80.dp)
            )

            Text(
                text = if (hasSearch || hasFilter) {
                    stringResource(R.string.library_empty_search)
                } else {
                    stringResource(R.string.library_empty)
                },
                fontSize = 18.sp,
                fontWeight = FontWeight.W500,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            if (hasSearch || hasFilter) {
                Text(
                    text = "Try adjusting your search or filters",
                    fontSize = 14.sp,
                    color = colors.outline,
                    textAlign = TextAlign.Center,
                )

                androidx.compose.material3.FilledButton(
                    onClick = onClearAll,
                    colors = androidx.compose.material3.ButtonDefaults.filledButtonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary,
                    )
                ) {
                    Text(text = "Clear all")
                }
            } else {
                Text(
                    text = stringResource(R.string.home_add_games),
                    fontSize = 14.sp,
                    color = colors.outline,
                    textAlign = TextAlign.Center,
                )

                androidx.compose.material3.FilledButton(
                    onClick = { /* TODO: Navigate to folder picker */ },
                    colors = androidx.compose.material3.ButtonDefaults.filledButtonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary,
                    )
                ) {
                    Text(text = stringResource(R.string.library_add_folder))
                }
            }
        }
    }
}

fun getConsoleDisplayName(consoleType: String): String = when (consoleType) {
    ConsoleType.GAME_BOY.id -> "Game Boy"
    ConsoleType.GAME_BOY_COLOR.id -> "Game Boy Color"
    ConsoleType.GAME_BOY_ADVANCE.id -> "Game Boy Advance"
    ConsoleType.NINTENDO_DS.id -> "Nintendo DS"
    else -> "Unknown"
}

fun getConsoleColor(consoleType: String, colors: MochiColors): Color = when (consoleType) {
    ConsoleType.GAME_BOY.id -> colors.gameBoyGreen
    ConsoleType.GAME_BOY_COLOR.id -> colors.gameBoyLightGreen
    ConsoleType.GAME_BOY_ADVANCE.id -> colors.gbaPurple
    ConsoleType.NINTENDO_DS.id -> colors.dsBlue
    else -> colors.primary
}

fun getConsoleIcon(consoleType: String): androidx.compose.ui.graphics.vector.ImageVector = when (consoleType) {
    ConsoleType.GAME_BOY.id -> androidx.compose.material.icons.Icons.Default.VideogameAsset
    ConsoleType.GAME_BOY_COLOR.id -> androidx.compose.material.icons.Icons.Default.ColorLens
    ConsoleType.GAME_BOY_ADVANCE.id -> androidx.compose.material.icons.Icons.Default.SportsEsports
    ConsoleType.NINTENDO_DS.id -> androidx.compose.material.icons.Icons.Default.TabletMac
    else -> androidx.compose.material.icons.Icons.Default.VideogameAsset
}