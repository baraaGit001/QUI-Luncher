package dev.aether.launcher.feature.drawer

import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp

@Composable
fun WaveAlphabetScrubber(
    onLetterSelected: (Char) -> Unit,
    modifier: Modifier = Modifier
) {
    val letters = remember { ("A".."Z").toList().map { it[0] } }
    val haptics = LocalHapticFeedback.current
    var heightPx by remember { mutableIntStateOf(1) }
    var lastChar by remember { mutableStateOf<Char?>(null) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly,
        modifier = modifier
            .fillMaxHeight()
            .width(24.dp)
            .padding(vertical = 8.dp)
            .onSizeChanged { heightPx = it.height.coerceAtLeast(1) }
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, _ ->
                    val frac = (change.position.y / heightPx).coerceIn(0f, 0.999f)
                    val ch = letters[(frac * letters.size).toInt()]
                    if (ch != lastChar) {
                        lastChar = ch
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onLetterSelected(ch)
                    }
                }
            }
    ) {
        letters.forEach { ch ->
            val active = ch == lastChar
            Text(
                text = ch.toString(),
                style = if (active) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelSmall,
                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
