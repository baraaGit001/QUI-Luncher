package dev.aether.launcher.data.apps

import android.content.ComponentCallbacks2
import android.content.Context
import android.content.pm.LauncherApps
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.aether.launcher.core.model.AppKey
import dev.aether.launcher.data.icons.IconPackLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IconCache @Inject constructor(
    @ApplicationContext context: Context,
    private val iconPackLoader: IconPackLoader
) {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val densityDpi = context.resources.displayMetrics.densityDpi
    private val maxKb = (Runtime.getRuntime().maxMemory() / 1024L / 8L).toInt().coerceAtLeast(8192)

    private val memoryCache = object : LruCache<String, ImageBitmap>(maxKb) {
        override fun sizeOf(key: String, value: ImageBitmap): Int =
            (value.width * value.height * 4) / 1024
    }

    suspend fun getIcon(key: AppKey, targetPx: Int = 192): ImageBitmap? {
        val cacheKey = cacheKey(key, targetPx)
        memoryCache.get(cacheKey)?.let { return it }
        return withContext(Dispatchers.IO) {
            val activityInfo = launcherApps.getActivityList(
                key.componentName.packageName,
                key.userHandle
            ).firstOrNull { it.componentName == key.componentName } ?: return@withContext null

            val drawable = iconPackLoader.getIconForComponent(key.componentName) ?: activityInfo.getBadgedIcon(densityDpi)
            val bitmap = drawableToBitmap(drawable, targetPx).asImageBitmap()
            memoryCache.put(cacheKey, bitmap)
            bitmap
        }
    }

    fun evictPackage(packageName: String) {
        val prefix = "$packageName/"
        memoryCache.snapshot().keys
            .filter { it.startsWith(prefix) }
            .forEach { memoryCache.remove(it) }
    }

    fun trimMemory(level: Int) {
        when {
            level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND -> memoryCache.evictAll()
            level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN -> memoryCache.trimToSize(maxKb / 2)
        }
    }

    fun clear() {
        memoryCache.evictAll()
    }

    private fun cacheKey(key: AppKey, targetPx: Int): String = "${key.stableId}@$targetPx"

    private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            val existing = drawable.bitmap
            return if (existing.width == sizePx && existing.height == sizePx) {
                existing
            } else {
                Bitmap.createScaledBitmap(existing, sizePx, sizePx, true)
            }
        }
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}