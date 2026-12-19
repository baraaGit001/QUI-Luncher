package dev.aether.launcher.data.layout

import dev.aether.launcher.core.model.AppEntry
import dev.aether.launcher.core.model.FolderStyle
import dev.aether.launcher.core.model.HomeItem
import dev.aether.launcher.data.apps.AppsRepository
import dev.aether.launcher.data.db.FolderDao
import dev.aether.launcher.data.db.HomeItemDao
import dev.aether.launcher.data.db.HomeItemEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HomeLayoutRepository @Inject constructor(
    private val homeItemDao: HomeItemDao,
    private val folderDao: FolderDao,
    private val appsRepository: AppsRepository
) {
    fun observeHomeItems(profileId: String): Flow<List<HomeItem>> = combine(
        homeItemDao.observeForProfile(profileId),
        folderDao.observeFolders(),
        folderDao.observeFolderItems(),
        appsRepository.apps
    ) { entities, folders, folderItems, apps ->
        val appById = apps.associateBy { it.key.stableId }
        val folderById = folders.associateBy { it.id }
        val itemsByFolder = folderItems.groupBy { it.folderId }

        entities.mapNotNull { entity ->
            val container = runCatching { HomeItem.Container.valueOf(entity.container) }
                .getOrDefault(HomeItem.Container.HOME)

            when (entity.itemType) {
                "APP" -> {
                    val app = appById[entity.componentKey] ?: return@mapNotNull null
                    HomeItem.AppShortcut(
                        id = entity.id,
                        container = container,
                        page = entity.page,
                        column = entity.column,
                        row = entity.row,
                        spanX = entity.spanX,
                        spanY = entity.spanY,
                        app = app
                    )
                }
                "FOLDER" -> {
                    val folder = folderById[entity.folderId] ?: return@mapNotNull null
                    val children = itemsByFolder[folder.id].orEmpty()
                        .mapNotNull { appById[it.componentKey] }
                    HomeItem.Folder(
                        id = entity.id,
                        container = container,
                        page = entity.page,
                        column = entity.column,
                        row = entity.row,
                        title = folder.title,
                        style = runCatching { FolderStyle.valueOf(folder.style) }
                            .getOrDefault(FolderStyle.GRID),
                        items = children
                    )
                }
                "WIDGET" -> HomeItem.Widget(
                    id = entity.id,
                    container = container,
                    page = entity.page,
                    column = entity.column,
                    row = entity.row,
                    spanX = entity.spanX,
                    spanY = entity.spanY,
                    appWidgetId = entity.appWidgetId ?: return@mapNotNull null,
                    providerComponent = entity.providerComponent.orEmpty()
                )
                else -> null
            }
        }
    }

    suspend fun seedIfEmpty(profileId: String, apps: List<AppEntry>, dockColumns: Int, homeColumns: Int) {
        if (homeItemDao.countForProfile(profileId) > 0 || apps.isEmpty()) return

        val entities = mutableListOf<HomeItemEntity>()
        apps.take(dockColumns).forEachIndexed { index, app ->
            entities += HomeItemEntity(
                profileId = profileId,
                container = HomeItem.Container.DOCK.name,
                itemType = "APP",
                page = 0,
                column = index,
                row = 0,
                componentKey = app.key.stableId
            )
        }
        apps.drop(dockColumns).take(homeColumns * 2).forEachIndexed { index, app ->
            entities += HomeItemEntity(
                profileId = profileId,
                container = HomeItem.Container.HOME.name,
                itemType = "APP",
                page = 0,
                column = index % homeColumns,
                row = index / homeColumns,
                componentKey = app.key.stableId
            )
        }
        homeItemDao.upsertAll(entities)
    }

    suspend fun removeItem(id: Long) = homeItemDao.deleteById(id)
}