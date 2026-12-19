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
data class LauncherSettings(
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
    val activeProfileId: String = "default"
)