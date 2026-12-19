package dev.aether.launcher.feature.home

import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.aether.launcher.core.model.AppEntry
import dev.aether.launcher.core.model.AppKey
import dev.aether.launcher.core.model.HomeItem
import dev.aether.launcher.core.model.LauncherSettings
import dev.aether.launcher.core.ui.AppIconView

@Composable
fun HomeScreen(
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = state.settings
    val realPageCount = state.homePages.size.coerceAtLeast(1)

    val useInfinite = settings.infiniteScroll && realPageCount > 1
    val pagerCount = if (useInfinite) Int.MAX_VALUE else realPageCount
    val startPage = if (useInfinite) (Int.MAX_VALUE / 2) - ((Int.MAX_VALUE / 2) % realPageCount) else 0
    val pagerState = rememberPagerState(initialPage = startPage, pageCount = { pagerCount })

    var swipeDelta by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { swipeDelta = 0f },
                    onVerticalDrag = { _, dragAmount -> swipeDelta += dragAmount },
                    onDragEnd = {
                        if (swipeDelta < -120f) onOpenDrawer()
                        swipeDelta = 0f
                    }
                )
            }
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { virtualPage ->
            val pageIndex = if (useInfinite) virtualPage % realPageCount else virtualPage
            val pageOffset = (pagerState.currentPage - virtualPage) + pagerState.currentPageOffsetFraction
            HomeGridPage(
                items = state.homePages.getOrNull(pageIndex).orEmpty(),
                settings = settings,
                loadIcon = viewModel::loadIcon,
                onAppClick = { viewModel.onIntent(HomeIntent.LaunchApp(it)) },
                modifier = Modifier
                    .fillMaxSize()
                    .pageTransition(settings.pageTransition, pageOffset)
            )
        }

        if (settings.dockEnabled) {
            DockBar(
                dockPages = state.dockPages,
                settings = settings,
                loadIcon = viewModel::loadIcon,
                onAppClick = { viewModel.onIntent(HomeIntent.LaunchApp(it)) }
            )
        }
    }
}

@Composable
private fun HomeGridPage(
    items: List<HomeItem>,
    settings: LauncherSettings,
    loadIcon: suspend (AppKey) -> ImageBitmap?,
    onAppClick: (AppEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val grid = remember(items) {
        items.associateBy { it.row to it.column }
    }

    Column(
        modifier = modifier.padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        repeat(settings.homeRows) { row ->
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(settings.homeColumns) { col ->
                    val item = grid[row to col]
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        if (item is HomeItem.AppShortcut) {
                            var icon by remember(item.app.key.stableId) { mutableStateOf<ImageBitmap?>(null) }
                            LaunchedEffect(item.app.key.stableId) { icon = loadIcon(item.app.key) }
                            AppIconView(
                                app = item.app,
                                icon = icon,
                                iconSize = settings.iconSizeDp.dp,
                                iconShape = settings.iconShape,
                                badgeStyle = settings.badgeStyle,
                                showLabel = settings.showHomeLabels,
                                onClick = { onAppClick(item.app) }
                            )
                        }
                    }
                }
            }
        }
    }
}