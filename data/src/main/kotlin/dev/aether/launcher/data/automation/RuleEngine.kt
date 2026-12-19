package dev.aether.launcher.data.automation

import kotlinx.serialization.Serializable
import javax.inject.Inject
import javax.inject.Singleton

data class DeviceContext(
    val hourOfDay: Int,
    val wifiSsid: String?,
    val isCharging: Boolean,
    val activeProfileId: String
)

@Serializable
sealed interface RuleCondition {
    @Serializable data class HourBetween(val start: Int, val end: Int) : RuleCondition
    @Serializable data class OnWifi(val ssid: String) : RuleCondition
    @Serializable data class IsCharging(val value: Boolean) : RuleCondition
}

@Serializable
sealed interface RuleEffect {
    @Serializable data class SwitchProfile(val profileId: String) : RuleEffect
    @Serializable data class SetAmoledTheme(val enabled: Boolean) : RuleEffect
    @Serializable data class ToggleFocusMode(val enabled: Boolean) : RuleEffect
}

@Serializable
data class AutomationRule(
    val id: String,
    val name: String,
    val condition: RuleCondition,
    val effect: RuleEffect,
    val enabled: Boolean = true
)

@Singleton
class RuleEngine @Inject constructor() {
    fun evaluate(rules: List<AutomationRule>, context: DeviceContext): List<RuleEffect> =
        rules
            .filter { it.enabled && matches(it.condition, context) }
            .map { it.effect }

    private fun matches(condition: RuleCondition, ctx: DeviceContext): Boolean = when (condition) {
        is RuleCondition.HourBetween -> {
            if (condition.start <= condition.end) {
                ctx.hourOfDay in condition.start..condition.end
            } else {
                ctx.hourOfDay >= condition.start || ctx.hourOfDay <= condition.end
            }
        }
        is RuleCondition.OnWifi -> ctx.wifiSsid.equals(condition.ssid, ignoreCase = true)
        is RuleCondition.IsCharging -> ctx.isCharging == condition.value
    }
}