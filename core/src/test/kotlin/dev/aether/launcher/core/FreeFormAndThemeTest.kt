package dev.aether.launcher.core

import dev.aether.launcher.core.model.FreeFormEditorEngine
import dev.aether.launcher.core.model.FreeFormEditorState
import dev.aether.launcher.core.model.FreeFormPageState
import dev.aether.launcher.core.model.FreeFormPlacement
import dev.aether.launcher.core.model.GestureConflictChecker
import dev.aether.launcher.core.model.GestureType
import dev.aether.launcher.core.model.GuideOrientation
import dev.aether.launcher.core.theme.ThemeManifest
import dev.aether.launcher.core.theme.ThemePackageValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FreeFormAndThemeTest {

    @Test
    fun freeFormMoveSnapUndoRedoAndLock() {
        val a = FreeFormPlacement(itemId = 1L, pageId = "p1", x = 1.0f, y = 1.0f, zIndex = 0)
        val b = FreeFormPlacement(itemId = 2L, pageId = "p1", x = 2.0f, y = 1.0f, zIndex = 1, isLocked = true)
        var state = FreeFormEditorState(
            page = FreeFormPageState("p1", listOf(a, b)),
            snapEnabled = true,
            snapStep = 0.5f
        )

        state = FreeFormEditorEngine.select(state, 1L)
        state = FreeFormEditorEngine.select(state, 2L, additive = true)
        state = FreeFormEditorEngine.moveSelected(state, dx = 0.6f, dy = 0.4f)

        val afterMove = state.page.placements.associateBy { it.itemId }
        assertEquals(1.5f, afterMove[1L]!!.x, 0.001f)
        assertEquals(1.5f, afterMove[1L]!!.y, 0.001f)
        // Locked item must not move
        assertEquals(2.0f, afterMove[2L]!!.x, 0.001f)

        state = FreeFormEditorEngine.undo(state)
        assertEquals(1.0f, state.page.placements.first { it.itemId == 1L }.x, 0.001f)

        state = FreeFormEditorEngine.redo(state)
        assertEquals(1.5f, state.page.placements.first { it.itemId == 1L }.x, 0.001f)
    }

    @Test
    fun freeFormZOrderCopyPasteAndGuides() {
        val a = FreeFormPlacement(itemId = 1L, pageId = "p1", x = 1.0f, y = 2.0f, zIndex = 0)
        val b = FreeFormPlacement(itemId = 2L, pageId = "p1", x = 1.05f, y = 4.0f, zIndex = 2)
        var state = FreeFormEditorState(page = FreeFormPageState("p1", listOf(a, b)))

        val guides = FreeFormEditorEngine.computeAlignmentGuides(state, movingId = 1L, threshold = 0.1f)
        assertTrue(guides.any { it.orientation == GuideOrientation.VERTICAL && it.position == 1.05f })

        state = FreeFormEditorEngine.bringToFront(state, 1L)
        assertEquals(3, state.page.placements.first { it.itemId == 1L }.zIndex)

        var nextId = 10L
        state = FreeFormEditorEngine.select(state, 1L)
        state = FreeFormEditorEngine.copySelected(state)
        state = FreeFormEditorEngine.paste(state, offsetX = 0.5f, offsetY = 0.5f) { nextId++ }
        assertEquals(3, state.page.placements.size)
        assertEquals(setOf(10L), state.selectedIds)
    }

    @Test
    fun gestureConflictCheckerDetectsDuplicatesOnly() {
        val bindings = mapOf(
            GestureType.DOUBLE_TAP to "LOCK_SCREEN",
            GestureType.PINCH_IN to "LOCK_SCREEN",
            GestureType.SWIPE_UP to "OPEN_DRAWER",
            GestureType.PINCH_OUT to "NONE",
            GestureType.SWIPE_DOWN to "NONE"
        )
        val conflicts = GestureConflictChecker.findConflicts(bindings, noneValue = "NONE")
        assertEquals(1, conflicts.size)
        assertTrue(conflicts.containsKey("LOCK_SCREEN"))
        assertEquals(2, conflicts["LOCK_SCREEN"]!!.size)
    }

    @Test
    fun themePackageValidatorBlocksUnsafeAssets() {
        val valid = ThemeManifest(
            id = "qui.minimal.dark",
            name = "QUI Minimal Dark",
            version = 1,
            accentColorHex = "#4F8CFF",
            wallpaperAsset = "wallpapers/home.webp",
            iconPackPackage = "dev.qui.icons"
        )
        assertTrue(ThemePackageValidator.validateManifest(valid).isValid)

        assertFalse(ThemePackageValidator.isSafeAssetPath("../secret.png"))
        assertFalse(ThemePackageValidator.isSafeAssetPath("payload.dex"))
        assertFalse(ThemePackageValidator.isSafeAssetPath("script.js"))
        assertFalse(ThemePackageValidator.isSafeAssetPath("/system/build.json"))
        assertFalse(ThemePackageValidator.isWithinSizeLimit(0))
        assertFalse(ThemePackageValidator.isWithinSizeLimit(ThemePackageValidator.MAX_PACKAGE_BYTES + 1))

        val badManifest = valid.copy(id = "BAD ID!", accentColorHex = "red")
        val result = ThemePackageValidator.validateManifest(badManifest)
        assertFalse(result.isValid)
        assertEquals(2, result.errors.size)
    }
}
