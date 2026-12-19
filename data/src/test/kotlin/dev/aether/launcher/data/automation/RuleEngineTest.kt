package dev.aether.launcher.data.automation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RuleEngineTest {

    private val engine = RuleEngine()

    @Test
    fun overnightHourRangeMatchesLateAndEarlyHours() {
        val rule = AutomationRule(
            id = "night",
            name = "Night AMOLED",
            condition = RuleCondition.HourBetween(start = 22, end = 6),
            effect = RuleEffect.SetAmoledTheme(true)
        )
        val late = DeviceContext(hourOfDay = 23, wifiSsid = null, isCharging = false, activeProfileId = "default")
        val early = DeviceContext(hourOfDay = 4, wifiSsid = null, isCharging = false, activeProfileId = "default")
        val noon = DeviceContext(hourOfDay = 12, wifiSsid = null, isCharging = false, activeProfileId = "default")

        assertEquals(listOf(RuleEffect.SetAmoledTheme(true)), engine.evaluate(listOf(rule), late))
        assertEquals(listOf(RuleEffect.SetAmoledTheme(true)), engine.evaluate(listOf(rule), early))
        assertTrue(engine.evaluate(listOf(rule), noon).isEmpty())
    }

    @Test
    fun wifiRuleIsCaseInsensitive() {
        val rule = AutomationRule(
            id = "office",
            name = "Work Profile",
            condition = RuleCondition.OnWifi("OfficeWiFi"),
            effect = RuleEffect.SwitchProfile("work")
        )
        val ctx = DeviceContext(hourOfDay = 10, wifiSsid = "officewifi", isCharging = false, activeProfileId = "default")
        assertEquals(listOf(RuleEffect.SwitchProfile("work")), engine.evaluate(listOf(rule), ctx))
    }
}