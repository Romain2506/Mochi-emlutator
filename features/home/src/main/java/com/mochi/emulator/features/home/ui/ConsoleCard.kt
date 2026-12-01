package com.mochi.emulator.features.home.ui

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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mochi.emulator.R
import com.mochi.emulator.common.model.ConsoleType
import com.mochi.emulator.designsystem.theme.MochiColors
import com.mochi.emulator.features.home.HomeDemoData.ConsoleInfo

@Composable
fun ConsoleCard(
    console: ConsoleInfo,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    colors: MochiColors,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .width(160.dp)
            .height(120.dp)
            .clip(RoundedCornerShape(16.dp)),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = console.backgroundColor,
            contentColor = colors.onSurface,
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            // Background pattern
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(console.accentColor.copy(alpha = 0.1f))
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                // Console icon
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = getConsoleIcon(console.consoleType),
                        contentDescription = console.name,
                        tint = console.accentColor,
                        modifier = Modifier.size(32.dp)
                    )
                }

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))

                // Console name
                Text(
                    text = console.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.W700,
                    color = console.accentColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                // Game count
                Text(
                    text = console.gameCount,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.W400,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

fun getConsoleIcon(consoleType: ConsoleType): androidx.compose.ui.graphics.vector.ImageVector = when (consoleType) {
    ConsoleType.GAME_BOY -> androidx.compose.material.icons.Icons.Default.VideogameAsset
    ConsoleType.GAME_BOY_COLOR -> androidx.compose.material.icons.Icons.Default.ColorLens
    ConsoleType.GAME_BOY_ADVANCE -> androidx.compose.material.icons.Icons.Default.SportsEsports
    ConsoleType.NINTENDO_DS -> androidx.compose.material.icons.Icons.Default.TabletMac
}