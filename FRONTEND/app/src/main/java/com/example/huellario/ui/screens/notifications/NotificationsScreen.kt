package com.example.huellario.ui.screens.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.huellario.data.model.RoutineDto
import com.example.huellario.reminders.NotificationHistory
import com.example.huellario.reminders.SentNotification
import com.example.huellario.ui.components.CategoryIcon
import com.example.huellario.ui.components.EmptyState
import com.example.huellario.ui.components.priorityLabel
import com.example.huellario.ui.components.HBackTopBar
import com.example.huellario.ui.components.HIconButton
import com.example.huellario.ui.components.HSectionTitle
import com.example.huellario.ui.components.pets.PetSpecies
import com.example.huellario.ui.theme.Fredoka
import com.example.huellario.ui.theme.Huellario
import com.example.huellario.ui.theme.Nunito
import com.example.huellario.ui.util.timeLabel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

/** Grupos de tiempo del historial, en el orden en que se muestran. */
internal enum class TimeGroup(val label: String) {
    RECIENTE("Reciente"),
    HOY("Hoy"),
    AYER("Ayer"),
    SEMANA("Hace una semana"),
    MES("Hace un mes"),
    ANTERIORES("Más antiguas")
}

private const val HOUR_MS = 60 * 60 * 1000L

internal fun groupFor(sentAt: Long, now: Long, zone: ZoneId = ZoneId.systemDefault()): TimeGroup {
    if (now - sentAt < HOUR_MS) return TimeGroup.RECIENTE
    val today = LocalDate.now(zone)
    val day = Instant.ofEpochMilli(sentAt).atZone(zone).toLocalDate()
    val daysAgo = ChronoUnit.DAYS.between(day, today)
    return when {
        daysAgo <= 0L -> TimeGroup.HOY
        daysAgo == 1L -> TimeGroup.AYER
        daysAgo <= 7L -> TimeGroup.SEMANA
        daysAgo <= 31L -> TimeGroup.MES
        else -> TimeGroup.ANTERIORES
    }
}

private val timeFormat = DateTimeFormatter.ofPattern("h:mm a", Locale.forLanguageTag("es-CO"))
private val dateFormat = DateTimeFormatter.ofPattern("EEE d MMM · h:mm a", Locale.forLanguageTag("es-CO"))

/** "hace 5 min", "3:40 p. m." o "lun 24 nov · 8:00 a. m." según qué tan vieja sea. */
internal fun whenLabel(sentAt: Long, now: Long, group: TimeGroup, zone: ZoneId = ZoneId.systemDefault()): String {
    val time = Instant.ofEpochMilli(sentAt).atZone(zone)
    return when (group) {
        TimeGroup.RECIENTE -> {
            val minutes = ((now - sentAt) / 60_000L).coerceAtLeast(0)
            if (minutes < 1) "ahora" else "hace $minutes min"
        }
        TimeGroup.HOY, TimeGroup.AYER -> time.format(timeFormat)
        else -> time.format(dateFormat)
    }
}

/**
 * Historial de todas las notificaciones que envió la app, agrupadas por tiempo:
 * Reciente, Hoy, Ayer, Hace una semana, Hace un mes y Más antiguas.
 */
@Composable
fun NotificationsScreen(
    onNavigateBack: () -> Unit,
    viewModel: NotificationsViewModel = viewModel()
) {
    val colors = Huellario.colors
    val pendingToday by viewModel.pendingToday.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.refresh() }
    val items = NotificationHistory.items
    // Se recuerda qué era "nuevo" al abrir, para resaltarlo aunque ya se marque como visto
    val seenBefore = remember { mutableLongStateOf(NotificationHistory.lastSeenAt) }.longValue
    val now = remember(items) { System.currentTimeMillis() }
    var confirmClear by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        NotificationHistory.markAllSeen()
        onDispose { NotificationHistory.markAllSeen() }
    }

    val grouped = remember(items, now) {
        items.sortedByDescending { it.sentAt }.groupBy { groupFor(it.sentAt, now) }
    }

    Column(modifier = Modifier.fillMaxSize().background(colors.bg).navigationBarsPadding()) {
        val clearAction: (@Composable () -> Unit)? = if (items.isNotEmpty()) {
            @Composable { HIconButton(Icons.Rounded.DeleteSweep, "Borrar historial", { confirmClear = true }) }
        } else {
            null
        }
        HBackTopBar(title = "Notificaciones", onBack = onNavigateBack, action = clearAction)

        if (items.isEmpty() && pendingToday.isEmpty()) {
            EmptyState(
                title = "Sin notificaciones",
                message = "No tienes rutinas pendientes hoy. Aquí verás los recordatorios y avisos de tus mascotas.",
                species = PetSpecies.PERRO,
                modifier = Modifier.padding(20.dp)
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 20.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (pendingToday.isNotEmpty()) {
                    item(key = "h_pendientes") {
                        HSectionTitle("Pendientes de hoy", Modifier.padding(top = 8.dp, bottom = 2.dp))
                    }
                    pendingToday.forEach { routine ->
                        item(key = "p_${routine.id}") { PendingRoutineRow(routine) }
                    }
                }
                TimeGroup.entries.forEach { group ->
                    val list = grouped[group].orEmpty()
                    if (list.isNotEmpty()) {
                        item(key = "h_${group.name}") {
                            HSectionTitle(group.label, Modifier.padding(top = 8.dp, bottom = 2.dp))
                        }
                        list.forEach { notification ->
                            item(key = "n_${notification.id}_${notification.sentAt}") {
                                NotificationRow(
                                    notification = notification,
                                    whenText = whenLabel(notification.sentAt, now, group),
                                    isNew = notification.sentAt > seenBefore
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            containerColor = colors.surface,
            titleContentColor = colors.text,
            textContentColor = colors.muted,
            title = { Text("Borrar historial", fontFamily = Fredoka, fontWeight = FontWeight.SemiBold) },
            text = { Text("Se borrarán todas las notificaciones guardadas. Los recordatorios seguirán llegando.", fontFamily = Nunito, fontWeight = FontWeight.SemiBold) },
            confirmButton = {
                TextButton(onClick = {
                    confirmClear = false
                    NotificationHistory.clear()
                }) { Text("Borrar", color = colors.danger, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) {
                    Text("Cancelar", color = colors.text, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold)
                }
            }
        )
    }
}

@Composable
private fun PendingRoutineRow(routine: RoutineDto) {
    val colors = Huellario.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(colors.surface)
            .padding(12.dp)
    ) {
        CategoryIcon(routine.category)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                routine.title.replaceFirstChar { it.uppercase() },
                fontFamily = Nunito,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                color = colors.text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                listOfNotNull(routine.petName, "Prioridad ${priorityLabel(routine.priority).lowercase()}").joinToString(" · "),
                fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = colors.muted
            )
        }
        Text(routine.timeLabel(), fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = colors.accent)
    }
}

@Composable
private fun NotificationRow(notification: SentNotification, whenText: String, isNew: Boolean) {
    val colors = Huellario.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(colors.surface)
            .padding(12.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(if (isNew) colors.accent else colors.surface2)
        ) {
            Icon(
                Icons.Rounded.NotificationsActive,
                contentDescription = null,
                tint = if (isNew) colors.onAccent else colors.muted,
                modifier = Modifier.size(24.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                notification.title,
                fontFamily = Nunito,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                color = colors.text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(notification.text, fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = colors.muted)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(whenText, fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = colors.muted)
            if (isNew) {
                Box(Modifier.padding(top = 6.dp).size(8.dp).clip(CircleShape).background(colors.accent))
            }
        }
    }
}
