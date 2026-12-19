package dev.aether.launcher.feature.home

import android.appwidget.AppWidgetHostView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import dev.aether.launcher.core.model.HomeItem
import dev.aether.launcher.data.widgets.LauncherWidgetHost

@Composable
fun WidgetContainer(
    widget: HomeItem.Widget,
    widgetHost: LauncherWidgetHost,
    isEditing: Boolean,
    onResize: (spanX: Int, spanY: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val hostView: AppWidgetHostView? = remember(widget.appWidgetId) {
        widgetHost.createView(widget.appWidgetId)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(20.dp))
            .then(
                if (isEditing) {
                    Modifier.border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(20.dp))
                } else Modifier
            )
    ) {
        if (hostView != null) {
            AndroidView(
                factory = { hostView },
                modifier = Modifier.fillMaxSize()
            )
        }

        if (isEditing) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = { onResize((widget.spanX - 1).coerceAtLeast(1), widget.spanY) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Shrink widget width")
                }
                IconButton(
                    onClick = { onResize((widget.spanX + 1).coerceAtMost(6), widget.spanY) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Expand widget width")
                }
            }
        }
    }
}

@Composable
fun WidgetStackContainer(
    widgets: List<HomeItem.Widget>,
    widgetHost: LauncherWidgetHost,
    isEditing: Boolean,
    onResize: (widgetId: Long, spanX: Int, spanY: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (widgets.isEmpty()) return
    val pagerState = rememberPagerState(pageCount = { widgets.size })

    Column(modifier = modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { page ->
            val current = widgets[page]
            WidgetContainer(
                widget = current,
                widgetHost = widgetHost,
                isEditing = isEditing,
                onResize = { sx, sy -> onResize(current.id, sx, sy) }
            )
        }

        if (widgets.size > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                repeat(widgets.size) { index ->
                    val selected = index == pagerState.currentPage
                    Box(
                        modifier = Modifier
                            .size(if (selected) 6.dp else 4.dp)
                            .clip(CircleShape)
                            .background(if (selected) Color.White else Color.White.copy(alpha = 0.4f))
                    )
                }
            }
        }
    }
}