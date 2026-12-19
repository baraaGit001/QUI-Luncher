package dev.aether.launcher.core.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape
import dev.aether.launcher.core.model.IconShapeType

fun IconShapeType.toComposeShape(): Shape = when (this) {
    IconShapeType.CIRCLE -> CircleShape
    IconShapeType.ROUNDED_SQUARE, IconShapeType.SYSTEM -> RoundedCornerShape(24)
    IconShapeType.SQUIRCLE -> GenericShape { size, _ ->
        val w = size.width
        val h = size.height
        val c = 0.08f
        moveTo(0f, h / 2f)
        cubicTo(0f, h * c, w * c, 0f, w / 2f, 0f)
        cubicTo(w * (1f - c), 0f, w, h * c, w, h / 2f)
        cubicTo(w, h * (1f - c), w * (1f - c), h, w / 2f, h)
        cubicTo(w * c, h, 0f, h * (1f - c), 0f, h / 2f)
        close()
    }
    IconShapeType.TEARDROP -> RoundedCornerShape(
        topStartPercent = 50,
        topEndPercent = 50,
        bottomEndPercent = 10,
        bottomStartPercent = 50
    )
}