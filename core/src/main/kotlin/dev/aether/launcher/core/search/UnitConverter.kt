package dev.aether.launcher.core.search

import java.util.Locale

data class ConversionResult(
    val display: String,
    val numericValue: Double
)

object UnitConverter {
    private val pattern = Regex("""^\s*(-?\d+(?:\.\d+)?)\s*([a-zA-Z]+)\s+(?:to|in)\s+([a-zA-Z]+)\s*$""", RegexOption.IGNORE_CASE)

    private val lengthToMeters = mapOf(
        "m" to 1.0,
        "km" to 1000.0,
        "cm" to 0.01,
        "mm" to 0.001,
        "mi" to 1609.344,
        "ft" to 0.3048,
        "in" to 0.0254
    )

    private val massToKg = mapOf(
        "kg" to 1.0,
        "g" to 0.001,
        "lb" to 0.45359237,
        "oz" to 0.0283495231
    )

    fun convert(query: String): ConversionResult? {
        val match = pattern.matchEntire(query) ?: return null
        val amount = match.groupValues[1].toDoubleOrNull() ?: return null
        val from = match.groupValues[2].lowercase(Locale.ROOT)
        val to = match.groupValues[3].lowercase(Locale.ROOT)

        val result = when {
            from in lengthToMeters && to in lengthToMeters ->
                amount * lengthToMeters.getValue(from) / lengthToMeters.getValue(to)
            from in massToKg && to in massToKg ->
                amount * massToKg.getValue(from) / massToKg.getValue(to)
            from == "c" && to == "f" -> (amount * 9.0 / 5.0) + 32.0
            from == "f" && to == "c" -> (amount - 32.0) * 5.0 / 9.0
            else -> return null
        }

        val formatted = String.format(Locale.US, "%.4g %s", result, to.uppercase(Locale.ROOT))
        return ConversionResult(display = formatted, numericValue = result)
    }
}