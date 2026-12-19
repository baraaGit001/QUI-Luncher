package dev.aether.launcher.core.model

/**
 * Detects gesture bindings where multiple gestures trigger the same non-empty action.
 */
object GestureConflictChecker {
    fun <T> findConflicts(
        bindings: Map<GestureType, T>,
        noneValue: T
    ): Map<T, List<GestureType>> =
        bindings.entries
            .filter { it.value != noneValue }
            .groupBy(keySelector = { it.value }, valueTransform = { it.key })
            .filterValues { it.size > 1 }
}
