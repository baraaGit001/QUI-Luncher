package dev.aether.launcher.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.aether.launcher.core.model.BadgeStyle
import dev.aether.launcher.core.model.DrawerLayoutMode
import dev.aether.launcher.core.model.FontCatalog
import dev.aether.launcher.core.model.IconShapeType
import dev.aether.launcher.core.model.LauncherSettings
import dev.aether.launcher.core.model.LayoutPreset
import dev.aether.launcher.core.model.NavigationAxis
import dev.aether.launcher.core.model.PageTransition
import dev.aether.launcher.core.model.ThemeMode
import dev.aether.launcher.core.theme.toComposeShape
import kotlin.math.roundToInt

private data class SettingItem(
    val id: String,
    val title: String,
    val keywords: String,
    val content: @Composable () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = state.settings
    val q = state.searchQuery.trim().lowercase()

    val allItems = listOf(
        SettingItem(
            id = "layout_preset",
            title = "Layout Preset",
            keywords = "one ui ios niagara custom mix preset style",
            content = {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        LayoutPreset.ONE_UI to "One UI",
                        LayoutPreset.IOS to "iOS",
                        LayoutPreset.NIAGARA to "Niagara",
                        LayoutPreset.CUSTOM to "Custom"
                    ).forEach { (preset, label) ->
                        FilterChip(
                            selected = settings.layoutPreset == preset,
                            onClick = { viewModel.applyPreset(preset) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        ),
        SettingItem(
            id = "home_axis",
            title = "Home Page Navigation",
            keywords = "horizontal vertical swipe scroll page axis flip cards",
            content = {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = settings.homeAxis == NavigationAxis.HORIZONTAL,
                        onClick = { viewModel.updateHomeAxis(NavigationAxis.HORIZONTAL) },
                        label = { Text("Horizontal") }
                    )
                    FilterChip(
                        selected = settings.homeAxis == NavigationAxis.VERTICAL,
                        onClick = { viewModel.updateHomeAxis(NavigationAxis.VERTICAL) },
                        label = { Text("Vertical") }
                    )
                }
            }
        ),
        SettingItem(
            id = "second_page",
            title = "Second Page",
            keywords = "second page extra home enable disable",
            content = {
                ToggleRow(
                    label = "Enable Second Page",
                    checked = settings.enableSecondPage,
                    onChange = viewModel::updateSecondPageEnabled
                )
            }
        ),
        SettingItem(
            id = "home_grid",
            title = "Home Grid (${settings.homeColumns} x ${settings.homeRows})",
            keywords = "grid columns rows density home layout labels infinite scroll",
            content = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Columns: ${settings.homeColumns}", style = MaterialTheme.typography.bodySmall)
                    Slider(
                        value = settings.homeColumns.toFloat(),
                        onValueChange = { viewModel.updateGrid(it.roundToInt(), settings.homeRows) },
                        valueRange = 3f..8f,
                        steps = 4
                    )
                    Text("Rows: ${settings.homeRows}", style = MaterialTheme.typography.bodySmall)
                    Slider(
                        value = settings.homeRows.toFloat(),
                        onValueChange = { viewModel.updateGrid(settings.homeColumns, it.roundToInt()) },
                        valueRange = 3f..10f,
                        steps = 6
                    )
                    ToggleRow("Show Home Labels", settings.showHomeLabels) { v ->
                        viewModel.updateSettings { it.copy(showHomeLabels = v) }
                    }
                    ToggleRow("Infinite Scroll", settings.infiniteScroll) { v ->
                        viewModel.updateSettings { it.copy(infiniteScroll = v) }
                    }
                }
            }
        ),
        SettingItem(
            id = "page_transition",
            title = "Page Transition",
            keywords = "animation slide depth cube fade transition",
            content = {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PageTransition.entries.forEach { t ->
                        FilterChip(
                            selected = settings.pageTransition == t,
                            onClick = { viewModel.updateSettings { it.copy(pageTransition = t) } },
                            label = { Text(t.name.lowercase().replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }
            }
        ),
        SettingItem(
            id = "dock",
            title = "Dock",
            keywords = "dock glass blur bottom bar",
            content = {
                Column {
                    ToggleRow("Enable Dock", settings.dockEnabled) { v ->
                        viewModel.updateSettings { it.copy(dockEnabled = v) }
                    }
                    ToggleRow("Dock Glass Effect", settings.dockGlassEffect) { v ->
                        viewModel.updateSettings { it.copy(dockGlassEffect = v) }
                    }
                }
            }
        ),
        SettingItem(
            id = "drawer",
            title = "App Drawer",
            keywords = "drawer vertical horizontal categorized columns fast scroll fuzzy search",
            content = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DrawerLayoutMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.drawerLayout == mode,
                                onClick = { viewModel.updateDrawerLayout(mode) },
                                label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }
                    Text("Columns: ${settings.drawerColumns}", style = MaterialTheme.typography.bodySmall)
                    Slider(
                        value = settings.drawerColumns.toFloat(),
                        onValueChange = { c ->
                            viewModel.updateSettings { it.copy(drawerColumns = c.roundToInt().coerceIn(3, 7)) }
                        },
                        valueRange = 3f..7f,
                        steps = 3
                    )
                    ToggleRow("Alphabet Fast Scrubber", settings.drawerFastScroll) { v ->
                        viewModel.updateSettings { it.copy(drawerFastScroll = v) }
                    }
                    ToggleRow("Fuzzy Search", settings.drawerFuzzySearch) { v ->
                        viewModel.updateSettings { it.copy(drawerFuzzySearch = v) }
                    }
                }
            }
        ),
        SettingItem(
            id = "icons",
            title = "Icons & Badges",
            keywords = "icon shape size circle squircle teardrop rounded badge dot count",
            content = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconShapeType.entries.forEach { shape ->
                            FilterChip(
                                selected = settings.iconShape == shape,
                                onClick = { viewModel.updateSettings { it.copy(iconShape = shape) } },
                                label = { Text(shape.name.lowercase().replace("_", " ").replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }
                    Text("Icon Pack", style = MaterialTheme.typography.bodySmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = settings.iconPackPackage.isBlank(),
                            onClick = { viewModel.applyIconPack("") },
                            label = { Text("Default") }
                        )
                        state.installedIconPacks.forEach { pack ->
                            FilterChip(
                                selected = settings.iconPackPackage == pack.packageName,
                                onClick = { viewModel.applyIconPack(pack.packageName) },
                                label = { Text(pack.label) }
                            )
                        }
                    }
                    Text("Icon Size: ${settings.iconSizeDp.roundToInt()} dp", style = MaterialTheme.typography.bodySmall)
                    Slider(
                        value = settings.iconSizeDp,
                        onValueChange = { sz -> viewModel.updateSettings { it.copy(iconSizeDp = sz.coerceIn(36f, 76f)) } },
                        valueRange = 36f..76f
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BadgeStyle.entries.forEach { style ->
                            FilterChip(
                                selected = settings.badgeStyle == style,
                                onClick = { viewModel.updateSettings { it.copy(badgeStyle = style) } },
                                label = { Text(style.name.lowercase().replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }
                }
            }
        ),
        SettingItem(
            id = "theme",
            title = "Theme",
            keywords = "theme dark light amoled system dynamic color material you",
            content = {
                Column {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.themeMode == mode,
                                onClick = { viewModel.updateTheme(mode, settings.dynamicColor, settings.accentColorArgb) },
                                label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }
                    ToggleRow("Dynamic Color (Material You)", settings.dynamicColor) { v ->
                        viewModel.updateTheme(settings.themeMode, v, settings.accentColorArgb)
                    }
                }
            }
        ),
        SettingItem(
            id = "fonts",
            title = "Typography & Fonts",
            keywords = "font typography outfit inter changa arabic geist jetbrains",
            content = {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FontCatalog.all.forEach { font ->
                        FilterChip(
                            selected = settings.fontFamilyId == font.id,
                            onClick = { viewModel.updateFont(font.id) },
                            label = {
                                Text(if (font.supportsArabic) "${font.displayName} • AR" else font.displayName)
                            }
                        )
                    }
                }
            }
        ),
        SettingItem(
            id = "interaction",
            title = "Interaction & Feel",
            keywords = "spring physics ios long press popup notifications reachability widgets haptics search",
            content = {
                Column {
                    ToggleRow("iOS Spring Physics", settings.iosSpringPhysics) { v ->
                        viewModel.updateSettings { it.copy(iosSpringPhysics = v) }
                    }
                    ToggleRow("Long-Press Popup Menu", settings.longPressMenu) { v ->
                        viewModel.updateSettings { it.copy(longPressMenu = v) }
                    }
                    ToggleRow("Inline Notifications", settings.inlineNotifications) { v ->
                        viewModel.updateSettings { it.copy(inlineNotifications = v) }
                    }
                    ToggleRow("Bottom Reachability", settings.bottomReachability) { v ->
                        viewModel.updateSettings { it.copy(bottomReachability = v) }
                    }
                    ToggleRow("Smart Widget Stacks", settings.smartStacks) { v ->
                        viewModel.updateSettings { it.copy(smartStacks = v) }
                    }
                    ToggleRow("Universal Search", settings.universalSearch) { v ->
                        viewModel.updateSettings { it.copy(universalSearch = v) }
                    }
                    ToggleRow("Haptic Feedback", settings.hapticsEnabled) { v ->
                        viewModel.updateSettings { it.copy(hapticsEnabled = v) }
                    }
                }
            }
        ),
        SettingItem(
            id = "reset",
            title = "Reset Settings",
            keywords = "reset defaults restore",
            content = {
                OutlinedButton(onClick = viewModel::resetToDefaults) {
                    Text("Reset to Defaults")
                }
            }
        )
    )

    val filtered = if (q.isEmpty()) allItems else allItems.filter {
        it.title.lowercase().contains(q) || it.keywords.contains(q)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("QUI Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            item {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = viewModel::onSearchQueryChanged,
                    placeholder = { Text("Search any setting...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.extraLarge,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item { LivePreviewCard(settings = settings) }
            items(filtered, key = { it.id }) { item ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(item.title, style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(8.dp))
                        item.content()
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun LivePreviewCard(settings: LauncherSettings) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Live Preview", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF1E2230))
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    repeat(settings.homeColumns.coerceAtMost(6)) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(settings.iconShape.toComposeShape())
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.75f))
                        )
                    }
                }
            }
        }
    }
}
