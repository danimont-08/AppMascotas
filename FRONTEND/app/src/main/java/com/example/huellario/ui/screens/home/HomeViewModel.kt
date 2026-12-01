package com.example.huellario.ui.screens.home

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
 * ViewModel de Inicio: mascotas del usuario y rutinas de hoy (para el aviso,
 * la tarjeta de "siguiente rutina" y el diario de cumplimiento).
 */
class HomeViewModel(
    private val petRepository: PetRepository = PetRepository(),
    private val routineRepository: RoutineRepository = RoutineRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun refresh() {
        loadPets()
        loadTodayRoutines()
    }

    fun loadPets() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingPets = true, petsError = null) }
            when (val result = petRepository.getPets()) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoadingPets = false, pets = result.data, petsError = null) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoadingPets = false, petsError = result.message) }
                is ApiResult.Loading -> _uiState.update { it.copy(isLoadingPets = true) }
            }
        }
    }

    fun loadTodayRoutines() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingRoutines = true, routinesError = null) }
            when (val result = routineRepository.getDailyRoutines(today().toString(), null)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoadingRoutines = false, todayRoutines = result.data.routines.sortedByPriority())
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoadingRoutines = false, routinesError = result.message) }
                is ApiResult.Loading -> Unit
            }
        }
    }

    /** Marca o desmarca una rutina de hoy desde la tarjeta de Inicio. */
    fun toggleRoutine(routine: RoutineDto) {
        val newStatus = if (routine.isDone()) "PENDING" else "COMPLETED"
        viewModelScope.launch {
            when (val result = routineRepository.setLogStatus(routine.id, today().toString(), newStatus)) {
                is ApiResult.Success -> loadTodayRoutines()
                is ApiResult.Error -> _uiState.update { it.copy(routinesError = result.message) }
                else -> Unit
            }
        }
    }
}
