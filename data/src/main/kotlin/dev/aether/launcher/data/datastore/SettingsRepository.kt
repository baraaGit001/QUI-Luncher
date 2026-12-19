package dev.aether.launcher.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.dataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.aether.launcher.core.model.BadgeStyle
import dev.aether.launcher.core.model.DrawerLayoutMode
import dev.aether.launcher.core.model.IconShapeType
import dev.aether.launcher.core.model.LauncherSettings
import dev.aether.launcher.core.model.LayoutPreset
import dev.aether.launcher.core.model.NavigationAxis
import dev.aether.launcher.core.model.PageTransition
import dev.aether.launcher.core.model.ThemeMode
import dev.aether.launcher.data.proto.BadgeStyleProto
import dev.aether.launcher.data.proto.DrawerLayoutProto
import dev.aether.launcher.data.proto.IconShapeProto
import dev.aether.launcher.data.proto.LauncherSettingsProto
import dev.aether.launcher.data.proto.LayoutPresetProto
import dev.aether.launcher.data.proto.NavigationAxisProto
import dev.aether.launcher.data.proto.PageTransitionProto
import dev.aether.launcher.data.proto.ThemeModeProto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore: DataStore<LauncherSettingsProto> by dataStore(
    fileName = "launcher_settings.pb",
    serializer = SettingsSerializer
)

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    val settings: Flow<LauncherSettings> = context.settingsDataStore.data
        .catch { err ->
            if (err is IOException) emit(LauncherSettingsProto.getDefaultInstance())
            else throw err
        }
        .map { proto -> proto.toDomain() }

    suspend fun update(transform: (LauncherSettings) -> LauncherSettings) {
        context.settingsDataStore.updateData { current ->
            transform(current.toDomain())
                .copy(schemaVersion = LauncherSettings.CURRENT_SCHEMA_VERSION)
                .toProto()
        }
    }

    suspend fun updateDrawerLayout(mode: DrawerLayoutMode) = update {
        it.copy(drawerLayout = mode, layoutPreset = LayoutPreset.CUSTOM)
    }

    suspend fun updateGrid(columns: Int, rows: Int) = update {
        it.copy(
            homeColumns = columns.coerceIn(3, 8),
            homeRows = rows.coerceIn(3, 10),
            layoutPreset = LayoutPreset.CUSTOM
        )
    }

    suspend fun updateTheme(mode: ThemeMode, dynamicColor: Boolean, accentColorArgb: Long) = update {
        it.copy(themeMode = mode, dynamicColor = dynamicColor, accentColorArgb = accentColorArgb)
    }

    suspend fun updateFont(fontFamilyId: String) = update {
        it.copy(fontFamilyId = fontFamilyId.ifBlank { "system" })
    }

    suspend fun updateHomeAxis(axis: NavigationAxis) = update {
        it.copy(homeAxis = axis, layoutPreset = LayoutPreset.CUSTOM)
    }

    suspend fun updateSecondPageEnabled(enabled: Boolean) = update {
        it.copy(enableSecondPage = enabled)
    }

    suspend fun updateOnboardingComplete(complete: Boolean) = update {
        it.copy(onboardingComplete = complete)
    }

    suspend fun resetToDefaults() = update { LauncherSettings(onboardingComplete = it.onboardingComplete) }

    private fun LauncherSettingsProto.toDomain(): LauncherSettings {
        val migrated = schemaVersion < LauncherSettings.CURRENT_SCHEMA_VERSION
        return LauncherSettings(
            schemaVersion = LauncherSettings.CURRENT_SCHEMA_VERSION,
            homeColumns = (if (homeColumns == 0) 4 else homeColumns).coerceIn(3, 8),
            homeRows = (if (homeRows == 0) 5 else homeRows).coerceIn(3, 10),
            infiniteScroll = if (migrated && schemaVersion == 0) true else infiniteScroll,
            pageTransition = when (pageTransition) {
                PageTransitionProto.TRANSITION_DEPTH -> PageTransition.DEPTH
                PageTransitionProto.TRANSITION_CUBE -> PageTransition.CUBE
                PageTransitionProto.TRANSITION_FADE -> PageTransition.FADE
                else -> PageTransition.SLIDE
            },
            showHomeLabels = if (migrated && schemaVersion == 0) true else showHomeLabels,
            dockEnabled = if (migrated && schemaVersion == 0) true else dockEnabled,
            dockColumns = (if (dockColumns == 0) 4 else dockColumns).coerceIn(2, 6),
            dockPages = (if (dockPages == 0) 2 else dockPages).coerceIn(1, 5),
            dockGlassEffect = if (migrated && schemaVersion == 0) true else dockGlassEffect,
            drawerLayout = when (drawerLayout) {
                DrawerLayoutProto.DRAWER_HORIZONTAL -> DrawerLayoutMode.HORIZONTAL
                DrawerLayoutProto.DRAWER_CATEGORIZED -> DrawerLayoutMode.CATEGORIZED
                else -> DrawerLayoutMode.VERTICAL
            },
            drawerColumns = (if (drawerColumns == 0) 4 else drawerColumns).coerceIn(3, 7),
            drawerFastScroll = if (migrated && schemaVersion == 0) true else drawerFastScroll,
            drawerFuzzySearch = if (migrated && schemaVersion == 0) true else drawerFuzzySearch,
            iconShape = when (iconShape) {
                IconShapeProto.SHAPE_CIRCLE -> IconShapeType.CIRCLE
                IconShapeProto.SHAPE_TEARDROP -> IconShapeType.TEARDROP
                IconShapeProto.SHAPE_ROUNDED_SQUARE -> IconShapeType.ROUNDED_SQUARE
                IconShapeProto.SHAPE_SYSTEM -> IconShapeType.SYSTEM
                else -> IconShapeType.SQUIRCLE
            },
            iconSizeDp = (if (iconSizeDp <= 0f) 56f else iconSizeDp).coerceIn(36f, 76f),
            badgeStyle = when (badgeStyle) {
                BadgeStyleProto.BADGE_DOT -> BadgeStyle.DOT
                BadgeStyleProto.BADGE_HIDDEN -> BadgeStyle.HIDDEN
                else -> BadgeStyle.COUNT
            },
            iconPackPackage = iconPackPackage,
            themeMode = when (themeMode) {
                ThemeModeProto.THEME_LIGHT -> ThemeMode.LIGHT
                ThemeModeProto.THEME_DARK -> ThemeMode.DARK
                ThemeModeProto.THEME_AMOLED -> ThemeMode.AMOLED
                else -> ThemeMode.SYSTEM
            },
            dynamicColor = if (migrated && schemaVersion == 0) true else dynamicColor,
            accentColorArgb = if (accentColorArgb == 0L) 0xFF6750A4 else accentColorArgb,
            hapticsEnabled = if (migrated && schemaVersion == 0) true else hapticsEnabled,
            onboardingComplete = onboardingComplete,
            activeProfileId = activeProfileId.ifBlank { "default" },
            layoutPreset = when (layoutPreset) {
                LayoutPresetProto.PRESET_ONE_UI -> LayoutPreset.ONE_UI
                LayoutPresetProto.PRESET_IOS -> LayoutPreset.IOS
                LayoutPresetProto.PRESET_NIAGARA -> LayoutPreset.NIAGARA
                else -> LayoutPreset.CUSTOM
            },
            homeAxis = if (homeAxis == NavigationAxisProto.NAV_VERTICAL) NavigationAxis.VERTICAL else NavigationAxis.HORIZONTAL,
            enableSecondPage = if (migrated) true else enableSecondPage,
            iosSpringPhysics = if (migrated) true else iosSpringPhysics,
            inlineNotifications = if (migrated) true else inlineNotifications,
            longPressMenu = if (migrated) true else longPressMenu,
            bottomReachability = if (migrated) true else bottomReachability,
            smartStacks = if (migrated) true else smartStacks,
            fontFamilyId = fontFamilyId.ifBlank { "system" },
            universalSearch = if (migrated) true else universalSearch
        )
    }

    private fun LauncherSettings.toProto(): LauncherSettingsProto =
        LauncherSettingsProto.newBuilder()
            .setSchemaVersion(schemaVersion)
            .setHomeColumns(homeColumns.coerceIn(3, 8))
            .setHomeRows(homeRows.coerceIn(3, 10))
            .setInfiniteScroll(infiniteScroll)
            .setPageTransition(
                when (pageTransition) {
                    PageTransition.DEPTH -> PageTransitionProto.TRANSITION_DEPTH
                    PageTransition.CUBE -> PageTransitionProto.TRANSITION_CUBE
                    PageTransition.FADE -> PageTransitionProto.TRANSITION_FADE
                    PageTransition.SLIDE -> PageTransitionProto.TRANSITION_SLIDE
                }
            )
            .setShowHomeLabels(showHomeLabels)
            .setDockEnabled(dockEnabled)
            .setDockColumns(dockColumns.coerceIn(2, 6))
            .setDockPages(dockPages.coerceIn(1, 5))
            .setDockGlassEffect(dockGlassEffect)
            .setDrawerLayout(
                when (drawerLayout) {
                    DrawerLayoutMode.HORIZONTAL -> DrawerLayoutProto.DRAWER_HORIZONTAL
                    DrawerLayoutMode.CATEGORIZED -> DrawerLayoutProto.DRAWER_CATEGORIZED
                    DrawerLayoutMode.VERTICAL -> DrawerLayoutProto.DRAWER_VERTICAL
                }
            )
            .setDrawerColumns(drawerColumns.coerceIn(3, 7))
            .setDrawerFastScroll(drawerFastScroll)
            .setDrawerFuzzySearch(drawerFuzzySearch)
            .setIconShape(
                when (iconShape) {
                    IconShapeType.CIRCLE -> IconShapeProto.SHAPE_CIRCLE
                    IconShapeType.TEARDROP -> IconShapeProto.SHAPE_TEARDROP
                    IconShapeType.ROUNDED_SQUARE -> IconShapeProto.SHAPE_ROUNDED_SQUARE
                    IconShapeType.SYSTEM -> IconShapeProto.SHAPE_SYSTEM
                    IconShapeType.SQUIRCLE -> IconShapeProto.SHAPE_SQUIRCLE
                }
            )
            .setIconSizeDp(iconSizeDp.coerceIn(36f, 76f))
            .setBadgeStyle(
                when (badgeStyle) {
                    BadgeStyle.DOT -> BadgeStyleProto.BADGE_DOT
                    BadgeStyle.HIDDEN -> BadgeStyleProto.BADGE_HIDDEN
                    BadgeStyle.COUNT -> BadgeStyleProto.BADGE_COUNT
                }
            )
            .setIconPackPackage(iconPackPackage)
            .setThemeMode(
                when (themeMode) {
                    ThemeMode.LIGHT -> ThemeModeProto.THEME_LIGHT
                    ThemeMode.DARK -> ThemeModeProto.THEME_DARK
                    ThemeMode.AMOLED -> ThemeModeProto.THEME_AMOLED
                    ThemeMode.SYSTEM -> ThemeModeProto.THEME_SYSTEM
                }
            )
            .setDynamicColor(dynamicColor)
            .setAccentColorArgb(accentColorArgb)
            .setHapticsEnabled(hapticsEnabled)
            .setOnboardingComplete(onboardingComplete)
            .setActiveProfileId(activeProfileId.ifBlank { "default" })
            .setLayoutPreset(
                when (layoutPreset) {
                    LayoutPreset.ONE_UI -> LayoutPresetProto.PRESET_ONE_UI
                    LayoutPreset.IOS -> LayoutPresetProto.PRESET_IOS
                    LayoutPreset.NIAGARA -> LayoutPresetProto.PRESET_NIAGARA
                    LayoutPreset.CUSTOM -> LayoutPresetProto.PRESET_CUSTOM
                }
            )
            .setHomeAxis(
                if (homeAxis == NavigationAxis.VERTICAL) NavigationAxisProto.NAV_VERTICAL
                else NavigationAxisProto.NAV_HORIZONTAL
            )
            .setEnableSecondPage(enableSecondPage)
            .setIosSpringPhysics(iosSpringPhysics)
            .setInlineNotifications(inlineNotifications)
            .setLongPressMenu(longPressMenu)
            .setBottomReachability(bottomReachability)
            .setSmartStacks(smartStacks)
            .setFontFamilyId(fontFamilyId.ifBlank { "system" })
            .setUniversalSearch(universalSearch)
            .build()
}
