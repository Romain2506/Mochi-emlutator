package com.mochi.emulator.features.themes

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
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.layout.ContentPadding
import androidx.compose.foundation.lazy.layout.contentPadding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Chip
import androidx.compose.material3.Divider
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mochi.emulator.R
import com.mochi.emulator.common.model.ConsoleType
import com.mochi.emulator.designsystem.theme.MochiColors
import com.mochi.emulator.designsystem.theme.ThemeMode
import com.mochi.emulator.designsystem.theme.mochiColors
import com.mochi.emulator.features.themes.ui.AccentColorPicker
import com.mochi.emulator.features.themes.ui.ControllerSkinEditor
import com.mochi.emulator.features.themes.ui.InterfaceThemeCard
import com.mochi.emulator.features.themes.ui.ThemeCategory

@Composable
fun ThemesScreen(
    modifier: Modifier = Modifier,
) {
    val colors = mochiColors()

    // State
    var selectedCategory by remember { mutableStateOf(ThemeCategory.INTERFACE) }
    var expandedDropdown by remember { mutableStateOf(false) }
    var showControllerEditor by remember { mutableStateOf(false) }
    var selectedConsoleSkin by remember { mutableStateOf(ConsoleType.GAME_BOY) }
    var accentColor by remember { mutableStateOf<Int?>(null) }
    var animationsEnabled by remember { mutableStateOf(true) }
    var reduceMotion by remember { mutableStateOf(false) }
    var cardStyle by remember { mutableStateOf(0) } // 0=Default, 1=Rounded, 2=Sharp, 3=Outlined, 4=Elevated, 5=Flat
    var libraryStyle by remember { mutableStateOf(0) } // 0=Grid, 1=List, 2=Compact, 3=Cover Flow
    var backgroundOpacity by remember { mutableStateOf(1.0f) }
    var density by remember { mutableStateOf(1.0f) }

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
                        text = stringResource(R.string.themes_title),
                        fontWeight = FontWeight.W700,
                        fontSize = 22.sp,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { /* Navigate back */ }) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = colors.onSurface
                        )
                    }
                },
                actions = {
                    // Category dropdown
                    ExposedDropdownMenuBox(
                        expanded = expandedDropdown,
                        onExpandedChange = { expandedDropdown = it },
                        modifier = Modifier.width(180.dp),
                    ) {
                        val categoryText = selectedCategory.displayName
                        Text(
                            text = categoryText,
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
                            contentDescription = stringResource(R.string.filter),
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.padding(end = 16.dp)
                        )
                        DropdownMenu(
                            expanded = expandedDropdown,
                            onDismissRequest = { expandedDropdown = false },
                        ) {
                            ThemeCategory.values().forEach { category ->
                                DropdownMenuItem(
                                    text = { Text(text = category.displayName) },
                                    onClick = {
                                        selectedCategory = category
                                        expandedDropdown = false
                                    },
                                )
                            }
                        }
                    }

                    // Import/Export actions
                    IconButton(onClick = { /* Import theme */ }) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.FileDownload,
                            contentDescription = stringResource(R.string.themes_import),
                            tint = colors.onSurface
                        )
                    }
                    IconButton(onClick = { /* Export theme */ }) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.FileUpload,
                            contentDescription = stringResource(R.string.themes_export),
                            tint = colors.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.surfaceContainer.copy(alpha = 0.9f),
                    titleContentColor = colors.onSurface,
                )
            )

            // Category tabs
            CategoryTabs(
                selectedCategory = selectedCategory,
                onCategoryClick = { selectedCategory = it },
                colors = colors
            )

            // Content based on category
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                when (selectedCategory) {
                    ThemeCategory.INTERFACE -> InterfaceThemesContent(
                        accentColor = accentColor,
                        onAccentColorChange = { accentColor = it },
                        animationsEnabled = animationsEnabled,
                        onAnimationsEnabledChange = { animationsEnabled = it },
                        reduceMotion = reduceMotion,
                        onReduceMotionChange = { reduceMotion = it },
                        cardStyle = cardStyle,
                        onCardStyleChange = { cardStyle = it },
                        libraryStyle = libraryStyle,
                        onLibraryStyleChange = { libraryStyle = it },
                        backgroundOpacity = backgroundOpacity,
                        onBackgroundOpacityChange = { backgroundOpacity = it },
                        density = density,
                        onDensityChange = { density = it },
                        colors = colors
                    )
                    ThemeCategory.CONTROLLER -> ControllerSkinsContent(
                        selectedConsole = selectedConsoleSkin,
                        onConsoleChange = { selectedConsoleSkin = it },
                        onEditClick = { showControllerEditor = true },
                        colors = colors
                    )
                    ThemeCategory.CUSTOM -> CustomThemesContent(
                        onCreateNew = { /* TODO: Navigate to theme creator */ },
                        colors = colors
                    )
                }
            }

            // Bottom padding for navigation bar
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(80.dp))
        }
    }

    // Controller skin editor bottom sheet
    if (showControllerEditor) {
        ControllerSkinEditorBottomSheet(
            consoleType = selectedConsoleSkin,
            onDismiss = { showControllerEditor = false },
            colors = colors
        )
    }
}

@Composable
fun CategoryTabs(
    selectedCategory: ThemeCategory,
    onCategoryClick: (ThemeCategory) -> Unit,
    colors: MochiColors,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ThemeCategory.values().forEach { category ->
            val isSelected = selectedCategory == category
            Chip(
                onClick = { onCategoryClick(category) },
                label = { Text(text = category.displayName) },
                selected = isSelected,
                onCloseRequest = null,
                colors = androidx.compose.material3.ChipDefaults.chipColors(
                    containerColor = if (isSelected) colors.primaryContainer else colors.surfaceContainerHigh,
                    selectedContainerColor = colors.primaryContainer,
                    labelColor = if (isSelected) colors.primary else colors.onSurfaceVariant,
                    selectedLabelColor = colors.primary,
                ),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
            )
        }
    }
}

@Composable
fun InterfaceThemesContent(
    accentColor: Int?,
    onAccentColorChange: (Int?) -> Unit,
    animationsEnabled: Boolean,
    onAnimationsEnabledChange: (Boolean) -> Unit,
    reduceMotion: Boolean,
    onReduceMotionChange: (Boolean) -> Unit,
    cardStyle: Int,
    onCardStyleChange: (Int) -> Unit,
    libraryStyle: Int,
    onLibraryStyleChange: (Int) -> Unit,
    backgroundOpacity: Float,
    onBackgroundOpacityChange: (Float) -> Unit,
    density: Float,
    onDensityChange: (Float) -> Unit,
    colors: MochiColors,
) {
    androidx.compose.foundation.lazy.LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        contentPadding = ContentPadding(vertical = 0.dp),
    ) {
        // System themes section
        item {
            SectionHeader(
                title = stringResource(R.string.themes_interface),
                colors = colors
            )
        }

        item {
            SystemThemesGrid(
                colors = colors
            )
        }

        // Accent color section
        item {
            SectionHeader(
                title = stringResource(R.string.themes_accent_color),
                colors = colors
            )
        }

        item {
            AccentColorPicker(
                currentColor = accentColor,
                onColorChange = onAccentColorChange,
                colors = colors
            )
        }

        // Background section
        item {
            SectionHeader(
                title = stringResource(R.string.themes_background),
                colors = colors
            )
        }

        item {
            BackgroundSettings(
                opacity = backgroundOpacity,
                onOpacityChange = onBackgroundOpacityChange,
                colors = colors
            )
        }

        // Card style section
        item {
            SectionHeader(
                title = stringResource(R.string.themes_card_style),
                colors = colors
            )
        }

        item {
            CardStyleSelector(
                currentStyle = cardStyle,
                onStyleChange = onCardStyleChange,
                colors = colors
            )
        }

        // Library style section
        item {
            SectionHeader(
                title = stringResource(R.string.themes_library_style),
                colors = colors
            )
        }

        item {
            LibraryStyleSelector(
                currentStyle = libraryStyle,
                onStyleChange = onLibraryStyleChange,
                colors = colors
            )
        }

        // Animations section
        item {
            SectionHeader(
                title = stringResource(R.string.themes_animations),
                colors = colors
            )
        }

        item {
            AnimationsSettings(
                animationsEnabled = animationsEnabled,
                onAnimationsEnabledChange = onAnimationsEnabledChange,
                reduceMotion = reduceMotion,
                onReduceMotionChange = onReduceMotionChange,
                colors = colors
            )
        }

        // Density section
        item {
            SectionHeader(
                title = stringResource(R.string.themes_density),
                colors = colors
            )
        }

        item {
            DensitySlider(
                density = density,
                onDensityChange = onDensityChange,
                colors = colors
            )
        }
    }
}

@Composable
fun SystemThemesGrid(
    colors: MochiColors,
) {
    val themes = listOf(
        SystemTheme("default_dark", "Mochi Dark", ThemeMode.DARK, colors.primary, colors.primaryContainer),
        SystemTheme("default_light", "Mochi Light", ThemeMode.LIGHT, colors.primary, colors.primaryContainer),
        SystemTheme("amoled", "Mochi AMOLED", ThemeMode.AMOLED, colors.primary, colors.primaryContainer),
        SystemTheme("gameboy", "Game Boy Classic", ThemeMode.DARK, colors.gameBoyGreen, colors.gameBoyDarkGreen),
        SystemTheme("gba", "Game Boy Advance", ThemeMode.DARK, colors.gbaPurple, Color(0xFF2A1A3A)),
        SystemTheme("nds", "Nintendo DS", ThemeMode.DARK, colors.dsBlue, colors.ndsRed),
    )

    LazyHorizontalGrid(
        rows = GridCells.Fixed(2),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 0.dp),
        contentPadding = ContentPadding(horizontal = 0.dp),
    ) {
        items(themes) { theme ->
            InterfaceThemeCard(
                theme = theme,
                isSelected = false, // TODO: track selected theme
                onClick = { /* Apply theme */ },
                colors = colors
            )
        }
    }
}

@Composable
fun ControllerSkinsContent(
    selectedConsole: ConsoleType,
    onConsoleChange: (ConsoleType) -> Unit,
    onEditClick: () -> Unit,
    colors: MochiColors,
) {
    androidx.compose.foundation.lazy.LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        contentPadding = ContentPadding(vertical = 0.dp),
    ) {
        // Console selector
        item {
            SectionHeader(
                title = stringResource(R.string.themes_controller),
                colors = colors
            )
        }

        item {
            ConsoleSkinSelector(
                consoles = ConsoleType.values(),
                selectedConsole = selectedConsole,
                onConsoleChange = onConsoleChange,
                colors = colors
            )
        }

        // Preview
        item {
            SectionHeader(
                title = stringResource(R.string.themes_preview),
                colors = colors
            )
        }

        item {
            ControllerPreview(
                consoleType = selectedConsole,
                colors = colors
            )
        }

        // Customize button
        item {
            androidx.compose.material3.FilledButton(
                onClick = onEditClick,
                modifier = Modifier.fillMaxWidth(),
                colors = androidx.compose.material3.ButtonDefaults.filledButtonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary,
                )
            ) {
                Text(text = stringResource(R.string.themes_customize))
            }
        }

        // Controller settings
        item {
            SectionHeader(
                title = "Button Settings",
                colors = colors
            )
        }

        item {
            ControllerSettings(
                consoleType = selectedConsole,
                colors = colors
            )
        }
    }
}

@Composable
fun CustomThemesContent(
    onCreateNew: () -> Unit,
    colors: MochiColors,
) {
    androidx.compose.foundation.lazy.LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        contentPadding = ContentPadding(vertical = 0.dp),
    ) {
        item {
            SectionHeader(
                title = "Custom Themes",
                colors = colors
            )
        }

        item {
            androidx.compose.material3.FilledButton(
                onClick = onCreateNew,
                modifier = Modifier.fillMaxWidth(),
                colors = androidx.compose.material3.ButtonDefaults.filledButtonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary,
                )
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Add,
                        contentDescription = "Add",
                        tint = colors.onPrimary,
                        modifier = Modifier.size(20.dp).padding(end = 8.dp)
                    )
                    Text(text = stringResource(R.string.themes_create_new))
                }
            }
        }

        item {
            Text(
                text = "No custom themes yet. Create your own theme to get started!",
                fontSize = 14.sp,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp)
            )
        }
    }
}

data class SystemTheme(
    val id: String,
    val name: String,
    val mode: ThemeMode,
    val accentColor: Color,
    val backgroundColor: Color,
)

enum class ThemeCategory(val displayName: String) {
    INTERFACE("Interface"),
    CONTROLLER("Controller"),
    CUSTOM("Custom"),
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    colors: MochiColors,
) {
    Text(
        text = title,
        modifier = modifier.fillMaxWidth(),
        fontSize = 18.sp,
        fontWeight = FontWeight.W700,
        color = colors.onSurface,
        maxLines = 1,
    )
}