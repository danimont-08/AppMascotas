package com.example.huellario.ui.screens.assistant

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.huellario.data.model.ApiResult
import com.example.huellario.data.model.ChatMessageDto
import com.example.huellario.data.model.PetDto
import com.example.huellario.data.repository.ChatRepository
import com.example.huellario.data.repository.PetRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Un mensaje en pantalla. [isError] pinta la burbuja como aviso (no se reenvía al backend). */
data class ChatBubble(
    val fromUser: Boolean,
    val text: String,
    val isError: Boolean = false
)

data class AssistantUiState(
    val messages: List<ChatBubble> = emptyList(),
    val pets: List<PetDto> = emptyList(),
    val selectedPetId: Int? = null,
    val isSending: Boolean = false
) {
    val selectedPet: PetDto? get() = pets.firstOrNull { it.id == selectedPetId }
}

/**
 * Lógica del asistente: guarda la conversación, la envía completa al backend
 * (que habla con Gemini) y permite elegir de qué mascota se habla.
 */
class AssistantViewModel(
    private val chatRepository: ChatRepository = ChatRepository(),
    private val petRepository: PetRepository = PetRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AssistantUiState())
    val uiState: StateFlow<AssistantUiState> = _uiState.asStateFlow()

    private var initialized = false

    fun init(initialPetId: Int?) {
        if (!initialized) {
            initialized = true
            _uiState.update { it.copy(selectedPetId = initialPetId) }
        }
        // Se recargan las mascotas cada vez que se abre, por si agregaste o borraste alguna
        viewModelScope.launch {
            val result = petRepository.getPets()
            if (result is ApiResult.Success) {
                _uiState.update { state ->
                    val valid = state.selectedPetId?.takeIf { id -> result.data.any { it.id == id } }
                    state.copy(pets = result.data, selectedPetId = valid)
                }
            }
        }
    }

    fun selectPet(petId: Int?) {
        _uiState.update { it.copy(selectedPetId = petId) }
    }

    fun send(text: String) {
        val question = text.trim()
        if (question.isEmpty() || _uiState.value.isSending) return

        _uiState.update {
            it.copy(messages = it.messages + ChatBubble(fromUser = true, text = question), isSending = true)
        }

        val state = _uiState.value
        val history = state.messages
            .filterNot { it.isError }
            .takeLast(MAX_HISTORY)
            .map { ChatMessageDto(role = if (it.fromUser) "user" else "assistant", content = it.text) }

        viewModelScope.launch {
            val bubble = when (val result = chatRepository.sendMessage(history, state.selectedPetId)) {
                is ApiResult.Success -> ChatBubble(fromUser = false, text = result.data)
                is ApiResult.Error -> ChatBubble(fromUser = false, text = result.message, isError = true)
                is ApiResult.Loading -> null
            }
            _uiState.update {
                it.copy(messages = if (bubble != null) it.messages + bubble else it.messages, isSending = false)
            }
        }
    }

    /** Al cerrar sesión: olvida la conversación y las mascotas del usuario anterior. */
    fun reset() {
        initialized = false
        _uiState.value = AssistantUiState()
    }

    fun clearConversation() {
        _uiState.update { it.copy(messages = emptyList()) }
    }

    private companion object {
        const val MAX_HISTORY = 20
    }
}
