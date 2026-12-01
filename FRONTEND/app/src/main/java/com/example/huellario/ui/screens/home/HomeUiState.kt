package com.example.huellario.ui.screens.home

import com.example.huellario.data.model.PetDto
import com.example.huellario.data.model.RoutineDto

/**
 * Estado de UI inmutable para la pantalla Inicio.
 */
data class HomeUiState(
    val pets: List<PetDto> = emptyList(),
    val isLoadingPets: Boolean = false,
    val petsError: String? = null,
    val todayRoutines: List<RoutineDto> = emptyList(),
    val isLoadingRoutines: Boolean = false,
    val routinesError: String? = null,
    val featureNoticeMessage: String? = null
)
