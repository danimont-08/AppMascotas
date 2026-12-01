package com.example.huellario.ui.screens.assistant

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.StartOffset
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.DeleteSweep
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.huellario.ui.components.HBackTopBar
import com.example.huellario.ui.components.HChip
import com.example.huellario.ui.components.HIconButton
import com.example.huellario.ui.components.HSub
import com.example.huellario.ui.components.PetAvatar
import com.example.huellario.ui.components.pets.PetIllustration
import com.example.huellario.ui.components.pets.PetSpecies
import com.example.huellario.ui.theme.Fredoka
import com.example.huellario.ui.theme.Huellario
import com.example.huellario.ui.theme.Nunito

/**
 * Asistente de mascotas: el gatito "Michi" responde preguntas de cuidado usando IA (Gemini, vía backend).
 * Se puede elegir una mascota para que las respuestas usen sus datos y rutinas.
 */
@Composable
fun AssistantScreen(
    initialPetId: Int?,
    onNavigateBack: () -> Unit,
    viewModel: AssistantViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = Huellario.colors
    var input by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(initialPetId) { viewModel.init(initialPetId) }

    // Baja al último mensaje cada vez que llega uno nuevo
    val itemCount = uiState.messages.size + (if (uiState.isSending) 1 else 0)
    LaunchedEffect(itemCount) {
        if (itemCount > 0) listState.animateScrollToItem(itemCount)
    }

    fun submit(text: String) {
        viewModel.send(text)
        input = ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .navigationBarsPadding()
            .imePadding()
    ) {
        val clearAction: (@Composable () -> Unit)? = if (uiState.messages.isNotEmpty()) {
            @Composable { HIconButton(Icons.Rounded.DeleteSweep, "Nueva conversación", { viewModel.clearConversation() }) }
        } else {
            null
        }
        HBackTopBar(
            title = "Asistente",
            onBack = onNavigateBack,
            action = clearAction
        )

        if (uiState.pets.isNotEmpty()) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                HChip("General", selected = uiState.selectedPetId == null, onClick = { viewModel.selectPet(null) })
                uiState.pets.forEach { pet ->
                    HChip(
                        text = pet.name,
                        selected = uiState.selectedPetId == pet.id,
                        onClick = { viewModel.selectPet(pet.id) },
                        leading = {
                            PetAvatar(photoUrl = pet.photoUrl, species = pet.species, size = 24.dp, background = colors.card(pet.id))
                        }
                    )
                }
            }
        }

        LazyColumn(
            state = listState,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 12.dp),
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) {
            item(key = "intro") {
                AssistantIntro(
                    petName = uiState.selectedPet?.name,
                    showSuggestions = uiState.messages.isEmpty(),
                    onSuggestion = ::submit
                )
            }
            items(uiState.messages.size) { index ->
                MessageBubble(uiState.messages[index])
            }
            if (uiState.isSending) {
                item(key = "typing") { TypingBubble() }
            }
        }

        ChatInput(
            value = input,
            onValueChange = { if (it.length <= 1000) input = it },
            enabled = !uiState.isSending,
            onSend = { submit(input) }
        )
    }
}

@Composable
private fun AssistantIntro(petName: String?, showSuggestions: Boolean, onSuggestion: (String) -> Unit) {
    val colors = Huellario.colors
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
        PetIllustration(PetSpecies.GATO, 110.dp)
        Text("¡Hola! Soy Michi", fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, color = colors.text)
        HSub(
            if (petName != null) "Pregúntame lo que quieras sobre $petName: comida, salud, higiene, juegos…"
            else "Pregúntame lo que quieras sobre el cuidado de tus mascotas.",
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp, start = 12.dp, end = 12.dp)
        )
        if (showSuggestions) {
            val subject = petName ?: "mi mascota"
            val suggestions = listOf(
                "¿Qué alimentos son peligrosos para $subject?",
                "¿Cada cuánto debo bañar a $subject?",
                "¿Qué vacunas necesita $subject?",
                "¿Cómo sé si $subject está enfermo?"
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
                suggestions.forEach { q ->
                    Text(
                        q,
                        fontFamily = Nunito,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = colors.text,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .border(2.dp, colors.line, RoundedCornerShape(18.dp))
                            .clickable(role = Role.Button) { onSuggestion(q) }
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
            HSub(
                "Michi da consejos generales y no reemplaza al veterinario.",
                size = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
    }
}

@Composable
private fun MessageBubble(message: ChatBubble) {
    val colors = Huellario.colors
    val shape = if (message.fromUser) RoundedCornerShape(22.dp, 22.dp, 6.dp, 22.dp)
    else RoundedCornerShape(22.dp, 22.dp, 22.dp, 6.dp)
    Row(
        horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier.fillMaxWidth()
    ) {
        if (!message.fromUser) {
            MichiAvatar()
        }
        val background = when {
            message.fromUser -> colors.accent
            else -> colors.surface
        }
        Text(
            message.text,
            fontFamily = Nunito,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            lineHeight = 21.sp,
            color = when {
                message.fromUser -> colors.onAccent
                message.isError -> colors.danger
                else -> colors.text
            },
            modifier = Modifier
                .padding(start = if (message.fromUser) 48.dp else 8.dp)
                .widthIn(max = 300.dp)
                .clip(shape)
                .background(background)
                .then(if (message.isError) Modifier.border(2.dp, colors.danger.copy(alpha = 0.5f), shape) else Modifier)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        )
    }
}

@Composable
private fun MichiAvatar() {
    val colors = Huellario.colors
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(36.dp).clip(CircleShape).background(colors.surface2)
    ) {
        PetIllustration(PetSpecies.GATO, 30.dp, animated = false, modifier = Modifier.offset(y = 2.dp))
    }
}

@Composable
private fun TypingBubble() {
    val colors = Huellario.colors
    val transition = rememberInfiniteTransition(label = "typing")
    Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.fillMaxWidth()) {
        MichiAvatar()
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(start = 8.dp)
                .clip(RoundedCornerShape(22.dp, 22.dp, 22.dp, 6.dp))
                .background(colors.surface)
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            repeat(3) { i ->
                val dotAlpha by transition.animateFloat(
                    initialValue = 0.25f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(tween(450), RepeatMode.Reverse, StartOffset(i * 150)),
                    label = "dot$i"
                )
                Box(Modifier.size(8.dp).alpha(dotAlpha).clip(CircleShape).background(colors.muted))
            }
        }
    }
}

@Composable
private fun ChatInput(value: String, onValueChange: (String) -> Unit, enabled: Boolean, onSend: () -> Unit) {
    val colors = Huellario.colors
    val canSend = enabled && value.isNotBlank()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 12.dp)
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            maxLines = 4,
            cursorBrush = SolidColor(colors.accent),
            textStyle = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = colors.text),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { if (canSend) onSend() }),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text("Escribe tu pregunta…", fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = colors.muted.copy(alpha = 0.75f))
                    }
                    inner()
                }
            },
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 52.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(colors.field)
                .border(2.dp, colors.fieldLine, RoundedCornerShape(26.dp))
                .padding(horizontal = 18.dp, vertical = 14.dp)
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(if (canSend) colors.accent else colors.surface)
                .clickable(enabled = canSend, role = Role.Button, onClickLabel = "Enviar", onClick = onSend)
        ) {
            Icon(
                Icons.AutoMirrored.Rounded.Send,
                contentDescription = "Enviar",
                tint = if (canSend) colors.onAccent else colors.muted,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
