package com.example.huellario.data.repository

import com.example.huellario.data.model.ApiResult
import com.example.huellario.data.model.ChatMessageDto
import com.example.huellario.data.model.ChatRequest
import com.example.huellario.data.model.ErrorResponse
import com.example.huellario.data.remote.ChatApiService
import com.example.huellario.data.remote.RetrofitClient
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response

/**
 * Repositorio del asistente: envía la conversación al backend y devuelve la respuesta.
 */
class ChatRepository(
    private val apiService: ChatApiService = RetrofitClient.chatApiService
) {
    // Toda la llamada (red y lectura del error) se hace fuera del hilo principal para no congelar la app
    suspend fun sendMessage(messages: List<ChatMessageDto>, petId: Int?): ApiResult<String> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.sendMessage(ChatRequest(messages = messages, petId = petId))
            val body = response.body()
            if (response.isSuccessful && body != null) {
                ApiResult.Success(body.reply)
            } else {
                ApiResult.Error(parseErrorMessage(response), response.code())
            }
        } catch (e: Exception) {
            ApiResult.Error("No pude conectarme con el asistente. Revisa tu conexión e intenta de nuevo.")
        }
    }

    private fun parseErrorMessage(response: Response<*>): String {
        return try {
            val errorJson = response.errorBody()?.string()
            if (!errorJson.isNullOrBlank()) {
                val errorObj = Gson().fromJson(errorJson, ErrorResponse::class.java)
                errorObj.message ?: errorObj.error ?: "El asistente no está disponible ahora."
            } else {
                "El asistente no está disponible ahora."
            }
        } catch (e: Exception) {
            "El asistente no está disponible ahora."
        }
    }
}
