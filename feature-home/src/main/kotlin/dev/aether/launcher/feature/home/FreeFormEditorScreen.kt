package dev.aether.launcher.feature.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.FlipToBack
import androidx.compose.material.icons.rounded.FlipToFront
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import dev.aether.launcher.core.model.FreeFormEditorEngine
import dev.aether.launcher.core.model.FreeFormEditorState
import dev.aether.launcher.core.model.FreeFormPageState
import dev.aether.launcher.core.model.FreeFormPlacement
import dev.aether.launcher.core.model.GuideOrientation
import kotlin.math.roundToInt

@Composable
fun FreeFormEditorScreen(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    initialPlacements: List<FreeFormPlacement> = defaultEditorPlacements()
) {
    var nextId by remember { mutableLongStateOf((initialPlacements.maxOfOrNull { it.itemId } ?: 0L) + 1L) }
    var editorState by remember {
        mutableStateOf(
            FreeFormEditorState(
                page = FreeFormPageState(pageId = "page-0", placements = initialPlacements)
            )
        )
    }

    val selectedId = editorState.selectedIds.firstOrNull()
    val selectedItem = editorState.page.placements.firstOrNull { it.itemId == selectedId }
    val guides = remember(editorState.page.placements, selectedId) {
        if (selectedId != null) {
            FreeFormEditorEngine.computeAlignmentGuides(editorState, selectedId)
        } else {
            emptyList()
        }
    }

    val density = LocalDensity.current
    val unitPx = with(density) { 80.dp.toPx() }
    val tileSizeDp = 76.dp
    val guideColor = MaterialTheme.colorScheme.primary

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Free-form editor",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f).padding(start = 4.dp)
            )
            FilterChip(
                selected = editorState.snapEnabled,
                onClick = { editorState = editorState.copy(snapEnabled = !editorState.snapEnabled) },
                label = { Text("Snap") },
                leadingIcon = { Icon(Icons.Rounded.GridOn, contentDescription = null, modifier = Modifier.size(16.dp)) }
            )
            IconButton(
                onClick = { editorState = FreeFormEditorEngine.undo(editorState) },
                enabled = editorState.undoStack.isNotEmpty()
            ) {
                Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Undo")
            }
            IconButton(
                onClick = { editorState = FreeFormEditorEngine.redo(editorState) },
                enabled = editorState.redoStack.isNotEmpty()
            ) {
                Icon(Icons.AutoMirrored.Rounded.Redo, contentDescription = "Redo")
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.Check, contentDescription = "Done")
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(12.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                .pointerInput(Unit) {
                    detectTapGestures(onTap = {
                        editorState = FreeFormEditorEngine.clearSelection(editorState)
                    })
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                guides.forEach { guide ->
                    when (guide.orientation) {
                        GuideOrientation.VERTICAL -> {
                            val gx = guide.position * unitPx
                            drawLine(
                                color = guideColor,
                                start = Offset(gx, 0f),
                                end = Offset(gx, size.height),
                                strokeWidth = 2f
                            )
                        }
                        GuideOrientation.HORIZONTAL -> {
                            val gy = guide.position * unitPx
                            drawLine(
                                color = guideColor,
                                start = Offset(0f, gy),
                                end = Offset(size.width, gy),
                                strokeWidth = 2f
                            )
                        }
                    }
                }
            }

            editorState.page.placements
                .sortedBy { it.zIndex }
                .forEach { item ->
                    val isSelected = item.itemId in editorState.selectedIds
                    val borderColor = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        tonalElevation = if (isSelected) 4.dp else 1.dp,
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (item.x * unitPx).roundToInt(),
                                    y = (item.y * unitPx).roundToInt()
                                )
                            }
                            .size(tileSizeDp)
                            .zIndex(item.zIndex.toFloat())
                            .border(2.dp, borderColor, RoundedCornerShape(16.dp))
                            .pointerInput(item.itemId) {
                                detectTapGestures(onTap = {
                                    editorState = FreeFormEditorEngine.select(editorState, item.itemId)
                                })
                            }
                            .pointerInput(item.itemId) {
                                detectDragGestures(
                                    onDragStart = {
                                        editorState = FreeFormEditorEngine.select(editorState, item.itemId)
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        editorState = FreeFormEditorEngine.moveSelected(
                                            editorState,
                                            dx = dragAmount.x / unitPx,
                                            dy = dragAmount.y / unitPx
                                        )
                                    }
                                )
                            }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize().padding(4.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "#${item.itemId}",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                if (item.isLocked) {
                                    Icon(
                                        Icons.Rounded.Lock,
                                        contentDescription = "Locked",
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
        }

        Surface(
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(
                    onClick = { selectedId?.let { editorState = FreeFormEditorEngine.bringToFront(editorState, it) } },
                    enabled = selectedId != null
                ) {
                    Icon(Icons.Rounded.FlipToFront, contentDescription = "Bring to front")
                }
                IconButton(
                    onClick = { selectedId?.let { editorState = FreeFormEditorEngine.sendToBack(editorState, it) } },
                    enabled = selectedId != null
                ) {
                    Icon(Icons.Rounded.FlipToBack, contentDescription = "Send to back")
                }
                IconButton(
                    onClick = { selectedId?.let { editorState = FreeFormEditorEngine.toggleLock(editorState, it) } },
                    enabled = selectedId != null
                ) {
                    Icon(
                        if (selectedItem?.isLocked == true) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                        contentDescription = if (selectedItem?.isLocked == true) "Unlock" else "Lock"
                    )
                }
                IconButton(
                    onClick = { editorState = FreeFormEditorEngine.copySelected(editorState) },
                    enabled = editorState.selectedIds.isNotEmpty()
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy")
                }
                IconButton(
                    onClick = {
                        editorState = FreeFormEditorEngine.paste(editorState) {
                            val assigned = nextId
                            nextId += 1L
                            assigned
                        }
                    },
                    enabled = editorState.clipboard.isNotEmpty()
                ) {
                    Icon(Icons.Rounded.ContentPaste, contentDescription = "Paste")
                }
            }
        }
    }
}

private fun defaultEditorPlacements(): List<FreeFormPlacement> = listOf(
    FreeFormPlacement(itemId = 1L, pageId = "page-0", x = 0.25f, y = 0.5f, zIndex = 0),
    FreeFormPlacement(itemId = 2L, pageId = "page-0", x = 1.5f, y = 0.5f, zIndex = 1),
    FreeFormPlacement(itemId = 3L, pageId = "page-0", x = 0.25f, y = 2.0f, zIndex = 2)
)
