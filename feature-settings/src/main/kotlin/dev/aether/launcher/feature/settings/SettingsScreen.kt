package dev.aether.launcher.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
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
import dev.aether.launcher.core.model.DrawerLayoutMode
import dev.aether.launcher.core.model.LauncherSettings
import dev.aether.launcher.core.theme.toComposeShape

private data class SettingItem(
    val id: String,
    val title: String,
    val keywords: String,
    val content: @Composable () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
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
            id = "grid_columns",
            title = "Home Grid Columns",
            keywords = "home grid columns layout rows icons",
            content = {
                Column {
                    Text("Columns: ${settings.homeColumns}", style = MaterialTheme.typography.bodyMedium)
                    Slider(
                        value = settings.homeColumns.toFloat(),
                        onValueChange = { viewModel.updateGrid(it.toInt(), settings.homeRows) },
                        valueRange = 3f..8f,
                        steps = 4
                    )
                }
            }
        ),
        SettingItem(
            id = "grid_rows",
            title = "Home Grid Rows",
            keywords = "home grid rows height density",
            content = {
                Column {
                    Text("Rows: ${settings.homeRows}", style = MaterialTheme.typography.bodyMedium)
                    Slider(
                        value = settings.homeRows.toFloat(),
                        onValueChange = { viewModel.updateGrid(settings.homeColumns, it.toInt()) },
                        valueRange = 3f..10f,
                        steps = 6
                    )
                }
            }
        ),
        SettingItem(
            id = "drawer_layout",
            title = "App Drawer Layout",
            keywords = "drawer layout vertical horizontal categorized tabs",
            content = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DrawerLayoutMode.entries.forEach { mode ->
                        FilterChip(
                            selected = settings.drawerLayout == mode,
                            onClick = { viewModel.updateDrawerLayout(mode) },
                            label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }
            }
        )
    )

    val filtered = if (q.isEmpty()) {
        allItems
    } else {
        allItems.filter { it.title.lowercase().contains(q) || it.keywords.contains(q) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Aether Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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

            item {
                LivePreviewCard(settings = settings)
            }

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