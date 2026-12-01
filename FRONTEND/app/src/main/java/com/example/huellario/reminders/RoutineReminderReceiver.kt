package com.example.huellario.reminders

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.huellario.MainActivity

/**
 * Recibe la alarma de una rutina y muestra la notificación de recordatorio.
 */
class RoutineReminderReceiver : BroadcastReceiver() {

    companion object {
        const val EXTRA_TITLE = "titulo"
        const val EXTRA_PET = "mascota"
        const val EXTRA_PRIORITY = "prioridad"
        const val EXTRA_NOTIFICATION_ID = "id_notificacion"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return

        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Rutina"
        val pet = intent.getStringExtra(EXTRA_PET)
        val priority = when (intent.getStringExtra(EXTRA_PRIORITY)?.uppercase()) {
            "ALTA" -> "Prioridad alta"
            "BAJA" -> "Prioridad baja"
            else -> "Prioridad media"
        }
        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, title.hashCode())

        // Al tocar la notificación se abre la app
        val openApp = PendingIntent.getActivity(
            context, notificationId,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, RoutineReminderScheduler.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("Es hora de: $title")
            .setContentText(if (pet.isNullOrBlank()) priority else "$pet · $priority")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }
}
