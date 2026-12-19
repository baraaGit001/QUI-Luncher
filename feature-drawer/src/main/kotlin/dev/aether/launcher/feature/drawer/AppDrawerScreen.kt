package dev.aether.launcher.feature.drawer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.aether.launcher.core.model.AppEntry
import dev.aether.launcher.core.model.AppKey
import dev.aether.launcher.core.model.DrawerLayoutMode
import dev.aether.launcher.core.model.LauncherSettings
import dev.aether.launcher.core.ui.AppIconView
import kotlinx.coroutines.launch

@Composable
fun AppDrawerScreen(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DrawerViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = state.settings
    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.94f))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = state.query,
                onValueChange = { viewModel.onIntent(DrawerIntent.QueryChanged(it)) },
                placeholder = { Text("Search apps...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onIntent(DrawerIntent.QueryChanged("")) }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.extraLarge,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = {
                    val next = when (settings.drawerLayout) {
                        DrawerLayoutMode.VERTICAL -> DrawerLayoutMode.HORIZONTAL
                        DrawerLayoutMode.HORIZONTAL -> DrawerLayoutMode.CATEGORIZED
                        DrawerLayoutMode.CATEGORIZED -> DrawerLayoutMode.VERTICAL
                    }
                    viewModel.onIntent(DrawerIntent.LayoutChanged(next))
                }
            ) {
                val icon = when (settings.drawerLayout) {
                    DrawerLayoutMode.VERTICAL -> Icons.Rounded.GridView
                    DrawerLayoutMode.HORIZONTAL -> Icons.Rounded.ViewCarousel
                    DrawerLayoutMode.CATEGORIZED -> Icons.Rounded.ViewList
                }
                Icon(icon, contentDescription = "Switch drawer layout")
            }
        }

        if (settings.drawerLayout == DrawerLayoutMode.CATEGORIZED && state.query.isBlank()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                item {
                    FilterChip(
                        selected = state.selectedCategory == null,
                        onClick = { viewModel.onIntent(DrawerIntent.CategorySelected(null)) },
                        label = { Text("All") }
                    )
                }
                items(state.categorized.keys.toList()) { category ->
                    FilterChip(
                        selected = state.selectedCategory == category,
                        onClick = { viewModel.onIntent(DrawerIntent.CategorySelected(category)) },
                        label = { Text(category.label) }
                    )
                }
            }
        }

        when (settings.drawerLayout) {
            DrawerLayoutMode.HORIZONTAL -> HorizontalPagedDrawer(
                apps = state.apps,
                settings = settings,
                loadIcon = viewModel::loadIcon,
                onAppClick = {
                    viewModel.onIntent(DrawerIntent.LaunchApp(it))
                    onDismiss()
                },
                modifier = Modifier.weight(1f)
            )
            DrawerLayoutMode.VERTICAL, DrawerLayoutMode.CATEGORIZED -> Box(
                modifier = Modifier.weight(1f)
            ) {
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(settings.drawerColumns),
                    contentPadding = PaddingValues(start = 12.dp, end = 28.dp, top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(state.apps, key = { it.key.stableId }) { app ->
                        DrawerAppItem(
                            app = app,
                            settings = settings,
                            loadIcon = viewModel::loadIcon,
                            onClick = {
                                viewModel.onIntent(DrawerIntent.LaunchApp(app))
                                onDismiss()
                            }
                        )
                    }
                }

                if (settings.drawerFastScroll && state.query.isBlank()) {
                    AlphabetFastScroller(
                        letters = state.alphabet,
                        onLetterSelected = { letter ->
                            val target = state.apps.indexOfFirst { it.initial == letter }
                            if (target >= 0) {
                                scope.launch { gridState.scrollToItem(target) }
                            }
                        },
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .fillMaxHeight()
                            .padding(end = 2.dp, top = 16.dp, bottom = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HorizontalPagedDrawer(
    apps: List<AppEntry>,
    settings: LauncherSettings,
    loadIcon: suspend (AppKey) -> ImageBitmap?,
    onAppClick: (AppEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val pageSize = (settings.drawerColumns * 5).coerceAtLeast(1)
    val pages = remember(apps, pageSize) { apps.chunked(pageSize).ifEmpty { listOf(emptyList()) } }
    val pagerState = rememberPagerState(pageCount = { pages.size })

    HorizontalPager(state = pagerState, modifier = modifier.fillMaxWidth()) { page ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(settings.drawerColumns),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(pages[page], key = { it.key.stableId }) { app ->
                DrawerAppItem(
                    app = app,
                    settings = settings,
                    loadIcon = loadIcon,
                    onClick = { onAppClick(app) }
                )
            }
        }
    }
}

@Composable
private fun DrawerAppItem(
    app: AppEntry,
    settings: LauncherSettings,
    loadIcon: suspend (AppKey) -> ImageBitmap?,
    onClick: () -> Unit
) {
    var icon by remember(app.key.stableId) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(app.key.stableId) { icon = loadIcon(app.key) }
    AppIconView(
        app = app,
        icon = icon,
        iconSize = settings.iconSizeDp.dp,
        iconShape = settings.iconShape,
        badgeStyle = settings.badgeStyle,
        showLabel = true,
        labelColor = MaterialTheme.colorScheme.onSurface,
        onClick = onClick
    )
}