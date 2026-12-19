package dev.aether.launcher.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class DrawerLayoutMode { VERTICAL, HORIZONTAL, CATEGORIZED }

@Serializable
enum class PageTransition { SLIDE, DEPTH, CUBE, FADE }

@Serializable
enum class IconShapeType { SYSTEM, CIRCLE, SQUIRCLE, TEARDROP, ROUNDED_SQUARE }

@Serializable
enum class BadgeStyle { DOT, COUNT, HIDDEN }

@Serializable
enum class ThemeMode { SYSTEM, LIGHT, DARK, AMOLED }

@Serializable
enum class LayoutPreset { CUSTOM, ONE_UI, IOS, NIAGARA }

@Serializable
enum class NavigationAxis { HORIZONTAL, VERTICAL }

@Serializable
data class LauncherSettings(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val homeColumns: Int = 4,
    val homeRows: Int = 5,
    val infiniteScroll: Boolean = true,
    val pageTransition: PageTransition = PageTransition.SLIDE,
    val showHomeLabels: Boolean = true,
    val dockEnabled: Boolean = true,
    val dockColumns: Int = 4,
    val dockPages: Int = 2,
    val dockGlassEffect: Boolean = true,
    val drawerLayout: DrawerLayoutMode = DrawerLayoutMode.VERTICAL,
    val drawerColumns: Int = 4,
    val drawerFastScroll: Boolean = true,
    val drawerFuzzySearch: Boolean = true,
    val iconShape: IconShapeType = IconShapeType.SQUIRCLE,
    val iconSizeDp: Float = 56f,
    val badgeStyle: BadgeStyle = BadgeStyle.COUNT,
    val iconPackPackage: String = "",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val accentColorArgb: Long = 0xFF6750A4,
    val hapticsEnabled: Boolean = true,
    val onboardingComplete: Boolean = false,
    val activeProfileId: String = "default",
    val layoutPreset: LayoutPreset = LayoutPreset.CUSTOM,
    val homeAxis: NavigationAxis = NavigationAxis.HORIZONTAL,
    val enableSecondPage: Boolean = true,
    val iosSpringPhysics: Boolean = true,
    val inlineNotifications: Boolean = true,
    val longPressMenu: Boolean = true,
    val bottomReachability: Boolean = true,
    val smartStacks: Boolean = true,
    val fontFamilyId: String = "system",
    val universalSearch: Boolean = true
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 2
    }
}
