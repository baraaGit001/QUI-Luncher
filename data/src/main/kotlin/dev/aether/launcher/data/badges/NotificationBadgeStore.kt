package dev.aether.launcher.data.badges

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationBadgeStore @Inject constructor() {
    private val _counts = MutableStateFlow>(emptyMap())
    val counts: StateFlow> = _counts.asStateFlow()

    fun replaceAll(newCounts: Map<String, Int>) {
        _counts.value = newCounts
    }

    fun updatePackage(packageName: String, count: Int) {
        _counts.update { current ->
            if (count <= 0) current - packageName else current + (packageName to count)
        }
    }
}
