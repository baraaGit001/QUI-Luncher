package dev.aether.launcher.core.theme

/**
 * Strict, declarative theme manifest — zero executable code allowed.
 */
data class ThemeManifest(
    val id: String,
    val name: String,
    val version: Int = 1,
    val author: String = "",
    val accentColorHex: String? = null,
    val fontFamilyId: String? = null,
    val wallpaperAsset: String? = null,
    val iconPackPackage: String? = null
)

data class ThemeValidationResult(
    val isValid: Boolean,
    val errors: List<String> = emptyList()
)

object ThemePackageValidator {
    const val MAX_PACKAGE_BYTES: Long = 20L * 1024L * 1024L // 20 MB

    private val ID_REGEX = Regex("^[a-z0-9][a-z0-9._-]{2,63}$")
    private val HEX_COLOR_REGEX = Regex("^#([0-9a-fA-F]{6}|[0-9a-fA-F]{8})$")
    private val PACKAGE_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")
    private val ALLOWED_ASSET_EXTENSIONS = setOf("png", "jpg", "jpeg", "webp", "ttf", "otf", "json")
    private val BLOCKED_EXTENSIONS = setOf("dex", "so", "apk", "jar", "sh", "exe", "js", "kts")

    fun validateManifest(manifest: ThemeManifest): ThemeValidationResult {
        val errors = mutableListOf<String>()

        if (!ID_REGEX.matches(manifest.id)) {
            errors += "Invalid theme id: must be 3-64 lowercase alphanumeric characters (._-)."
        }
        if (manifest.name.isBlank() || manifest.name.length > 64) {
            errors += "Theme name must be 1-64 characters."
        }
        if (manifest.version < 1) {
            errors += "Theme version must be >= 1."
        }
        manifest.accentColorHex?.let { hex ->
            if (!HEX_COLOR_REGEX.matches(hex)) {
                errors += "Invalid accentColorHex: expected #RRGGBB or #AARRGGBB."
            }
        }
        manifest.wallpaperAsset?.let { asset ->
            if (!isSafeAssetPath(asset)) {
                errors += "Unsafe or unsupported wallpaperAsset path."
            }
        }
        manifest.iconPackPackage?.let { pkg ->
            if (!PACKAGE_REGEX.matches(pkg)) {
                errors += "Invalid iconPackPackage name."
            }
        }

        return ThemeValidationResult(isValid = errors.isEmpty(), errors = errors)
    }

    fun isSafeAssetPath(relativePath: String): Boolean {
        if (relativePath.isBlank()) return false
        if (relativePath.startsWith("/") || relativePath.contains('\\')) return false
        if (relativePath.split("/").any { it == ".." || it.isBlank() }) return false
        val ext = relativePath.substringAfterLast('.', missingDelimiterValue = "").lowercase()
        if (ext in BLOCKED_EXTENSIONS) return false
        return ext in ALLOWED_ASSET_EXTENSIONS
    }

    fun isWithinSizeLimit(byteSize: Long): Boolean = byteSize in 1..MAX_PACKAGE_BYTES
}
