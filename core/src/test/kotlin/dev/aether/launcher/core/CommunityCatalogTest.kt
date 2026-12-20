package dev.aether.launcher.core

import dev.aether.launcher.core.theme.CommunityCatalogFilter
import dev.aether.launcher.core.theme.CommunityThemeListing
import dev.aether.launcher.core.theme.ModerationStatus
import dev.aether.launcher.core.theme.ThemeManifest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CommunityCatalogTest {

    private val validHash = "a".repeat(64)

    private fun baseListing(
        id: String = "qui.nord",
        name: String = "Nord Minimal",
        status: ModerationStatus = ModerationStatus.APPROVED,
        url: String = "https://example.com/themes/nord.zip",
        sha256: String = validHash,
        size: Long = 1024L,
        tags: List<String> = listOf("minimal", "dark")
    ) = CommunityThemeListing(
        manifest = ThemeManifest(id = id, name = name, version = 1, author = "QUI"),
        summary = "Clean nordic theme",
        tags = tags,
        packageUrl = url,
        sha256Hex = sha256,
        sizeBytes = size,
        updatedAtEpochMs = 1L,
        moderationStatus = status,
        downloadCount = 42L
    )

    @Test
    fun rejectsUnapprovedOrInsecureListings() {
        assertTrue(CommunityCatalogFilter.isSafeToDisplay(baseListing()))
        assertFalse(CommunityCatalogFilter.isSafeToDisplay(baseListing(status = ModerationStatus.PENDING_REVIEW)))
        assertFalse(CommunityCatalogFilter.isSafeToDisplay(baseListing(url = "http://insecure.example/t.zip")))
        assertFalse(CommunityCatalogFilter.isSafeToDisplay(baseListing(sha256 = "bad")))
        assertFalse(CommunityCatalogFilter.isSafeToDisplay(baseListing(size = 0L)))
    }

    @Test
    fun filtersByTagAndQuery() {
        val list = listOf(
            baseListing(id = "qui.nord", name = "Nord Minimal", tags = listOf("minimal", "dark")),
            baseListing(id = "qui.sun", name = "Solar Light", tags = listOf("light")),
            baseListing(id = "qui.pend", name = "Pending Theme", status = ModerationStatus.PENDING_REVIEW)
        )
        val minimal = CommunityCatalogFilter.filterApproved(list, tag = "minimal")
        assertEquals(1, minimal.size)
        assertEquals("qui.nord", minimal.first().manifest.id)

        val solar = CommunityCatalogFilter.filterApproved(list, query = "solar")
        assertEquals(1, solar.size)
        assertEquals("qui.sun", solar.first().manifest.id)
    }
}
