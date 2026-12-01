package com.example.huellario.ui.screens.pets

import com.example.huellario.data.model.PetDto
import com.example.huellario.data.model.RoutineDto

/**
 * Estado UI inmutable para el perfil de la mascota.
 */
data class PetDetailUiState(
    val pet: PetDto? = null,
    val isLoading: Boolean = false,
    val isDeleting: Boolean = false,
    val isDeleteSuccess: Boolean = false,
    val errorMessage: String? = null,
    /** Rutinas de hoy de esta mascota ("Hoy con Luna"). */
    val todayRoutines: List<RoutineDto> = emptyList()
)
