package dev.aether.launcher.data.apps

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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IconCache @Inject constructor(
    @ApplicationContext context: Context
) {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val densityDpi = context.resources.displayMetrics.densityDpi
    private val maxKb = (Runtime.getRuntime().maxMemory() / 1024L / 8L).toInt().coerceAtLeast(8192)

    private val memoryCache = object : LruCache<String, ImageBitmap>(maxKb) {
        override fun sizeOf(key: String, value: ImageBitmap): Int =
            (value.width * value.height * 4) / 1024
    }

    suspend fun getIcon(key: AppKey, targetPx: Int = 192): ImageBitmap? {
        memoryCache.get(key.stableId)?.let { return it }
        return withContext(Dispatchers.IO) {
            val activityInfo = launcherApps.getActivityList(
                key.componentName.packageName,
                key.userHandle
            ).firstOrNull { it.componentName == key.componentName } ?: return@withContext null

            val drawable = activityInfo.getBadgedIcon(densityDpi)
            val bitmap = drawableToBitmap(drawable, targetPx).asImageBitmap()
            memoryCache.put(key.stableId, bitmap)
            bitmap
        }
    }

    fun evictPackage(packageName: String) {
        memoryCache.snapshot().keys
            .filter { it.startsWith("$packageName/") }
            .forEach { memoryCache.remove(it) }
    }

    private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return Bitmap.createScaledBitmap(drawable.bitmap, sizePx, sizePx, true)
        }
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}