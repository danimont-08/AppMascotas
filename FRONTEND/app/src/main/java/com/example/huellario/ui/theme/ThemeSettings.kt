package com.example.huellario.ui.theme

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Preferencias de la interfaz que se guardan en el teléfono:
 * modo oscuro/claro, recordatorios y la foto de perfil del propietario.
 * Son estados observables, así que la app se repinta al cambiarlos.
 */
object ThemeSettings {
    private const val PREFS = "huellario_ui_prefs"
    private const val KEY_DARK = "modo_oscuro"
    private const val KEY_REMINDERS = "recordatorios"
    private const val KEY_PROFILE_PHOTO = "foto_perfil"

    private var prefs: SharedPreferences? = null

    var isDark by mutableStateOf(true)
        private set
    var remindersEnabled by mutableStateOf(true)
        private set
    /** Ruta local de la foto de perfil del propietario (null = usa la ilustración). */
    var profilePhotoPath by mutableStateOf<String?>(null)
        private set

    fun init(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = p
        isDark = p.getBoolean(KEY_DARK, true)
        remindersEnabled = p.getBoolean(KEY_REMINDERS, true)
        profilePhotoPath = p.getString(KEY_PROFILE_PHOTO, null)
    }

    fun updateDark(dark: Boolean) {
        isDark = dark
        prefs?.edit()?.putBoolean(KEY_DARK, dark)?.apply()
    }

    fun updateReminders(enabled: Boolean) {
        remindersEnabled = enabled
        prefs?.edit()?.putBoolean(KEY_REMINDERS, enabled)?.apply()
    }

    fun updateProfilePhoto(path: String?) {
        profilePhotoPath = path
        prefs?.edit()?.apply {
            if (path == null) remove(KEY_PROFILE_PHOTO) else putString(KEY_PROFILE_PHOTO, path)
        }?.apply()
    }
}
