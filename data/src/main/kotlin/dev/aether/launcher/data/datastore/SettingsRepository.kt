package dev.aether.launcher.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.dataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.aether.launcher.core.model.BadgeStyle
import dev.aether.launcher.core.model.DrawerLayoutMode
import dev.aether.launcher.core.model.IconShapeType
import dev.aether.launcher.core.model.LauncherSettings
import dev.aether.launcher.core.model.PageTransition
import dev.aether.launcher.core.model.ThemeMode
import dev.aether.launcher.data.proto.BadgeStyleProto
import dev.aether.launcher.data.proto.DrawerLayoutProto
import dev.aether.launcher.data.proto.IconShapeProto
import dev.aether.launcher.data.proto.LauncherSettingsProto
import dev.aether.launcher.data.proto.PageTransitionProto
import dev.aether.launcher.data.proto.ThemeModeProto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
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
    val settings: Flow<LauncherSettings> = context.settingsDataStore.data.map { proto ->
        LauncherSettings(
            homeColumns = proto.homeColumns.coerceIn(3, 8),
            homeRows = proto.homeRows.coerceIn(3, 10),
            infiniteScroll = proto.infiniteScroll,
            pageTransition = when (proto.pageTransition) {
                PageTransitionProto.TRANSITION_DEPTH -> PageTransition.DEPTH
                PageTransitionProto.TRANSITION_CUBE -> PageTransition.CUBE
                PageTransitionProto.TRANSITION_FADE -> PageTransition.FADE
                else -> PageTransition.SLIDE
            },
            showHomeLabels = proto.showHomeLabels,
            dockEnabled = proto.dockEnabled,
            dockColumns = proto.dockColumns.coerceIn(2, 6),
            dockPages = proto.dockPages.coerceIn(1, 5),
            dockGlassEffect = proto.dockGlassEffect,
            drawerLayout = when (proto.drawerLayout) {
                DrawerLayoutProto.DRAWER_HORIZONTAL -> DrawerLayoutMode.HORIZONTAL
                DrawerLayoutProto.DRAWER_CATEGORIZED -> DrawerLayoutMode.CATEGORIZED
                else -> DrawerLayoutMode.VERTICAL
            },
            drawerColumns = proto.drawerColumns.coerceIn(3, 7),
            drawerFastScroll = proto.drawerFastScroll,
            drawerFuzzySearch = proto.drawerFuzzySearch,
            iconShape = when (proto.iconShape) {
                IconShapeProto.SHAPE_CIRCLE -> IconShapeType.CIRCLE
                IconShapeProto.SHAPE_TEARDROP -> IconShapeType.TEARDROP
                IconShapeProto.SHAPE_ROUNDED_SQUARE -> IconShapeType.ROUNDED_SQUARE
                IconShapeProto.SHAPE_SYSTEM -> IconShapeType.SYSTEM
                else -> IconShapeType.SQUIRCLE
            },
            iconSizeDp = proto.iconSizeDp.coerceIn(36f, 76f),
            badgeStyle = when (proto.badgeStyle) {
                BadgeStyleProto.BADGE_DOT -> BadgeStyle.DOT
                BadgeStyleProto.BADGE_HIDDEN -> BadgeStyle.HIDDEN
                else -> BadgeStyle.COUNT
            },
            iconPackPackage = proto.iconPackPackage,
            themeMode = when (proto.themeMode) {
                ThemeModeProto.THEME_LIGHT -> ThemeMode.LIGHT
                ThemeModeProto.THEME_DARK -> ThemeMode.DARK
                ThemeModeProto.THEME_AMOLED -> ThemeMode.AMOLED
                else -> ThemeMode.SYSTEM
            },
            dynamicColor = proto.dynamicColor,
            accentColorArgb = proto.accentColorArgb,
            hapticsEnabled = proto.hapticsEnabled,
            onboardingComplete = proto.onboardingComplete,
            activeProfileId = proto.activeProfileId.ifBlank { "default" }
        )
    }

    suspend fun updateDrawerLayout(mode: DrawerLayoutMode) {
        context.settingsDataStore.updateData { current ->
            current.toBuilder().setDrawerLayout(
                when (mode) {
                    DrawerLayoutMode.VERTICAL -> DrawerLayoutProto.DRAWER_VERTICAL
                    DrawerLayoutMode.HORIZONTAL -> DrawerLayoutProto.DRAWER_HORIZONTAL
                    DrawerLayoutMode.CATEGORIZED -> DrawerLayoutProto.DRAWER_CATEGORIZED
                }
            ).build()
        }
    }

    suspend fun updateGrid(columns: Int, rows: Int) {
        context.settingsDataStore.updateData { current ->
            current.toBuilder()
                .setHomeColumns(columns.coerceIn(3, 8))
                .setHomeRows(rows.coerceIn(3, 10))
                .build()
        }
    }
}