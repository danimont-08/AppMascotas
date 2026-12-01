package com.example.huellario.reminders

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/** Una notificación que la app ya envió. [sentAt] en milisegundos. */
data class SentNotification(
    val id: Long,
    val title: String,
    val text: String,
    val sentAt: Long
)

/**
 * Historial de las notificaciones enviadas, guardado en el teléfono.
 * Es observable: la pantalla de notificaciones y la campana de Inicio se actualizan solas.
 */
object NotificationHistory {
    private const val PREFS = "huellario_notificaciones"
    private const val KEY_ITEMS = "historial"
    private const val KEY_LAST_SEEN = "ultima_vista"
    private const val MAX_ITEMS = 200
    private const val MAX_AGE_MS = 90L * 24 * 60 * 60 * 1000 // se guardan 3 meses

    private val gson = Gson()
    private var prefs: SharedPreferences? = null

    var items by mutableStateOf<List<SentNotification>>(emptyList())
        private set
    var lastSeenAt by mutableLongStateOf(0L)
        private set

    /** Hay notificaciones nuevas desde la última vez que se abrió el historial. */
    val hasUnread: Boolean get() = items.any { it.sentAt > lastSeenAt }

    fun init(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = p
        lastSeenAt = p.getLong(KEY_LAST_SEEN, 0L)
        items = runCatching {
            val type = object : TypeToken<List<SentNotification>>() {}.type
            gson.fromJson<List<SentNotification>>(p.getString(KEY_ITEMS, null), type)
        }.getOrNull().orEmpty()
    }

    @Synchronized
    fun record(context: Context, title: String, text: String, sentAt: Long = System.currentTimeMillis()) {
        init(context)
        val cutoff = sentAt - MAX_AGE_MS
        items = (listOf(SentNotification(sentAt, title, text, sentAt)) + items)
            .filter { it.sentAt >= cutoff }
            .take(MAX_ITEMS)
        save()
    }

    /**
     * Guarda un aviso mostrado dentro de la app (como el de rutinas pendientes de Inicio).
     * No repite el mismo aviso el mismo día.
     */
    @Synchronized
    fun recordAppNotice(title: String, text: String, now: Long = System.currentTimeMillis()) {
        if (prefs == null) return
        val today = java.time.Instant.ofEpochMilli(now).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
        val alreadyToday = items.any {
            it.title == title && it.text == text &&
                java.time.Instant.ofEpochMilli(it.sentAt).atZone(java.time.ZoneId.systemDefault()).toLocalDate() == today
        }
        if (alreadyToday) return
        items = (listOf(SentNotification(now, title, text, now)) + items).take(MAX_ITEMS)
        save()
    }

    fun markAllSeen() {
        lastSeenAt = System.currentTimeMillis()
        prefs?.edit()?.putLong(KEY_LAST_SEEN, lastSeenAt)?.apply()
    }

    fun clear() {
        items = emptyList()
        save()
    }

    private fun save() {
        prefs?.edit()?.putString(KEY_ITEMS, gson.toJson(items))?.apply()
    }
}

/** Pide abrir el historial cuando se toca una notificación del sistema (se atiende al llegar a Inicio). */
object PendingNotificationOpen {
    const val EXTRA_OPEN = "abrir_notificaciones"
    var requested by mutableStateOf(false)
}
