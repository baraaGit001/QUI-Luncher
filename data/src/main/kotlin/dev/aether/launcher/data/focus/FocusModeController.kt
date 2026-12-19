package dev.aether.launcher.data.focus

import dev.aether.launcher.core.model.AppEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class FocusState(
    val enabled: Boolean = false,
    val dimAlpha: Float = 0.28f,
    val distractingPackages: Set<String> = emptySet(),
    val hideInsteadOfDim: Boolean = false
)

@Singleton
class FocusModeController @Inject constructor() {
    private val _state = MutableStateFlow(FocusState())
    val state: StateFlow<FocusState> = _state.asStateFlow()

    fun setEnabled(enabled: Boolean) {
        _state.value = _state.value.copy(enabled = enabled)
    }

    fun setDistractingPackages(packages: Set<String>) {
        _state.value = _state.value.copy(distractingPackages = packages)
    }

    fun setHideInsteadOfDim(hide: Boolean) {
        _state.value = _state.value.copy(hideInsteadOfDim = hide)
    }

    fun isDistracting(app: AppEntry): Boolean =
        _state.value.enabled && app.packageName in _state.value.distractingPackages

    fun iconAlpha(app: AppEntry): Float =
        if (isDistracting(app) && !_state.value.hideInsteadOfDim) _state.value.dimAlpha else 1f
}