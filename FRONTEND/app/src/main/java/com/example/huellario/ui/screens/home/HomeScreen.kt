package com.example.huellario.ui.screens.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.huellario.data.model.PetDto
import com.example.huellario.data.model.RoutineDto
import com.example.huellario.data.model.UserDto
import com.example.huellario.reminders.NotificationHistory
import com.example.huellario.ui.components.AccentButton
import com.example.huellario.ui.components.CategoryIcon
import com.example.huellario.ui.components.HBanner
import com.example.huellario.ui.components.HCard
import com.example.huellario.ui.components.HChip
import com.example.huellario.ui.components.HIconButton
import com.example.huellario.ui.components.HSectionTitle
import com.example.huellario.ui.components.HSub
import com.example.huellario.ui.components.HTopBar
import com.example.huellario.ui.components.OwnerAvatar
import com.example.huellario.ui.components.PagerDots
import com.example.huellario.ui.components.PetAvatar
import com.example.huellario.ui.components.SegBar
import com.example.huellario.ui.components.dashedBorder
import com.example.huellario.ui.components.pets.PetIllustration
import com.example.huellario.ui.components.pets.PetSpecies
import com.example.huellario.ui.theme.Fredoka
import com.example.huellario.ui.theme.Huellario
import com.example.huellario.ui.theme.Nunito
import com.example.huellario.ui.theme.ThemeSettings
import com.example.huellario.ui.util.firstName
import com.example.huellario.ui.util.isDone
import com.example.huellario.ui.util.timeLabel

/**
 * Inicio: saludo, aviso de rutinas pendientes, "MIS mascotas", la siguiente rutina
 * de cada mascota (carrusel), el diario de cumplimiento y accesos por categoría.
 */
@Composable
fun HomeScreen(
    user: UserDto?,
    onNavigateToPets: () -> Unit,
    onNavigateToRoutines: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToCalendar: () -> Unit,
    onOpenNotifications: () -> Unit,
    onAddPetClick: () -> Unit,
    onAddRoutineClick: () -> Unit,
    onPetClick: (Int) -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = Huellario.colors
    var bannerVisible by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(Unit) { viewModel.refresh() }

    val routines = uiState.todayRoutines
    val doneCount = routines.count { it.isDone() }
    val pending = routines.filterNot { it.isDone() }.sortedBy { it.scheduledTime }

    // El aviso de rutinas pendientes también queda en el historial de Notificaciones
    val pendingNotice = if (!uiState.isLoadingRoutines && uiState.routinesError == null && pending.isNotEmpty()) {
        bannerText(routines, pending)
    } else null
    LaunchedEffect(pendingNotice) {
        pendingNotice?.let { NotificationHistory.recordAppNotice("Rutinas pendientes de hoy", it) }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.bg)) {
        Column(modifier = Modifier.fillMaxSize()) {
            HTopBar {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(role = Role.Button, onClickLabel = "Ver mi perfil", onClick = onNavigateToProfile)
                ) {
                    OwnerAvatar(
                        photoPath = ThemeSettings.profilePhotoPath,
                        size = 40.dp,
                        background = Color(0xFFFFFBF4),
                        illustrationSize = 34.dp
                    )
                    Text(
                        "¡Hola, ${firstName(user?.fullName)}!",
                        fontFamily = Nunito,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = colors.text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                HIconButton(Icons.Rounded.CalendarMonth, "Calendario", onNavigateToCalendar)
                HIconButton(
                    Icons.Rounded.Notifications,
                    "Notificaciones",
                    onClick = onOpenNotifications,
                    badge = NotificationHistory.hasUnread
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(top = 12.dp, bottom = 150.dp)
            ) {
                if (bannerVisible) {
                    HBanner(
                        text = bannerText(routines, pending),
                        onClose = { bannerVisible = false },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }

                PetsStrip(
                    pets = uiState.pets,
                    onNavigateToPets = onNavigateToPets,
                    onPetClick = onPetClick,
                    onAddPetClick = onAddPetClick
                )

                NextRoutineCarousel(
                    routines = routines,
                    pets = uiState.pets,
                    onOpenRoutines = onNavigateToRoutines,
                    onToggle = viewModel::toggleRoutine,
                    onAddRoutine = onAddRoutineClick
                )

                HCard(
                    padding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
                    modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth(),
                    onClick = onNavigateToRoutines
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        HSectionTitle("Diario de cumplimiento", Modifier.weight(1f))
                        Text("hoy", fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = colors.muted)
                    }
                    HSub(
                        when {
                            routines.isEmpty() -> "Todavía no hay rutinas para hoy."
                            doneCount == routines.size -> "$doneCount de ${routines.size} rutinas hechas. ¡Día completo!"
                            doneCount * 2 >= routines.size -> "$doneCount de ${routines.size} rutinas hechas. ¡Vas muy bien!"
                            else -> "$doneCount de ${routines.size} rutinas hechas. ¡Tú puedes!"
                        },
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )
                    SegBar(done = doneCount, total = routines.size)
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                ) {
                    listOf("Alimentación", "Paseos", "Salud", "Higiene", "Juego").forEach { label ->
                        HChip(label, selected = false, onClick = onNavigateToRoutines)
                    }
                }
            }
        }

        // Gatito asomándose y botón flotante
        PetIllustration(
            PetSpecies.GATO,
            96.dp,
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 8.dp)
        )
        AccentButton(
            text = "Nueva rutina",
            onClick = onAddRoutineClick,
            fontSize = 18.sp,
            minHeight = 48.dp,
            leadingIcon = Icons.Rounded.Add,
            contentPadding = PaddingValues(horizontal = 22.dp),
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 24.dp, bottom = 18.dp)
        )
    }
}

private fun bannerText(routines: List<RoutineDto>, pending: List<RoutineDto>): String {
    if (routines.isEmpty()) return "Aún no hay rutinas para hoy. Crea una con el botón «Nueva rutina»."
    if (pending.isEmpty()) return "¡Todo listo por hoy! Tus peludos están felices."
    val byPet = pending.groupBy { it.petName ?: "Tu mascota" }
    val (petName, petPending) = byPet.maxBy { it.value.size }
    val next = petPending.first()
    val count = petPending.size
    val countText = if (count == 1) "1 rutina pendiente" else "$count rutinas pendientes"
    return "$petName tiene $countText hoy. ${next.title.replaceFirstChar { it.uppercase() }} es a las ${next.timeLabel()}."
}

/** "MIS mascotas" + mosaicos con foto o ilustración + "Agregar". */
@Composable
private fun PetsStrip(
    pets: List<PetDto>,
    onNavigateToPets: () -> Unit,
    onPetClick: (Int) -> Unit,
    onAddPetClick: () -> Unit
) {
    val colors = Huellario.colors
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .width(74.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable(role = Role.Button, onClick = onNavigateToPets)
                .padding(top = 6.dp)
        ) {
            Text("MIS", fontFamily = Fredoka, fontWeight = FontWeight.Bold, fontSize = 38.sp, lineHeight = 34.sp, color = colors.text)
            Text("mascotas", fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = colors.text)
            Icon(Icons.Rounded.ChevronRight, contentDescription = "Ver todas", tint = colors.text)
        }
        pets.forEachIndexed { index, pet ->
            PetTile(
                label = pet.name,
                onClick = { onPetClick(pet.id) }
            ) {
                PetAvatar(
                    photoUrl = pet.photoUrl,
                    species = pet.species,
                    size = 76.dp,
                    shape = RoundedCornerShape(22.dp),
                    background = colors.card(index),
                    illustrationSize = 58.dp,
                    contentDescription = "Foto de ${pet.name}"
                )
            }
        }
        PetTile(label = "Agregar", muted = true, onClick = onAddPetClick) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(76.dp)
                    .dashedBorder(colors.line, 22.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Agregar mascota", tint = colors.muted)
            }
        }
    }
}

@Composable
private fun PetTile(
    label: String,
    onClick: () -> Unit,
    muted: Boolean = false,
    content: @Composable () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(76.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        content()
        Text(
            label,
            fontFamily = Nunito,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp,
            color = if (muted) Huellario.colors.muted else Huellario.colors.text,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

/** Una tarjeta por mascota con rutinas hoy: su siguiente rutina pendiente y el botón para marcarla. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NextRoutineCarousel(
    routines: List<RoutineDto>,
    pets: List<PetDto>,
    onOpenRoutines: () -> Unit,
    onToggle: (RoutineDto) -> Unit,
    onAddRoutine: () -> Unit
) {
    val groups = routines.groupBy { it.petId }.toList()
    if (groups.isEmpty()) {
        NextRoutineCard(
            petName = null, pet = null, species = null, next = null, categories = emptyList(),
            onOpenRoutines = onAddRoutine, onToggle = {}
        )
        return
    }
    val pagerState = rememberPagerState { groups.size }
    HorizontalPager(
        state = pagerState,
        pageSpacing = 12.dp,
        contentPadding = PaddingValues(horizontal = 20.dp)
    ) { page ->
        val (petId, petRoutines) = groups.getOrNull(page) ?: return@HorizontalPager
        val pet = pets.firstOrNull { it.id == petId }
        val next = petRoutines.filterNot { it.isDone() }.minByOrNull { it.scheduledTime }
        NextRoutineCard(
            petName = pet?.name ?: petRoutines.first().petName,
            pet = pet,
            species = pet?.species ?: petRoutines.first().petSpecies,
            next = next,
            categories = petRoutines.map { it.category }.distinct().take(3),
            onOpenRoutines = onOpenRoutines,
            onToggle = onToggle
        )
    }
    PagerDots(count = groups.size, selected = pagerState.currentPage, modifier = Modifier.padding(top = 0.dp))
}

@Composable
private fun NextRoutineCard(
    petName: String?,
    pet: PetDto?,
    species: String?,
    next: RoutineDto?,
    categories: List<String>,
    onOpenRoutines: () -> Unit,
    onToggle: (RoutineDto) -> Unit
) {
    val colors = Huellario.colors
    Box(
        modifier = Modifier
            .then(if (pet == null && petName == null) Modifier.padding(horizontal = 20.dp) else Modifier)
            .fillMaxWidth()
            .heightIn(min = 168.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(colors.surface)
            .clickable(role = Role.Button, onClick = onOpenRoutines)
    ) {
        Column(modifier = Modifier.padding(start = 18.dp, top = 18.dp, bottom = 18.dp, end = 130.dp)) {
            HSub(if (petName != null) "¿Cómo va el día de $petName?" else "¿Cómo va el día?")
            Text(
                text = when {
                    petName == null -> "Crea la primera rutina de tus peludos"
                    next == null -> "¡Todo hecho por hoy!"
                    else -> "Siguiente: ${next.title.replaceFirstChar { it.lowercase() }}"
                },
                fontFamily = Fredoka,
                fontWeight = FontWeight.SemiBold,
                fontSize = 21.sp,
                lineHeight = 24.sp,
                color = colors.text,
                modifier = Modifier.padding(top = 2.dp)
            )
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                Text(
                    if (petName == null) "Nueva rutina" else if (next != null) "Mis rutinas · ${next.timeLabel()}" else "Mis rutinas",
                    fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = colors.muted
                )
                Icon(Icons.Rounded.ChevronRight, null, tint = colors.muted, modifier = Modifier.size(18.dp))
            }
            if (categories.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 16.dp)) {
                    categories.forEach { CategoryIcon(it, size = 42.dp, radius = 14.dp) }
                }
            }
        }
        PetAvatar(
            photoUrl = pet?.photoUrl,
            species = species ?: "GATO",
            size = 104.dp,
            background = colors.card(pet?.id ?: 0),
            contentDescription = petName?.let { "Foto de $it" },
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 18.dp, end = 18.dp)
        )
        if (next != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 18.dp, bottom = 18.dp)
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(colors.accent)
                    .clickable(role = Role.Checkbox, onClickLabel = "Marcar ${next.title} como hecha") { onToggle(next) }
            ) {
                Icon(Icons.Rounded.Check, contentDescription = "Marcar como hecha", tint = colors.onAccent, modifier = Modifier.size(28.dp))
            }
        } else if (petName != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 18.dp, bottom = 18.dp)
                    .size(52.dp)
                    .clip(CircleShape)
                    .border(2.5.dp, colors.accent, CircleShape)
            ) {
                Icon(Icons.Rounded.Check, contentDescription = "Todo hecho", tint = colors.accent, modifier = Modifier.size(28.dp))
            }
        }
    }
}
