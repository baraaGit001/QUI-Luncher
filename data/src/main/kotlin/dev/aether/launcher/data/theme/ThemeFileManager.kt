package dev.aether.launcher.data.theme

import dev.aether.launcher.core.theme.ShareableTheme
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ThemeFileManager @Inject constructor() {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    fun exportToJson(theme: ShareableTheme): String = json.encodeToString(theme)

    fun importFromJson(raw: String): Result<ShareableTheme> = runCatching {
        json.decodeFromString<ShareableTheme>(raw)
    }
}