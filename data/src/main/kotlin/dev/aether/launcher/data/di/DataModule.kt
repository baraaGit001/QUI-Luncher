package dev.aether.launcher.data.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.aether.launcher.data.db.AppMetadataDao
import dev.aether.launcher.data.db.FolderDao
import dev.aether.launcher.data.db.HomeItemDao
import dev.aether.launcher.data.db.LauncherDatabase
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): LauncherDatabase =
        Room.databaseBuilder(context, LauncherDatabase::class.java, "aether_launcher.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideHomeItemDao(db: LauncherDatabase): HomeItemDao = db.homeItemDao()
    @Provides fun provideFolderDao(db: LauncherDatabase): FolderDao = db.folderDao()
    @Provides fun provideAppMetadataDao(db: LauncherDatabase): AppMetadataDao = db.appMetadataDao()
}