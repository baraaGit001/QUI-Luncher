package dev.aether.launcher.feature.home

import dev.aether.launcher.core.model.LayoutEngineConfig
import dev.aether.launcher.core.model.LayoutPreset
import dev.aether.launcher.core.model.NavigationAxis

object PresetResolver {
    fun apply(preset: LayoutPreset, current: LayoutEngineConfig): LayoutEngineConfig =
        when (preset) {
            LayoutPreset.ONE_UI_GRID -> current.copy(
                preset = preset,
                homeAxis = NavigationAxis.HORIZONTAL,
                drawerAxis = NavigationAxis.HORIZONTAL,
                enableBottomReachability = true,
                enableWaveScrubber = false,
                enableSmartStacks = true,
                enableLongPressMenu = true
            )
            LayoutPreset.IOS_FLUID -> current.copy(
                preset = preset,
                homeAxis = NavigationAxis.HORIZONTAL,
                drawerAxis = NavigationAxis.HORIZONTAL,
                enableIosSpringPhysics = true,
                enableSmartStacks = true,
                enableWaveScrubber = false,
                enableLongPressMenu = true
            )
            LayoutPreset.NIAGARA_LIST -> current.copy(
                preset = preset,
                homeAxis = NavigationAxis.VERTICAL,
                drawerAxis = NavigationAxis.VERTICAL,
                enableWaveScrubber = true,
                enableInlineNotifications = true,
                enableBottomReachability = true,
                enableLongPressMenu = true
            )
            LayoutPreset.CUSTOM_MIX -> current.copy(preset = LayoutPreset.CUSTOM_MIX)
        }
}
