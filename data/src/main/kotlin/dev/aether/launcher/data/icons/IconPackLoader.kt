package dev.aether.launcher.data.icons

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.drawable.Drawable
import android.util.Xml
import androidx.core.content.res.ResourcesCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import javax.inject.Inject
import javax.inject.Singleton

data class IconPackInfo(
    val packageName: String,
    val label: String
)

@Singleton
class IconPackLoader @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val packageManager: PackageManager = context.packageManager
    private var loadedPackage: String = ""
    private var packResources: Resources? = null
    private var componentMap: Map<String, String> = emptyMap()

    fun getInstalledIconPacks(): List<IconPackInfo> {
        val intentActions = listOf(
            "org.adw.launcher.THEMES",
            "com.novalauncher.THEME",
            "com.anddoes.launcher.THEME"
        )
        return intentActions
            .flatMap { action ->
                packageManager.queryIntentActivities(Intent(action), PackageManager.GET_META_DATA)
            }
            .distinctBy { it.activityInfo.packageName }
            .map { info ->
                IconPackInfo(
                    packageName = info.activityInfo.packageName,
                    label = info.loadLabel(packageManager).toString()
                )
            }
            .sortedBy { it.label.lowercase() }
    }

    suspend fun loadPack(packageName: String): Boolean = withContext(Dispatchers.IO) {
        if (packageName.isBlank()) {
            loadedPackage = ""
            packResources = null
            componentMap = emptyMap()
            return@withContext true
        }
        if (loadedPackage == packageName && packResources != null) return@withContext true

        runCatching {
            val res = packageManager.getResourcesForApplication(packageName)
            val parsed = parseAppFilter(res, packageName)
            loadedPackage = packageName
            packResources = res
            componentMap = parsed
            true
        }.getOrDefault(false)
    }

    fun getIconForComponent(componentName: ComponentName): Drawable? {
        val res = packResources ?: return null
        val key = "ComponentInfo{${componentName.packageName}/${componentName.className}}"
        val drawableName = componentMap[key] ?: return null
        val resId = res.getIdentifier(drawableName, "drawable", loadedPackage)
        if (resId == 0) return null
        return runCatching { ResourcesCompat.getDrawable(res, resId, null) }.getOrNull()
    }

    private fun parseAppFilter(res: Resources, packageName: String): Map<String, String> {
        val map = mutableMapOf<String, String>()
        val xmlId = res.getIdentifier("appfilter", "xml", packageName)
        val parser: XmlPullParser = if (xmlId != 0) {
            res.getXml(xmlId)
        } else {
            val stream = runCatching { res.assets.open("appfilter.xml") }.getOrNull() ?: return emptyMap()
            Xml.newPullParser().apply { setInput(stream, "UTF-8") }
        }

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            if (eventType == XmlPullParser.START_TAG && parser.name == "item") {
                val component = parser.getAttributeValue(null, "component")
                val drawable = parser.getAttributeValue(null, "drawable")
                if (!component.isNullOrBlank() && !drawable.isNullOrBlank()) {
                    map[component] = drawable
                }
            }
            eventType = parser.next()
        }
        return map
    }
}