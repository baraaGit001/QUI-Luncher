package dev.aether.launcher.data.theme

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.aether.launcher.core.theme.ThemeManifest
import dev.aether.launcher.core.theme.ThemePackageValidator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Offline cache for validated, declarative theme packages.
 * Stores files strictly inside app-private storage with canonical-path jail checks.
 */
@Singleton
class ThemeCacheManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val cacheRoot: File
        get() = File(context.filesDir, "theme_cache").apply { if (!exists()) mkdirs() }

    suspend fun saveManifestJson(manifest: ThemeManifest, rawJson: String): Result<File> =
        withContext(Dispatchers.IO) {
            runCatching {
                val validation = ThemePackageValidator.validateManifest(manifest)
                require(validation.isValid) {
                    "Invalid theme manifest: ${validation.errors.joinToString("; ")}"
                }
                val bytes = rawJson.toByteArray(Charsets.UTF_8)
                require(ThemePackageValidator.isWithinSizeLimit(bytes.size.toLong())) {
                    "Theme manifest exceeds package size limit."
                }
                val target = resolveSafeFile(manifest.id, "manifest.json")
                target.parentFile?.mkdirs()
                target.writeBytes(bytes)
                target
            }
        }

    suspend fun saveValidatedAsset(
        themeId: String,
        relativePath: String,
        bytes: ByteArray
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            require(ThemePackageValidator.isSafeAssetPath(relativePath)) {
                "Blocked unsafe theme asset path: $relativePath"
            }
            require(ThemePackageValidator.isWithinSizeLimit(bytes.size.toLong())) {
                "Theme asset exceeds size limit."
            }
            val target = resolveSafeFile(themeId, relativePath)
            target.parentFile?.mkdirs()
            target.writeBytes(bytes)
            target
        }
    }

    suspend fun loadManifestJson(themeId: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            val file = resolveSafeFile(themeId, "manifest.json")
            if (file.exists() && file.isFile) file.readText(Charsets.UTF_8) else null
        }.getOrNull()
    }

    suspend fun listCachedThemeIds(): List<String> = withContext(Dispatchers.IO) {
        cacheRoot.listFiles()
            ?.filter { it.isDirectory && File(it, "manifest.json").isFile }
            ?.map { it.name }
            ?.sorted()
            .orEmpty()
    }

    suspend fun evictTheme(themeId: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val dir = resolveSafeDir(themeId)
            if (dir.exists()) dir.deleteRecursively() else false
        }.getOrDefault(false)
    }

    private fun resolveSafeDir(themeId: String): File {
        require(themeId.matches(Regex("^[a-z0-9][a-z0-9._-]{2,63}$"))) {
            "Invalid theme cache id: $themeId"
        }
        val dir = File(cacheRoot, themeId)
        val rootCanonical = cacheRoot.canonicalPath + File.separator
        require(dir.canonicalPath.startsWith(rootCanonical)) {
            "Theme directory escaped cache root."
        }
        return dir
    }

    private fun resolveSafeFile(themeId: String, relativePath: String): File {
        val dir = resolveSafeDir(themeId)
        val target = File(dir, relativePath)
        val dirCanonical = dir.canonicalPath + File.separator
        require(target.canonicalPath.startsWith(dirCanonical)) {
            "Theme asset escaped theme directory."
        }
        return target
    }
}
