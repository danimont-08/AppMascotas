package com.example.huellario.data.remote

import com.example.huellario.data.model.ChatRequest
import com.example.huellario.data.model.ChatResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Servicio Retrofit del asistente de mascotas.
 */
interface ChatApiService {

    @POST("chat")
    suspend fun sendMessage(
        @Body request: ChatRequest
    ): Response<ChatResponse>
}
