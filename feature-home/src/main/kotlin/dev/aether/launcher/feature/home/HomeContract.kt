package dev.aether.launcher.feature.home

import dev.aether.launcher.core.model.AppEntry
import dev.aether.launcher.core.model.HomeItem
import dev.aether.launcher.core.model.LauncherSettings

data class HomeUiState(
    val settings: LauncherSettings = LauncherSettings(),
    val homePages: List<List<HomeItem>> = listOf(emptyList()),
    val dockPages: List<List<HomeItem>> = listOf(emptyList()),
    val isLoading: Boolean = true
)

sealed interface HomeIntent {
    data class LaunchApp(val app: AppEntry) : HomeIntent
    data class RemoveItem(val itemId: Long) : HomeIntent
    data object OpenDrawer : HomeIntent
}