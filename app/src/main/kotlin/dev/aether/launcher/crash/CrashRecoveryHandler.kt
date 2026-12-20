package dev.aether.launcher.crash

import android.content.Context
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter

/**
 * Installs a lightweight uncaught-exception handler that records the most recent
 * crash stack trace locally (no network upload, no PII) and tracks rapid crash loops.
 */
object CrashRecoveryHandler {
    private const val CRASH_FILE = "last_crash.txt"
    private const val META_FILE = "crash_loop_meta.txt"
    private const val MAX_REPORT_BYTES = 8 * 1024
    private const val LOOP_WINDOW_MS = 30_000L
    private const val LOOP_THRESHOLD = 2

    fun install(context: Context) {
        val appContext = context.applicationContext
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching { recordCrash(appContext, thread.name, throwable) }
            previousHandler?.uncaughtException(thread, throwable)
        }
    }

    fun isInCrashLoop(context: Context, nowMs: Long = System.currentTimeMillis()): Boolean {
        val file = File(context.applicationContext.filesDir, META_FILE)
        if (!file.exists()) return false
        val timestamps = runCatching {
            file.readLines()
                .mapNotNull { it.trim().toLongOrNull() }
                .filter { nowMs - it in 0L..LOOP_WINDOW_MS }
        }.getOrDefault(emptyList())
        return timestamps.size >= LOOP_THRESHOLD
    }

    fun readLastCrash(context: Context): String? {
        val file = File(context.applicationContext.filesDir, CRASH_FILE)
        if (!file.exists()) return null
        return runCatching { file.readText() }.getOrNull()
    }

    fun clearCrashState(context: Context) {
        val dir = context.applicationContext.filesDir
        runCatching { File(dir, CRASH_FILE).delete() }
        runCatching { File(dir, META_FILE).delete() }
    }

    private fun recordCrash(context: Context, threadName: String, throwable: Throwable) {
        val nowMs = System.currentTimeMillis()
        val dir = context.filesDir
        val trace = StringWriter().use { sw ->
            PrintWriter(sw).use { pw -> throwable.printStackTrace(pw) }
            sw.toString()
        }
        val report = buildString {
            appendLine("timestampMs=$nowMs")
            appendLine("thread=$threadName")
            append(trace)
        }.take(MAX_REPORT_BYTES)

        File(dir, CRASH_FILE).writeText(report)

        val metaFile = File(dir, META_FILE)
        val recent = if (metaFile.exists()) {
            metaFile.readLines()
                .mapNotNull { it.trim().toLongOrNull() }
                .filter { nowMs - it in 0L..LOOP_WINDOW_MS }
        } else {
            emptyList()
        }
        val updated = (recent + nowMs).takeLast(LOOP_THRESHOLD + 2)
        metaFile.writeText(updated.joinToString("\n"))
    }
}