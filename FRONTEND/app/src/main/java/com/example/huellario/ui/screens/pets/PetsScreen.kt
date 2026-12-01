package com.example.huellario.ui.screens.pets

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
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
import com.example.huellario.ui.components.EmptyState
import com.example.huellario.ui.components.HChip
import com.example.huellario.ui.components.HErrorBox
import com.example.huellario.ui.components.HIconButton
import com.example.huellario.ui.components.HLoading
import com.example.huellario.ui.components.HSectionTitle
import com.example.huellario.ui.components.HSub
import com.example.huellario.ui.components.HTitle
import com.example.huellario.ui.components.HTopBar
import com.example.huellario.ui.components.PagerDots
import com.example.huellario.ui.components.PetAvatar
import com.example.huellario.ui.components.PillDark
import com.example.huellario.ui.components.PlusButton
import com.example.huellario.ui.components.dashedBorder
import com.example.huellario.ui.components.AccentButton
import com.example.huellario.ui.components.pets.PetSpecies
import com.example.huellario.ui.theme.Fredoka
import com.example.huellario.ui.theme.Huellario
import com.example.huellario.ui.theme.Nunito
import com.example.huellario.ui.util.summary

/** Filtros por especie de la pantalla Mis mascotas. */
private enum class PetFilter(val label: String, val species: PetSpecies?) {
    TODAS("Todas", null),
    PERROS("Perros", PetSpecies.PERRO),
    GATOS("Gatos", PetSpecies.GATO),
    AVES("Aves", PetSpecies.AVE),
    HAMSTERS("Hámsters", PetSpecies.HAMSTER),
    OTROS("Otros", PetSpecies.CONEJO)
}

private const val CAROUSEL_SIZE = 4

/**
 * Mis mascotas: filtros por especie, carrusel de tarjetas pastel y la lista "Más compañeros".
 */
@Composable
fun PetsScreen(
    onAddPetClick: () -> Unit,
    onPetClick: (Int) -> Unit,
    onAddRoutineForPet: (Int) -> Unit = {},
    viewModel: PetsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = Huellario.colors
    var filter by rememberSaveable { mutableStateOf(PetFilter.TODAS) }

    LaunchedEffect(Unit) { viewModel.loadPets() }

    val allPets = uiState.pets
    val filtered = allPets.filter { filter.species == null || PetSpecies.fromApi(it.species) == filter.species }
    val carousel = filtered.take(CAROUSEL_SIZE)
    val others = filtered.drop(CAROUSEL_SIZE)
    // Solo se muestran los filtros de especies que el usuario tiene
    val presentSpecies = allPets.map { PetSpecies.fromApi(it.species) }.toSet()
    val filters = PetFilter.entries.filter { it == PetFilter.TODAS || it.species in presentSpecies }

    Column(modifier = Modifier.fillMaxSize().background(colors.bg)) {
        HTopBar {
            Column(modifier = Modifier.weight(1f)) {
                HTitle("Mis mascotas")
                HSub("Tus compañeros registrados en Huellario", modifier = Modifier.padding(top = 4.dp))
            }
            HIconButton(Icons.Rounded.Add, "Agregar mascota", onAddPetClick, filled = true)
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(top = 14.dp, bottom = 24.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                filters.forEach { f ->
                    HChip(
                        text = if (f == PetFilter.TODAS) "Todas · ${allPets.size}" else f.label,
                        selected = filter == f,
                        onClick = { filter = f }
                    )
                }
            }

            HErrorBox(uiState.errorMessage, modifier = Modifier.padding(horizontal = 20.dp))

            when {
                uiState.isLoading && allPets.isEmpty() -> HLoading()
                allPets.isEmpty() -> EmptyState(
                    title = "Aún no tienes mascotas",
                    message = "Registra a tu primer peludo para empezar su diario.",
                    species = PetSpecies.PERRO,
                    modifier = Modifier.padding(horizontal = 20.dp),
                    action = { AccentButton("Agregar mascota", onAddPetClick, fontSize = 18.sp, leadingIcon = Icons.Rounded.Add) }
                )
                else -> {
                    if (carousel.isNotEmpty()) {
                        val listState = rememberLazyListState()
                        LazyRow(
                            state = listState,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            contentPadding = PaddingValues(horizontal = 20.dp)
                        ) {
                            itemsIndexed(carousel, key = { _, pet -> pet.id }) { _, pet ->
                                PetCarouselCard(
                                    pet = pet,
                                    colorIndex = allPets.indexOf(pet),
                                    onOpen = { onPetClick(pet.id) },
                                    onAddRoutine = { onAddRoutineForPet(pet.id) }
                                )
                            }
                        }
                        PagerDots(count = carousel.size, selected = listState.firstVisibleItemIndex)
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(horizontal = 20.dp)
                    ) {
                        if (others.isNotEmpty()) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                HSectionTitle("Más compañeros", Modifier.weight(1f))
                                Text("${others.size}", fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = colors.muted)
                            }
                            others.forEach { pet ->
                                PetListRow(pet = pet, colorIndex = allPets.indexOf(pet), onClick = { onPetClick(pet.id) })
                            }
                        } else if (filtered.isEmpty()) {
                            HSub("No hay mascotas con este filtro.", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        }
                        // Agregar mascota (borde discontinuo)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 64.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .dashedBorder(colors.line, 22.dp)
                                .clickable(role = Role.Button, onClick = onAddPetClick)
                                .padding(12.dp)
                        ) {
                            Icon(Icons.Rounded.Add, null, tint = colors.muted)
                            Text("Agregar mascota", fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = colors.muted)
                        }
                    }
                }
            }
        }
    }
}

/** Tarjeta pastel grande con la mascota, su resumen, "Ver perfil" y "+" (nueva rutina). */
@Composable
private fun PetCarouselCard(
    pet: PetDto,
    colorIndex: Int,
    onOpen: () -> Unit,
    onAddRoutine: () -> Unit
) {
    val colors = Huellario.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(240.dp)
            .height(318.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(colors.card(colorIndex))
            .clickable(role = Role.Button, onClickLabel = "Ver perfil de ${pet.name}", onClick = onOpen)
            .padding(18.dp)
    ) {
        PetAvatar(
            photoUrl = pet.photoUrl,
            species = pet.species,
            size = 132.dp,
            background = Color.White.copy(alpha = 0.22f),
            illustrationSize = 112.dp,
            contentDescription = "Foto de ${pet.name}"
        )
        Text(
            pet.name,
            fontFamily = Fredoka,
            fontWeight = FontWeight.SemiBold,
            fontSize = 26.sp,
            color = colors.onCard,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 14.dp)
        )
        Text(
            pet.summary(),
            fontFamily = Nunito,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = colors.onCard.copy(alpha = 0.9f),
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 2.dp)
        )
        Spacer(Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            PillDark("Ver perfil", onOpen)
            Spacer(Modifier.weight(1f))
            PlusButton("Nueva rutina para ${pet.name}", onAddRoutine, tint = colors.onCard)
        }
    }
}

/** Fila compacta para las mascotas que no caben en el carrusel. */
@Composable
private fun PetListRow(pet: PetDto, colorIndex: Int, onClick: () -> Unit) {
    val colors = Huellario.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(colors.surface)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(12.dp)
    ) {
        PetAvatar(
            photoUrl = pet.photoUrl,
            species = pet.species,
            size = 46.dp,
            shape = CircleShape,
            background = colors.card(colorIndex),
            illustrationSize = 34.dp
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(pet.name, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = colors.text)
            Text(pet.summary(), fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = colors.muted)
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = colors.muted, modifier = Modifier.size(24.dp))
    }
}
