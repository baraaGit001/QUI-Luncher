package dev.aether.launcher.plugins

import dev.aether.launcher.core.theme.ShareableTheme

sealed interface PluginCapability {
    data object Widget : PluginCapability
    data object Theme : PluginCapability
    data object Gesture : PluginCapability
}

interface AetherPlugin {
    val pluginId: String
    val displayName: String
    val version: String
    val capabilities: Set<PluginCapability>
}

interface ThemePlugin : AetherPlugin {
    fun provideThemes(): List<ShareableTheme>
}

interface GesturePlugin : AetherPlugin {
    val actionId: String
    val actionLabel: String
    fun onTrigger()
}

interface WidgetPlugin : AetherPlugin {
    val widgetId: String
    val widgetLabel: String
    fun onRefresh()
}

class PluginRegistry {
    private val plugins = linkedMapOf<String, AetherPlugin>()

    fun register(plugin: AetherPlugin) {
        plugins[plugin.pluginId] = plugin
    }

    fun unregister(pluginId: String) {
        plugins.remove(pluginId)
    }

    fun all(): List<AetherPlugin> = plugins.values.toList()
    fun themes(): List<ShareableTheme> = plugins.values.filterIsInstance<ThemePlugin>().flatMap { it.provideThemes() }
    fun gestures(): List<GesturePlugin> = plugins.values.filterIsInstance<GesturePlugin>()
    fun widgets(): List<WidgetPlugin> = plugins.values.filterIsInstance<WidgetPlugin>()
}