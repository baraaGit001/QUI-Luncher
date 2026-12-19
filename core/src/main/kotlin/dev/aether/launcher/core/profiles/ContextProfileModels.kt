package dev.aether.launcher.core.profiles

import dev.aether.launcher.core.model.ThemeMode
import kotlinx.serialization.Serializable

@Serializable
sealed interface ProfileTrigger {
    @Serializable
    data object Manual : ProfileTrigger

    @Serializable
    data class TimeRange(val startHour: Int, val endHour: Int) : ProfileTrigger

    @Serializable
    data class WifiSsid(val ssid: String) : ProfileTrigger

    @Serializable
    data class Charging(val mustBeCharging: Boolean = true) : ProfileTrigger
}

@Serializable
data class ContextProfile(
    val id: String,
    val name: String,
    val trigger: ProfileTrigger,
    val themeModeOverride: ThemeMode? = null,
    val hiddenPackages: Set<String> = emptySet(),
    val enabled: Boolean = true
)

object BuiltInProfiles {
    val defaults: List<ContextProfile> = listOf(
        ContextProfile(
            id = "work",
            name = "Work",
            trigger = ProfileTrigger.TimeRange(startHour = 9, endHour = 17),
            themeModeOverride = ThemeMode.LIGHT
        ),
        ContextProfile(
            id = "focus",
            name = "Focus",
            trigger = ProfileTrigger.Manual,
            themeModeOverride = ThemeMode.DARK
        ),
        ContextProfile(
            id = "night",
            name = "Night",
            trigger = ProfileTrigger.TimeRange(startHour = 22, endHour = 6),
            themeModeOverride = ThemeMode.AMOLED
        ),
        ContextProfile(
            id = "commute",
            name = "Commute",
            trigger = ProfileTrigger.Manual,
            themeModeOverride = ThemeMode.SYSTEM
        )
    )
}