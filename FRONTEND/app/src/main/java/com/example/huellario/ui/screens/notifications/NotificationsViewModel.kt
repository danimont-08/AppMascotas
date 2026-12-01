package com.example.huellario.ui.screens.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.huellario.data.model.ApiResult
import com.example.huellario.data.model.RoutineDto
import com.example.huellario.data.repository.RoutineRepository
import com.example.huellario.ui.util.isDone
import com.example.huellario.ui.util.today
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Carga las rutinas que aún faltan hoy, para mostrarlas arriba del historial. */
class NotificationsViewModel(
    private val routineRepository: RoutineRepository = RoutineRepository()
) : ViewModel() {

    private val _pendingToday = MutableStateFlow<List<RoutineDto>>(emptyList())
    val pendingToday: StateFlow<List<RoutineDto>> = _pendingToday.asStateFlow()

    fun refresh() {
        viewModelScope.launch {
            val result = routineRepository.getDailyRoutines(today().toString(), null)
            if (result is ApiResult.Success) {
                _pendingToday.value = result.data.routines.filterNot { it.isDone() }.sortedBy { it.scheduledTime }
            }
        }
    }
}
