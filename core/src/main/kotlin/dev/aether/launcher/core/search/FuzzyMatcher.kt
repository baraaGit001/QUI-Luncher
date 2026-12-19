package dev.aether.launcher.core.search

object FuzzyMatcher {
    fun score(query: String, candidate: String, fuzzy: Boolean = true): Int? {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return 0
        val c = candidate.lowercase()

        if (c == q) return 1000
        if (c.startsWith(q)) return 800 - (c.length - q.length).coerceAtMost(100)
        val idx = c.indexOf(q)
        if (idx >= 0) {
            val wordBoundaryBonus = if (idx == 0 || c[idx - 1] == ' ' || c[idx - 1] == '-') 150 else 0
            return 500 + wordBoundaryBonus - idx
        }
        if (!fuzzy) return null

        var qi = 0
        var consecutive = 0
        var total = 0
        for (ci in c.indices) {
            if (qi < q.length && c[ci] == q[qi]) {
                val boundary = ci == 0 || c[ci - 1] == ' ' || c[ci - 1] == '_' || c[ci - 1] == '-'
                consecutive += 1
                total += 10 + (if (boundary) 25 else 0) + (consecutive * 8)
                qi++
            } else {
                consecutive = 0
            }
        }
        return if (qi == q.length) total else null
    }
}