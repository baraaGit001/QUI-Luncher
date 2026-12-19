package dev.aether.launcher.data.suggestions

import dev.aether.launcher.core.model.AppEntry
import kotlin.math.exp
import kotlin.math.ln
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppSuggestionEngine @Inject constructor() {
    /**
     * Pure on-device suggestion ranking using log-scaled launch frequency
     * blended with exponential recency decay (half-life = 48h).
     */
    fun rank(
        apps: List<AppEntry>,
        nowMs: Long = System.currentTimeMillis(),
        limit: Int = 5
    ): List<AppEntry> {
        val halfLifeMs = 48.0 * 3600.0 * 1000.0
        val lambda = ln(2.0) / halfLifeMs

        return apps
            .filterNot { it.isHidden }
            .filter { it.launchCount > 0 }
            .map { app ->
                val ageMs = (nowMs - app.lastLaunchedMs).coerceAtLeast(0L).toDouble()
                val recency = exp(-lambda * ageMs)
                val frequency = ln(1.0 + app.launchCount.toDouble())
                val score = (0.6 * recency) + (0.4 * frequency)
                app to score
            }
            .sortedByDescending { it.second }
            .take(limit)
            .map { it.first }
    }
}