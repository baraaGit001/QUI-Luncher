package dev.aether.launcher.feature.home

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import dev.aether.launcher.core.ui.LocalAppLaunchGate
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.aether.launcher.core.model.AppEntry
import dev.aether.launcher.core.model.AppKey
import dev.aether.launcher.core.model.HomeItem
import dev.aether.launcher.core.model.LauncherSettings
import dev.aether.launcher.core.model.LayoutPreset
import dev.aether.launcher.core.model.NavigationAxis
import dev.aether.launcher.core.ui.AppActionPopup
import dev.aether.launcher.core.ui.AppIconView
import dev.aether.launcher.core.ui.LongPressAction
import android.content.pm.ShortcutInfo
import dev.aether.launcher.core.ui.AppShortcutsDialog
import dev.aether.launcher.core.ui.RenameAppDialog

@Composable
fun HomeScreen(
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val launchGate = LocalAppLaunchGate.current
    val settings = state.settings
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    val visiblePages = remember(state.homePages, settings.enableSecondPage) {
        if (settings.enableSecondPage) state.homePages
        else state.homePages.take(1)
    }
    val realPageCount = visiblePages.size.coerceAtLeast(1)

    val useInfinite = settings.infiniteScroll && realPageCount > 1
    val pagerCount = if (useInfinite) Int.MAX_VALUE else realPageCount
    val startPage = if (useInfinite) (Int.MAX_VALUE / 2) - ((Int.MAX_VALUE / 2) % realPageCount) else 0
    val pagerState = rememberPagerState(initialPage = startPage, pageCount = { pagerCount })

    var swipeDelta by remember { mutableFloatStateOf(0f) }

    var renameTarget by remember { mutableStateOf<AppEntry?>(null) }
    var shortcutsTarget by remember { mutableStateOf<Pair<AppEntry, List<ShortcutInfo>>?>(null) }

    renameTarget?.let { target ->
        RenameAppDialog(
            app = target,
            onDismiss = { renameTarget = null },
            onConfirm = { newLabel -> viewModel.onIntent(HomeIntent.RenameApp(target, newLabel)) }
        )
    }
    shortcutsTarget?.let { (target, shortcuts) ->
        AppShortcutsDialog(
            app = target,
            shortcuts = shortcuts,
            onDismiss = { shortcutsTarget = null },
            onShortcutClick = { info -> viewModel.onIntent(HomeIntent.LaunchShortcut(info)) }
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
            LongPressAction.HIDE_APP -> viewModel.onIntent(HomeIntent.ToggleHideApp(app))
            LongPressAction.LOCK_APP -> viewModel.onIntent(HomeIntent.ToggleLockApp(app))
            LongPressAction.EDIT_ICON_LABEL -> renameTarget = app
            LongPressAction.APP_SHORTCUTS -> shortcutsTarget = app to viewModel.getShortcuts(app)
            else -> Unit
        }
    }

    if (settings.layoutPreset == LayoutPreset.NIAGARA) {
        val niagaraApps = remember(state.homePages, state.dockPages) {
            (state.homePages + state.dockPages)
                .flatten()
                .filterIsInstance<HomeItem.AppShortcut>()
                .map { it.app }
        }
        NiagaraHomeLayout(
            apps = niagaraApps,
            settings = settings,
            loadIcon = viewModel::loadIcon,
            onAppClick = { app -> launchGate(app) { viewModel.onIntent(HomeIntent.LaunchApp(app)) } },
            onOpenDrawer = onOpenDrawer,
            onLongPressHaptic = {
                if (settings.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            },
            onLongPressAction = handleLongPressAction,
            modifier = modifier
        )
        return
    }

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
        if (settings.homeAxis == NavigationAxis.HORIZONTAL) {
            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 1,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { virtualPage ->
                val pageIndex = if (useInfinite) virtualPage % realPageCount else virtualPage
                val pageOffset = (pagerState.currentPage - virtualPage) + pagerState.currentPageOffsetFraction
                HomeGridPage(
                    items = visiblePages.getOrNull(pageIndex).orEmpty(),
                    settings = settings,
                    loadIcon = viewModel::loadIcon,
                    onAppClick = { app -> launchGate(app) { viewModel.onIntent(HomeIntent.LaunchApp(app)) } },
                    onLongPressHaptic = {
                        if (settings.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    },
                    onLongPressAction = handleLongPressAction,
                    modifier = Modifier
                        .fillMaxSize()
                        .pageTransition(settings.pageTransition, pageOffset)
                )
            }
        } else {
            VerticalPager(
                state = pagerState,
                beyondViewportPageCount = 1,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { virtualPage ->
                val pageIndex = if (useInfinite) virtualPage % realPageCount else virtualPage
                val pageOffset = (pagerState.currentPage - virtualPage) + pagerState.currentPageOffsetFraction
                HomeGridPage(
                    items = visiblePages.getOrNull(pageIndex).orEmpty(),
                    settings = settings,
                    loadIcon = viewModel::loadIcon,
                    onAppClick = { app -> launchGate(app) { viewModel.onIntent(HomeIntent.LaunchApp(app)) } },
                    onLongPressHaptic = {
                        if (settings.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    },
                    onLongPressAction = handleLongPressAction,
                    modifier = Modifier
                        .fillMaxSize()
                        .pageTransition(settings.pageTransition, pageOffset)
                )
            }
        }

        if (settings.dockEnabled) {
            DockBar(
                dockPages = state.dockPages,
                settings = settings,
                loadIcon = viewModel::loadIcon,
                onAppClick = { app -> launchGate(app) { viewModel.onIntent(HomeIntent.LaunchApp(app)) } }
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
    onLongPressHaptic: () -> Unit,
    onLongPressAction: (AppEntry, LongPressAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val grid = remember(items) {
        items.associateBy { it.row to it.column }
    }
    var menuAppKey by remember { mutableStateOf<String?>(null) }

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
                            val key = item.app.key.stableId
                            var icon by remember(key) { mutableStateOf<ImageBitmap?>(null) }
                            LaunchedEffect(key) { icon = loadIcon(item.app.key) }
                            Box {
                                AppIconView(
                                    app = item.app,
                                    icon = icon,
                                    iconSize = settings.iconSizeDp.dp,
                                    iconShape = settings.iconShape,
                                    badgeStyle = settings.badgeStyle,
                                    showLabel = settings.showHomeLabels,
                                    onClick = { onAppClick(item.app) },
                                    onLongClick = if (settings.longPressMenu) {
                                        {
                                            onLongPressHaptic()
                                            menuAppKey = key
                                        }
                                    } else null
                                )
                                AppActionPopup(
                                    expanded = settings.longPressMenu && menuAppKey == key,
                                    app = item.app,
                                    onDismiss = { menuAppKey = null },
                                    onAction = { action -> onLongPressAction(item.app, action) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
