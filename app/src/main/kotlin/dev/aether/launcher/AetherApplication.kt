package dev.aether.launcher

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import dev.aether.launcher.crash.CrashRecoveryHandler
import dev.aether.launcher.data.apps.IconCache
import javax.inject.Inject

@HiltAndroidApp
class AetherApplication : Application() {

    @Inject
    lateinit var iconCache: IconCache

    override fun onCreate() {
        super.onCreate()
        CrashRecoveryHandler.install(this)
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (::iconCache.isInitialized) {
            iconCache.trimMemory(level)
        }
    }
}