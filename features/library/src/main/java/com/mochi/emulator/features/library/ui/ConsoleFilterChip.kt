package com.mochi.emulator.features.library.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Chip
import androidx.compose.material3.ChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mochi.emulator.designsystem.theme.MochiColors

@Composable
fun ConsoleFilterChip(
    label: String,
    isSelected: Boolean,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    colors: MochiColors,
) {
    Chip(
        modifier = modifier,
        onClick = onClick,
        selected = isSelected,
        onCloseRequest = null,
        leadingIcon = {
            if (label != stringResource(com.mochi.emulator.R.string.library_filter_all)) {
                // Show console icon for specific consoles
                // We'll skip the icon for "All" filter
            }
        },
        colors = ChipDefaults.filterChipColors(
            containerColor = if (isSelected) color.copy(alpha = 0.2f) else colors.surfaceContainerHigh,
            selectedContainerColor = color.copy(alpha = 0.2f),
            labelColor = if (isSelected) color else colors.onSurface,
            selectedLabelColor = color,
            leadingIconColor = if (isSelected) color else colors.onSurfaceVariant,
        ),
        shape = RoundedCornerShape(16.dp),
        border = if (isSelected)
            androidx.compose.ui.graphics.Outline.BorderStroke(1.5.dp, color)
        else
            null,
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.W500,
            maxLines = 1,
        )
    }
}