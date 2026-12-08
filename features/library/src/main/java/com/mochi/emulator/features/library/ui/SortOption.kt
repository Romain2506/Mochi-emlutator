package com.mochi.emulator.features.library.ui

import com.mochi.emulator.R

enum class SortOption(val displayName: String) {
    ALPHA("A-Z"),
    RECENT("Recently Played"),
    PLAYTIME("Most Played"),
    DATE_ADDED("Date Added");

    companion object {
        fun getDisplayName(option: SortOption): String = option.displayName
    }
}

enum class ViewMode {
    GRID,
    LIST,
}