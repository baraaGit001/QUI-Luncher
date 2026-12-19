package dev.aether.launcher.feature.drawer

import dev.aether.launcher.core.model.AppCategory
import dev.aether.launcher.core.model.AppEntry
import dev.aether.launcher.core.model.DrawerLayoutMode
import dev.aether.launcher.core.model.LauncherSettings

data class DrawerUiState(
    val settings: LauncherSettings = LauncherSettings(),
    val query: String = "",
    val apps: List<AppEntry> = emptyList(),
    val categorized: Map<AppCategory, List<AppEntry>> = emptyMap(),
    val alphabet: List<Char> = emptyList(),
    val selectedCategory: AppCategory? = null
)

sealed interface DrawerIntent {
    data class QueryChanged(val value: String) : DrawerIntent
    data class LayoutChanged(val mode: DrawerLayoutMode) : DrawerIntent
    data class CategorySelected(val category: AppCategory?) : DrawerIntent
    data class LaunchApp(val app: AppEntry) : DrawerIntent
}