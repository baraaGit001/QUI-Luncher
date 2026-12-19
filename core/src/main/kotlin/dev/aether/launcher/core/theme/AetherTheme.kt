package dev.aether.launcher.core.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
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

private fun resolveFontFamily(fontFamilyId: String): FontFamily = when (fontFamilyId) {
    "playfair" -> FontFamily.Serif
    "jetbrains_mono" -> FontFamily.Monospace
    "outfit", "inter", "jakarta", "space_grotesk", "chakra_petch", "geist", "changa" -> FontFamily.SansSerif
    else -> FontFamily.Default
}

private fun typographyWithFont(family: FontFamily): Typography {
    val base = Typography()
    return base.copy(
        displayLarge = base.displayLarge.copy(fontFamily = family),
        displayMedium = base.displayMedium.copy(fontFamily = family),
        displaySmall = base.displaySmall.copy(fontFamily = family),
        headlineLarge = base.headlineLarge.copy(fontFamily = family),
        headlineMedium = base.headlineMedium.copy(fontFamily = family),
        headlineSmall = base.headlineSmall.copy(fontFamily = family),
        titleLarge = base.titleLarge.copy(fontFamily = family),
        titleMedium = base.titleMedium.copy(fontFamily = family),
        titleSmall = base.titleSmall.copy(fontFamily = family),
        bodyLarge = base.bodyLarge.copy(fontFamily = family),
        bodyMedium = base.bodyMedium.copy(fontFamily = family),
        bodySmall = base.bodySmall.copy(fontFamily = family),
        labelLarge = base.labelLarge.copy(fontFamily = family),
        labelMedium = base.labelMedium.copy(fontFamily = family),
        labelSmall = base.labelSmall.copy(fontFamily = family)
    )
}

@Composable
fun AetherTheme(
    themeMode: ThemeMode,
    dynamicColor: Boolean,
    accentColorArgb: Long,
    fontFamilyId: String = "system",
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

    val typography = remember(fontFamilyId) {
        typographyWithFont(resolveFontFamily(fontFamilyId))
    }

    MaterialTheme(
        colorScheme = finalScheme,
        typography = typography,
        content = content
    )
}
