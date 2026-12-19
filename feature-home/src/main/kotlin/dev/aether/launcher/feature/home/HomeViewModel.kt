package dev.aether.launcher.feature.home

import android.content.pm.ShortcutInfo
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.aether.launcher.core.model.AppEntry
import dev.aether.launcher.core.model.AppKey
import dev.aether.launcher.core.model.HomeItem
import dev.aether.launcher.data.apps.AppsRepository
import dev.aether.launcher.data.apps.IconCache
import dev.aether.launcher.data.datastore.SettingsRepository
import dev.aether.launcher.data.layout.HomeLayoutRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val appsRepository: AppsRepository,
    private val layoutRepository: HomeLayoutRepository,
    private val iconCache: IconCache
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        settingsRepository.settings,
        layoutRepository.observeHomeItems("default")
    ) { settings, items ->
        val homeItems = items.filter { it.container == HomeItem.Container.HOME }
        val dockItems = items.filter { it.container == HomeItem.Container.DOCK }

        val maxHomePage = homeItems.maxOfOrNull { it.page } ?: 0
        val homePages = (0..maxHomePage).map { p -> homeItems.filter { it.page == p } }

        val dockPageCount = maxOf(settings.dockPages, (dockItems.maxOfOrNull { it.page } ?: 0) + 1)
        val dockPages = (0 until dockPageCount).map { p -> dockItems.filter { it.page == p } }

        HomeUiState(
            settings = settings,
            homePages = homePages,
            dockPages = dockPages,
            isLoading = false
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    init {
        viewModelScope.launch {
            appsRepository.refresh()
            val settings = settingsRepository.settings.first()
            val currentApps = appsRepository.apps.first()
            layoutRepository.seedIfEmpty(
                profileId = settings.activeProfileId,
                apps = currentApps,
                dockColumns = settings.dockColumns,
                homeColumns = settings.homeColumns
            )
        }
    }

    suspend fun loadIcon(key: AppKey): ImageBitmap? = iconCache.getIcon(key)

    fun getShortcuts(entry: AppEntry): List<ShortcutInfo> = appsRepository.getAppShortcuts(entry)

    fun onIntent(intent: HomeIntent) {
        when (intent) {
            is HomeIntent.LaunchApp -> viewModelScope.launch { appsRepository.launch(intent.app) }
            is HomeIntent.RemoveItem -> viewModelScope.launch { layoutRepository.removeItem(intent.itemId) }
            is HomeIntent.ToggleHideApp -> viewModelScope.launch {
                appsRepository.setHidden(intent.app, !intent.app.isHidden)
            }
            is HomeIntent.ToggleLockApp -> viewModelScope.launch {
                appsRepository.setLocked(intent.app, !intent.app.isLocked)
            }
            is HomeIntent.RenameApp -> viewModelScope.launch {
                appsRepository.setCustomLabel(intent.app, intent.newLabel)
            }
            is HomeIntent.LaunchShortcut -> appsRepository.launchShortcut(intent.shortcut)
            HomeIntent.OpenDrawer -> Unit
        }
    }
}
