package com.example.huellario.reminders

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.huellario.data.model.ApiResult
import com.example.huellario.data.model.RoutineDto
import com.example.huellario.data.remote.TokenManager
import com.example.huellario.data.repository.PetRepository
import com.example.huellario.data.repository.RoutineRepository
import android.util.Log
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale

/**
 * Programa recordatorios (alarmas del sistema) a la hora de cada rutina pendiente.
 *
 * Cada vez que se abre la app o cambia una rutina se cancelan las alarmas anteriores y se
 * vuelven a programar las de los próximos [DaysAhead] días. Las rutinas de hoy que ya están
 * completadas no generan recordatorio.
 */
object RoutineReminderScheduler {

    const val CHANNEL_ID = "recordatorios_rutinas"
    private const val PREFS = "huellario_recordatorios"
    private const val KEY_CODES = "codigos_programados"
    private const val DaysAhead = 7L

    /** Las horas de las rutinas se guardan en hora de Colombia. */
    private val zone: ZoneId = ZoneId.of("America/Bogota")

    // Un error al programar recordatorios nunca debe cerrar la app: se registra y se ignora
    private val errorHandler = CoroutineExceptionHandler { _, error ->
        Log.e("Recordatorios", "No se pudieron programar los recordatorios", error)
    }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO + errorHandler)
    private var appContext: Context? = null
    private var pendingRefresh: Job? = null

    /** Se llama una vez al iniciar la app. */
    fun init(context: Context) {
        appContext = context.applicationContext
        createChannel(context.applicationContext)
    }

    /** Vuelve a programar los recordatorios en segundo plano (no bloquea la pantalla). */
    fun requestRefresh() {
        val context = appContext ?: return
        pendingRefresh?.cancel()
        pendingRefresh = scope.launch { refresh(context) }
    }

    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Recordatorios de rutinas",
            NotificationManager.IMPORTANCE_HIGH
        ).apply { description = "Avisos a la hora programada de cada rutina de tus mascotas" }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private suspend fun refresh(context: Context) {
        // Sin sesión iniciada no hay rutinas que consultar: se quitan los recordatorios
        if (!TokenManager.getInstance(context).hasToken()) {
            cancelAll(context)
            return
        }

        val routineRepository = RoutineRepository()
        val routines = (routineRepository.listRoutines() as? ApiResult.Success)?.data ?: return
        val petNames = (PetRepository().getPets() as? ApiResult.Success)?.data
            ?.associate { it.id to it.name }.orEmpty()

        val today = LocalDate.now(zone)
        val completedToday = (routineRepository.getDailyRoutines(today.toString()) as? ApiResult.Success)
            ?.data?.routines
            ?.filter { it.status?.uppercase() == "COMPLETADA" }
            ?.map { it.id }?.toSet().orEmpty()

        cancelAll(context)

        val now = ZonedDateTime.now(zone)
        val codes = mutableSetOf<String>()
        for (offset in 0..DaysAhead) {
            val date = today.plusDays(offset)
            for (routine in routines) {
                if (!routine.isScheduledOn(date)) continue
                if (offset == 0L && routine.id in completedToday) continue
                val time = runCatching { LocalTime.parse(routine.scheduledTime.take(5)) }.getOrNull() ?: continue
                val triggerAt = ZonedDateTime.of(date, time, zone)
                if (!triggerAt.isAfter(now)) continue

                val requestCode = requestCodeFor(routine.id, date)
                val scheduled = runCatching {
                    schedule(context, requestCode, triggerAt.toInstant().toEpochMilli(), routine, petNames[routine.petId])
                }.onFailure { Log.e("Recordatorios", "No se pudo programar la rutina ${routine.id}", it) }
                if (scheduled.isSuccess) codes += requestCode.toString()
            }
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putStringSet(KEY_CODES, codes).apply()
    }

    private fun schedule(context: Context, requestCode: Int, triggerAtMillis: Long, routine: RoutineDto, petName: String?) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val intent = Intent(context, RoutineReminderReceiver::class.java).apply {
            putExtra(RoutineReminderReceiver.EXTRA_TITLE, routine.title)
            putExtra(RoutineReminderReceiver.EXTRA_PET, petName)
            putExtra(RoutineReminderReceiver.EXTRA_PRIORITY, routine.priority)
            putExtra(RoutineReminderReceiver.EXTRA_NOTIFICATION_ID, requestCode)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
        if (canExact) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    private fun cancelAll(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        prefs.getStringSet(KEY_CODES, emptySet()).orEmpty().forEach { code ->
            val requestCode = code.toIntOrNull() ?: return@forEach
            val pendingIntent = PendingIntent.getBroadcast(
                context, requestCode, Intent(context, RoutineReminderReceiver::class.java),
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
                pendingIntent.cancel()
            }
        }
        prefs.edit().remove(KEY_CODES).apply()
    }

    /** Código único por rutina y día. */
    private fun requestCodeFor(routineId: Int, date: LocalDate): Int =
        routineId * 10_000 + (date.toEpochDay() % 10_000).toInt()

    /** Indica si la rutina se repite en la fecha dada, según su frecuencia. */
    private fun RoutineDto.isScheduledOn(date: LocalDate): Boolean {
        if (!isActive) return false
        val start = runCatching { LocalDate.parse(startDate.take(10)) }.getOrNull() ?: return false
        val end = endDate?.let { runCatching { LocalDate.parse(it.take(10)) }.getOrNull() }
        if (date.isBefore(start) || (end != null && date.isAfter(end))) return false

        val weekday = date.dayOfWeek.value % 7 // domingo = 0
        // Gson puede dejar en null campos que Kotlin declara no nulos si el backend no los envía
        @Suppress("SENSELESS_COMPARISON")
        if (frequency == null) return false
        return when (frequency.uppercase()) {
            "DIARIA" -> true
            "SEMANAL" -> date.dayOfWeek == start.dayOfWeek
            "UNICA" -> date == start
            "DIAS_ESPECIFICOS" -> selectedDays.orEmpty()
                .split(Regex("[,;|\\[\\]\"]+"))
                .any { weekdayIndex(it) == weekday }
            else -> false
        }
    }

    private fun weekdayIndex(value: String): Int? {
        val token = value.trim().uppercase(Locale.ROOT)
        token.toIntOrNull()?.let { return it.takeIf { day -> day in 0..6 } }
        return when (token) {
            "DOMINGO", "SUNDAY", "DOM", "SUN" -> 0
            "LUNES", "MONDAY", "LUN", "MON" -> 1
            "MARTES", "TUESDAY", "MAR", "TUE" -> 2
            "MIERCOLES", "MIÉRCOLES", "WEDNESDAY", "MIE", "WED" -> 3
            "JUEVES", "THURSDAY", "JUE", "THU" -> 4
            "VIERNES", "FRIDAY", "VIE", "FRI" -> 5
            "SABADO", "SÁBADO", "SATURDAY", "SAB", "SAT" -> 6
            else -> null
        }
    }
}
