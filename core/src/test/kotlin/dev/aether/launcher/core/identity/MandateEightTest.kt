package dev.aether.launcher.core.identity

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MandateEightTest {
    @Test fun contextualHomeResolvesWindows() {
        assertEquals(ContextWindow.MORNING, ContextualHomeEngine.resolveWindow(7, false))
        assertEquals(ContextWindow.WORKDAY, ContextualHomeEngine.resolveWindow(13, false))
        assertEquals(ContextWindow.EVENING, ContextualHomeEngine.resolveWindow(19, false))
        assertEquals(ContextWindow.NIGHT, ContextualHomeEngine.resolveWindow(2, false))
        assertEquals(ContextWindow.WEEKEND, ContextualHomeEngine.resolveWindow(14, true))
    }

    @Test fun desktopLayoutScalesCleanly() {
        val phone = DesktopLayoutCalculator.compute(390, 844)
        assertFalse(phone.isDesktop)
        val tablet = DesktopLayoutCalculator.compute(1000, 700)
        assertTrue(tablet.isDesktop)
        assertTrue(tablet.showSideDock)
        assertEquals(6, tablet.gridColumns)
    }

    @Test fun quickControlCatalogHasUniqueIds() {
        val tiles = QuickControlCatalog.defaultTiles
        assertTrue(tiles.isNotEmpty())
        assertEquals(tiles.size, tiles.map { it.id }.toSet().size)
    }
}
