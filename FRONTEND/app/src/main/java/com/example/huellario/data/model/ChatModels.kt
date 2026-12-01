package com.example.huellario.data.model

import com.google.gson.annotations.SerializedName

/**
 * Mensaje de la conversación con el asistente. [role] es "user" o "assistant".
 */
data class ChatMessageDto(
    @SerializedName("role")
    val role: String,
    @SerializedName("content")
    val content: String
)

/**
 * Solicitud para POST /api/chat. [petId] es opcional: si viene, el asistente usa los datos de esa mascota.
 */
data class ChatRequest(
    @SerializedName("messages")
    val messages: List<ChatMessageDto>,
    @SerializedName("petId")
    val petId: Int? = null
)

data class ChatResponse(
    @SerializedName("reply")
    val reply: String
)
