package dev.aether.launcher.core.model

import androidx.compose.runtime.Immutable

@Immutable
data class LauncherFontSpec(
    val id: String,
    val displayName: String,
    val category: String,
    val supportsArabic: Boolean = false
)

object FontCatalog {
    val all: List<LauncherFontSpec> = listOf(
        LauncherFontSpec("system", "System Default", "Sans", supportsArabic = true),
        LauncherFontSpec("outfit", "Outfit", "Geometric Sans"),
        LauncherFontSpec("inter", "Inter", "UI Sans"),
        LauncherFontSpec("jakarta", "Plus Jakarta Sans", "Modern Sans"),
        LauncherFontSpec("space_grotesk", "Space Grotesk", "Tech Sans"),
        LauncherFontSpec("chakra_petch", "Chakra Petch", "Futuristic"),
        LauncherFontSpec("geist", "Geist", "Minimal Sans"),
        LauncherFontSpec("changa", "Changa", "Arabic + Display", supportsArabic = true),
        LauncherFontSpec("jetbrains_mono", "JetBrains Mono", "Monospace"),
        LauncherFontSpec("playfair", "Playfair Display", "Serif")
    )
}
