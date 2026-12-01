package com.example.huellario.ui.screens.pets

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.huellario.ui.components.CtaButton
import com.example.huellario.ui.components.DateWheelSheet
import com.example.huellario.ui.components.FillScrollColumn
import com.example.huellario.ui.components.HBackTopBar
import com.example.huellario.ui.components.HErrorBox
import com.example.huellario.ui.components.HField
import com.example.huellario.ui.components.HLabel
import com.example.huellario.ui.components.HPickerField
import com.example.huellario.ui.components.HSub
import com.example.huellario.ui.components.PetAvatar
import com.example.huellario.ui.components.dashedBorder
import com.example.huellario.ui.components.pets.PetIllustration
import com.example.huellario.ui.components.pets.PetSpecies
import com.example.huellario.ui.theme.Huellario
import com.example.huellario.ui.theme.Nunito
import com.example.huellario.ui.util.parseDate
import com.example.huellario.ui.util.shortDate

/** Opciones de especie del formulario (código del backend → ilustración). */
private val speciesOptions = listOf(
    Triple("PERRO", "Perro", PetSpecies.PERRO),
    Triple("GATO", "Gato", PetSpecies.GATO),
    Triple("AVE", "Ave", PetSpecies.AVE),
    Triple("HAMSTER", "Hámster", PetSpecies.HAMSTER),
    Triple("OTRO", "Otro", PetSpecies.CONEJO)
)

/**
 * Registrar o editar mascota. Si no se sube foto, la mascota usa su ilustración animada.
 */
@Composable
fun PetFormScreen(
    petId: Int? = null,
    onNavigateBack: () -> Unit,
    viewModel: PetFormViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val colors = Huellario.colors

    LaunchedEffect(petId) {
        if (petId != null) viewModel.loadPetForEditing(petId)
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.onPhotoSelected(uri)
    }

    // PEZ y otras especies antiguas se muestran con la ilustración del conejito ("Otro")
    val selectedSpecies = if (uiState.species == "PEZ") PetSpecies.CONEJO
    else speciesOptions.firstOrNull { it.first == uiState.species }?.third ?: PetSpecies.CONEJO
    val hasPhoto = uiState.photoUri != null || !uiState.existingPhotoUrl.isNullOrBlank()
    val displayName = uiState.name.trim().ifEmpty { "tu mascota" }

    Column(modifier = Modifier.fillMaxSize().background(colors.bg).navigationBarsPadding().imePadding()) {
        HBackTopBar(
            title = if (petId != null) "Editar mascota" else "Registrar mascota",
            onBack = onNavigateBack
        )

        FillScrollColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 40.dp, bottom = 24.dp),
            modifier = Modifier.weight(1f)
        ) {
            // Foto o ilustración
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(132.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(132.dp)
                        .clip(CircleShape)
                        .background(colors.surface)
                        .dashedBorder(colors.line, 66.dp, 3.dp)
                        .clickable(role = Role.Button, onClickLabel = "Subir foto de la galería") {
                            photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                ) {
                    if (hasPhoto) {
                        PetAvatar(
                            photoUrl = uiState.existingPhotoUrl,
                            species = uiState.species,
                            size = 126.dp,
                            model = uiState.photoUri,
                            contentDescription = "Foto de $displayName"
                        )
                    } else {
                        PetIllustration(selectedSpecies, 96.dp, modifier = Modifier.offset(y = 2.dp))
                    }
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 2.dp, y = (-4).dp)
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(colors.accent)
                ) { Icon(Icons.Rounded.PhotoCamera, contentDescription = null, tint = colors.onAccent, modifier = Modifier.size(22.dp)) }
            }
            HSub(
                if (hasPhoto) "Toca la foto para cambiarla."
                else "Sin foto, $displayName usará su ilustración animada. Toca para subir una.",
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().offset(y = (-4).dp)
            )

            HErrorBox(uiState.errorMessage)

            HField(
                value = uiState.name,
                onValueChange = viewModel::onNameChanged,
                label = "Nombre de la mascota *",
                placeholder = "Ej. Luna",
                errorMessage = uiState.nameError,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next)
            )

            Column {
                HLabel("Especie *")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    speciesOptions.forEach { (code, label, species) ->
                        val selected = uiState.species == code || (code == "OTRO" && uiState.species == "PEZ")
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .background(if (selected) colors.accent else colors.surface)
                                .clickable(role = Role.RadioButton, onClickLabel = label) { viewModel.onSpeciesChanged(code) }
                                .padding(top = 6.dp, bottom = 8.dp, start = 2.dp, end = 2.dp)
                        ) {
                            PetIllustration(species, 40.dp, animated = selected)
                            Text(label, fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if (selected) colors.onAccent else colors.text, maxLines = 1)
                        }
                    }
                }
            }

            if (uiState.species == "AVE" || uiState.species == "OTRO") {
                HField(
                    value = uiState.specificSpecies,
                    onValueChange = viewModel::onSpecificSpeciesChanged,
                    label = if (uiState.species == "AVE") "Tipo de ave (opcional)" else "¿Qué animal es? (opcional)",
                    placeholder = if (uiState.species == "AVE") "Ej. Canario, Periquito" else "Ej. Conejo, Hurón, Tortuga",
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next)
                )
            }

            HField(
                value = uiState.breed,
                onValueChange = viewModel::onBreedChanged,
                label = "Raza o variedad (opcional)",
                placeholder = "Ej. Siamés",
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                BirthDateField(
                    value = uiState.birthDate,
                    onDateSelected = viewModel::onBirthDateChanged,
                    modifier = Modifier.weight(1f)
                )
                HField(
                    value = uiState.weightKg,
                    onValueChange = viewModel::onWeightChanged,
                    label = "Peso (kg)",
                    placeholder = "Ej. 4.5",
                    errorMessage = uiState.weightError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.weight(1f))

            CtaButton(
                text = if (petId != null) "Guardar cambios" else "Registrar mascota",
                isLoading = uiState.isLoading,
                onClick = { viewModel.savePet(context) { onNavigateBack() } }
            )
        }
    }
}

/** Fecha de nacimiento con rueda (mes, día, año). Se guarda como AAAA-MM-DD. */
@Composable
private fun BirthDateField(
    value: String,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showSheet by remember { mutableStateOf(false) }
    val currentDate = parseDate(value)

    HPickerField(
        value = currentDate?.let(::shortDate) ?: "",
        label = "Nacimiento",
        placeholder = "Elegir fecha",
        onClick = { showSheet = true },
        modifier = modifier
    )

    if (showSheet) {
        DateWheelSheet(
            title = "Fecha de nacimiento",
            initialDate = currentDate,
            onDismiss = { showSheet = false },
            onConfirm = { date ->
                onDateSelected(date.toString())
                showSheet = false
            },
            onClear = if (currentDate != null) {
                {
                    onDateSelected("")
                    showSheet = false
                }
            } else null
        )
    }
}
