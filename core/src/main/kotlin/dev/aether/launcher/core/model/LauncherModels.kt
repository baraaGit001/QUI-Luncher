package dev.aether.launcher.core.model

import android.content.ComponentName
import android.os.UserHandle
import kotlinx.serialization.Serializable

data class AppKey(
    val componentName: ComponentName,
    val userHandle: UserHandle
) {
    val stableId: String
        get() = "${componentName.flattenToShortString()}#${userHandle.hashCode()}"
}

enum class AppCategory(val label: String) {
    COMMUNICATION("Communication"),
    SOCIAL("Social"),
    MEDIA("Media"),
    PRODUCTIVITY("Productivity"),
    UTILITIES("Utilities"),
    GAMES("Games"),
    FINANCE("Finance"),
    SHOPPING("Shopping"),
    TRAVEL("Travel"),
    OTHER("Other")
}

data class AppEntry(
    val key: AppKey,
    val label: String,
    val customLabel: String? = null,
    val packageName: String,
    val category: AppCategory = AppCategory.OTHER,
    val isHidden: Boolean = false,
    val isLocked: Boolean = false,
    val badgeCount: Int = 0,
    val installTimeMs: Long = 0L,
    val launchCount: Int = 0,
    val lastLaunchedMs: Long = 0L
) {
    val displayLabel: String get() = customLabel?.takeIf { it.isNotBlank() } ?: label
    val initial: Char get() = displayLabel.firstOrNull()?.uppercaseChar() ?: '#'
}

sealed interface HomeItem {
    val id: Long
    val container: Container
    val page: Int
    val column: Int
    val row: Int
    val spanX: Int
    val spanY: Int

    enum class Container { HOME, DOCK }

    data class AppShortcut(
        override val id: Long,
        override val container: Container,
        override val page: Int,
        override val column: Int,
        override val row: Int,
        override val spanX: Int = 1,
        override val spanY: Int = 1,
        val app: AppEntry
    ) : HomeItem

    data class Folder(
        override val id: Long,
        override val container: Container,
        override val page: Int,
        override val column: Int,
        override val row: Int,
        override val spanX: Int = 1,
        override val spanY: Int = 1,
        val title: String,
        val style: FolderStyle,
        val items: List<AppEntry>
    ) : HomeItem

    data class Widget(
        override val id: Long,
        override val container: Container = Container.HOME,
        override val page: Int,
        override val column: Int,
        override val row: Int,
        override val spanX: Int,
        override val spanY: Int,
        val appWidgetId: Int,
        val providerComponent: String
    ) : HomeItem
}

@Serializable
enum class FolderStyle { GRID, STACK, CAROUSEL }