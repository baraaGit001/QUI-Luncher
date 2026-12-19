package dev.aether.launcher.data.sharing

import dev.aether.launcher.data.backup.LauncherBackup
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.Base64
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LayoutShareCodec @Inject constructor() {
    private val json = Json { ignoreUnknownKeys = true }
    private val prefix = "aether://layout?d="

    fun encodeShareLink(backup: LauncherBackup): String {
        val raw = json.encodeToString(backup).toByteArray(Charsets.UTF_8)
        val encoded = Base64.getUrlEncoder().withoutPadding().encodeToString(raw)
        return "$prefix$encoded"
    }

    fun decodeShareLink(link: String): Result<LauncherBackup> = runCatching {
        val payload = link.removePrefix(prefix).trim()
        val decoded = Base64.getUrlDecoder().decode(payload).toString(Charsets.UTF_8)
        json.decodeFromString<LauncherBackup>(decoded)
    }
}