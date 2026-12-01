package com.example.huellario.ui.screens.routines

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.huellario.data.model.RoutineDto
import com.example.huellario.ui.components.CategoryIcon
import com.example.huellario.ui.components.HBackTopBar
import com.example.huellario.ui.components.HCard
import com.example.huellario.ui.components.HErrorBox
import com.example.huellario.ui.components.HIconButton
import com.example.huellario.ui.components.HLoading
import com.example.huellario.ui.components.HSectionTitle
import com.example.huellario.ui.components.HSub
import com.example.huellario.ui.components.PriorityTag
import com.example.huellario.ui.components.pets.PetIllustration
import com.example.huellario.ui.components.pets.PetSpecies
import com.example.huellario.ui.theme.Fredoka
import com.example.huellario.ui.theme.Huellario
import com.example.huellario.ui.theme.Nunito
import com.example.huellario.ui.util.frequencyLabel
import com.example.huellario.ui.util.monthName
import com.example.huellario.ui.util.timeLabel
import com.example.huellario.ui.util.today
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale

/**
 * Calendario mensual de rutinas. Puntos por frecuencia:
 * Diaria (verde), Semanal (morado) y Única (naranja).
 */
@Composable
fun RoutineCalendarScreen(
    onNavigateBack: () -> Unit,
    viewModel: RoutineCalendarViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = Huellario.colors
    var currentMonth by remember { mutableStateOf(YearMonth.from(today())) }
    var selectedDate by remember { mutableStateOf(today()) }
    val allRoutines = uiState.routines
    val selectedDayRoutines = allRoutines.filter { it.isScheduledOn(selectedDate) }.sortedBy { it.scheduledTime }

    Column(modifier = Modifier.fillMaxSize().background(colors.bg)) {
        HBackTopBar(title = "Calendario", onBack = onNavigateBack)

        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 24.dp)
        ) {
            HCard(padding = PaddingValues(start = 12.dp, end = 12.dp, top = 14.dp, bottom = 12.dp), modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
                    HIconButton(Icons.Rounded.ChevronLeft, "Mes anterior", { currentMonth = currentMonth.minusMonths(1) })
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text("${currentMonth.year}", fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = colors.muted)
                        Text(monthName(currentMonth.atDay(1)), fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, color = colors.text)
                    }
                    HIconButton(Icons.Rounded.ChevronRight, "Mes siguiente", { currentMonth = currentMonth.plusMonths(1) })
                }

                if (uiState.isLoading) {
                    HLoading(Modifier.height(220.dp))
                } else {
                    CalendarGrid(
                        currentMonth = currentMonth,
                        selectedDate = selectedDate,
                        allRoutines = allRoutines,
                        onDateSelected = { selectedDate = it }
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                ) {
                    LegendItem(colors.low, "Diaria")
                    LegendItem(colors.card1, "Semanal")
                    LegendItem(colors.high, "Única")
                }
            }

            HErrorBox(uiState.errorMessage)

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                HSectionTitle("Rutinas del ${selectedDate.dayOfMonth} de ${monthName(selectedDate)}", Modifier.weight(1f))
                PetIllustration(PetSpecies.AVE, 46.dp)
            }

            if (selectedDayRoutines.isEmpty() && !uiState.isLoading) {
                HSub("Sin rutinas programadas para este día.")
            }
            selectedDayRoutines.forEach { CalendarRoutineRow(it) }
        }
    }
}

private fun frequencyColorKey(frequency: String): Int = when (frequency.uppercase()) {
    "DIARIA" -> 0
    "SEMANAL", "DIAS_ESPECIFICOS" -> 1
    "UNICA" -> 2
    else -> -1
}

@Composable
private fun CalendarGrid(
    currentMonth: YearMonth,
    selectedDate: LocalDate,
    allRoutines: List<RoutineDto>,
    onDateSelected: (LocalDate) -> Unit
) {
    val colors = Huellario.colors
    val todayDate = today()
    val firstDay = currentMonth.atDay(1)
    val startOffset = firstDay.dayOfWeek.value - 1 // lunes = 0
    val daysInMonth = currentMonth.lengthOfMonth()
    val rows = (startOffset + daysInMonth + 6) / 7
    val dotColors = listOf(colors.low, colors.card1, colors.high)

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
            listOf("L", "M", "M", "J", "V", "S", "D").forEach { day ->
                Text(day, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = colors.muted)
            }
        }
        for (row in 0 until rows) {
            Row(modifier = Modifier.fillMaxWidth()) {
                for (col in 0..6) {
                    val dayNumber = row * 7 + col - startOffset + 1
                    if (dayNumber < 1 || dayNumber > daysInMonth) {
                        Box(Modifier.weight(1f).height(44.dp))
                        continue
                    }
                    val date = currentMonth.atDay(dayNumber)
                    val selected = date == selectedDate
                    val kinds = allRoutines.filter { it.isScheduledOn(date) }
                        .map { frequencyColorKey(it.frequency) }
                        .filter { it >= 0 }
                        .distinct()
                        .sorted()
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .alpha(if (date.isBefore(todayDate) && !selected) 0.5f else 1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) colors.accent else Color.Transparent)
                            .clickable(role = Role.Button, onClickLabel = "Ver rutinas del $dayNumber") { onDateSelected(date) }
                    ) {
                        Text(
                            "$dayNumber",
                            fontFamily = Nunito,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = if (selected) colors.onAccent else colors.text
                        )
                        if (kinds.isNotEmpty()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                kinds.forEach { k ->
                                    Box(Modifier.size(5.dp).clip(CircleShape).background(if (selected) colors.onAccent else dotColors[k]))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = Huellario.colors.muted)
    }
}

@Composable
private fun CalendarRoutineRow(routine: RoutineDto) {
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
            Text(routine.title, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = colors.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                listOfNotNull(routine.petName, routine.timeLabel(), frequencyLabel(routine.frequency)).joinToString(" · "),
                fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = colors.muted, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
        PriorityTag(routine.priority)
    }
}

/** ¿La rutina toca ese día? (según frecuencia, fecha de inicio y fin). */
private fun RoutineDto.isScheduledOn(date: LocalDate): Boolean {
    if (!isActive) return false
    val start = runCatching { LocalDate.parse(startDate.take(10)) }.getOrNull() ?: return false
    val end = endDate?.let { runCatching { LocalDate.parse(it.take(10)) }.getOrNull() }
    if (date.isBefore(start) || (end != null && date.isAfter(end))) return false

    val weekday = date.dayOfWeek.value % 7
    return when (frequency.uppercase()) {
        "DIARIA" -> true
        "SEMANAL" -> date.dayOfWeek == start.dayOfWeek
        "UNICA" -> date == start
        "DIAS_ESPECIFICOS" -> selectedDays.orEmpty()
            .split(Regex("[,;|\\[\\]\"]+"))
            .any { token -> token.toWeekdayIndex() == weekday }
        else -> false
    }
}

private fun String.toWeekdayIndex(): Int? {
    val token = trim().uppercase(Locale.ROOT)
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
