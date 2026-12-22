package dev.aether.launcher.feature.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.aether.launcher.core.model.AppEntry
import dev.aether.launcher.core.model.AppKey
import dev.aether.launcher.core.model.LauncherSettings
import dev.aether.launcher.core.ui.LongPressAction
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ALPHABET = ('A'..'Z').toList()

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NiagaraHomeLayout(
    apps: List<AppEntry>,
    settings: LauncherSettings,
    loadIcon: suspend (AppKey) -> ImageBitmap?,
    onAppClick: (AppEntry) -> Unit,
    onOpenDrawer: () -> Unit,
    onLongPressHaptic: () -> Unit,
    onLongPressAction: (AppEntry, LongPressAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val sortedApps = remember(apps) {
        apps.distinctBy { it.key }.sortedBy { it.displayLabel.lowercase(Locale.getDefault()) }
    }
    val letterIndex = remember(sortedApps) {
        val map = mutableMapOf<Char, Int>()
        sortedApps.forEachIndexed { idx, app ->
            val ch = app.displayLabel.firstOrNull()?.uppercaseChar() ?: '#'
            if (ch !in map) map[ch] = idx
        }
        map
    }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var activeLetter by remember { mutableStateOf<Char?>(null) }
    var barHeight by remember { mutableIntStateOf(1) }

    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(30_000L)
        }
    }
    val timeText = remember(now) { SimpleDateFormat("h:mm", Locale.getDefault()).format(now) }
    val dateText = remember(now) { SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(now) }
    val textShadow = remember {
        Shadow(color = Color.Black.copy(alpha = 0.65f), offset = Offset(0f, 1f), blurRadius = 6f)
    }

    fun jumpToOffset(y: Float) {
        val idx = ((y / barHeight.coerceAtLeast(1)) * ALPHABET.size)
            .toInt()
            .coerceIn(0, ALPHABET.lastIndex)
        val letter = ALPHABET[idx]
        activeLetter = letter
        val target = letterIndex[letter]
        if (target != null) {
            scope.launch { listState.scrollToItem(target) }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color.Black.copy(alpha = 0.30f), Color.Black.copy(alpha = 0.52f))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(start = 24.dp, end = 40.dp)
        ) {
            Spacer(Modifier.size(20.dp))
            Text(
                text = timeText,
                color = Color.White,
                fontSize = 44.sp,
                fontWeight = FontWeight.Light,
                style = MaterialTheme.typography.displayMedium.copy(shadow = textShadow)
            )
            Text(
                text = dateText,
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodyMedium.copy(shadow = textShadow)
            )
            Spacer(Modifier.size(16.dp))

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                items(sortedApps, key = { it.key.stableId }) { app ->
                    val icon by produceState<ImageBitmap?>(initialValue = null, app.key) {
                        value = loadIcon(app.key)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .combinedClickable(
                                onClick = { onAppClick(app) },
                                onLongClick = { onLongPressHaptic() }
                            )
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                    ) {
                        val iconSize = settings.iconSizeDp.coerceIn(32f, 52f).dp
                        val img = icon
                        if (img != null) {
                            Image(
                                bitmap = img,
                                contentDescription = app.displayLabel,
                                modifier = Modifier.size(iconSize)
                            )
                        } else {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(iconSize)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.18f))
                            ) {
                                Text(
                                    text = app.displayLabel.take(1).uppercase(Locale.getDefault()),
                                    color = Color.White,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        Spacer(Modifier.width(16.dp))
                        Text(
                            text = app.displayLabel,
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium.copy(shadow = textShadow)
                        )
                    }
                }
            }

            TextButton(onClick = onOpenDrawer) {
                Text(
                    text = "All apps",
                    color = Color.White.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.labelLarge.copy(shadow = textShadow)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight(0.72f)
                .width(28.dp)
                .padding(end = 4.dp)
                .onSizeChanged { barHeight = it.height }
                .pointerInput(letterIndex) {
                    detectTapGestures { offset ->
                        jumpToOffset(offset.y)
                        activeLetter = null
                    }
                }
                .pointerInput(letterIndex) {
                    detectVerticalDragGestures(
                        onDragStart = { offset -> jumpToOffset(offset.y) },
                        onVerticalDrag = { change, _ ->
                            change.consume()
                            jumpToOffset(change.position.y)
                        },
                        onDragEnd = { activeLetter = null },
                        onDragCancel = { activeLetter = null }
                    )
                }
        ) {
            ALPHABET.forEach { ch ->
                val hasApps = ch in letterIndex
                Text(
                    text = ch.toString(),
                    fontSize = 10.sp,
                    fontWeight = if (activeLetter == ch) FontWeight.Bold else FontWeight.Medium,
                    color = Color.White.copy(alpha = if (hasApps) 0.92f else 0.35f)
                )
            }
        }

        activeLetter?.let { ch ->
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.72f))
            ) {
                Text(
                    text = ch.toString(),
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
