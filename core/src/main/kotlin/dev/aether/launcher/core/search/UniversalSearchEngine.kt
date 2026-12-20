package dev.aether.launcher.core.search

import dev.aether.launcher.core.model.AppEntry
import java.net.URLEncoder

/**
 * Pure, unified search pipeline combining:
 * 1. Instant math evaluation (CalculatorEngine)
 * 2. Unit conversion (UnitConverter)
 * 3. Fuzzy app matching (FuzzyMatcher)
 * 4. Setting shortcuts
 * 5. Optional web search fallback
 */
object UniversalSearchEngine {

    val defaultSettingsIndex: List<Pair<String, String>> = listOf(
        "grid_columns" to "Home grid columns",
        "home_axis" to "Home navigation axis",
        "layout_preset" to "Layout presets",
        "font_family" to "Typography & fonts",
        "theme_mode" to "Theme mode",
        "drawer_layout" to "Drawer layout mode",
        "icon_shape" to "Icon shape",
        "universal_search" to "Universal search"
    )

    fun search(
        rawQuery: String,
        apps: List<AppEntry>,
        fuzzy: Boolean = true,
        settingsIndex: List<Pair<String, String>> = defaultSettingsIndex,
        maxApps: Int = 12,
        maxSettings: Int = 4,
        includeWebFallback: Boolean = true
    ): List<SearchResult> {
        val q = rawQuery.trim()
        if (q.isEmpty()) return emptyList()

        val results = mutableListOf<SearchResult>()

        // 1. Instant calculator result (avoid echoing plain single numbers)
        val hasOperator = q.any { it in "+-*/^()" }
        if (hasOperator) {
            CalculatorEngine.evaluate(q)?.let { value ->
                if (value.isFinite()) {
                    results += SearchResult.Calculation(expression = q, result = value)
                }
            }
        }

        // 2. Unit conversion
        UnitConverter.convert(q)?.let { conversion ->
            results += SearchResult.UnitConversion(query = q, formatted = conversion.display)
        }

        // 3. Matching apps (visible only)
        val matchedApps = apps
            .asSequence()
            .filterNot { it.isHidden }
            .mapNotNull { app ->
                FuzzyMatcher.score(q, app.displayLabel, fuzzy = fuzzy)?.let { app to it }
            }
            .sortedByDescending { it.second }
            .take(maxApps)
            .map { SearchResult.AppItem(it.first) }
            .toList()
        results += matchedApps

        // 4. Matching settings shortcuts
        val matchedSettings = settingsIndex
            .asSequence()
            .mapNotNull { (id, title) ->
                FuzzyMatcher.score(q, title, fuzzy = fuzzy)?.let { Triple(id, title, it) }
            }
            .sortedByDescending { it.third }
            .take(maxSettings)
            .map { SearchResult.SettingShortcut(settingId = it.first, title = it.second) }
            .toList()
        results += matchedSettings

        // 5. Web fallback
        if (includeWebFallback) {
            val encoded = URLEncoder.encode(q, "UTF-8")
            results += SearchResult.WebSearch(
                query = q,
                url = "https://www.google.com/search?q=$encoded"
            )
        }

        return results
    }
}
