package dev.aether.launcher.data.apps

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherApps
import android.content.pm.ShortcutInfo
import android.os.Build
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.aether.launcher.core.model.AppCategory
import dev.aether.launcher.core.model.AppEntry
import dev.aether.launcher.core.model.AppKey
import dev.aether.launcher.data.badges.NotificationBadgeStore
import dev.aether.launcher.data.db.AppMetadataDao
import dev.aether.launcher.data.db.AppMetadataEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val iconCache: IconCache,
    private val metadataDao: AppMetadataDao,
    private val badgeStore: NotificationBadgeStore
) {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val userManager = context.getSystemService(UserManager::class.java)
    private val rawApps = MutableStateFlow<List<AppEntry>>(emptyList())

    val apps: Flow<List<AppEntry>> = combine(
        rawApps,
        metadataDao.observeAll(),
        badgeStore.counts
    ) { installed, metadata, badges ->
        val metaMap = metadata.associateBy { it.componentKey }
        installed.map { entry ->
            val meta = metaMap[entry.key.stableId]
            entry.copy(
                customLabel = meta?.customLabel,
                isHidden = meta?.isHidden ?: false,
                isLocked = meta?.isLocked ?: false,
                launchCount = meta?.launchCount ?: 0,
                lastLaunchedMs = meta?.lastLaunchedMs ?: 0L,
                category = meta?.categoryOverride?.let { runCatching { AppCategory.valueOf(it) }.getOrNull() }
                    ?: entry.category,
                badgeCount = badges[entry.packageName] ?: 0
            )
        }.sortedBy { it.displayLabel.lowercase() }
    }

    init {
        launcherApps.registerCallback(object : LauncherApps.Callback() {
            override fun onPackageRemoved(packageName: String, user: UserHandle) {
                iconCache.evictPackage(packageName)
                rawApps.value = rawApps.value.filterNot {
                    it.packageName == packageName && it.key.userHandle == user
                }
            }

            override fun onPackageAdded(packageName: String, user: UserHandle) {
                val added = loadPackage(packageName, user)
                rawApps.value = (rawApps.value + added).distinctBy { it.key.stableId }
            }

            override fun onPackageChanged(packageName: String, user: UserHandle) {
                iconCache.evictPackage(packageName)
                val updated = loadPackage(packageName, user)
                rawApps.value = (rawApps.value.filterNot {
                    it.packageName == packageName && it.key.userHandle == user
                } + updated)
            }

            override fun onPackagesAvailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) {
                packageNames.forEach { onPackageChanged(it, user) }
            }

            override fun onPackagesUnavailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) {
                packageNames.forEach { onPackageRemoved(it, user) }
            }
        })
    }

    suspend fun refresh() = withContext(Dispatchers.IO) {
        val all = userManager.userProfiles.flatMap { user ->
            launcherApps.getActivityList(null, user).map { info ->
                AppEntry(
                    key = AppKey(info.componentName, user),
                    label = info.label.toString(),
                    packageName = info.componentName.packageName,
                    category = mapCategory(info.applicationInfo),
                    installTimeMs = info.firstInstallTime
                )
            }
        }.filterNot { it.packageName == context.packageName }
        rawApps.value = all
    }

    suspend fun launch(entry: AppEntry) {
        runCatching {
            launcherApps.startMainActivity(entry.key.componentName, entry.key.userHandle, null, null)
            updateMetadata(entry) { current ->
                current.copy(
                    launchCount = current.launchCount + 1,
                    lastLaunchedMs = System.currentTimeMillis()
                )
            }
        }
    }

    suspend fun setHidden(entry: AppEntry, hidden: Boolean) = withContext(Dispatchers.IO) {
        updateMetadata(entry) { it.copy(isHidden = hidden) }
    }

    suspend fun setLocked(entry: AppEntry, locked: Boolean) = withContext(Dispatchers.IO) {
        updateMetadata(entry) { it.copy(isLocked = locked) }
    }

    suspend fun setCustomLabel(entry: AppEntry, customLabel: String?) = withContext(Dispatchers.IO) {
        val cleaned = customLabel?.trim()?.takeIf { it.isNotEmpty() }
        updateMetadata(entry) { it.copy(customLabel = cleaned) }
    }

    fun getAppShortcuts(entry: AppEntry): List<ShortcutInfo> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1) return emptyList()
        if (!launcherApps.hasShortcutHostPermission()) return emptyList()
        return runCatching {
            val query = LauncherApps.ShortcutQuery().apply {
                setQueryFlags(
                    LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                        LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or
                        LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED
                )
                setPackage(entry.packageName)
                setActivity(entry.key.componentName)
            }
            launcherApps.getShortcuts(query, entry.key.userHandle).orEmpty()
        }.getOrDefault(emptyList())
    }

    fun launchShortcut(shortcut: ShortcutInfo) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1) return
        runCatching {
            launcherApps.startShortcut(shortcut, null, null)
        }
    }

    private suspend fun updateMetadata(
        entry: AppEntry,
        transform: (AppMetadataEntity) -> AppMetadataEntity
    ) {
        val existing = metadataDao.observeAll().first()
            .firstOrNull { it.componentKey == entry.key.stableId }
            ?: AppMetadataEntity(
                componentKey = entry.key.stableId,
                customLabel = entry.customLabel,
                isHidden = entry.isHidden,
                isLocked = entry.isLocked,
                launchCount = entry.launchCount,
                lastLaunchedMs = entry.lastLaunchedMs
            )
        metadataDao.upsert(transform(existing))
    }

    private fun loadPackage(packageName: String, user: UserHandle): List<AppEntry> =
        launcherApps.getActivityList(packageName, user).map { info ->
            AppEntry(
                key = AppKey(info.componentName, user),
                label = info.label.toString(),
                packageName = info.componentName.packageName,
                category = mapCategory(info.applicationInfo),
                installTimeMs = info.firstInstallTime
            )
        }

    private fun mapCategory(info: ApplicationInfo): AppCategory {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return when (info.category) {
                ApplicationInfo.CATEGORY_GAME -> AppCategory.GAMES
                ApplicationInfo.CATEGORY_AUDIO,
                ApplicationInfo.CATEGORY_VIDEO,
                ApplicationInfo.CATEGORY_IMAGE -> AppCategory.MEDIA
                ApplicationInfo.CATEGORY_SOCIAL -> AppCategory.SOCIAL
                ApplicationInfo.CATEGORY_PRODUCTIVITY -> AppCategory.PRODUCTIVITY
                ApplicationInfo.CATEGORY_MAPS -> AppCategory.TRAVEL
                else -> AppCategory.OTHER
            }
        }
        return AppCategory.OTHER
    }

    fun isMainProfile(user: UserHandle): Boolean = user == Process.myUserHandle()
}
