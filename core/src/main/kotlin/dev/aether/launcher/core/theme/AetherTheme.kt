package dev.aether.launcher.core.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import dev.aether.launcher.core.model.IconShapeType
import dev.aether.launcher.core.model.ThemeMode
import kotlinx.serialization.Serializable

@Serializable
data class ShareableTheme(
    val name: String,
    val author: String = "Local",
    val themeMode: ThemeMode = ThemeMode.DARK,
    val accentColorArgb: Long = 0xFF6750A4,
    val glassAlpha: Float = 0.16f,
    val iconShape: IconShapeType = IconShapeType.SQUIRCLE,
    val cornerRadiusDp: Int = 24
)

@Composable
fun AetherTheme(
    themeMode: ThemeMode,
    dynamicColor: Boolean,
    accentColorArgb: Long,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.AMOLED -> true
        ThemeMode.SYSTEM -> systemDark
    }

    val baseScheme: ColorScheme = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (useDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        val accent = Color(accentColorArgb)
        if (useDark) {
            darkColorScheme(primary = accent, secondary = accent.copy(alpha = 0.8f))
        } else {
            lightColorScheme(primary = accent, secondary = accent.copy(alpha = 0.8f))
        }
    }

    val finalScheme = if (themeMode == ThemeMode.AMOLED) {
        baseScheme.copy(
            background = Color.Black,
            surface = Color.Black,
            surfaceVariant = Color(0xFF121212)
        )
    } else {
        baseScheme
    }

    MaterialTheme(
        colorScheme = finalScheme,
        content = content
    )
}