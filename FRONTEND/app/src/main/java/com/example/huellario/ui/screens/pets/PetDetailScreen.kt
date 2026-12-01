package com.example.huellario.ui.screens.pets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.huellario.data.model.PetDto
import com.example.huellario.data.model.RoutineDto
import com.example.huellario.ui.components.CategoryIcon
import com.example.huellario.ui.components.CheckCircle
import com.example.huellario.ui.components.CtaButton
import com.example.huellario.ui.components.FillScrollColumn
import com.example.huellario.ui.components.HBackTopBar
import com.example.huellario.ui.components.HErrorBox
import com.example.huellario.ui.components.HIconButton
import com.example.huellario.ui.components.HLoading
import com.example.huellario.ui.components.HSectionTitle
import com.example.huellario.ui.components.HSub
import com.example.huellario.ui.components.OutlineButton
import com.example.huellario.ui.components.petPhotoUrl
import com.example.huellario.ui.components.PetAvatar
import com.example.huellario.ui.components.ZoomablePhotoDialog
import com.example.huellario.ui.components.pets.PetIllustration
import com.example.huellario.ui.components.pets.PetSpecies
import com.example.huellario.ui.components.routineCategory
import com.example.huellario.ui.theme.Fredoka
import com.example.huellario.ui.theme.Huellario
import com.example.huellario.ui.theme.Nunito
import com.example.huellario.ui.theme.PesoGold
import com.example.huellario.ui.util.isDone
import com.example.huellario.ui.util.parseDate
import com.example.huellario.ui.util.shortDate
import com.example.huellario.ui.util.speciesLabel
import com.example.huellario.ui.util.timeLabel
import com.example.huellario.ui.util.weightLabel

/**
 * Perfil de la mascota: tarjeta pastel con su foto o ilustración grande, datos en píldoras,
 * rutinas de hoy y accesos para ver todas sus rutinas o eliminarla.
 */
@Composable
fun PetDetailScreen(
    petId: Int,
    onNavigateBack: () -> Unit,
    onEditPet: (Int) -> Unit,
    onViewRoutines: (Int) -> Unit,
    onAskAssistant: (Int) -> Unit,
    viewModel: PetDetailViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = Huellario.colors
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(petId) { viewModel.loadPetDetail(petId) }

    Column(modifier = Modifier.fillMaxSize().background(colors.bg).navigationBarsPadding()) {
        HBackTopBar(
            title = "Perfil de la mascota",
            onBack = onNavigateBack,
            titleIsDisplay = false,
            action = { HIconButton(Icons.Rounded.Edit, "Editar", { onEditPet(petId) }, filled = true) }
        )

        val pet = uiState.pet
        when {
            pet == null && uiState.isLoading -> HLoading(Modifier.padding(top = 40.dp))
            pet == null -> HErrorBox(uiState.errorMessage ?: "No se encontró la mascota", Modifier.padding(20.dp))
            else -> FillScrollColumn(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 20.dp),
                modifier = Modifier.weight(1f)
            ) {
                PetHeroCard(pet)

                HErrorBox(uiState.errorMessage)

                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    HSectionTitle("Hoy con ${pet.name}", Modifier.weight(1f))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(role = Role.Button) { onViewRoutines(pet.id) }
                            .padding(4.dp)
                    ) {
                        Text("ver todo", fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = colors.muted)
                        Icon(Icons.Rounded.ChevronRight, null, tint = colors.muted, modifier = Modifier.size(18.dp))
                    }
                }

                if (uiState.todayRoutines.isEmpty()) {
                    HSub("No hay rutinas para hoy. ¡Día libre!")
                } else {
                    uiState.todayRoutines.forEach { routine ->
                        PetRoutineRow(routine, onToggle = { viewModel.toggleRoutine(pet.id, routine) })
                    }
                }

                Spacer(Modifier.weight(1f))

                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CtaButton("Ver rutinas de ${pet.name}", onClick = { onViewRoutines(pet.id) })
                    OutlineButton(
                        "Preguntar a Michi sobre ${pet.name}",
                        onClick = { onAskAssistant(pet.id) },
                        leadingIcon = Icons.Rounded.Forum,
                        modifier = Modifier.fillMaxWidth()
                    )
                    TextButton(onClick = { showDeleteDialog = true }) {
                        Text(
                            if (uiState.isDeleting) "Eliminando…" else "Eliminar mascota",
                            fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = colors.muted
                        )
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = colors.surface,
            titleContentColor = colors.text,
            textContentColor = colors.muted,
            title = { Text("Eliminar a ${uiState.pet?.name}", fontFamily = Fredoka, fontWeight = FontWeight.SemiBold) },
            text = { Text("¿Seguro que quieres eliminar esta mascota? También se borrarán sus rutinas. Esta acción no se puede deshacer.", fontFamily = Nunito, fontWeight = FontWeight.SemiBold) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.deletePet(petId) { onNavigateBack() }
                }) { Text("Eliminar", color = colors.danger, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar", color = colors.text, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold)
                }
            }
        )
    }
}

@Composable
private fun PetHeroCard(pet: PetDto) {
    val colors = Huellario.colors
    val photoUrl = petPhotoUrl(pet.photoUrl)
    val hasPhoto = photoUrl != null
    var showFullPhoto by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxWidth().padding(top = 96.dp)) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(colors.card(pet.id))
                .padding(start = 18.dp, end = 18.dp, bottom = 18.dp, top = if (hasPhoto) 84.dp else 92.dp)
        ) {
            Text(pet.name, fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 34.sp, color = colors.onCard, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val since = parseDate(pet.createdAt)?.year
            if (since != null) {
                Text("Con tu familia desde $since", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = colors.onCard.copy(alpha = 0.92f))
            }
            Box(Modifier.padding(vertical = 14.dp).fillMaxWidth().height(2.dp).background(Color.White.copy(alpha = 0.3f)))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                InfoPill(Icons.Rounded.Pets, colors.card4, "Especie", speciesLabel(pet.species), Modifier.weight(1f))
                InfoPill(Icons.Rounded.Sell, colors.card3, "Raza", pet.breed?.takeIf { it.isNotBlank() } ?: "—", Modifier.weight(1f))
                InfoPill(Icons.Rounded.Cake, colors.card1, "Nació", parseDate(pet.birthDate)?.let(::shortDate) ?: "—", Modifier.weight(1f))
                InfoPill(Icons.Rounded.MonitorWeight, PesoGold, "Peso", weightLabel(pet.weightKg) ?: "—", Modifier.weight(1f))
            }
        }
        // La mascota sale por encima de la tarjeta
        Box(modifier = Modifier.align(Alignment.TopCenter).offset(y = (-100).dp)) {
            if (hasPhoto) {
                PetAvatar(
                    photoUrl = pet.photoUrl,
                    species = pet.species,
                    size = 170.dp,
                    background = colors.card(pet.id),
                    contentDescription = "Foto de ${pet.name}. Toca para verla en grande",
                    modifier = Modifier
                        .border(4.dp, colors.bg, CircleShape)
                        .clip(CircleShape)
                        .clickable(role = Role.Image, onClickLabel = "Ver foto en grande") { showFullPhoto = true }
                )
            } else {
                PetIllustration(PetSpecies.fromApi(pet.species), 170.dp)
            }
        }
    }

    // Foto a pantalla completa con zoom
    if (showFullPhoto && photoUrl != null) {
        ZoomablePhotoDialog(photoUrl = photoUrl, title = pet.name, onDismiss = { showFullPhoto = false })
    }
}

@Composable
private fun InfoPill(icon: ImageVector, color: Color, label: String, value: String, modifier: Modifier = Modifier) {
    val onCard = Huellario.colors.onCard
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(color)
                .border(2.dp, Color.White.copy(alpha = 0.5f), CircleShape)
        ) { Icon(icon, null, tint = onCard, modifier = Modifier.size(24.dp)) }
        Text(label, fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = onCard.copy(alpha = 0.85f), modifier = Modifier.padding(top = 6.dp))
        Text(value, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = onCard, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun PetRoutineRow(routine: RoutineDto, onToggle: () -> Unit) {
    val colors = Huellario.colors
    val done = routine.isDone()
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
                routine.title,
                fontFamily = Nunito,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                color = colors.text.copy(alpha = if (done) 0.7f else 1f),
                textDecoration = if (done) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
            )
            Text("${routine.timeLabel()} · ${routineCategory(routine.category).label}", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = colors.muted)
        }
        CheckCircle(done = done, onClick = onToggle)
    }
}
