package dev.aether.launcher.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "home_items",
    indices = [Index(value = ["profileId", "container", "page"])]
)
data class HomeItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val profileId: String = "default",
    val container: String,
    val itemType: String,
    val page: Int,
    val column: Int,
    val row: Int,
    val spanX: Int = 1,
    val spanY: Int = 1,
    val componentKey: String? = null,
    val folderId: Long? = null,
    val appWidgetId: Int? = null,
    val providerComponent: String? = null
)

@Entity(tableName = "folders")
data class FolderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val style: String = "GRID",
    val isLocked: Boolean = false,
    val customIconUri: String? = null
)

@Entity(
    tableName = "folder_items",
    primaryKeys = ["folderId", "componentKey"]
)
data class FolderItemEntity(
    val folderId: Long,
    val componentKey: String,
    val position: Int
)

@Entity(tableName = "app_metadata")
data class AppMetadataEntity(
    @PrimaryKey val componentKey: String,
    val customLabel: String? = null,
    val customIconUri: String? = null,
    val isHidden: Boolean = false,
    val isLocked: Boolean = false,
    val categoryOverride: String? = null,
    val launchCount: Int = 0,
    val lastLaunchedMs: Long = 0L
)

@Entity(tableName = "context_profiles")
data class ContextProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val triggerType: String,
    val triggerValue: String,
    val isEnabled: Boolean = true
)

@Entity(tableName = "automation_rules")
data class AutomationRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val conditionType: String,
    val conditionValue: String,
    val actionType: String,
    val actionValue: String,
    val isEnabled: Boolean = true
)