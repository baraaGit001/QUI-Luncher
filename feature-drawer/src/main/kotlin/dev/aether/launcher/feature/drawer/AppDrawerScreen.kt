package dev.aether.launcher.feature.drawer

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.aether.launcher.core.model.AppEntry
import dev.aether.launcher.core.model.AppKey
import dev.aether.launcher.core.model.DrawerLayoutMode
import dev.aether.launcher.core.model.LauncherSettings
import dev.aether.launcher.core.ui.AppActionPopup
import dev.aether.launcher.core.ui.AppIconView
import dev.aether.launcher.core.ui.LocalAppLaunchGate
import dev.aether.launcher.core.ui.LongPressAction
import android.content.pm.ShortcutInfo
import dev.aether.launcher.core.ui.AppShortcutsDialog
import dev.aether.launcher.core.search.SearchResult
import dev.aether.launcher.core.ui.RenameAppDialog
import kotlinx.coroutines.launch

@Composable
fun AppDrawerScreen(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenSettings: () -> Unit = {},
    viewModel: DrawerViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val launchGate = LocalAppLaunchGate.current
    val settings = state.settings
    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    var renameTarget by remember { mutableStateOf<AppEntry?>(null) }
    var shortcutsTarget by remember { mutableStateOf<Pair<AppEntry, List<ShortcutInfo>>?>(null) }

    renameTarget?.let { target ->
        RenameAppDialog(
            app = target,
            onDismiss = { renameTarget = null },
            onConfirm = { newLabel -> viewModel.onIntent(DrawerIntent.RenameApp(target, newLabel)) }
        )
    }
    shortcutsTarget?.let { (target, shortcuts) ->
        AppShortcutsDialog(
            app = target,
            shortcuts = shortcuts,
            onDismiss = { shortcutsTarget = null },
            onShortcutClick = { info -> viewModel.onIntent(DrawerIntent.LaunchShortcut(info)) }
        )
    }

    val handleLongPressAction: (AppEntry, LongPressAction) -> Unit = { app, action ->
        when (action) {
            LongPressAction.APP_INFO -> {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", app.packageName, null)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }
            LongPressAction.UNINSTALL -> {
                val intent = Intent(Intent.ACTION_DELETE).apply {
                    data = Uri.fromParts("package", app.packageName, null)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }
            LongPressAction.HIDE_APP -> viewModel.onIntent(DrawerIntent.ToggleHideApp(app))
            LongPressAction.LOCK_APP -> viewModel.onIntent(DrawerIntent.ToggleLockApp(app))
            LongPressAction.EDIT_ICON_LABEL -> renameTarget = app
            LongPressAction.APP_SHORTCUTS -> shortcutsTarget = app to viewModel.getShortcuts(app)
            else -> Unit
        }
    }

    val onLongPressHaptic: () -> Unit = {
        if (settings.hapticsEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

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

        val quickResults = state.searchResults.filterNot { it is SearchResult.AppItem }
        if (state.query.isNotBlank() && quickResults.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickResults.take(5).forEach { result ->
                    when (result) {
                        is SearchResult.Calculation -> {
                            val formatted = if (result.result % 1.0 == 0.0) {
                                result.result.toLong().toString()
                            } else {
                                "%.6f".format(result.result).trimEnd('0').trimEnd('.')
                            }
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Rounded.Calculate, contentDescription = null)
                                    Text(
                                        text = "${result.expression} = $formatted",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                        is SearchResult.UnitConversion -> {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Rounded.SwapHoriz, contentDescription = null)
                                    Text(
                                        text = result.formatted,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                        is SearchResult.SettingShortcut -> {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onOpenSettings()
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Rounded.Settings, contentDescription = null)
                                    Text(
                                        text = result.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        is SearchResult.WebSearch -> {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(result.url)).apply {
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                        context.startActivity(intent)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Rounded.Public, contentDescription = null)
                                    Text(
                                        text = "Search web for ${result.query}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        is SearchResult.AppItem -> Unit
                    }
                }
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
                    launchGate(it) {
                        viewModel.onIntent(DrawerIntent.LaunchApp(it))
                        onDismiss()
                    }
                },
                onLongPressHaptic = onLongPressHaptic,
                onLongPressAction = handleLongPressAction,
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
                                launchGate(app) {
                                    viewModel.onIntent(DrawerIntent.LaunchApp(app))
                                    onDismiss()
                                }
                            },
                            onLongPressHaptic = onLongPressHaptic,
                            onLongPressAction = { action -> handleLongPressAction(app, action) }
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
    onLongPressHaptic: () -> Unit,
    onLongPressAction: (AppEntry, LongPressAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val perPage = (settings.drawerColumns * 5).coerceAtLeast(1)
    val pages = remember(apps, perPage) { apps.chunked(perPage) }
    val pagerState = rememberPagerState(pageCount = { pages.size.coerceAtLeast(1) })

    HorizontalPager(
        state = pagerState,
        beyondViewportPageCount = 1,
        modifier = modifier.fillMaxWidth()
    ) { pageIndex ->
        val pageApps = pages.getOrElse(pageIndex) { emptyList() }
        LazyVerticalGrid(
            columns = GridCells.Fixed(settings.drawerColumns),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(pageApps, key = { it.key.stableId }) { app ->
                DrawerAppItem(
                    app = app,
                    settings = settings,
                    loadIcon = loadIcon,
                    onClick = { onAppClick(app) },
                    onLongPressHaptic = onLongPressHaptic,
                    onLongPressAction = { action -> onLongPressAction(app, action) }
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
    onClick: () -> Unit,
    onLongPressHaptic: () -> Unit,
    onLongPressAction: (LongPressAction) -> Unit
) {
    var icon by remember(app.key.stableId) { mutableStateOf<ImageBitmap?>(null) }
    var menuExpanded by remember { mutableStateOf(false) }
    LaunchedEffect(app.key.stableId) { icon = loadIcon(app.key) }

    Box(contentAlignment = Alignment.Center) {
        AppIconView(
            app = app,
            icon = icon,
            iconSize = settings.iconSizeDp.dp,
            iconShape = settings.iconShape,
            badgeStyle = settings.badgeStyle,
            showLabel = true,
            labelColor = MaterialTheme.colorScheme.onSurface,
            onClick = onClick,
            onLongClick = if (settings.longPressMenu) {
                {
                    onLongPressHaptic()
                    menuExpanded = true
                }
            } else null
        )
        AppActionPopup(
            expanded = settings.longPressMenu && menuExpanded,
            app = app,
            onDismiss = { menuExpanded = false },
            onAction = onLongPressAction,
            showRemoveFromHome = false
        )
    }
}
