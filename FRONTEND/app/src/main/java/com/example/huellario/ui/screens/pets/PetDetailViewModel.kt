package com.example.huellario.ui.screens.pets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.huellario.data.model.ApiResult
import com.example.huellario.data.model.RoutineDto
import com.example.huellario.data.model.sortedByPriority
import com.example.huellario.data.repository.PetRepository
import com.example.huellario.data.repository.RoutineRepository
import com.example.huellario.ui.util.isDone
import com.example.huellario.ui.util.today
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel encargado de la consulta y eliminación de una mascota específica.
 */
class PetDetailViewModel(
    private val petRepository: PetRepository = PetRepository(),
    private val routineRepository: RoutineRepository = RoutineRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(PetDetailUiState())
    val uiState: StateFlow<PetDetailUiState> = _uiState.asStateFlow()

    fun loadPetDetail(petId: Int) {
        loadTodayRoutines(petId)
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = petRepository.getPetById(petId)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            pet = result.data,
                            errorMessage = null
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }
                is ApiResult.Loading -> {
                    _uiState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun deletePet(petId: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true, errorMessage = null) }

            when (val result = petRepository.deletePet(petId)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isDeleting = false, isDeleteSuccess = true) }
                    onSuccess()
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isDeleting = false, errorMessage = result.message) }
                }
                is ApiResult.Loading -> {
                    _uiState.update { it.copy(isDeleting = true) }
                }
            }
        }
    }

    /** Rutinas de hoy de la mascota (no bloquea el perfil si fallan). */
    fun loadTodayRoutines(petId: Int) {
        viewModelScope.launch {
            when (val result = routineRepository.getDailyRoutines(today().toString(), petId)) {
                is ApiResult.Success -> _uiState.update { it.copy(todayRoutines = result.data.routines.sortedByPriority()) }
                else -> Unit
            }
        }
    }

    fun toggleRoutine(petId: Int, routine: RoutineDto) {
        val newStatus = if (routine.isDone()) "PENDING" else "COMPLETED"
        viewModelScope.launch {
            when (val result = routineRepository.setLogStatus(routine.id, today().toString(), newStatus)) {
                is ApiResult.Success -> loadTodayRoutines(petId)
                is ApiResult.Error -> _uiState.update { it.copy(errorMessage = result.message) }
                else -> Unit
            }
        }
    }
}
