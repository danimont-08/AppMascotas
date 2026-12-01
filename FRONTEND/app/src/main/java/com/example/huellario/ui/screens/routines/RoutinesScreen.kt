package com.example.huellario.ui.screens.routines

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.huellario.data.model.RoutineDto
import com.example.huellario.ui.components.AccentButton
import com.example.huellario.ui.components.CategoryIcon
import com.example.huellario.ui.components.CheckCircle
import com.example.huellario.ui.components.EmptyState
import com.example.huellario.ui.components.HChip
import com.example.huellario.ui.components.HErrorBox
import com.example.huellario.ui.components.HIconButton
import com.example.huellario.ui.components.HLoading
import com.example.huellario.ui.components.HTitle
import com.example.huellario.ui.components.HTopBar
import com.example.huellario.ui.components.PriorityTag
import com.example.huellario.ui.components.SegBar
import com.example.huellario.ui.components.pets.PetIllustration
import com.example.huellario.ui.components.pets.PetSpecies
import com.example.huellario.ui.theme.Fredoka
import com.example.huellario.ui.theme.Huellario
import com.example.huellario.ui.theme.Nunito
import com.example.huellario.ui.util.isDone
import com.example.huellario.ui.util.longDayLabel
import com.example.huellario.ui.util.timeLabel
import com.example.huellario.ui.util.today
import java.time.LocalDate

/**
 * Rutinas del día: cambio de día, filtro por mascota, progreso y lista ordenada por prioridad.
 * [initialPetId] pre-filtra por mascota cuando se llega desde su perfil.
 * Tocar una rutina la edita; mantenerla presionada permite eliminarla.
 */
@Composable
fun RoutinesScreen(
    initialPetId: Int? = null,
    onAddRoutineClick: (Int?) -> Unit,
    onEditRoutineClick: (Int) -> Unit,
    onViewCalendar: () -> Unit = {},
    viewModel: RoutinesViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = Huellario.colors
    val todayDate = today()
    val selectedDate = LocalDate.parse(uiState.selectedDate)

    LaunchedEffect(initialPetId) {
        if (initialPetId != null) viewModel.onPetFilterSelected(initialPetId)
        viewModel.loadPetsAndDailyRoutines()
    }

    var routineToDelete by remember { mutableStateOf<RoutineDto?>(null) }

    val routines = uiState.dailyRoutines
    val doneCount = routines.count { it.isDone() }

    Box(modifier = Modifier.fillMaxSize().background(colors.bg)) {
        Column(modifier = Modifier.fillMaxSize()) {
            HTopBar {
                HTitle("Rutinas", Modifier.weight(1f))
                HIconButton(Icons.Rounded.CalendarMonth, "Ver calendario", onViewCalendar, filled = true)
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 10.dp)
            ) {
                // Selector de día
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(colors.surface)
                        .padding(6.dp)
                ) {
                    HIconButton(Icons.Rounded.ChevronLeft, "Día anterior", { viewModel.onDateSelected(selectedDate.minusDays(1).toString()) })
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text(
                            when (selectedDate) {
                                todayDate -> "Hoy"
                                todayDate.plusDays(1) -> "Mañana"
                                todayDate.minusDays(1) -> "Ayer"
                                else -> selectedDate.dayOfMonth.toString()
                            },
                            fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = colors.text
                        )
                        Text(longDayLabel(selectedDate), fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = colors.muted)
                    }
                    HIconButton(Icons.Rounded.ChevronRight, "Día siguiente", { viewModel.onDateSelected(selectedDate.plusDays(1).toString()) })
                }

                // Filtro por mascota
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                ) {
                    HChip("Todas", selected = uiState.selectedPetId == null, onClick = { viewModel.onPetFilterSelected(null) })
                    uiState.pets.forEach { pet ->
                        HChip(pet.name, selected = uiState.selectedPetId == pet.id, onClick = { viewModel.onPetFilterSelected(pet.id) })
                    }
                }

                // Progreso del día
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                        Text("$doneCount de ${routines.size} hechas", fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = colors.text, modifier = Modifier.weight(1f))
                        Text("ordenadas por prioridad", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = colors.muted)
                    }
                    SegBar(done = doneCount, total = routines.size)
                }

                HErrorBox(uiState.errorMessage)
            }

            when {
                uiState.isLoading && routines.isEmpty() -> HLoading()
                routines.isEmpty() -> EmptyState(
                    title = "No hay rutinas para este día",
                    message = "Crea actividades como comidas, paseos, medicinas o cepillado.",
                    species = PetSpecies.HAMSTER,
                    modifier = Modifier.padding(20.dp)
                )
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 140.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(routines, key = { it.id }) { routine ->
                        RoutineRow(
                            routine = routine,
                            canChangeStatus = !selectedDate.isAfter(todayDate),
                            onToggle = { viewModel.markLogStatus(routine.id, if (routine.isDone()) "PENDING" else "COMPLETED") },
                            onClick = { onEditRoutineClick(routine.id) },
                            onLongClick = { routineToDelete = routine }
                        )
                    }
                }
            }
        }

        PetIllustration(PetSpecies.GATO, 92.dp, modifier = Modifier.align(Alignment.BottomStart).padding(start = 6.dp))
        AccentButton(
            text = "Nueva rutina",
            onClick = { onAddRoutineClick(uiState.selectedPetId) },
            fontSize = 18.sp,
            minHeight = 48.dp,
            leadingIcon = Icons.Rounded.Add,
            contentPadding = PaddingValues(horizontal = 22.dp),
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 20.dp, bottom = 18.dp)
        )
    }

    routineToDelete?.let { routine ->
        AlertDialog(
            onDismissRequest = { routineToDelete = null },
            containerColor = colors.surface,
            titleContentColor = colors.text,
            textContentColor = colors.muted,
            title = { Text("Eliminar rutina", fontFamily = Fredoka, fontWeight = FontWeight.SemiBold) },
            text = { Text("¿Seguro que quieres eliminar \"${routine.title}\"? También se borrará su historial de cumplimiento. Esta acción no se puede deshacer.", fontFamily = Nunito, fontWeight = FontWeight.SemiBold) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteRoutine(routine.id)
                    routineToDelete = null
                }) { Text("Eliminar", color = colors.danger, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold) }
            },
            dismissButton = {
                TextButton(onClick = { routineToDelete = null }) { Text("Cancelar", color = colors.text, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold) }
            }
        )
    }
}

/** Fila de rutina: icono de categoría, nombre, mascota y hora, prioridad y casilla de hecho. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RoutineRow(
    routine: RoutineDto,
    canChangeStatus: Boolean,
    onToggle: () -> Unit,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = Huellario.colors
    val done = routine.isDone()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(colors.surface)
            .combinedClickable(
                onClickLabel = "Editar rutina",
                onLongClickLabel = "Eliminar rutina",
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(12.dp)
    ) {
        CategoryIcon(routine.category)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                routine.title,
                fontFamily = Nunito,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                color = colors.text.copy(alpha = if (done) 0.7f else 1f),
                textDecoration = if (done) TextDecoration.LineThrough else null,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                listOfNotNull(routine.petName, routine.timeLabel()).joinToString(" · "),
                fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = colors.muted,
                maxLines = 1, textAlign = TextAlign.Start
            )
        }
        PriorityTag(routine.priority)
        CheckCircle(done = done, onClick = if (canChangeStatus) onToggle else null)
    }
}
