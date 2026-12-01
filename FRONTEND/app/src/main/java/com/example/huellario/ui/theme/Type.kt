package com.example.huellario.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.huellario.R

/** Fredoka: títulos redonditos y botones (como en el boceto). */
val Fredoka = FontFamily(
    Font(R.font.fredoka_medium, FontWeight.Medium),
    Font(R.font.fredoka_semibold, FontWeight.SemiBold),
    Font(R.font.fredoka_bold, FontWeight.Bold)
)

/** Nunito: texto de la interfaz. */
val Nunito = FontFamily(
    Font(R.font.nunito_semibold, FontWeight.SemiBold),
    Font(R.font.nunito_bold, FontWeight.Bold),
    Font(R.font.nunito_extrabold, FontWeight.ExtraBold)
)

private fun nunito(size: Int, weight: FontWeight = FontWeight.Bold, line: Int = (size * 1.35f).toInt()) =
    TextStyle(fontFamily = Nunito, fontWeight = weight, fontSize = size.sp, lineHeight = line.sp)

private fun fredoka(size: Int, weight: FontWeight = FontWeight.SemiBold, line: Int = (size * 1.15f).toInt()) =
    TextStyle(fontFamily = Fredoka, fontWeight = weight, fontSize = size.sp, lineHeight = line.sp)

val Typography = Typography(
    displayLarge = fredoka(58, FontWeight.Bold, 60),
    displayMedium = fredoka(44, FontWeight.Bold, 46),
    displaySmall = fredoka(34),
    headlineLarge = fredoka(30),
    headlineMedium = fredoka(26),
    headlineSmall = fredoka(22),
    titleLarge = fredoka(21),
    titleMedium = fredoka(19),
    titleSmall = nunito(15, FontWeight.ExtraBold),
    bodyLarge = nunito(16, FontWeight.SemiBold),
    bodyMedium = nunito(14, FontWeight.SemiBold),
    bodySmall = nunito(12, FontWeight.Bold),
    labelLarge = nunito(14, FontWeight.ExtraBold),
    labelMedium = nunito(13, FontWeight.ExtraBold),
    labelSmall = nunito(11, FontWeight.ExtraBold)
)
