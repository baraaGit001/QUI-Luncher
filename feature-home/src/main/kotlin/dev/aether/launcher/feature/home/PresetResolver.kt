package dev.aether.launcher.feature.home

import dev.aether.launcher.core.model.DrawerLayoutMode
import dev.aether.launcher.core.model.LauncherSettings
import dev.aether.launcher.core.model.LayoutPreset
import dev.aether.launcher.core.model.NavigationAxis

object PresetResolver {
    fun apply(preset: LayoutPreset, current: LauncherSettings): LauncherSettings =
        when (preset) {
            LayoutPreset.ONE_UI -> current.copy(
                layoutPreset = preset,
                homeAxis = NavigationAxis.HORIZONTAL,
                drawerLayout = DrawerLayoutMode.HORIZONTAL,
                bottomReachability = true,
                drawerFastScroll = false,
                smartStacks = true,
                longPressMenu = true,
                dockEnabled = true
            )
            LayoutPreset.IOS -> current.copy(
                layoutPreset = preset,
                homeAxis = NavigationAxis.HORIZONTAL,
                drawerLayout = DrawerLayoutMode.CATEGORIZED,
                iosSpringPhysics = true,
                smartStacks = true,
                drawerFastScroll = false,
                longPressMenu = true,
                dockGlassEffect = true
            )
            LayoutPreset.NIAGARA -> current.copy(
                layoutPreset = preset,
                homeAxis = NavigationAxis.VERTICAL,
                drawerLayout = DrawerLayoutMode.VERTICAL,
                drawerFastScroll = true,
                inlineNotifications = true,
                bottomReachability = true,
                longPressMenu = true,
                dockEnabled = false
            )
            LayoutPreset.CUSTOM -> current.copy(layoutPreset = LayoutPreset.CUSTOM)
        }
}
