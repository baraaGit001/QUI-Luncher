package dev.aether.launcher.core

import dev.aether.launcher.core.search.SearchResult
import dev.aether.launcher.core.search.UniversalSearchEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UniversalSearchEngineTest {

    @Test
    fun blankQueryReturnsEmpty() {
        val results = UniversalSearchEngine.search("   ", apps = emptyList())
        assertTrue(results.isEmpty())
    }

    @Test
    fun mathQueryReturnsCalculationFirst() {
        val results = UniversalSearchEngine.search("12 * 5 + 3", apps = emptyList())
        val first = results.first() as SearchResult.Calculation
        assertEquals(63.0, first.result, 0.0001)
    }

    @Test
    fun unitQueryReturnsConversion() {
        val results = UniversalSearchEngine.search("10 km to miles", apps = emptyList())
        assertTrue(results.any { it is SearchResult.UnitConversion })
    }

    @Test
    fun settingQueryMatchesShortcutAndWebFallback() {
        val results = UniversalSearchEngine.search("font", apps = emptyList())
        assertTrue(results.any { it is SearchResult.SettingShortcut && it.settingId == "font_family" })
        assertTrue(results.last() is SearchResult.WebSearch)
    }
}
