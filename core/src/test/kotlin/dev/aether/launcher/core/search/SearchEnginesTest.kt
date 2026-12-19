package dev.aether.launcher.core.search

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchEnginesTest {

    @Test
    fun DcJHrrHSgvFpsYxqb6g97uaQTd2kE31rPUeDZTeDsjVq() {
        val exact = FuzzyMatcher.score("cam", "cam")!!
        val prefix = FuzzyMatcher.score("cam", "Camera")!!
        val fuzzy = FuzzyMatcher.score("cmr", "Camera", fuzzy = true)!!
        assertTrue(exact > prefix)
        assertTrue(prefix > fuzzy)
        assertNull(FuzzyMatcher.score("cmr", "Camera", fuzzy = false))
    }

    @Test
    fun calculatorEvaluatesPrecedenceAndParens() {
        assertEquals(14.0, CalculatorEngine.evaluate("2 + 3 * 4")!!, 1e-6)
        assertEquals(20.0, CalculatorEngine.evaluate("(2 + 3) * 4")!!, 1e-6)
        assertEquals(8.0, CalculatorEngine.evaluate("2^3")!!, 1e-6)
        assertNull(CalculatorEngine.evaluate("hello"))
    }

    @Test
    fun unitConverterHandlesLengthMassAndTemperature() {
        val km = UnitConverter.convert("5 km to m")
        assertNotNull(km)
        assertEquals(5000.0, km!!.numericValue, 1e-3)

        val temp = UnitConverter.convert("0 C to F")
        assertNotNull(temp)
        assertEquals(32.0, temp!!.numericValue, 1e-3)

        val mass = UnitConverter.convert("1000 g to kg")
        assertNotNull(mass)
        assertEquals(1.0, mass!!.numericValue, 1e-3)

        assertNull(UnitConverter.convert("10 kg to km"))
    }
}