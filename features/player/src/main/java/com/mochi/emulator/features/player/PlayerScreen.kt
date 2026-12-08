package com.mochi.emulator.features.player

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
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mochi.emulator.R
import com.mochi.emulator.common.model.ConsoleType
import com.mochi.emulator.database.entity.Game
import com.mochi.emulator.designsystem.theme.MochiColors
import com.mochi.emulator.designsystem.theme.mochiColors
import com.mochi.emulator.features.player.ui.ControllerOverlay
import com.mochi.emulator.features.player.ui.GameScreenView
import com.mochi.emulator.features.player.ui.PlayerMenu
import com.mochi.emulator.features.player.ui.PlayerToolbar

@Composable
fun PlayerScreen(
    game: Game,
    modifier: Modifier = Modifier,
    onClose: () -> Unit = {},
    onPause: () -> Unit = {},
    onSaveState: () -> Unit = {},
    onLoadState: () -> Unit = {},
    onQuickSave: () -> Unit = {},
    onQuickLoad: () -> Unit = {},
    onRewind: () -> Unit = {},
    onFastForward: () -> Unit = {},
    onScreenshot: () -> Unit = {},
    onSettings: () -> Unit = {},
    onController: () -> Unit = {},
    onCheats: () -> Unit = {},
    onReset: () -> Unit = {},
) {
    val colors = mochiColors()
    val consoleColor = getConsoleColor(game.consoleType, colors)

    var showToolbar by remember { mutableStateOf(true) }
    var showMenu by remember { mutableStateOf(false) }
    var showController by remember { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }
    var isFastForwarding by remember { mutableStateOf(false) }
    var isRewinding by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
        color = Color.Black,
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            // Game screen
            GameScreenView(
                game = game,
                consoleColor = consoleColor,
                colors = colors
            )

            // Top toolbar
            if (showToolbar) {
                PlayerToolbar(
                    game = game,
                    consoleColor = consoleColor,
                    isPaused = isPaused,
                    onClose = onClose,
                    onPause = { isPaused = true; onPause() },
                    onMenu = { showMenu = true },
                    onScreenshot = onScreenshot,
                    colors = colors
                )
            }

            // Bottom controller overlay
            if (showController) {
                ControllerOverlay(
                    game = game,
                    consoleType = game.consoleType,
                    consoleColor = consoleColor,
                    onClose = { showController = false },
                    colors = colors
                )
            }

            // Menu overlay
            if (showMenu) {
                PlayerMenu(
                    game = game,
                    consoleColor = consoleColor,
                    isPaused = isPaused,
                    onClose = { showMenu = false },
                    onResume = { isPaused = false; onPause() }, // Toggle pause
                    onSaveState = { showMenu = false; onSaveState() },
                    onLoadState = { showMenu = false; onLoadState() },
                    onQuickSave = { showMenu = false; onQuickSave() },
                    onQuickLoad = { showMenu = false; onQuickLoad() },
                    onRewind = { showMenu = false; onRewind() },
                    onFastForward = { showMenu = false; isFastForwarding = true; onFastForward() },
                    onScreenshot = { showMenu = false; onScreenshot() },
                    onSettings = { showMenu = false; onSettings() },
                    onController = { showMenu = false; showController = true },
                    onCheats = { showMenu = false; onCheats() },
                    onReset = { showMenu = false; onReset() },
                    colors = colors
                )
            }

            // Touch to show/hide toolbar
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        androidx.compose.foundation.gestures.detectTapGestures(
                            onTap = { showToolbar = !showToolbar },
                            onDoubleTap = { /* Fast forward toggle */ }
                        )
                    }
            )
        }
    }
}

@Composable
fun GameScreenView(
    game: Game,
    consoleColor: Color,
    colors: MochiColors,
) {
    // This would be replaced with the actual emulator surface view
    // For now, show a placeholder with the game info
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            // Console logo
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .background(consoleColor.copy(alpha = 0.1f), androidx.compose.foundation.shape.RoundedCornerShape(60.dp)),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.Icon(
                    imageVector = getConsoleIcon(game.consoleType),
                    contentDescription = getConsoleDisplayName(game.consoleType),
                    tint = consoleColor,
                    modifier = Modifier.size(80.dp)
                )
            }

            // Game title
            Text(
                text = game.title ?: game.fileName,
                fontSize = 28.sp,
                fontWeight = FontWeight.W700,
                color = colors.onSurface,
                textAlign = TextAlign.Center,
            )

            // Console name
            Text(
                text = getConsoleDisplayName(game.consoleType),
                fontSize = 16.sp,
                color = consoleColor,
                textAlign = TextAlign.Center,
            )

            // Placeholder text
            Text(
                text = "Emulator Core Not Loaded\nTap menu to access controls",
                fontSize = 14.sp,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            // Fake screen for visual
            Box(
                modifier = Modifier
                    .width(300.dp)
                    .height(200.dp)
                    .background(Color.Black)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                    .border(2.dp, consoleColor, androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "GAME SCREEN",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.W700,
                        color = consoleColor,
                    )
                    Text(
                        text = "FPS: 60 • Frame: 12345",
                        fontSize = 12.sp,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }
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