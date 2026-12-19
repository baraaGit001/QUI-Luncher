package dev.aether.launcher.core.model

import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Pure visual placement for a home-screen element, decoupled from underlying item data
 * so switching layouts never loses item arrangements.
 */
data class FreeFormPlacement(
    val itemId: Long,
    val pageId: String,
    val x: Float,
    val y: Float,
    val width: Float = 1f,
    val height: Float = 1f,
    val zIndex: Int = 0,
    val isLocked: Boolean = false
)

enum class GuideOrientation { VERTICAL, HORIZONTAL }

data class AlignmentGuide(
    val orientation: GuideOrientation,
    val position: Float
)

data class FreeFormPageState(
    val pageId: String,
    val placements: List<FreeFormPlacement> = emptyList(),
    val wallpaperUri: String? = null
)

data class FreeFormEditorState(
    val page: FreeFormPageState,
    val selectedIds: Set<Long> = emptySet(),
    val clipboard: List<FreeFormPlacement> = emptyList(),
    val undoStack: List<List<FreeFormPlacement>> = emptyList(),
    val redoStack: List<List<FreeFormPlacement>> = emptyList(),
    val snapEnabled: Boolean = true,
    val snapStep: Float = 0.25f,
    val maxUndoDepth: Int = 30
)

object FreeFormEditorEngine {

    fun select(state: FreeFormEditorState, itemId: Long, additive: Boolean = false): FreeFormEditorState {
        val next = if (additive) {
            if (itemId in state.selectedIds) state.selectedIds - itemId else state.selectedIds + itemId
        } else {
            setOf(itemId)
        }
        return state.copy(selectedIds = next)
    }

    fun clearSelection(state: FreeFormEditorState): FreeFormEditorState =
        state.copy(selectedIds = emptySet())

    fun moveSelected(state: FreeFormEditorState, dx: Float, dy: Float): FreeFormEditorState {
        if (state.selectedIds.isEmpty()) return state
        val movable = state.page.placements.filter { it.itemId in state.selectedIds && !it.isLocked }
        if (movable.isEmpty()) return state

        val updated = state.page.placements.map { item ->
            if (item.itemId in state.selectedIds && !item.isLocked) {
                val rawX = (item.x + dx).coerceAtLeast(0f)
                val rawY = (item.y + dy).coerceAtLeast(0f)
                item.copy(
                    x = snapIfEnabled(rawX, state.snapEnabled, state.snapStep),
                    y = snapIfEnabled(rawY, state.snapEnabled, state.snapStep)
                )
            } else item
        }
        return pushUndo(state, updated)
    }

    fun toggleLock(state: FreeFormEditorState, itemId: Long): FreeFormEditorState {
        val updated = state.page.placements.map { item ->
            if (item.itemId == itemId) item.copy(isLocked = !item.isLocked) else item
        }
        return pushUndo(state, updated)
    }

    fun bringToFront(state: FreeFormEditorState, itemId: Long): FreeFormEditorState {
        val maxZ = state.page.placements.maxOfOrNull { it.zIndex } ?: 0
        val updated = state.page.placements.map { item ->
            if (item.itemId == itemId) item.copy(zIndex = maxZ + 1) else item
        }
        return pushUndo(state, updated)
    }

    fun sendToBack(state: FreeFormEditorState, itemId: Long): FreeFormEditorState {
        val minZ = state.page.placements.minOfOrNull { it.zIndex } ?: 0
        val updated = state.page.placements.map { item ->
            if (item.itemId == itemId) item.copy(zIndex = minZ - 1) else item
        }
        return pushUndo(state, updated)
    }

    fun copySelected(state: FreeFormEditorState): FreeFormEditorState {
        val copied = state.page.placements.filter { it.itemId in state.selectedIds }
        return state.copy(clipboard = copied)
    }

    fun paste(
        state: FreeFormEditorState,
        offsetX: Float = 0.5f,
        offsetY: Float = 0.5f,
        nextId: () -> Long
    ): FreeFormEditorState {
        if (state.clipboard.isEmpty()) return state
        val maxZ = state.page.placements.maxOfOrNull { it.zIndex } ?: 0
        val clones = state.clipboard.mapIndexed { idx, src ->
            src.copy(
                itemId = nextId(),
                pageId = state.page.pageId,
                x = snapIfEnabled((src.x + offsetX).coerceAtLeast(0f), state.snapEnabled, state.snapStep),
                y = snapIfEnabled((src.y + offsetY).coerceAtLeast(0f), state.snapEnabled, state.snapStep),
                zIndex = maxZ + idx + 1,
                isLocked = false
            )
        }
        val updated = state.page.placements + clones
        return pushUndo(state, updated).copy(selectedIds = clones.map { it.itemId }.toSet())
    }

    fun undo(state: FreeFormEditorState): FreeFormEditorState {
        if (state.undoStack.isEmpty()) return state
        val previous = state.undoStack.last()
        return state.copy(
            page = state.page.copy(placements = previous),
            undoStack = state.undoStack.dropLast(1),
            redoStack = state.redoStack + listOf(state.page.placements)
        )
    }

    fun redo(state: FreeFormEditorState): FreeFormEditorState {
        if (state.redoStack.isEmpty()) return state
        val next = state.redoStack.last()
        return state.copy(
            page = state.page.copy(placements = next),
            undoStack = state.undoStack + listOf(state.page.placements),
            redoStack = state.redoStack.dropLast(1)
        )
    }

    fun computeAlignmentGuides(
        state: FreeFormEditorState,
        movingId: Long,
        threshold: Float = 0.1f
    ): List<AlignmentGuide> {
        val moving = state.page.placements.firstOrNull { it.itemId == movingId } ?: return emptyList()
        val others = state.page.placements.filter { it.itemId != movingId }
        val guides = mutableSetOf<AlignmentGuide>()
        others.forEach { other ->
            if (abs(moving.x - other.x) <= threshold) {
                guides += AlignmentGuide(GuideOrientation.VERTICAL, other.x)
            }
            if (abs(moving.y - other.y) <= threshold) {
                guides += AlignmentGuide(GuideOrientation.HORIZONTAL, other.y)
            }
        }
        return guides.toList()
    }

    private fun snapIfEnabled(value: Float, enabled: Boolean, step: Float): Float {
        if (!enabled || step <= 0f) return value
        return (value / step).roundToInt() * step
    }

    private fun pushUndo(
        state: FreeFormEditorState,
        updated: List<FreeFormPlacement>
    ): FreeFormEditorState {
        val nextUndo = (state.undoStack + listOf(state.page.placements)).takeLast(state.maxUndoDepth)
        return state.copy(
            page = state.page.copy(placements = updated),
            undoStack = nextUndo,
            redoStack = emptyList()
        )
    }
}
