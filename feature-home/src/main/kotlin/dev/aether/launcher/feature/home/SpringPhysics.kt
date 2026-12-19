package dev.aether.launcher.feature.home

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring

object SpringPhysics {
    fun <T> snappy(enabled: Boolean): SpringSpec<T> =
        if (enabled) spring(dampingRatio = 0.85f, stiffness = 520f)
        else spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessHigh)

    fun <T> fluid(enabled: Boolean): SpringSpec<T> =
        if (enabled) spring(dampingRatio = 0.78f, stiffness = 360f)
        else spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)

    fun <T> sheet(enabled: Boolean): SpringSpec<T> =
        if (enabled) spring(dampingRatio = 0.9f, stiffness = 420f)
        else spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)
}
