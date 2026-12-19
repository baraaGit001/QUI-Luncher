package dev.aether.launcher.core.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

enum class LayoutPreset { CUSTOM_MIX, ONE_UI_GRID, IOS_FLUID, NIAGARA_LIST }
enum class NavigationAxis { HORIZONTAL, VERTICAL }
enum class PageStyle { GRID, VERTICAL_LIST, FREE_FORM, WIDGET_BOARD }

enum class LongPressAction {
    APP_SHORTCUTS,
    EDIT_ICON_LABEL,
    ADD_TO_FOLDER,
    LOCK_APP,
    HIDE_APP,
    APP_INFO,
    REMOVE_FROM_HOME,
    UNINSTALL
}

@Immutable
@Serializable
data class HomePageConfig(
    val pageId: String,
    val pageIndex: Int,
    val title: String,
    val style: PageStyle = PageStyle.GRID,
    val rows: Int = 6,
    val columns: Int = 5,
    val enabled: Boolean = true
)

@Immutable
@Serializable
data class LayoutEngineConfig(
    val preset: LayoutPreset = LayoutPreset.CUSTOM_MIX,
    val homeAxis: NavigationAxis = NavigationAxis.HORIZONTAL,
    val drawerAxis: NavigationAxis = NavigationAxis.HORIZONTAL,
    val enableSecondPage: Boolean = false,
    val enableWaveScrubber: Boolean = true,
    val enableInlineNotifications: Boolean = true,
    val enableIosSpringPhysics: Boolean = true,
    val enableSmartStacks: Boolean = true,
    val enableLongPressMenu: Boolean = true,
    val enableBottomReachability: Boolean = true,
    val enableUniversalSearch: Boolean = true,
    val fontFamilyId: String = "outfit",
    val pages: List<HomePageConfig> = defaultPages()
) {
    fun activePages(): List<HomePageConfig> =
        pages.filter { it.enabled && (it.pageIndex != 1 || enableSecondPage) }
            .sortedBy { it.pageIndex }

    companion object {
        fun defaultPages(): List<HomePageConfig> = listOf(
            HomePageConfig("first", 0, "First Page", PageStyle.GRID, 6, 5, true),
            HomePageConfig("second", 1, "Second Page", PageStyle.VERTICAL_LIST, 6, 4, true)
        )
    }
}
