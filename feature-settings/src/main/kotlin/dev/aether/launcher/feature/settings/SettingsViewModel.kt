package dev.aether.launcher.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.aether.launcher.core.model.DrawerLayoutMode
import dev.aether.launcher.core.model.LauncherSettings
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

    fun updateGrid(columns: Int, rows: Int) {
        viewModelScope.launch { settingsRepository.updateGrid(columns, rows) }
    }

    fun updateDrawerLayout(mode: DrawerLayoutMode) {
        viewModelScope.launch { settingsRepository.updateDrawerLayout(mode) }
    }
}