package com.mobileshield.security

import android.app.*
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build

object Alerts {
    fun show(c: Context, title: String, body: String) {
        val nm = c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        val audio = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build()
        val b = if (Build.VERSION.SDK_INT >= 26) {
            val ch = NotificationChannel("alarm", "Fraud alarm", NotificationManager.IMPORTANCE_HIGH)
            ch.setSound(sound, audio)
            ch.enableVibration(true)
            nm.createNotificationChannel(ch)
            Notification.Builder(c, "alarm").setTimeoutAfter(30000)
        } else Notification.Builder(c).setSound(sound).setPriority(Notification.PRIORITY_MAX)
        val id = (title + body).hashCode()
        val open = Intent(c, MainActivity::class.java).putExtra("alert", "$title\n$body")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val pi = PendingIntent.getActivity(c, id, open,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        b.setSmallIcon(android.R.drawable.ic_dialog_alert).setContentTitle(title).setContentText(body)
            .setStyle(Notification.BigTextStyle().bigText("$body\nक्या करें, जानने के लिए दबाएँ"))
            .setContentIntent(pi).setOnlyAlertOnce(true).setAutoCancel(true)
        val n = b.build()
        n.flags = n.flags or Notification.FLAG_INSISTENT
        nm.notify(id, n)
    }
}
