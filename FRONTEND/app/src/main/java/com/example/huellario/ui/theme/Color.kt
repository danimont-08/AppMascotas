package com.example.huellario.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Paleta de Huellario tomada del boceto (huellario.css).
 * Hay dos modos: oscuro ("cálido", el principal) y claro (fondo blanco).
 */
@Immutable
data class HuellarioColors(
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val surface2: Color,
    val line: Color,
    val text: Color,
    val muted: Color,
    val title: Color,
    val accent: Color,
    val onAccent: Color,
    val banner: Color,
    val onBanner: Color,
    val cta: Color,
    val onCta: Color,
    val card1: Color,
    val card2: Color,
    val card3: Color,
    val card4: Color,
    val onCard: Color,
    val field: Color,
    val fieldLine: Color,
    val shadow: Color,
    val high: Color,
    val mid: Color,
    val low: Color,
    val danger: Color,
    /** Fondo de las píldoras oscuras ("Ver perfil") y del botón + de las tarjetas pastel. */
    val pillDark: Color,
    val plusBg: Color
) {
    /** Color pastel por posición (para alternar tarjetas de mascotas y categorías). */
    fun card(index: Int): Color = when (((index % 4) + 4) % 4) {
        0 -> card1
        1 -> card2
        2 -> card3
        else -> card4
    }
}

/** Modo oscuro cálido: fondo café grisáceo con acento naranja. */
val CalidoColors = HuellarioColors(
    isDark = true,
    bg = Color(0xFF3B3834),
    surface = Color(0xFF4A4641),
    surface2 = Color(0xFF56514B),
    line = Color(0xFF67615A),
    text = Color(0xFFF5EFE6),
    muted = Color(0xFFCBC1B4),
    title = Color(0xFFF5EFE6),
    accent = Color(0xFFF08A3C),
    onAccent = Color(0xFF2A1A0C),
    banner = Color(0xFFF08A3C),
    onBanner = Color(0xFF2A1A0C),
    cta = Color(0xFF1F1C19),
    onCta = Color(0xFFF5EFE6),
    card1 = Color(0xFF7B6CA8),
    card2 = Color(0xFF4F785A),
    card3 = Color(0xFF9A6553),
    card4 = Color(0xFF477489),
    onCard = Color(0xFFFFFFFF),
    field = Color(0xFF4A4641),
    fieldLine = Color(0xFF67615A),
    shadow = Color(0x47000000),
    high = Color(0xFFF08A3C),
    mid = Color(0xFFE8C45A),
    low = Color(0xFF8FC79B),
    danger = Color(0xFFE0533F),
    pillDark = Color(0x47000000),
    plusBg = Color(0x38FFFFFF)
)

/** Modo claro: fondo blanco, superficies crema y el mismo acento naranja. */
val ClaroColors = HuellarioColors(
    isDark = false,
    bg = Color(0xFFFFFFFF),
    surface = Color(0xFFF6F2EC),
    surface2 = Color(0xFFEDE6DC),
    line = Color(0xFFDCD1C3),
    text = Color(0xFF2E2621),
    muted = Color(0xFF6B5D51),
    title = Color(0xFF2E2621),
    accent = Color(0xFFF08A3C),
    onAccent = Color(0xFF2A1A0C),
    banner = Color(0xFFF08A3C),
    onBanner = Color(0xFF2A1A0C),
    cta = Color(0xFF2E2621),
    onCta = Color(0xFFFFFFFF),
    card1 = Color(0xFFE6DEF7),
    card2 = Color(0xFFDAEEDD),
    card3 = Color(0xFFFBE1D4),
    card4 = Color(0xFFDAEDF8),
    onCard = Color(0xFF2E2621),
    field = Color(0xFFF6F2EC),
    fieldLine = Color(0xFFDCD1C3),
    shadow = Color(0x1F2E2621),
    high = Color(0xFFE2702A),
    mid = Color(0xFFC99A1E),
    low = Color(0xFF4E9A60),
    danger = Color(0xFFC23B28),
    pillDark = Color(0xFF2E2621),
    plusBg = Color(0x142E2621)
)

/** Color de la tarjeta de peso en el perfil de la mascota (fijo en ambos modos). */
val PesoGold = Color(0xFFB9893B)

val BlancoPuro = Color(0xFFFFFFFF)
val ErrorRed = Color(0xFFE0533F)
val ErrorContainerRed = Color(0x38E0533F)
val FondoClaro = Color(0xFFF6F2EC)
val TextoCharcoal = Color(0xFF2E2621)
val TextoMuted = Color(0xFF6B5D51)
val VioletaPrincipal = Color(0xFF7B6CA8)
val AzulCielo = Color(0xFFDAEDF8)
val AzulSuave = Color(0xFF477489)

val Violeta50 = Color(0xFFF5F3FF)
val Violeta100 = Color(0xFFEDE9FE)
val Violeta200 = Color(0xFFDDD6FE)
val Violeta300 = Color(0xFFC4B5FD)
val Violeta600 = Color(0xFF7C3AED)
val Violeta700 = Color(0xFF6D28D9)
val Violeta800 = Color(0xFF5B21B6)
val Violeta900 = Color(0xFF4C1D95)

