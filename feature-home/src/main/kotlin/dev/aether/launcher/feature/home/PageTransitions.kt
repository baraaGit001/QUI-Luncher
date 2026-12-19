package dev.aether.launcher.feature.home

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import dev.aether.launcher.core.model.PageTransition
import kotlin.math.abs

fun Modifier.pageTransition(
    transition: PageTransition,
    pageOffset: Float
): Modifier = graphicsLayer {
    val clamped = pageOffset.coerceIn(-1f, 1f)
    when (transition) {
        PageTransition.SLIDE -> Unit
        PageTransition.FADE -> {
            alpha = 1f - abs(clamped)
        }
        PageTransition.DEPTH -> {
            val scale = 1f - (abs(clamped) * 0.14f)
            scaleX = scale
            scaleY = scale
            alpha = 1f - (abs(clamped) * 0.5f)
        }
        PageTransition.CUBE -> {
            cameraDistance = 12f * density
            rotationY = clamped * -22f
            alpha = 1f - (abs(clamped) * 0.25f)
        }
    }
}