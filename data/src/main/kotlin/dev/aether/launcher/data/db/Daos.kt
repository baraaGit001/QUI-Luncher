package dev.aether.launcher.data.db

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface HomeItemDao {
    @Query("SELECT * FROM home_items WHERE profileId = :profileId ORDER BY container, page, row, column")
    fun observeForProfile(profileId: String): Flow<List<HomeItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<HomeItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: HomeItemEntity): Long

    @Query("DELETE FROM home_items WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COUNT(*) FROM home_items WHERE profileId = :profileId")
    suspend fun countForProfile(profileId: String): Int
}

@Dao
interface FolderDao {
    @Query("SELECT * FROM folders")
    fun observeFolders(): Flow<List<FolderEntity>>

    @Query("SELECT * FROM folder_items ORDER BY position ASC")
    fun observeFolderItems(): Flow<List<FolderItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFolder(folder: FolderEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFolderItems(items: List<FolderItemEntity>)
}

@Dao
interface AppMetadataDao {
    @Query("SELECT * FROM app_metadata")
    fun observeAll(): Flow<List<AppMetadataEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: AppMetadataEntity)

    @Query(
        """
        UPDATE app_metadata 
        SET launchCount = launchCount + 1, lastLaunchedMs = :timestamp 
        WHERE componentKey = :key
        """
    )
    suspend fun incrementLaunch(key: String, timestamp: Long)
}

@Database(
    entities = [
        HomeItemEntity::class,
        FolderEntity::class,
        FolderItemEntity::class,
        AppMetadataEntity::class,
        ContextProfileEntity::class,
        AutomationRuleEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LauncherDatabase : RoomDatabase() {
    abstract fun homeItemDao(): HomeItemDao
    abstract fun folderDao(): FolderDao
    abstract fun appMetadataDao(): AppMetadataDao
}