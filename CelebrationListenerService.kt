package com.siuuunotifier.app

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class CelebrationListenerService : NotificationListenerService() {

    private lateinit var overlayManager: CelebrationOverlayManager
    private var lastTriggerMs = 0L

    private val messagingPackages = setOf(
        "com.whatsapp",
        "com.whatsapp.w4b",
        "com.google.android.apps.messaging",
        "com.samsung.android.messaging",
        "org.telegram.messenger",
        "com.instagram.android",
        "com.facebook.orca"
    )

    override fun onCreate() {
        super.onCreate()
        overlayManager = CelebrationOverlayManager(applicationContext)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        if (sbn.packageName !in messagingPackages) return

        // Simple debounce so burst notifications don't overlap
        val now = System.currentTimeMillis()
        if (now - lastTriggerMs < 2500L) return
        lastTriggerMs = now

        overlayManager.showCelebration()
    }
}
