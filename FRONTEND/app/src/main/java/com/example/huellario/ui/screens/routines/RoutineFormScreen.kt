package com.example.huellario.ui.screens.routines

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.huellario.ui.components.CtaButton
import com.example.huellario.ui.components.DateWheelSheet
import com.example.huellario.ui.components.FillScrollColumn
import com.example.huellario.ui.components.HBackTopBar
import com.example.huellario.ui.components.HChip
import com.example.huellario.ui.components.HErrorBox
import com.example.huellario.ui.components.HField
import com.example.huellario.ui.components.HLabel
import com.example.huellario.ui.components.HPickerField
import com.example.huellario.ui.components.HSub
import com.example.huellario.ui.components.PetAvatar
import com.example.huellario.ui.components.PriorityTag
import com.example.huellario.ui.components.RoutineCategories
import com.example.huellario.ui.components.TimeWheelSheet
import com.example.huellario.ui.theme.Fredoka
import com.example.huellario.ui.theme.Huellario
import com.example.huellario.ui.theme.Nunito
import com.example.huellario.ui.util.formatTime
import com.example.huellario.ui.util.parseDate
import com.example.huellario.ui.util.shortDate
import com.example.huellario.ui.util.today
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * Crear o editar una rutina: mascota (con su foto o ilustración), nombre, categoría,
 * prioridad, frecuencia, hora y notas.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoutineFormScreen(
    routineId: Int? = null,
    defaultPetId: Int? = null,
    onNavigateBack: () -> Unit,
    viewModel: RoutineFormViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = Huellario.colors
    var showTimeSheet by remember { mutableStateOf(false) }
    var showDateSheet by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(routineId, defaultPetId) {
        viewModel.initForm(routineId, defaultPetId)
    }

    val selectedTime = runCatching { LocalTime.parse(uiState.scheduledTime.take(5)) }.getOrNull()

    Column(modifier = Modifier.fillMaxSize().background(colors.bg).navigationBarsPadding().imePadding()) {
        HBackTopBar(
            title = if (routineId != null) "Editar rutina" else "Nueva rutina",
            onBack = onNavigateBack
        )

        FillScrollColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 32.dp, bottom = 24.dp),
            modifier = Modifier.weight(1f)
        ) {
            HErrorBox(uiState.errorMessage)

            // Mascota asociada
            Column {
                HLabel("Mascota asociada *")
                if (uiState.pets.isEmpty()) {
                    HSub("Primero registra una mascota para poder crearle rutinas.")
                } else {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                    ) {
                        uiState.pets.forEachIndexed { index, pet ->
                            val selected = uiState.petId == pet.id
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(68.dp)
                                    .clip(CircleShape)
                                    .clickable(role = Role.RadioButton, onClickLabel = pet.name) { viewModel.onPetSelected(pet.id) }
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(if (selected) colors.surface2 else colors.surface)
                                        .border(if (selected) 3.dp else 2.dp, if (selected) colors.accent else colors.line, CircleShape)
                                ) {
                                    PetAvatar(
                                        photoUrl = pet.photoUrl,
                                        species = pet.species,
                                        size = 58.dp,
                                        illustrationSize = 44.dp,
                                        contentDescription = "Foto de ${pet.name}"
                                    )
                                }
                                Text(
                                    pet.name,
                                    fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp,
                                    color = colors.text, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }
                uiState.petIdError?.let { Text(it, color = colors.danger, fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp)) }
            }

            HField(
                value = uiState.title,
                onValueChange = viewModel::onTitleChanged,
                label = "Nombre de la actividad *",
                placeholder = "Ej. Paseo de la tarde",
                errorMessage = uiState.titleError,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next)
            )

            Column {
                HLabel("Categoría *")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    RoutineCategories.forEach { cat ->
                        HChip(cat.label, selected = uiState.category == cat.code, onClick = { viewModel.onCategoryChanged(cat.code) })
                    }
                }
            }

            Column {
                HLabel("Prioridad *")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("BAJA", "MEDIA", "ALTA").forEach { code ->
                        val selected = uiState.priority == code
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(androidx.compose.foundation.shape.RoundedCornerShape(14.dp))
                                .background(if (selected) colors.accent else colors.surface)
                                .clickable(role = Role.RadioButton) { viewModel.onPriorityChanged(code) }
                                .padding(vertical = 14.dp)
                        ) {
                            PriorityTag(code, transparent = true, fontSize = 14.sp, textColor = if (selected) colors.onAccent else colors.text)
                        }
                    }
                }
            }

            Column {
                HLabel("Frecuencia *")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("UNICA" to "Una sola vez", "DIARIA" to "Diaria", "SEMANAL" to "Semanal").forEach { (code, label) ->
                        HChip(label, selected = uiState.frequency == code, ghost = true, onClick = { viewModel.onFrequencyChanged(code) })
                    }
                }
            }

            if (uiState.frequency == "UNICA" || uiState.frequency == "SEMANAL") {
                HPickerField(
                    value = parseDate(uiState.startDate)?.let(::shortDate) ?: "",
                    label = if (uiState.frequency == "UNICA") "Día" else "Empieza el (se repite ese día cada semana)",
                    placeholder = "Elegir fecha",
                    onClick = { showDateSheet = true }
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                HPickerField(
                    value = selectedTime?.let(::formatTime) ?: "",
                    label = "Hora *",
                    placeholder = "Elegir",
                    onClick = { showTimeSheet = true },
                    errorMessage = uiState.scheduledTimeError,
                    modifier = Modifier.weight(1f)
                )
                HField(
                    value = uiState.description,
                    onValueChange = viewModel::onDescriptionChanged,
                    label = "Notas",
                    placeholder = "Opcional",
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.weight(1f))

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                CtaButton(
                    text = if (routineId != null) "Guardar cambios" else "Crear rutina",
                    isLoading = uiState.isLoading,
                    onClick = { viewModel.saveRoutine { onNavigateBack() } }
                )
                if (routineId != null) {
                    TextButton(onClick = { showDeleteDialog = true }) {
                        Text("Eliminar rutina", fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = colors.muted)
                    }
                }
            }
        }
    }

    if (showTimeSheet) {
        TimeWheelSheet(
            title = "Hora de la rutina",
            initialTime = selectedTime,
            onDismiss = { showTimeSheet = false },
            onConfirm = { time ->
                viewModel.onTimeChanged(time.format(DateTimeFormatter.ofPattern("HH:mm")))
                showTimeSheet = false
            }
        )
    }

    if (showDateSheet) {
        DateWheelSheet(
            title = if (uiState.frequency == "UNICA") "Día de la rutina" else "Primer día",
            initialDate = parseDate(uiState.startDate),
            onDismiss = { showDateSheet = false },
            onConfirm = { date ->
                viewModel.onStartDateChanged(date.toString())
                showDateSheet = false
            },
            minYear = today().year - 1,
            maxDate = today().plusYears(2)
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = colors.surface,
            titleContentColor = colors.text,
            textContentColor = colors.muted,
            title = { Text("Eliminar rutina", fontFamily = Fredoka, fontWeight = FontWeight.SemiBold) },
            text = { Text("¿Seguro que quieres eliminar \"${uiState.title}\"? También se borrará su historial de cumplimiento.", fontFamily = Nunito, fontWeight = FontWeight.SemiBold) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.deleteRoutine { onNavigateBack() }
                }) { Text("Eliminar", color = colors.danger, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancelar", color = colors.text, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold) }
            }
        )
    }
}
