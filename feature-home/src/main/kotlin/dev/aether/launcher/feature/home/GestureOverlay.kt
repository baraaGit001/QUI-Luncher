package dev.aether.launcher.feature.home

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import dev.aether.launcher.core.model.GestureType
import kotlin.math.abs

fun Modifier.launcherGestures(
    onGesture: (GestureType) -> Unit
): Modifier = this
    .pointerInput(onGesture) {
        detectTapGestures(
            onDoubleTap = { onGesture(GestureType.DOUBLE_TAP) },
            onLongPress = { onGesture(GestureType.LONG_PRESS) }
        )
    }
    .pointerInput(onGesture) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false)
            var totalPanY = 0f
            var totalZoom = 1f
            var maxPointers = 1
            var triggered = false

            do {
                val event = awaitPointerEvent()
                val pointerCount = event.changes.count { it.pressed }
                if (pointerCount > maxPointers) maxPointers = pointerCount

                val pan = event.calculatePan()
                val zoom = event.calculateZoom()
                totalPanY += pan.y
                totalZoom *= zoom
                event.calculateCentroid()

                if (!triggered) {
                    when {
                        maxPointers >= 2 && totalZoom < 0.82f -> {
                            onGesture(GestureType.PINCH_IN)
                            triggered = true
                        }
                        maxPointers >= 2 && totalZoom > 1.22f -> {
                            onGesture(GestureType.PINCH_OUT)
                            triggered = true
                        }
                        maxPointers >= 2 && totalPanY < -140f -> {
                            onGesture(GestureType.TWO_FINGER_SWIPE_UP)
                            triggered = true
                        }
                        maxPointers >= 2 && totalPanY > 140f -> {
                            onGesture(GestureType.TWO_FINGER_SWIPE_DOWN)
                            triggered = true
                        }
                    }
                }
            } while (event.changes.any { it.pressed })

            if (!triggered && maxPointers == 1 && abs(totalPanY) > 120f) {
                if (totalPanY < 0f) {
                    onGesture(GestureType.SWIPE_UP)
                } else {
                    onGesture(GestureType.SWIPE_DOWN)
                }
            }
        }
    }