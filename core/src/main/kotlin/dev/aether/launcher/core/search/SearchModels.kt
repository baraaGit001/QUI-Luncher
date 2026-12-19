package dev.aether.launcher.core.search

import dev.aether.launcher.core.model.AppEntry

sealed interface SearchResult {
    val id: String

    data class AppItem(val app: AppEntry) : SearchResult {
        override val id: String = "app:${app.key.stableId}"
    }

    data class Calculation(val expression: String, val result: Double) : SearchResult {
        override val id: String = "calc:$expression"
    }

    data class UnitConversion(val query: String, val formatted: String) : SearchResult {
        override val id: String = "unit:$query"
    }

    data class WebSearch(val query: String, val url: String) : SearchResult {
        override val id: String = "web:$query"
    }

    data class SettingShortcut(val settingId: String, val title: String) : SearchResult {
        override val id: String = "setting:$settingId"
    }
}