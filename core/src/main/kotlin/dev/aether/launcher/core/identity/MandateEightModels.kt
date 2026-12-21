package dev.aether.launcher.core.identity

import dev.aether.launcher.core.model.AppCategory
import dev.aether.launcher.core.model.AppEntry
import java.util.Calendar

enum class ContextWindow(val greeting: String, val priorityCategories: Set<AppCategory>) {
    MORNING("Good morning", setOf(AppCategory.PRODUCTIVITY, AppCategory.UTILITIES, AppCategory.COMMUNICATION)),
    WORKDAY("Focus time", setOf(AppCategory.PRODUCTIVITY, AppCategory.COMMUNICATION, AppCategory.FINANCE)),
    EVENING("Good evening", setOf(AppCategory.MEDIA, AppCategory.SOCIAL, AppCategory.COMMUNICATION)),
    NIGHT("Wind down", setOf(AppCategory.MEDIA, AppCategory.UTILITIES)),
    WEEKEND("Weekend mode", setOf(AppCategory.MEDIA, AppCategory.GAMES, AppCategory.SOCIAL))
}

object ContextualHomeEngine {
    fun resolveWindow(hourOfDay: Int, isWeekend: Boolean): ContextWindow {
        if (isWeekend && hourOfDay in 9..22) return ContextWindow.WEEKEND
        return when (hourOfDay) {
            in 5..9 -> ContextWindow.MORNING
            in 10..17 -> ContextWindow.WORKDAY
            in 18..21 -> ContextWindow.EVENING
            else -> ContextWindow.NIGHT
        }
    }

    fun currentWindow(nowMillis: Long = System.currentTimeMillis()): ContextWindow {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val day = cal.get(Calendar.DAY_OF_WEEK)
        val isWeekend = day == Calendar.FRIDAY || day == Calendar.SATURDAY || day == Calendar.SUNDAY
        return resolveWindow(cal.get(Calendar.HOUR_OF_DAY), isWeekend)
    }

    fun prioritize(apps: List<AppEntry>, window: ContextWindow): List<AppEntry> =
        apps.sortedWith(
            compareByDescending<AppEntry> { it.category in window.priorityCategories }
                .thenBy { it.displayLabel.lowercase() }
        )
}

data class DesktopLayoutSpec(
    val isDesktop: Boolean,
    val gridColumns: Int,
    val gridRows: Int,
    val showSideDock: Boolean,
    val maxDrawerColumns: Int
)

object DesktopLayoutCalculator {
    const val DESKTOP_MIN_WIDTH_DP = 600

    fun compute(widthDp: Int, heightDp: Int, baseColumns: Int = 4, baseRows: Int = 5): DesktopLayoutSpec {
        if (widthDp < DESKTOP_MIN_WIDTH_DP) {
            return DesktopLayoutSpec(
                isDesktop = false,
                gridColumns = baseColumns.coerceIn(3, 6),
                gridRows = baseRows.coerceIn(4, 8),
                showSideDock = false,
                maxDrawerColumns = baseColumns.coerceIn(3, 6)
            )
        }
        val cols = when { widthDp >= 1200 -> 8; widthDp >= 840 -> 6; else -> 5 }
        val rows = when { heightDp >= 900 -> 6; heightDp >= 600 -> 5; else -> 4 }
        return DesktopLayoutSpec(true, cols, rows, widthDp > heightDp && widthDp >= 840, (cols + 1).coerceAtMost(8))
    }
}

enum class WorkspaceProfile(val label: String, val hiddenCategories: Set<AppCategory>) {
    PERSONAL("Personal", emptySet()),
    WORK("Work", setOf(AppCategory.GAMES, AppCategory.SOCIAL)),
    DEEP_FOCUS("Deep Focus", setOf(AppCategory.GAMES, AppCategory.SOCIAL, AppCategory.MEDIA, AppCategory.SHOPPING))
}

object WorkspaceFilter {
    fun filterApps(apps: List<AppEntry>, profile: WorkspaceProfile): List<AppEntry> =
        apps.filterNot { it.isHidden || it.category in profile.hiddenCategories }
}

enum class QuickControlAction {
    WIFI, BLUETOOTH, DISPLAY, SOUND_DND, AIRPLANE, BATTERY, APP_SETTINGS, SYSTEM_SETTINGS
}

data class QuickControlTile(val id: String, val label: String, val action: QuickControlAction)

object QuickControlCatalog {
    val defaultTiles: List<QuickControlTile> = listOf(
        QuickControlTile("wifi", "Wi-Fi", QuickControlAction.WIFI),
        QuickControlTile("bt", "Bluetooth", QuickControlAction.BLUETOOTH),
        QuickControlTile("display", "Display", QuickControlAction.DISPLAY),
        QuickControlTile("dnd", "Sound / DND", QuickControlAction.SOUND_DND),
        QuickControlTile("airplane", "Airplane", QuickControlAction.AIRPLANE),
        QuickControlTile("battery", "Battery", QuickControlAction.BATTERY),
        QuickControlTile("launcher", "QUI Settings", QuickControlAction.APP_SETTINGS),
        QuickControlTile("system", "System", QuickControlAction.SYSTEM_SETTINGS)
    )
}
