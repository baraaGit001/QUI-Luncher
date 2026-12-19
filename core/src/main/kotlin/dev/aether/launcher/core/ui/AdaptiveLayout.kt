package dev.aether.launcher.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class WindowFormFactor { COMPACT, MEDIUM, EXPANDED }

data class AdaptiveGridRecommendation(
    val formFactor: WindowFormFactor,
    val recommendedHomeColumns: Int,
    val recommendedDrawerColumns: Int,
    val recommendedDockColumns: Int,
    val horizontalPadding: Dp
)

@Composable
fun rememberAdaptiveGrid(): AdaptiveGridRecommendation {
    val widthDp = LocalConfiguration.current.screenWidthDp
    return when {
        widthDp >= 840 -> AdaptiveGridRecommendation(
            formFactor = WindowFormFactor.EXPANDED,
            recommendedHomeColumns = 6,
            recommendedDrawerColumns = 6,
            recommendedDockColumns = 6,
            horizontalPadding = 32.dp
        )
        widthDp >= 600 -> AdaptiveGridRecommendation(
            formFactor = WindowFormFactor.MEDIUM,
            recommendedHomeColumns = 5,
            recommendedDrawerColumns = 5,
            recommendedDockColumns = 5,
            horizontalPadding = 24.dp
        )
        else -> AdaptiveGridRecommendation(
            formFactor = WindowFormFactor.COMPACT,
            recommendedHomeColumns = 4,
            recommendedDrawerColumns = 4,
            recommendedDockColumns = 4,
            horizontalPadding = 16.dp
        )
    }
}