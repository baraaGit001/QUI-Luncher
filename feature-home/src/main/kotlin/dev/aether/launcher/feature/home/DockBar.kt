package dev.aether.launcher.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.dp
import dev.aether.launcher.core.model.AppEntry
import dev.aether.launcher.core.model.AppKey
import dev.aether.launcher.core.model.HomeItem
import dev.aether.launcher.core.model.LauncherSettings
import dev.aether.launcher.core.ui.AppIconView

@Composable
fun DockBar(
    dockPages: List<List<HomeItem>>,
    settings: LauncherSettings,
    loadIcon: suspend (AppKey) -> ImageBitmap?,
    onAppClick: (AppEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val pageCount = dockPages.size.coerceAtLeast(1)
    val pagerState = rememberPagerState(pageCount = { pageCount })

    val surfaceColor = if (settings.dockGlassEffect) {
        Color.White.copy(alpha = 0.16f)
    } else {
        Color.Black.copy(alpha = 0.45f)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (pageCount > 1) {
            Row(
                modifier = Modifier.padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(pageCount) { index ->
                    val selected = index == pagerState.currentPage
                    Box(
                        modifier = Modifier
                            .size(if (selected) 7.dp else 5.dp)
                            .clip(CircleShape)
                            .background(if (selected) Color.White else Color.White.copy(alpha = 0.4f))
                    )
                }
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(surfaceColor)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) { page ->
            val items = dockPages.getOrNull(page).orEmpty()
            val byCol = items.associateBy { it.column }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(settings.dockColumns) { col ->
                    val item = byCol[col]
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        if (item is HomeItem.AppShortcut) {
                            var icon by remember(item.app.key.stableId) { mutableStateOf<ImageBitmap?>(null) }
                            LaunchedEffect(item.app.key.stableId) { icon = loadIcon(item.app.key) }
                            AppIconView(
                                app = item.app,
                                icon = icon,
                                iconSize = (settings.iconSizeDp - 4f).coerceAtLeast(40f).dp,
                                iconShape = settings.iconShape,
                                badgeStyle = settings.badgeStyle,
                                showLabel = false,
                                onClick = { onAppClick(item.app) }
                            )
                        }
                    }
                }
            }
        }
    }
}