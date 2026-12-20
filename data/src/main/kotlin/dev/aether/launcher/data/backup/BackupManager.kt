package dev.aether.launcher.data.backup

import dev.aether.launcher.core.model.LauncherSettings
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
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
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val createdAtMs: Long = System.currentTimeMillis(),
    val settings: LauncherSettings,
    val homeItems: List<BackupHomeItem>
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 2
    }
}

@Serializable
private data class EncryptedBackupEnvelope(
    val format: String = "QUI_ENC_V1",
    val iterations: Int = 100_000,
    val saltB64: String,
    val ivB64: String,
    val ciphertextB64: String
)

@Singleton
class BackupManager @Inject constructor() {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    private val random = SecureRandom()

    fun encode(backup: LauncherBackup): String = json.encodeToString(backup)

    fun decode(raw: String): Result<LauncherBackup> = runCatching {
        val parsed = json.decodeFromString<LauncherBackup>(raw)
        require(parsed.schemaVersion in 1..LauncherBackup.CURRENT_SCHEMA_VERSION) {
            "Unsupported backup schema version: ${parsed.schemaVersion}"
        }
        parsed
    }

    fun writeToFile(target: File, backup: LauncherBackup): Result<File> =
        atomicWrite(target, encode(backup).toByteArray(Charsets.UTF_8))

    fun readFromFile(source: File): Result<LauncherBackup> = runCatching {
        decode(source.readText(Charsets.UTF_8)).getOrThrow()
    }

    fun writeEncryptedToFile(
        target: File,
        backup: LauncherBackup,
        passphrase: CharArray
    ): Result<File> = runCatching {
        require(passphrase.isNotEmpty()) { "Backup passphrase must not be empty." }
        val salt = ByteArray(16).also(random::nextBytes)
        val iv = ByteArray(12).also(random::nextBytes)
        val iterations = 100_000
        val key = deriveKey(passphrase, salt, iterations)

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(128, iv))
        val plaintext = encode(backup).toByteArray(Charsets.UTF_8)
        val ciphertext = cipher.doFinal(plaintext)

        val encoder = Base64.getEncoder()
        val envelope = EncryptedBackupEnvelope(
            iterations = iterations,
            saltB64 = encoder.encodeToString(salt),
            ivB64 = encoder.encodeToString(iv),
            ciphertextB64 = encoder.encodeToString(ciphertext)
        )
        atomicWrite(target, json.encodeToString(envelope).toByteArray(Charsets.UTF_8)).getOrThrow()
    }

    fun readEncryptedFromFile(
        source: File,
        passphrase: CharArray
    ): Result<LauncherBackup> = runCatching {
        require(passphrase.isNotEmpty()) { "Backup passphrase must not be empty." }
        val envelope = json.decodeFromString<EncryptedBackupEnvelope>(source.readText(Charsets.UTF_8))
        require(envelope.format == "QUI_ENC_V1") { "Unsupported encrypted backup format." }

        val decoder = Base64.getDecoder()
        val salt = decoder.decode(envelope.saltB64)
        val iv = decoder.decode(envelope.ivB64)
        val ciphertext = decoder.decode(envelope.ciphertextB64)
        val key = deriveKey(passphrase, salt, envelope.iterations)

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
        val plaintext = cipher.doFinal(ciphertext).toString(Charsets.UTF_8)
        decode(plaintext).getOrThrow()
    }

    private fun deriveKey(passphrase: CharArray, salt: ByteArray, iterations: Int): SecretKeySpec {
        val spec = PBEKeySpec(passphrase, salt, iterations, 256)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val derived = factory.generateSecret(spec).encoded
        spec.clearPassword()
        return SecretKeySpec(derived, "AES")
    }

    private fun atomicWrite(target: File, bytes: ByteArray): Result<File> = runCatching {
        target.parentFile?.mkdirs()
        val tmp = File(target.parentFile, "${target.name}.tmp")
        FileOutputStream(tmp).use { out ->
            out.write(bytes)
            out.flush()
            out.fd.sync()
        }
        if (target.exists() && !target.delete()) {
            // Fallback overwrite only if delete failed on legacy FS
            tmp.copyTo(target, overwrite = true)
            tmp.delete()
        } else if (!tmp.renameTo(target)) {
            tmp.copyTo(target, overwrite = true)
            tmp.delete()
        }
        target
    }
}
