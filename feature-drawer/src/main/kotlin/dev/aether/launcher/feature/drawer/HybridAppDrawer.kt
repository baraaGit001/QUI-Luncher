package dev.aether.launcher.feature.drawer

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.aether.launcher.core.model.AppEntry
import dev.aether.launcher.core.model.LayoutEngineConfig
import dev.aether.launcher.core.model.LongPressAction
import dev.aether.launcher.core.model.NavigationAxis
import dev.aether.launcher.core.ui.AppActionPopup
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HybridAppDrawer(
    apps: List<AppEntry>,
    config: LayoutEngineConfig,
    onLaunch: (AppEntry) -> Unit,
    onAppAction: (AppEntry, LongPressAction) -> Unit,
    modifier: Modifier = Modifier,
    columns: Int = 4,
    rowsPerPage: Int = 5
) {
    var menuApp by remember { mutableStateOf<AppEntry?>(null) }
    val scope = rememberCoroutineScope()
    val sorted = remember(apps) { apps.sortedBy { it.displayLabel.lowercase() } }

    Box(modifier = modifier.fillMaxSize()) {
        if (config.drawerAxis == NavigationAxis.HORIZONTAL) {
            val perPage = (columns * rowsPerPage).coerceAtLeast(1)
            val pages = remember(sorted, perPage) { sorted.chunked(perPage) }
            val pager = rememberPagerState(pageCount = { pages.size.coerceAtLeast(1) })
            Column(modifier = Modifier.fillMaxSize()) {
                HorizontalPager(
                    state = pager,
                    beyondViewportPageCount = 1,
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) { pageIndex ->
                    val pageApps = pages.getOrElse(pageIndex) { emptyList() }
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize().padding(16.dp)
                    ) {
                        pageApps.chunked(columns).forEach { rowApps ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                rowApps.forEach { app ->
                                    DrawerAppCell(
                                        app = app,
                                        menuExpanded = config.enableLongPressMenu && menuApp?.key?.stableId == app.key.stableId,
                                        onClick = { onLaunch(app) },
                                        onLongClick = { if (config.enableLongPressMenu) menuApp = app },
                                        onDismissMenu = { menuApp = null },
                                        onAction = { onAppAction(app, it) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat((columns - rowApps.size).coerceAtLeast(0)) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
                if (pages.size > 1) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 12.dp)
                    ) {
                        repeat(pages.size) { i ->
                            val sel = pager.currentPage == i
                            Box(
                                Modifier.size(if (sel) 8.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(0.25f))
                            )
                        }
                    }
                }
            }
        } else {
            val listState = rememberLazyListState()
            Row(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f).fillMaxHeight()
                ) {
                    items(sorted, key = { it.key.stableId }) { app ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .combinedClickable(
                                    onClick = { onLaunch(app) },
                                    onLongClick = { if (config.enableLongPressMenu) menuApp = app }
                                )
                                .padding(horizontal = 12.dp, vertical = 12.dp)
                        ) {
                            Text(app.displayLabel, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            AppActionPopup(
                                expanded = config.enableLongPressMenu && menuApp?.key?.stableId == app.key.stableId,
                                app = app,
                                onDismiss = { menuApp = null },
                                onAction = { onAppAction(app, it) },
                                showRemoveFromHome = false
                            )
                        }
                    }
                }
                if (config.enableWaveScrubber) {
                    WaveAlphabetScrubber(
                        onLetterSelected = { ch ->
                            val idx = sorted.indexOfFirst { it.initial == ch }
                            if (idx >= 0) scope.launch { listState.scrollToItem(idx) }
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerAppCell(
    app: AppEntry,
    menuExpanded: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onDismissMenu: () -> Unit,
    onAction: (LongPressAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(vertical = 8.dp, horizontal = 4.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.primaryContainer)
        ) {
            Text(app.initial.toString(), style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.height(6.dp))
        Text(app.displayLabel, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        AppActionPopup(
            expanded = menuExpanded,
            app = app,
            onDismiss = onDismissMenu,
            onAction = onAction,
            showRemoveFromHome = false
        )
    }
}
