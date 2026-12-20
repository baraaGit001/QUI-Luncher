package dev.aether.launcher.feature.drawer

import android.content.pm.ShortcutInfo
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.aether.launcher.core.model.AppCategory
import dev.aether.launcher.core.model.AppEntry
import dev.aether.launcher.core.model.AppKey
import dev.aether.launcher.core.search.FuzzyMatcher
import dev.aether.launcher.core.search.SearchResult
import dev.aether.launcher.core.search.UniversalSearchEngine
import dev.aether.launcher.data.apps.AppsRepository
import dev.aether.launcher.data.apps.IconCache
import dev.aether.launcher.data.datastore.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DrawerViewModel @Inject constructor(
    private val appsRepository: AppsRepository,
    private val settingsRepository: SettingsRepository,
    private val iconCache: IconCache
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow<AppCategory?>(null)

    val uiState: StateFlow<DrawerUiState> = combine(
        appsRepository.apps,
        settingsRepository.settings,
        query,
        selectedCategory
    ) { allApps, settings, q, cat ->
        val visible = allApps.filterNot { it.isHidden }
        val hidden = allApps.filter { it.isHidden }
        val universalResults = if (q.isNotBlank() && settings.universalSearch) {
            UniversalSearchEngine.search(
                rawQuery = q,
                apps = allApps,
                fuzzy = settings.drawerFuzzySearch
            )
        } else {
            emptyList()
        }

        val filtered = when {
            q.isBlank() -> visible
            settings.universalSearch -> universalResults.filterIsInstance<SearchResult.AppItem>().map { it.app }
            else -> visible.mapNotNull { app ->
                FuzzyMatcher.score(q, app.displayLabel, fuzzy = settings.drawerFuzzySearch)
                    ?.let { app to it }
            }
                .sortedByDescending { it.second }
                .map { it.first }
        }

        val universal = if (settings.universalSearch && q.isNotBlank()) {
            UniversalSearchEngine.search(
                rawQuery = q,
                apps = visible,
                fuzzy = settings.drawerFuzzySearch
            )
        } else {
            emptyList()
        }

        val byCategory = filtered.groupBy { it.category }
            .toSortedMap(compareBy { it.label })

        val displayApps = if (cat != null && q.isBlank()) {
            filtered.filter { it.category == cat }
        } else {
            filtered
        }

        DrawerUiState(
            settings = settings,
            query = q,
            apps = displayApps,
            hiddenApps = hidden,
            universalResults = universal,
            categorized = byCategory,
            alphabet = displayApps.map { it.initial }.distinct().sorted(),
            selectedCategory = cat,
            searchResults = universalResults
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DrawerUiState())

    suspend fun loadIcon(key: AppKey): ImageBitmap? = iconCache.getIcon(key)

    fun getShortcuts(entry: AppEntry): List<ShortcutInfo> = appsRepository.getAppShortcuts(entry)

    fun onIntent(intent: DrawerIntent) {
        when (intent) {
            is DrawerIntent.QueryChanged -> query.value = intent.value
            is DrawerIntent.CategorySelected -> selectedCategory.value = intent.category
            is DrawerIntent.LayoutChanged -> viewModelScope.launch {
                settingsRepository.updateDrawerLayout(intent.mode)
            }
            is DrawerIntent.LaunchApp -> viewModelScope.launch {
                appsRepository.launch(intent.app)
            }
            is DrawerIntent.ToggleHideApp -> viewModelScope.launch {
                appsRepository.setHidden(intent.app, !intent.app.isHidden)
            }
            is DrawerIntent.ToggleLockApp -> viewModelScope.launch {
                appsRepository.setLocked(intent.app, !intent.app.isLocked)
            }
            is DrawerIntent.RenameApp -> viewModelScope.launch {
                appsRepository.setCustomLabel(intent.app, intent.newLabel)
            }
            is DrawerIntent.LaunchShortcut -> appsRepository.launchShortcut(intent.shortcut)
        }
    }
}
