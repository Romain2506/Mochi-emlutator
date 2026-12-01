package com.mochi.emulator.features.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mochi.emulator.designsystem.theme.MochiColors

@Composable
fun SectionHeader(
    title: String,
    onShowAllClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    colors: MochiColors,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.W700,
            color = colors.onSurface,
            maxLines = 1,
        )

        onShowAllClick?.let { click ->
            Box(
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Show all",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.W500,
                    color = colors.primary,
                )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .background(colors.primaryContainer, androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                    .fillMaxSize()
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                    .pointerInput(Unit) {
                        androidx.compose.foundation.gestures.detectTapGestures(onTap = click)
                    }
            }
        }
    }
}