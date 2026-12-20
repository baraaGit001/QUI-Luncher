package dev.aether.launcher.core.ui

import androidx.compose.runtime.staticCompositionLocalOf
import dev.aether.launcher.core.model.AppEntry

/**
 * Intercepts app launches so the host Activity can require biometric
 * authentication when an app is marked as locked.
 */
val LocalAppLaunchGate = staticCompositionLocalOf<(AppEntry, () -> Unit) -> Unit> {
    { _, proceed -> proceed() }
}
