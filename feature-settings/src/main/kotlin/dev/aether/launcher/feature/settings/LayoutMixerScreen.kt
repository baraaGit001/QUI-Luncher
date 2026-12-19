package dev.aether.launcher.feature.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.aether.launcher.core.model.FontCatalog
import dev.aether.launcher.core.model.LayoutEngineConfig
import dev.aether.launcher.core.model.LayoutPreset
import dev.aether.launcher.core.model.NavigationAxis

@Composable
fun LayoutMixerScreen(
    config: LayoutEngineConfig,
    onUpdate: (LayoutEngineConfig) -> Unit,
    onPresetSelect: (LayoutPreset) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Text("Layout Preset", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    LayoutPreset.ONE_UI_GRID to "One UI",
                    LayoutPreset.IOS_FLUID to "iOS",
                    LayoutPreset.NIAGARA_LIST to "Niagara",
                    LayoutPreset.CUSTOM_MIX to "Mix"
                ).forEach { (preset, label) ->
                    FilterChip(
                        selected = config.preset == preset,
                        onClick = { onPresetSelect(preset) },
                        label = { Text(label) }
                    )
                }
            }
        }
        item {
            HorizontalDivider()
            ToggleRow("Enable Second Page", config.enableSecondPage) {
                onUpdate(config.copy(enableSecondPage = it, preset = LayoutPreset.CUSTOM_MIX))
            }
            ToggleRow("Horizontal Home Paging", config.homeAxis == NavigationAxis.HORIZONTAL) {
                onUpdate(config.copy(homeAxis = if (it) NavigationAxis.HORIZONTAL else NavigationAxis.VERTICAL, preset = LayoutPreset.CUSTOM_MIX))
            }
            ToggleRow("Horizontal App Drawer", config.drawerAxis == NavigationAxis.HORIZONTAL) {
                onUpdate(config.copy(drawerAxis = if (it) NavigationAxis.HORIZONTAL else NavigationAxis.VERTICAL, preset = LayoutPreset.CUSTOM_MIX))
            }
            ToggleRow("Wave Alphabet Scrubber", config.enableWaveScrubber) {
                onUpdate(config.copy(enableWaveScrubber = it, preset = LayoutPreset.CUSTOM_MIX))
            }
            ToggleRow("Inline Notifications", config.enableInlineNotifications) {
                onUpdate(config.copy(enableInlineNotifications = it, preset = LayoutPreset.CUSTOM_MIX))
            }
            ToggleRow("iOS Spring Physics", config.enableIosSpringPhysics) {
                onUpdate(config.copy(enableIosSpringPhysics = it, preset = LayoutPreset.CUSTOM_MIX))
            }
            ToggleRow("Smart Widget Stacks", config.enableSmartStacks) {
                onUpdate(config.copy(enableSmartStacks = it, preset = LayoutPreset.CUSTOM_MIX))
            }
            ToggleRow("Long-Press Popup Menu", config.enableLongPressMenu) {
                onUpdate(config.copy(enableLongPressMenu = it, preset = LayoutPreset.CUSTOM_MIX))
            }
            ToggleRow("Bottom Reachability", config.enableBottomReachability) {
                onUpdate(config.copy(enableBottomReachability = it, preset = LayoutPreset.CUSTOM_MIX))
            }
            ToggleRow("Universal Search", config.enableUniversalSearch) {
                onUpdate(config.copy(enableUniversalSearch = it, preset = LayoutPreset.CUSTOM_MIX))
            }
        }
        item {
            HorizontalDivider()
            Text("Launcher Font", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
        }
        items(FontCatalog.all, key = { it.id }) { font ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onUpdate(config.copy(fontFamilyId = font.id)) }
                    .padding(vertical = 10.dp)
            ) {
                RadioButton(selected = config.fontFamilyId == font.id, onClick = { onUpdate(config.copy(fontFamilyId = font.id)) })
                Column(Modifier.padding(start = 8.dp)) {
                    Text(font.displayName, style = MaterialTheme.typography.bodyLarge)
                    Text(font.category + if (font.supportsArabic) " • Arabic" else "", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
