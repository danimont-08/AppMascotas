package com.example.huellario.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SportsBaseball
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.huellario.data.remote.ApiConfig
import com.example.huellario.ui.components.pets.PetIllustration
import com.example.huellario.ui.components.pets.PetSpecies
import com.example.huellario.ui.theme.Fredoka
import com.example.huellario.ui.theme.Huellario
import com.example.huellario.ui.theme.Nunito

// =====================================================================
//  Piezas de interfaz de Huellario (equivalentes a las clases del boceto)
// =====================================================================

/** Barra superior: deja espacio para la barra de estado y agrupa los botones. */
@Composable
fun HTopBar(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 18.dp)
            .defaultMinSize(minHeight = 44.dp),
        content = content
    )
}

/** Barra superior con botón atrás, título centrado y un hueco o acción a la derecha. */
@Composable
fun HBackTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    titleIsDisplay: Boolean = true,
    action: (@Composable () -> Unit)? = null
) {
    HTopBar(modifier) {
        HIconButton(Icons.Rounded.ChevronLeft, "Regresar", onBack, filled = true)
        Text(
            text = title,
            style = if (titleIsDisplay) TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 22.sp)
            else TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp),
            color = if (titleIsDisplay) Huellario.colors.text else Huellario.colors.muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f)
        )
        if (action != null) action() else Spacer(Modifier.size(44.dp))
    }
}

/** Botón redondo de 44 dp (con o sin fondo). */
@Composable
fun HIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = false,
    tint: Color = Huellario.colors.text,
    badge: Boolean = false
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(if (filled) Huellario.colors.surface else Color.Transparent)
            .clickable(role = Role.Button, onClickLabel = contentDescription, onClick = onClick)
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(24.dp))
        if (badge) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-11).dp, y = 10.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Huellario.colors.accent)
            )
        }
    }
}

/** Título grande de pantalla (Fredoka 30). */
@Composable
fun HTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, style = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 30.sp, lineHeight = 32.sp), color = Huellario.colors.title, modifier = modifier)
}

/** Subtítulo de sección (Fredoka 19). */
@Composable
fun HSectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, style = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 19.sp), color = Huellario.colors.text, modifier = modifier)
}

/** Etiqueta sobre un grupo de opciones ("Especie *", "Prioridad *"). */
@Composable
fun HLabel(text: String, modifier: Modifier = Modifier) {
    Text(text, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Huellario.colors.text, modifier = modifier.padding(bottom = 8.dp))
}

/** Texto secundario. */
@Composable
fun HSub(text: String, modifier: Modifier = Modifier, textAlign: TextAlign? = null, size: TextUnit = 14.sp) {
    Text(text, fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = size, lineHeight = size * 1.4f, color = Huellario.colors.muted, textAlign = textAlign, modifier = modifier)
}

/** Tarjeta de superficie (radio 26). */
@Composable
fun HCard(
    modifier: Modifier = Modifier,
    color: Color = Huellario.colors.surface,
    radius: Dp = 26.dp,
    padding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(radius))
            .background(color)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(padding),
        content = content
    )
}

// ------------------------------- Campos -------------------------------

/**
 * Campo de texto del boceto: caja redondeada con la etiqueta pequeña arriba y el texto debajo.
 */
@Composable
fun HField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    errorMessage: String? = null,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    readOnly: Boolean = false,
    trailing: (@Composable () -> Unit)? = null
) {
    val colors = Huellario.colors
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val borderColor = when {
        errorMessage != null -> colors.danger
        focused && !readOnly -> colors.accent
        else -> colors.fieldLine
    }
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 64.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(colors.field)
                .border(2.dp, borderColor, RoundedCornerShape(22.dp))
                .padding(start = 18.dp, end = if (trailing != null) 6.dp else 18.dp, top = 10.dp, bottom = 10.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(label, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = colors.muted)
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = singleLine,
                    readOnly = readOnly,
                    keyboardOptions = keyboardOptions,
                    keyboardActions = keyboardActions,
                    visualTransformation = visualTransformation,
                    interactionSource = interaction,
                    cursorBrush = SolidColor(colors.accent),
                    textStyle = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = colors.text),
                    decorationBox = { inner ->
                        Box {
                            if (value.isEmpty() && placeholder.isNotEmpty()) {
                                Text(placeholder, fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = colors.muted.copy(alpha = 0.75f))
                            }
                            inner()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            trailing?.invoke()
        }
        FieldError(errorMessage)
    }
}

/** Campo de contraseña con el ojito para mostrarla u ocultarla. */
@Composable
fun HPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String = "Contraseña",
    modifier: Modifier = Modifier,
    placeholder: String = "",
    errorMessage: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    showToggle: Boolean = true
) {
    var visible by remember { mutableStateOf(false) }
    HField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        modifier = modifier,
        placeholder = placeholder,
        errorMessage = errorMessage,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailing = if (showToggle) {
            {
                HIconButton(
                    icon = if (visible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                    contentDescription = if (visible) "Ocultar contraseña" else "Mostrar contraseña",
                    onClick = { visible = !visible }
                )
            }
        } else null
    )
}

/** Campo de solo lectura que abre un selector (fecha u hora) al tocarlo. */
@Composable
fun HPickerField(
    value: String,
    label: String,
    placeholder: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    errorMessage: String? = null
) {
    val colors = Huellario.colors
    Column(modifier = modifier.fillMaxWidth()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 64.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(colors.field)
                .border(2.dp, if (errorMessage != null) colors.danger else colors.fieldLine, RoundedCornerShape(22.dp))
                .clickable(role = Role.Button, onClickLabel = label, onClick = onClick)
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
            Text(label, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = colors.muted)
            Text(
                text = value.ifEmpty { placeholder },
                fontFamily = Nunito,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                maxLines = 1,
                color = if (value.isEmpty()) colors.muted.copy(alpha = 0.75f) else colors.text
            )
        }
        FieldError(errorMessage)
    }
}

@Composable
private fun FieldError(message: String?) {
    if (message != null) {
        Text(
            text = message,
            color = Huellario.colors.danger,
            fontFamily = Nunito,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            modifier = Modifier.padding(start = 16.dp, top = 4.dp)
        )
    }
}

/** Aviso de error del servidor dentro de una pantalla. */
@Composable
fun HErrorBox(message: String?, modifier: Modifier = Modifier) {
    if (message.isNullOrBlank()) return
    Text(
        text = message,
        color = Huellario.colors.danger,
        fontFamily = Nunito,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(2.dp, Huellario.colors.danger.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    )
}

// ------------------------------- Botones -------------------------------

/**
 * Botón naranja en forma de píldora con sombra sólida abajo ("woof >", "Nueva rutina").
 */
@Composable
fun AccentButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 20.sp,
    minHeight: Dp = 52.dp,
    isLoading: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 26.dp)
) {
    val colors = Huellario.colors
    Box(
        modifier = modifier
            .padding(bottom = 6.dp)
            .drawBehind {
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.18f),
                    topLeft = Offset(0f, 6.dp.toPx()),
                    size = size,
                    cornerRadius = CornerRadius(size.height / 2f)
                )
            }
            .clip(CircleShape)
            .background(colors.accent)
            .clickable(enabled = !isLoading, role = Role.Button, onClick = onClick)
            .defaultMinSize(minHeight = minHeight)
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(color = colors.onAccent, strokeWidth = 2.5.dp, modifier = Modifier.size(24.dp))
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                leadingIcon?.let { Icon(it, null, tint = colors.onAccent, modifier = Modifier.size(24.dp)) }
                Text(text, fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = fontSize, color = colors.onAccent)
                trailingIcon?.let { Icon(it, null, tint = colors.onAccent, modifier = Modifier.size(26.dp)) }
            }
        }
    }
}

/** Botón principal a lo ancho (fondo oscuro "cta"). */
@Composable
fun CtaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false
) {
    val colors = Huellario.colors
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clip(CircleShape)
            .background(colors.cta)
            .clickable(enabled = !isLoading, role = Role.Button, onClick = onClick)
            .padding(horizontal = 26.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(color = colors.onCta, strokeWidth = 2.5.dp, modifier = Modifier.size(24.dp))
        } else {
            Text(text, fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, color = colors.onCta)
        }
    }
}

/** Botón con borde (Listo, Cerrar sesión). */
@Composable
fun OutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = Huellario.colors.text,
    borderColor: Color = Huellario.colors.line,
    fontSize: TextUnit = 17.sp,
    leadingIcon: ImageVector? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        modifier = modifier
            .defaultMinSize(minHeight = 52.dp)
            .clip(CircleShape)
            .border(BorderStroke(2.dp, borderColor), CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp)
    ) {
        leadingIcon?.let { Icon(it, null, tint = color, modifier = Modifier.size(24.dp)) }
        Text(text, fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = fontSize, color = color)
    }
}

/** Chip seleccionable (filtros, categorías, frecuencia). */
@Composable
fun HChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    ghost: Boolean = false,
    leading: (@Composable () -> Unit)? = null
) {
    val colors = Huellario.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        modifier = modifier
            .defaultMinSize(minHeight = 40.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) colors.accent else if (ghost) Color.Transparent else colors.surface)
            .border(2.dp, if (ghost && !selected) colors.line else Color.Transparent, RoundedCornerShape(14.dp))
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        leading?.invoke()
        Text(text, fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = if (selected) colors.onAccent else colors.text, maxLines = 1)
    }
}

/** Píldora oscura "Ver perfil" sobre las tarjetas pastel. */
@Composable
fun PillDark(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .defaultMinSize(minHeight = 40.dp)
            .clip(CircleShape)
            .background(Huellario.colors.pillDark)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp)
    ) {
        Text(text, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = Color.White)
    }
}

/** Botón + redondo translúcido de las tarjetas pastel. */
@Composable
fun PlusButton(contentDescription: String, onClick: () -> Unit, tint: Color, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Huellario.colors.plusBg)
            .clickable(role = Role.Button, onClickLabel = contentDescription, onClick = onClick)
    ) { Icon(Icons.Rounded.Add, contentDescription, tint = tint) }
}

// --------------------------- Rutinas: piezas ---------------------------

/** Etiqueta de prioridad con su puntito de color. */
@Composable
fun PriorityTag(priority: String?, modifier: Modifier = Modifier, transparent: Boolean = false, fontSize: TextUnit = 11.sp, textColor: Color = Huellario.colors.text) {
    val colors = Huellario.colors
    val code = priority?.uppercase() ?: "MEDIA"
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .clip(CircleShape)
            .background(if (transparent) Color.Transparent else colors.surface2)
            .padding(horizontal = if (transparent) 0.dp else 9.dp, vertical = 3.dp)
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(priorityColor(code)))
        Text(priorityLabel(code), fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = fontSize, color = textColor)
    }
}

fun priorityLabel(priority: String?): String = when (priority?.uppercase()) {
    "ALTA" -> "Alta"
    "BAJA" -> "Baja"
    else -> "Media"
}

@Composable
fun priorityColor(priority: String?): Color = when (priority?.uppercase()) {
    "ALTA" -> Huellario.colors.high
    "BAJA" -> Huellario.colors.low
    else -> Huellario.colors.mid
}

/** Categorías de rutina: nombre visible, icono y color pastel. */
data class RoutineCategory(val code: String, val label: String, val icon: ImageVector, val cardIndex: Int)

val RoutineCategories = listOf(
    RoutineCategory("ALIMENTACION", "Alimentación", Icons.Rounded.Restaurant, 2),
    RoutineCategory("ACTIVIDAD", "Actividad", Icons.Rounded.Pets, 1),
    RoutineCategory("SALUD", "Salud", Icons.Rounded.MedicalServices, 3),
    RoutineCategory("HIGIENE", "Higiene", Icons.Rounded.CleaningServices, 0),
    RoutineCategory("JUEGO", "Juego", Icons.Rounded.SportsBaseball, 0),
    RoutineCategory("OTRO", "Otro", Icons.Rounded.Favorite, 2)
)

/** Normaliza categorías antiguas (AGUA, LIMPIEZA, MEDICACION...) a las actuales. */
fun routineCategory(code: String?): RoutineCategory {
    val normalized = when (code?.uppercase()) {
        "AGUA" -> "ALIMENTACION"
        "LIMPIEZA" -> "HIGIENE"
        "MEDICACION" -> "SALUD"
        "EJERCICIO", "SOCIALIZACION" -> "ACTIVIDAD"
        else -> code?.uppercase()
    }
    return RoutineCategories.firstOrNull { it.code == normalized } ?: RoutineCategories.last()
}

/** Cuadrito de color con el icono de la categoría. */
@Composable
fun CategoryIcon(category: String?, modifier: Modifier = Modifier, size: Dp = 46.dp, radius: Dp = 16.dp) {
    val cat = routineCategory(category)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(radius))
            .background(Huellario.colors.card(cat.cardIndex))
    ) {
        Icon(cat.icon, contentDescription = cat.label, tint = Huellario.colors.onCard, modifier = Modifier.size(24.dp))
    }
}

/** Círculo para marcar una rutina como hecha. */
@Composable
fun CheckCircle(done: Boolean, onClick: (() -> Unit)?, modifier: Modifier = Modifier, size: Dp = 40.dp) {
    val colors = Huellario.colors
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(if (done) colors.accent else Color.Transparent)
            .border(2.5.dp, if (done) colors.accent else colors.line, CircleShape)
            .then(
                if (onClick != null) Modifier.clickable(
                    role = Role.Checkbox,
                    onClickLabel = if (done) "Marcar como pendiente" else "Marcar como hecha",
                    onClick = onClick
                ) else Modifier
            )
            .semantics { contentDescription = if (done) "Hecha" else "Pendiente" }
    ) {
        if (done) Icon(Icons.Rounded.Check, null, tint = colors.onAccent, modifier = Modifier.size(size * 0.6f))
    }
}

/** Barra segmentada de cumplimiento ("3 de 5 hechas"). */
@Composable
fun SegBar(done: Int, total: Int, modifier: Modifier = Modifier) {
    val colors = Huellario.colors
    val segments = if (total <= 0) 5 else total.coerceAtMost(10)
    val filled = if (total <= 0) 0 else ((done.toFloat() / total) * segments).toInt().coerceIn(0, segments)
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = "$done de $total rutinas completadas" }
    ) {
        repeat(segments) { i ->
            Box(
                Modifier
                    .weight(1f)
                    .height(14.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (i < filled) colors.low else colors.surface2)
            )
        }
    }
}

/** Puntitos de paginación del carrusel. */
@Composable
fun PagerDots(count: Int, selected: Int, modifier: Modifier = Modifier) {
    if (count <= 1) return
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally), modifier = modifier.fillMaxWidth()) {
        repeat(count.coerceAtMost(8)) { i ->
            Box(Modifier.size(6.dp).clip(CircleShape).background(if (i == selected) Huellario.colors.text else Huellario.colors.line))
        }
    }
}

/** Globo naranja de aviso con su piquito y botón para cerrarlo. */
@Composable
fun HBanner(text: String, onClose: () -> Unit, modifier: Modifier = Modifier) {
    val colors = Huellario.colors
    Box(modifier = modifier.fillMaxWidth()) {
        Canvas(Modifier.align(Alignment.TopEnd).padding(end = 74.dp).size(18.dp, 9.dp).offset(y = 0.dp)) {
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, size.height); lineTo(size.width / 2f, 0f); lineTo(size.width, size.height); close()
            }
            drawPath(path, colors.banner)
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(top = 8.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(colors.banner)
                .padding(start = 16.dp, top = 6.dp, bottom = 6.dp)
        ) {
            Text(text, fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 19.sp, color = colors.onBanner, modifier = Modifier.weight(1f).padding(vertical = 6.dp))
            HIconButton(Icons.Rounded.Close, "Cerrar aviso", onClose, tint = colors.onBanner)
        }
    }
}

/** Recuadro con borde discontinuo (Agregar mascota). */
fun Modifier.dashedBorder(color: Color, radius: Dp, width: Dp = 2.dp): Modifier = drawBehind {
    val stroke = width.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(stroke / 2, stroke / 2),
        size = Size(size.width - stroke, size.height - stroke),
        cornerRadius = CornerRadius(radius.toPx()),
        style = Stroke(width = stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx())))
    )
}

// --------------------------- Mascotas: foto o ilustración ---------------------------

/** Convierte la ruta de la foto del backend en una URL completa (o null si no hay foto). */
fun petPhotoUrl(photoUrl: String?): String? = ApiConfig.resolveImageUrl(photoUrl)

/**
 * Regla del boceto: si la mascota tiene foto se muestra la foto;
 * si no (o si no carga), se muestra su ilustración animada según la especie.
 */
@Composable
fun PetAvatar(
    photoUrl: String?,
    species: String?,
    size: Dp,
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    background: Color = Color.Transparent,
    illustrationSize: Dp = size * 0.76f,
    contentDescription: String? = null,
    model: Any? = null
) {
    val resolved = model ?: petPhotoUrl(photoUrl)
    val petSpecies = PetSpecies.fromApi(species)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(background)
    ) {
        if (resolved != null) {
            SubcomposeAsyncImage(
                model = resolved,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                error = { IllustrationFallback(petSpecies, illustrationSize) },
                loading = { IllustrationFallback(petSpecies, illustrationSize) },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            PetIllustration(petSpecies, illustrationSize, modifier = Modifier.offset(y = illustrationSize * 0.02f))
        }
    }
}

@Composable
private fun BoxScope.IllustrationFallback(species: PetSpecies, size: Dp) {
    Box(Modifier.matchParentSize(), contentAlignment = Alignment.Center) {
        PetIllustration(species, size)
    }
}

/** Avatar del propietario: su foto si la eligió, si no el gatito naranja. */
@Composable
fun OwnerAvatar(
    photoPath: String?,
    size: Dp,
    modifier: Modifier = Modifier,
    background: Color = Huellario.colors.card1,
    border: Dp = 0.dp,
    illustrationSize: Dp = size * 0.75f
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(background)
            .then(if (border > 0.dp) Modifier.border(border, Huellario.colors.line, CircleShape) else Modifier)
    ) {
        if (photoPath != null) {
            SubcomposeAsyncImage(
                model = java.io.File(photoPath),
                contentDescription = "Foto de perfil",
                contentScale = ContentScale.Crop,
                error = { IllustrationFallback(PetSpecies.GATO, illustrationSize) },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            PetIllustration(PetSpecies.GATO, illustrationSize, modifier = Modifier.offset(y = illustrationSize * 0.04f))
        }
    }
}

/** Contenedor vacío amable cuando una lista no tiene elementos. */
@Composable
fun EmptyState(
    title: String,
    message: String,
    species: PetSpecies,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    HCard(modifier = modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            PetIllustration(species, 96.dp)
            Spacer(Modifier.height(8.dp))
            Text(title, fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 19.sp, color = Huellario.colors.text, textAlign = TextAlign.Center)
            Spacer(Modifier.height(4.dp))
            HSub(message, textAlign = TextAlign.Center)
            if (action != null) {
                Spacer(Modifier.height(14.dp))
                action()
            }
        }
    }
}

/** Indicador de carga centrado. */
@Composable
fun HLoading(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = Huellario.colors.accent)
    }
}

/** Ancho fijo de relleno para equilibrar barras superiores. */
@Composable
fun HSpacer44() = Spacer(Modifier.width(44.dp))

/**
 * Columna desplazable que ocupa al menos toda la pantalla, para que los
 * `Spacer(Modifier.weight(1f))` empujen el contenido final hacia abajo como en el boceto.
 */
@Composable
fun FillScrollColumn(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: @Composable ColumnScope.() -> Unit
) {
    androidx.compose.foundation.layout.BoxWithConstraints(modifier) {
        // Si el padre no limita el alto (p. ej. otro scroll), no se fuerza un alto mínimo infinito
        val minHeight = if (constraints.hasBoundedHeight) maxHeight else 0.dp
        Column(
            verticalArrangement = verticalArrangement,
            horizontalAlignment = horizontalAlignment,
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(androidx.compose.foundation.rememberScrollState())
                .heightIn(min = minHeight)
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun HuellarioButton(
    text: String,
    isLoading: Boolean = false,
    onClick: () -> Unit
) {
    AccentButton(text = text, onClick = onClick, modifier = Modifier.fillMaxWidth())
}

@Composable
fun HuellarioFormCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    HCard(modifier = modifier, content = content)
}

@Composable
fun HuellarioTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    isError: Boolean = false,
    errorMessage: String? = null
) {
    HField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        modifier = modifier,
        keyboardOptions = keyboardOptions,
        errorMessage = errorMessage
    )
}

@Composable
fun PickerField(
    value: String,
    label: String,
    placeholder: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    HPickerField(
        value = value,
        label = label,
        placeholder = placeholder,
        onClick = onClick
    )
}

