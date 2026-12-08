package com.mochi.emulator.features.player.ui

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
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
fun PlayerMenu(
    game: Game,
    consoleColor: Color,
    isPaused: Boolean,
    onClose: () -> Unit,
    onResume: () -> Unit,
    onSaveState: () -> Unit,
    onLoadState: () -> Unit,
    onQuickSave: () -> Unit,
    onQuickLoad: () -> Unit,
    onRewind: () -> Unit,
    onFastForward: () -> Unit,
    onScreenshot: () -> Unit,
    onSettings: () -> Unit,
    onController: () -> Unit,
    onCheats: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
    colors: MochiColors,
) {
    androidx.compose.material3.ModalBottomSheetLayout(
        sheetContent = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(480.dp)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                color = colors.surfaceContainer,
                tonalElevation = 16.dp,
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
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
                            text = "Game Menu",
                            fontSize = 20.sp,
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

                    Divider(
                        color = colors.outlineVariant,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    )

                    // Menu items
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(0.dp),
                    ) {
                        // Resume/Pause
                        MenuItem(
                            icon = if (isPaused)
                                androidx.compose.material.icons.Icons.Default.PlayArrow
                            else
                                androidx.compose.material.icons.Icons.Default.Pause,
                            title = if (isPaused) stringResource(R.string.player_resume) else stringResource(R.string.player_pause),
                            subtitle = if (isPaused) "Resume game" else "Pause game",
                            color = consoleColor,
                            onClick = { onResume(); onClose() },
                            colors = colors
                        )

                        Divider(
                            color = colors.outlineVariant,
                            modifier = Modifier.padding(start = 72.dp, end = 16.dp)
                        )

                        // Save state
                        MenuItem(
                            icon = androidx.compose.material.icons.Icons.Default.Save,
                            title = stringResource(R.string.player_save_state),
                            subtitle = "Create a new save state",
                            color = colors.primary,
                            onClick = { onSaveState(); onClose() },
                            colors = colors
                        )

                        Divider(
                            color = colors.outlineVariant,
                            modifier = Modifier.padding(start = 72.dp, end = 16.dp)
                        )

                        // Load state
                        MenuItem(
                            icon = androidx.compose.material.icons.Icons.Default.FolderOpen,
                            title = stringResource(R.string.player_load_state),
                            subtitle = "Load a previous save state",
                            color = colors.secondary,
                            onClick = { onLoadState(); onClose() },
                            colors = colors
                        )

                        Divider(
                            color = colors.outlineVariant,
                            modifier = Modifier.padding(start = 72.dp, end = 16.dp)
                        )

                        // Quick save
                        MenuItem(
                            icon = androidx.compose.material.icons.Icons.Default.FlashOn,
                            title = stringResource(R.string.player_quick_save),
                            subtitle = "Quick save to slot 1",
                            color = colors.tertiary,
                            onClick = { onQuickSave(); onClose() },
                            colors = colors
                        )

                        Divider(
                            color = colors.outlineVariant,
                            modifier = Modifier.padding(start = 72.dp, end = 16.dp)
                        )

                        // Quick load
                        MenuItem(
                            icon = androidx.compose.material.icons.Icons.Default.Bolt,
                            title = stringResource(R.string.player_quick_load),
                            subtitle = "Quick load from slot 1",
                            color = colors.tertiary,
                            onClick = { onQuickLoad(); onClose() },
                            colors = colors
                        )

                        Divider(
                            color = colors.outlineVariant,
                            modifier = Modifier.padding(start = 72.dp, end = 16.dp)
                        )

                        // Rewind
                        MenuItem(
                            icon = androidx.compose.material.icons.Icons.Default.Replay,
                            title = stringResource(R.string.player_rewind),
                            subtitle = "Rewind game by a few seconds",
                            color = colors.info,
                            onClick = { onRewind(); onClose() },
                            colors = colors
                        )

                        Divider(
                            color = colors.outlineVariant,
                            modifier = Modifier.padding(start = 72.dp, end = 16.dp)
                        )

                        // Fast forward
                        MenuItem(
                            icon = androidx.compose.material.icons.Icons.Default.FastForward,
                            title = stringResource(R.string.player_fast_forward),
                            subtitle = "Speed up emulation",
                            color = colors.warning,
                            onClick = { onFastForward(); onClose() },
                            colors = colors
                        )

                        Divider(
                            color = colors.outlineVariant,
                            modifier = Modifier.padding(start = 72.dp, end = 16.dp)
                        )

                        // Screenshot
                        MenuItem(
                            icon = androidx.compose.material.icons.Icons.Default.Camera,
                            title = stringResource(R.string.player_screenshot),
                            subtitle = "Capture current screen",
                            color = colors.success,
                            onClick = { onScreenshot(); onClose() },
                            colors = colors
                        )

                        Divider(
                            color = colors.outlineVariant,
                            modifier = Modifier.padding(start = 72.dp, end = 16.dp)
                        )

                        // Settings
                        MenuItem(
                            icon = androidx.compose.material.icons.Icons.Default.Tune,
                            title = stringResource(R.string.player_settings),
                            subtitle = "Game and emulator settings",
                            color = colors.outline,
                            onClick = { onSettings(); onClose() },
                            colors = colors
                        )

                        Divider(
                            color = colors.outlineVariant,
                            modifier = Modifier.padding(start = 72.dp, end = 16.dp)
                        )

                        // Controller
                        MenuItem(
                            icon = androidx.compose.material.icons.Icons.Default.Gamepad,
                            title = stringResource(R.string.player_controller),
                            subtitle = "Show on-screen controller",
                            color = consoleColor,
                            onClick = { onController(); onClose() },
                            colors = colors
                        )

                        Divider(
                            color = colors.outlineVariant,
                            modifier = Modifier.padding(start = 72.dp, end = 16.dp)
                        )

                        // Cheats
                        MenuItem(
                            icon = androidx.compose.material.icons.Icons.Default.AutoFixHigh,
                            title = stringResource(R.string.player_cheats),
                            subtitle = "Manage cheat codes",
                            color = colors.error,
                            onClick = { onCheats(); onClose() },
                            colors = colors
                        )

                        Divider(
                            color = colors.outlineVariant,
                            modifier = Modifier.padding(start = 72.dp, end = 16.dp)
                        )

                        // Reset
                        MenuItem(
                            icon = androidx.compose.material.icons.Icons.Default.RestartAlt,
                            title = stringResource(R.string.player_reset),
                            subtitle = "Reset the game",
                            color = colors.error,
                            isDestructive = true,
                            onClick = { onReset(); onClose() },
                            colors = colors
                        )

                        Divider(
                            color = colors.outlineVariant,
                            modifier = Modifier.padding(start = 72.dp, end = 16.dp)
                        )

                        // Close game
                        MenuItem(
                            icon = androidx.compose.material.icons.Icons.Default.Close,
                            title = stringResource(R.string.player_close),
                            subtitle = "Return to library",
                            color = colors.error,
                            isDestructive = true,
                            onClick = { onClose() },
                            colors = colors
                        )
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
        Box(modifier = Modifier.fillMaxSize())
    }
}

@Composable
fun MenuItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    color: Color,
    isDestructive: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    colors: MochiColors,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .pointerInput(Unit) {
                androidx.compose.foundation.gestures.detectTapGestures(onTap = onClick)
            },
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(
                    if (isDestructive) colors.error.copy(alpha = 0.15f) else color.copy(alpha = 0.15f),
                    RoundedCornerShape(24.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isDestructive) colors.error else color,
                modifier = Modifier.size(24.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.W500,
                color = if (isDestructive) colors.error else colors.onSurface,
                maxLines = 1,
            )
            Text(
                text = subtitle,
                fontSize = 13.sp,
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