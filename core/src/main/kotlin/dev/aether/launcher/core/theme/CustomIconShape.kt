package dev.aether.launcher.core.theme

import androidx.compose.foundation.shape.GenericShape
import androidx.compose.ui.graphics.Shape
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

object CustomIconShape {
    fun superellipse(exponent: Float = 3.2f, segments: Int = 64): Shape = GenericShape { size, _ ->
        val rx = size.width / 2f
        val ry = size.height / 2f
        val cx = rx
        val cy = ry
        val inv = 2f / exponent.coerceIn(1.2f, 12f)

        for (i in 0..segments) {
            val theta = (2.0 * PI * i) / segments
            val cosT = cos(theta)
            val sinT = sin(theta)
            val x = cx + (rx * kotlin.math.sign(cosT) * Math.pow(kotlin.math.abs(cosT), inv.toDouble())).toFloat()
            val y = cy + (ry * kotlin.math.sign(sinT) * Math.pow(kotlin.math.abs(sinT), inv.toDouble())).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }

    fun regularPolygon(sides: Int, rotationDeg: Float = -90f): Shape = GenericShape { size, _ ->
        val clampedSides = sides.coerceIn(3, 12)
        val radius = min(size.width, size.height) / 2f
        val cx = size.width / 2f
        val cy = size.height / 2f
        val rotRad = Math.toRadians(rotationDeg.toDouble())

        for (i in 0 until clampedSides) {
            val angle = rotRad + (2.0 * PI * i) / clampedSides
            val x = cx + (radius * cos(angle)).toFloat()
            val y = cy + (radius * sin(angle)).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
}