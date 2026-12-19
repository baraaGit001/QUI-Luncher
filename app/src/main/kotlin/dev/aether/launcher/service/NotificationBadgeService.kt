package dev.aether.launcher.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import dagger.hilt.android.AndroidEntryPoint
import dev.aether.launcher.data.badges.NotificationBadgeStore
import javax.inject.Inject

@AndroidEntryPoint
class NotificationBadgeService : NotificationListenerService() {

    @Inject
    lateinit var badgeStore: NotificationBadgeStore

    override fun onListenerConnected() {
        syncAll()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        syncAll()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        syncAll()
    }

    private fun syncAll() {
        val grouped = activeNotifications
            ?.filter { it.isClearable }
            ?.groupingBy { it.packageName }
            ?.eachCount()
            .orEmpty()
        badgeStore.replaceAll(grouped)
    }
}