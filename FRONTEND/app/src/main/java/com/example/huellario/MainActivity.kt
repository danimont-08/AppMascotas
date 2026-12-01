package com.example.huellario

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.navigation.compose.rememberNavController
import com.example.huellario.data.remote.TokenManager
import com.example.huellario.navigation.HuellarioNavGraph
import com.example.huellario.reminders.NotificationHistory
import com.example.huellario.reminders.PendingNotificationOpen
import com.example.huellario.reminders.RoutineReminderScheduler
import com.example.huellario.ui.theme.HuellarioTheme
import com.example.huellario.ui.theme.ThemeSettings

class MainActivity : ComponentActivity() {

    // Android 17 (API 37) exige este permiso para conectarse a direcciones de la red local,
    // como el backend en 10.0.2.2 (emulador) o 192.168.x.x (Wi-Fi / hotspot).
    private val localNetworkPermission = "android.permission.ACCESS_LOCAL_NETWORK"

    // Pide de una vez los permisos que falten (red local y notificaciones)
    private val requestPermissions =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            RoutineReminderScheduler.requestRefresh()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicializar TokenManager y vincularlo inmediatamente con RetrofitClient
        TokenManager.getInstance(applicationContext)

        // Preferencias de la interfaz (modo oscuro/claro, foto de perfil)
        ThemeSettings.init(applicationContext)
        RoutineReminderScheduler.init(this)
        NotificationHistory.init(applicationContext)
        handleNotificationIntent(intent)
        requestMissingPermissions()

        enableEdgeToEdge()
        setContent {
            HuellarioTheme {
                val navController = rememberNavController()
                HuellarioNavGraph(navController = navController)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleNotificationIntent(intent)
    }

    /** Si se abrió desde una notificación, se pide ir al historial de notificaciones. */
    private fun handleNotificationIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(PendingNotificationOpen.EXTRA_OPEN, false) == true) {
            PendingNotificationOpen.requested = true
            intent.removeExtra(PendingNotificationOpen.EXTRA_OPEN)
        }
    }

    override fun onResume() {
        super.onResume()
        // Cada vez que se abre la app se actualizan los recordatorios de las rutinas
        RoutineReminderScheduler.requestRefresh()
    }

    private fun requestMissingPermissions() {
        val wanted = buildList {
            if (Build.VERSION.SDK_INT >= 37) add(localNetworkPermission)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) add(Manifest.permission.POST_NOTIFICATIONS)
        }
        val missing = wanted.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) {
            requestPermissions.launch(missing.toTypedArray())
        }
    }
}
