package dev.aether.launcher.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import dev.aether.launcher.core.model.HomePageConfig
import dev.aether.launcher.core.model.LayoutEngineConfig
import dev.aether.launcher.core.model.NavigationAxis

@Composable
fun HybridHomePager(
    config: LayoutEngineConfig,
    modifier: Modifier = Modifier,
    pageContent: @Composable (HomePageConfig) -> Unit
) {
    val pages = remember(config.pages, config.enableSecondPage) {
        config.activePages()
    }
    if (pages.isEmpty()) return

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { pages.size })

    Column(modifier = modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
            if (config.homeAxis == NavigationAxis.HORIZONTAL) {
                HorizontalPager(
                    state = pagerState,
                    beyondViewportPageCount = 1,
                    key = { pages[it].pageId },
                    modifier = Modifier.fillMaxSize()
                ) { index ->
                    pageContent(pages[index])
                }
            } else {
                VerticalPager(
                    state = pagerState,
                    beyondViewportPageCount = 1,
                    key = { pages[it].pageId },
                    modifier = Modifier.fillMaxSize()
                ) { index ->
                    pageContent(pages[index])
                }
            }
        }
        if (pages.size > 1) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(vertical = 8.dp)
            ) {
                repeat(pages.size) { index ->
                    val selected = pagerState.currentPage == index
                    val color = if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f)
                    Box(
                        modifier = Modifier
                            .size(if (selected) 10.dp else 6.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                }
            }
        }
    }
}
