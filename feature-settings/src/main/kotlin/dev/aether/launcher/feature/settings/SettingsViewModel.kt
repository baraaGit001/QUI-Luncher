package dev.aether.launcher.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.aether.launcher.core.model.DrawerLayoutMode
import dev.aether.launcher.core.model.LauncherSettings
import dev.aether.launcher.core.model.LayoutPreset
import dev.aether.launcher.core.model.NavigationAxis
import dev.aether.launcher.core.model.ThemeMode
import dev.aether.launcher.data.datastore.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val settings: LauncherSettings = LauncherSettings(),
    val searchQuery: String = ""
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val query = MutableStateFlow("")

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.settings,
        query
    ) { settings, q ->
        SettingsUiState(settings = settings, searchQuery = q)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun onSearchQueryChanged(value: String) {
        query.value = value
    }

    fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        viewModelScope.launch { settingsRepository.update(transform) }
    }

    fun updateGrid(columns: Int, rows: Int) {
        viewModelScope.launch { settingsRepository.updateGrid(columns, rows) }
    }

    fun updateDrawerLayout(mode: DrawerLayoutMode) {
        viewModelScope.launch { settingsRepository.updateDrawerLayout(mode) }
    }

    fun updateTheme(mode: ThemeMode, dynamicColor: Boolean, accentColorArgb: Long) {
        viewModelScope.launch { settingsRepository.updateTheme(mode, dynamicColor, accentColorArgb) }
    }

    fun updateFont(fontFamilyId: String) {
        viewModelScope.launch { settingsRepository.updateFont(fontFamilyId) }
    }

    fun updateHomeAxis(axis: NavigationAxis) {
        viewModelScope.launch { settingsRepository.updateHomeAxis(axis) }
    }

    fun updateSecondPageEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.updateSecondPageEnabled(enabled) }
    }

    fun applyPreset(preset: LayoutPreset) {
        viewModelScope.launch {
            settingsRepository.update { current ->
                when (preset) {
                    LayoutPreset.ONE_UI -> current.copy(
                        layoutPreset = preset,
                        homeAxis = NavigationAxis.HORIZONTAL,
                        drawerLayout = DrawerLayoutMode.HORIZONTAL,
                        bottomReachability = true,
                        drawerFastScroll = false,
                        smartStacks = true,
                        longPressMenu = true,
                        dockEnabled = true
                    )
                    LayoutPreset.IOS -> current.copy(
                        layoutPreset = preset,
                        homeAxis = NavigationAxis.HORIZONTAL,
                        drawerLayout = DrawerLayoutMode.CATEGORIZED,
                        iosSpringPhysics = true,
                        smartStacks = true,
                        drawerFastScroll = false,
                        longPressMenu = true,
                        dockGlassEffect = true
                    )
                    LayoutPreset.NIAGARA -> current.copy(
                        layoutPreset = preset,
                        homeAxis = NavigationAxis.VERTICAL,
                        drawerLayout = DrawerLayoutMode.VERTICAL,
                        drawerFastScroll = true,
                        inlineNotifications = true,
                        bottomReachability = true,
                        longPressMenu = true,
                        dockEnabled = false
                    )
                    LayoutPreset.CUSTOM -> current.copy(layoutPreset = LayoutPreset.CUSTOM)
                }
            }
        }
    }

    fun resetToDefaults() {
        viewModelScope.launch { settingsRepository.resetToDefaults() }
    }
}
