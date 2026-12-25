package com.mobileshield.security

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class MessageGuard : NotificationListenerService() {
    private val apps = setOf("com.whatsapp", "com.whatsapp.w4b", "com.google.android.apps.messaging",
        "com.samsung.android.messaging", "com.android.mms")

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName !in apps) return
        val n = sbn.notification
        val from = n.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = (n.extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?: n.extras.getCharSequence(Notification.EXTRA_TEXT))?.toString().orEmpty()
        val flags = Scanner.scan(text).toMutableList()
        if (Scanner.isForeign(from)) flags.add(
            if (n.category == Notification.CATEGORY_CALL) "विदेशी नंबर से कॉल, न उठाएँ" else "विदेशी नंबर से मैसेज")
        if (flags.isNotEmpty()) Alerts.show(this, "⚠ सावधान: $from", flags.joinToString("\n"))
    }
}
