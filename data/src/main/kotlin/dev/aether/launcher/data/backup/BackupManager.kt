package dev.aether.launcher.data.backup

import dev.aether.launcher.core.model.LauncherSettings
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class BackupHomeItem(
    val profileId: String,
    val container: String,
    val itemType: String,
    val page: Int,
    val column: Int,
    val row: Int,
    val spanX: Int,
    val spanY: Int,
    val componentKey: String? = null
)

@Serializable
data class LauncherBackup(
    val schemaVersion: Int = 1,
    val createdAtMs: Long = System.currentTimeMillis(),
    val settings: LauncherSettings,
    val homeItems: List<BackupHomeItem>
)

@Singleton
class BackupManager @Inject constructor() {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    fun encode(backup: LauncherBackup): String = json.encodeToString(backup)

    fun decode(raw: String): Result<LauncherBackup> = runCatching {
        json.decodeFromString<LauncherBackup>(raw)
    }

    fun writeToFile(target: File, backup: LauncherBackup): Result<File> = runCatching {
        target.parentFile?.mkdirs()
        target.writeText(encode(backup), Charsets.UTF_8)
        target
    }

    fun readFromFile(source: File): Result<LauncherBackup> = runCatching {
        decode(source.readText(Charsets.UTF_8)).getOrThrow()
    }
}