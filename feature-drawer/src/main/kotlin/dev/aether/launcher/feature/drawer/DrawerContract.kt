package dev.aether.launcher.feature.drawer

import android.content.pm.ShortcutInfo
import dev.aether.launcher.core.model.AppCategory
import dev.aether.launcher.core.model.AppEntry
import dev.aether.launcher.core.model.DrawerLayoutMode
import dev.aether.launcher.core.model.LauncherSettings
import dev.aether.launcher.core.search.SearchResult

data class DrawerUiState(
    val settings: LauncherSettings = LauncherSettings(),
    val query: String = "",
    val apps: List<AppEntry> = emptyList(),
    val hiddenApps: List<AppEntry> = emptyList(),
    val universalResults: List<SearchResult> = emptyList(),
    val categorized: Map<AppCategory, List<AppEntry>> = emptyMap(),
    val alphabet: List<Char> = emptyList(),
    val selectedCategory: AppCategory? = null,
    val searchResults: List<SearchResult> = emptyList()
)

sealed interface DrawerIntent {
    data class QueryChanged(val value: String) : DrawerIntent
    data class LayoutChanged(val mode: DrawerLayoutMode) : DrawerIntent
    data class CategorySelected(val category: AppCategory?) : DrawerIntent
    data class LaunchApp(val app: AppEntry) : DrawerIntent
    data class ToggleHideApp(val app: AppEntry) : DrawerIntent
    data class ToggleLockApp(val app: AppEntry) : DrawerIntent
    data class RenameApp(val app: AppEntry, val newLabel: String?) : DrawerIntent
    data class LaunchShortcut(val shortcut: ShortcutInfo) : DrawerIntent
}
