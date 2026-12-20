package dev.aether.launcher.core.theme

/**
 * Moderation status for a theme submitted to the QUI community catalog.
 */
enum class ModerationStatus {
    PENDING_REVIEW,
    APPROVED,
    REJECTED,
    REMOVED
}

/**
 * Declarative listing for a free community theme package.
 * Verified via [ThemePackageValidator] before local caching or application.
 */
data class CommunityThemeListing(
    val manifest: ThemeManifest,
    val summary: String,
    val tags: List<String> = emptyList(),
    val previewUrls: List<String> = emptyList(),
    val packageUrl: String,
    val sha256Hex: String,
    val sizeBytes: Long,
    val updatedAtEpochMs: Long,
    val moderationStatus: ModerationStatus = ModerationStatus.PENDING_REVIEW,
    val downloadCount: Long = 0L
)

object CommunityCatalogFilter {
    private val SHA256_REGEX = Regex("^[0-9a-fA-F]{64}$")

    fun isSafeToDisplay(listing: CommunityThemeListing): Boolean {
        if (listing.moderationStatus != ModerationStatus.APPROVED) return false
        if (!listing.packageUrl.startsWith("https://")) return false
        if (!SHA256_REGEX.matches(listing.sha256Hex)) return false
        if (!ThemePackageValidator.isWithinSizeLimit(listing.sizeBytes)) return false
        return ThemePackageValidator.validateManifest(listing.manifest).isValid
    }

    fun filterApproved(
        listings: List<CommunityThemeListing>,
        query: String = "",
        tag: String? = null
    ): List<CommunityThemeListing> {
        val q = query.trim().lowercase()
        val t = tag?.trim()?.lowercase()?.takeIf { it.isNotEmpty() }
        return listings
            .filter { isSafeToDisplay(it) }
            .filter { item ->
                (t == null || item.tags.any { it.lowercase() == t }) &&
                    (q.isEmpty() ||
                        item.manifest.name.lowercase().contains(q) ||
                        item.summary.lowercase().contains(q) ||
                        item.manifest.author.lowercase().contains(q))
            }
            .sortedByDescending { it.downloadCount }
    }
}
