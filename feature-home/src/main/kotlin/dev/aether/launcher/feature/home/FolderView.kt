

package dev.aether.launcher.feature.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import dev.aether.launcher.core.model.AppEntry
import dev.aether.launcher.core.model.AppKey
import dev.aether.launcher.core.model.FolderStyle
import dev.aether.launcher.core.model.HomeItem
import dev.aether.launcher.core.model.LauncherSettings
import dev.aether.launcher.core.theme.toComposeShape
import dev.aether.launcher.core.ui.AppIconView

@Composable
fun FolderIconView(
    folder: HomeItem.Folder,
    settings: LauncherSettings,
    loadIcon: suspend (AppKey) -> ImageBitmap?,
    onAppClick: (AppEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable { expanded = true }
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(settings.iconSizeDp.dp)
                .clip(settings.iconShape.toComposeShape())
                .background(Color.White.copy(alpha = 0.22f))
                .padding(6.dp),
            contentAlignment = Alignment.Center
        ) {
            when (folder.style) {
                FolderStyle.GRID -> FolderGridPreview(folder.items.take(4), loadIcon)
                FolderStyle.STACK -> FolderStackPreview(folder.items.take(3), loadIcon)
                FolderStyle.CAROUSEL -> FolderCarouselPreview(folder.items.take(3), loadIcon)
            }
        }

        if (settings.showHomeLabels) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = folder.title,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }

    if (expanded) {
        FolderExpandedDialog(
            folder = folder,
            settings = settings,
            loadIcon = loadIcon,
            onAppClick = {
                expanded = false
                onAppClick(it)
            },
            onDismiss = { expanded = false }
        )
    }
}

@Composable
private fun FolderGridPreview(
    items: List<AppEntry>,
    loadIcon: suspend (AppKey) -> ImageBitmap?
) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        for (row in 0..1) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                for (col in 0..1) {
                    val app = items.getOrNull(row * 2 + col)
                    if (app != null) {
                        MiniIcon(app, loadIcon, Modifier.size(18.dp))
                    } else {
                        Spacer(modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun FolderStackPreview(
    items: List<AppEntry>,
    loadIcon: suspend (AppKey) -> ImageBitmap?
) {
    Box(contentAlignment = Alignment.Center) {
        items.reversed().forEachIndexed { idx, app ->
            MiniIcon(
                app = app,
                loadIcon = loadIcon,
                modifier = Modifier
                    .size(28.dp)
                    .offset(x = ((idx - 1) * 4).dp, y = ((1 - idx) * 2).dp)
            )
        }
    }
}

@Composable
private fun FolderCarouselPreview(
    items: List<AppEntry>,
    loadIcon: suspend (AppKey) -> ImageBitmap?
) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
        items.forEachIndexed { idx, app ->
            val size = if (idx == 0) 22.dp else 16.dp
            MiniIcon(app, loadIcon, Modifier.size(size))
        }
    }
}

@Composable
private fun MiniIcon(
    app: AppEntry,
    loadIcon: suspend (AppKey) -> ImageBitmap?,
    modifier: Modifier = Modifier
) {
    var icon by remember(app.key.stableId) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(app.key.stableId) { icon = loadIcon(app.key) }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color.White.copy(alpha = 0.25f)),
        contentAlignment = Alignment.Center
    ) {
        if (icon != null) {
            Image(
                bitmap = icon!!,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Composable
private fun FolderExpandedDialog(
    folder: HomeItem.Folder,
    settings: LauncherSettings,
    loadIcon: suspend (AppKey) -> ImageBitmap?,
    onAppClick: (AppEntry) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            tonalElevation = 6.dp,
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = folder.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                if (folder.style == FolderStyle.CAROUSEL) {
                    val pages = remember(folder.items) {
                        folder.items.chunked(9).ifEmpty { listOf(emptyList()) }
                    }
                    val pagerState = rememberPagerState(pageCount = { pages.size })
                    HorizontalPager(state = pagerState, modifier = Modifier.fillMaxWidth()) { page ->
                        FolderItemsGrid(pages[page], settings, loadIcon, onAppClick)
                    }
                } else {
                    FolderItemsGrid(folder.items, settings, loadIcon, onAppClick)
                }
            }
        }
    }
}

@Composable
private fun FolderItemsGrid(
    items: List<AppEntry>,
    settings: LauncherSettings,
    loadIcon: suspend (AppKey) -> ImageBitmap?,
    onAppClick: (AppEntry) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        contentPadding = PaddingValues(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(items, key = { it.key.stableId }) { app ->
            var icon by remember(app.key.stableId) { mutableStateOf<ImageBitmap?>(null) }
            LaunchedEffect(app.key.stableId) { icon = loadIcon(app.key) }
            AppIconView(
                app = app,
                icon = icon,
                iconSize = (settings.iconSizeDp - 4f).coerceAtLeast(40f).dp,
                iconShape = settings.iconShape,
                badgeStyle = settings.badgeStyle,
                showLabel = true,
                labelColor = MaterialTheme.colorScheme.onSurface,
                onClick = { onAppClick(app) }
            )
        }
    }
}