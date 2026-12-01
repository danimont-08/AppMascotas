package com.example.huellario.ui.screens.pets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.huellario.data.model.PetDto
import com.example.huellario.data.remote.ApiConfig
import com.example.huellario.ui.components.ZoomablePhotoDialog
import com.example.huellario.ui.theme.BlancoPuro
import com.example.huellario.ui.theme.ErrorRed
import com.example.huellario.ui.theme.TextoCharcoal
import com.example.huellario.ui.theme.TextoMuted
import com.example.huellario.ui.theme.Violeta100
import com.example.huellario.ui.theme.Violeta200
import com.example.huellario.ui.theme.Violeta300
import com.example.huellario.ui.theme.Violeta50
import com.example.huellario.ui.theme.Violeta600
import com.example.huellario.ui.theme.Violeta700
import com.example.huellario.ui.theme.Violeta800
import com.example.huellario.ui.theme.Violeta900
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Perfil de la mascota: foto grande en círculo, tarjeta con nombre, raza,
 * datos principales (especie, edad, peso), descripción y acciones.
 */
@Composable
fun PetDetailScreen(
    petId: Int,
    onNavigateBack: () -> Unit,
    onEditPet: (Int) -> Unit,
    onViewRoutines: (Int) -> Unit,
    viewModel: PetDetailViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(petId) {
        viewModel.loadPetDetail(petId)
    }

    Scaffold(
        containerColor = Violeta50,
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                // Degradado suave de violeta claro hacia el fondo
                .background(Brush.verticalGradient(listOf(Violeta200, Violeta100, Violeta50)))
                .padding(innerPadding)
        ) {
            val pet = uiState.pet
            when {
                uiState.isLoading -> Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    CircularProgressIndicator(color = Violeta700)
                }
                pet != null -> PetProfileContent(
                    pet = pet,
                    onNavigateBack = onNavigateBack,
                    onEdit = { onEditPet(pet.id) },
                    onViewRoutines = { onViewRoutines(pet.id) },
                    onDelete = { showDeleteDialog = true }
                )
            }

            if (showDeleteDialog && pet != null) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },
                    title = { Text("Eliminar a ${pet.name}") },
                    text = { Text("¿Estás seguro de eliminar esta mascota? También se borrarán sus rutinas. Esta acción no se puede deshacer.") },
                    confirmButton = {
                        TextButton(onClick = {
                            showDeleteDialog = false
                            viewModel.deletePet(petId) { onNavigateBack() }
                        }) {
                            Text("Eliminar", color = ErrorRed, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteDialog = false }) { Text("Cancelar") }
                    }
                )
            }
        }
    }
}

@Composable
private fun PetProfileContent(
    pet: PetDto,
    onNavigateBack: () -> Unit,
    onEdit: () -> Unit,
    onViewRoutines: () -> Unit,
    onDelete: () -> Unit
) {
    val photoUrl = ApiConfig.resolveImageUrl(pet.photoUrl)
    var showFullPhoto by remember { mutableStateOf(false) }
    val species = speciesLabel(pet.species)
    val age = ageText(pet.birthDate)
    val weight = weightText(pet.weightKg)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        // Barra superior: regresar + marca
        Box(modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onNavigateBack, modifier = Modifier.align(Alignment.CenterStart)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar", tint = Violeta900)
            }
            Text(
                text = "Huellario",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = Violeta900,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Foto grande con borde blanco; al tocarla se abre en grande con zoom
        Box(contentAlignment = Alignment.BottomEnd) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(210.dp)
                    .shadow(elevation = 12.dp, shape = CircleShape, spotColor = Violeta700)
                    .clip(CircleShape)
                    .background(BlancoPuro)
                    .border(6.dp, BlancoPuro, CircleShape)
                    .then(if (photoUrl != null) Modifier.clickable { showFullPhoto = true } else Modifier)
            ) {
                if (photoUrl != null) {
                    AsyncImage(
                        model = photoUrl,
                        contentDescription = "Foto de ${pet.name}. Toca para verla en grande",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp)
                            .clip(CircleShape)
                    )
                } else {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp)
                            .clip(CircleShape)
                            .background(Violeta100)
                    ) {
                        Icon(Icons.Default.Pets, contentDescription = null, tint = Violeta700, modifier = Modifier.size(84.dp))
                    }
                }
            }
            if (photoUrl != null) {
                // Indicador de que la foto se puede ampliar
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .offset(x = (-8).dp, y = (-8).dp)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Violeta700)
                        .border(3.dp, BlancoPuro, CircleShape)
                        .clickable { showFullPhoto = true }
                ) {
                    Icon(Icons.Default.ZoomIn, contentDescription = "Ver foto en grande", tint = BlancoPuro, modifier = Modifier.size(22.dp))
                }
            }
        }

        if (showFullPhoto && photoUrl != null) {
            ZoomablePhotoDialog(photoUrl = photoUrl, title = pet.name, onDismiss = { showFullPhoto = false })
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Tarjeta de información
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(elevation = 6.dp, shape = RoundedCornerShape(28.dp), spotColor = Violeta300)
                .clip(RoundedCornerShape(28.dp))
                .background(BlancoPuro)
                .padding(22.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = pet.name,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = TextoCharcoal,
                    modifier = Modifier.weight(1f)
                )
                Icon(Icons.Default.Pets, contentDescription = null, tint = Violeta300, modifier = Modifier.size(30.dp))
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!pet.breed.isNullOrBlank()) InfoChip(text = pet.breed)
                InfoChip(text = species)
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Datos principales en tres recuadros
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatBox(label = "Especie", value = species)
                StatBox(label = "Edad", value = age ?: "—")
                StatBox(label = "Peso", value = weight?.let { "$it kg" } ?: "—")
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Sobre ${pet.name}",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = Violeta900
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = aboutText(pet, species, weight),
                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                color = TextoCharcoal
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Acción principal: editar perfil (botón con degradado de la paleta)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .shadow(elevation = 8.dp, shape = RoundedCornerShape(28.dp), spotColor = Violeta700)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Brush.horizontalGradient(listOf(Violeta600, Violeta800)))
                    .clickable(onClick = onEdit)
            ) {
                Text("Editar perfil", color = BlancoPuro, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = BlancoPuro)
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onViewRoutines,
                shape = RoundedCornerShape(28.dp),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, Violeta300),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Violeta700),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.EventNote, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ver rutinas de ${pet.name}", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(onClick = onDelete) {
            Icon(Icons.Default.Delete, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Eliminar mascota", color = ErrorRed, fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

/** Etiqueta redondeada (raza, especie). */
@Composable
private fun InfoChip(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Violeta100)
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(text = text, color = Violeta800, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

/** Recuadro con un dato principal (título arriba, valor abajo). */
@Composable
private fun RowScope.StatBox(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(18.dp))
            .background(Violeta50)
            .border(1.dp, Violeta100, RoundedCornerShape(18.dp))
            .padding(vertical = 12.dp, horizontal = 6.dp)
    ) {
        Text(text = label, color = Violeta900, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = value, color = TextoCharcoal, fontSize = 15.sp, textAlign = TextAlign.Center, maxLines = 1)
    }
}

private fun speciesLabel(species: String): String = when (species.uppercase()) {
    "PERRO" -> "Perro"
    "GATO" -> "Gato"
    "AVE" -> "Ave"
    "HAMSTER" -> "Hámster"
    "PEZ" -> "Pez"
    "OTRO" -> "Otro"
    else -> species.lowercase().replaceFirstChar { it.uppercase() }
}

/** Edad a partir de la fecha de nacimiento: "2 años", "5 meses" o "Recién nacido". */
private fun ageText(birthDate: String?): String? {
    val birth = birthDate?.take(10)?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: return null
    val period = Period.between(birth, LocalDate.now())
    return when {
        period.years >= 1 -> if (period.years == 1) "1 año" else "${period.years} años"
        period.months >= 1 -> if (period.months == 1) "1 mes" else "${period.months} meses"
        else -> "Recién nacido"
    }
}

/** Peso sin decimales innecesarios: "28" o "4,5". */
private fun weightText(weightKg: String?): String? {
    val weight = weightKg?.toDoubleOrNull() ?: return null
    return if (weight % 1.0 == 0.0) weight.toInt().toString() else weight.toString().replace('.', ',')
}

/** Descripción armada con los datos registrados de la mascota. */
private fun aboutText(pet: PetDto, species: String, weight: String?): String {
    val spanish = Locale.forLanguageTag("es-CO")
    val parts = mutableListOf<String>()
    val article = if (species == "Ave") "un ave" else "un ${species.lowercase()}"
    parts += if (!pet.breed.isNullOrBlank()) "${pet.name} es $article de raza ${pet.breed}." else "${pet.name} es $article."
    pet.birthDate?.take(10)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }?.let { birth ->
        parts += "Nació el ${birth.format(DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", spanish))}."
    }
    if (weight != null) parts += "Pesa $weight kg."
    if (pet.birthDate.isNullOrBlank() || weight == null) {
        parts += "Toca \"Editar perfil\" para completar sus datos."
    }
    return parts.joinToString(" ")
}
