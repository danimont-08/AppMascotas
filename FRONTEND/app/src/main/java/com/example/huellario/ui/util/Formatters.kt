package com.example.huellario.ui.util

import com.example.huellario.data.model.PetDto
import com.example.huellario.data.model.RoutineDto
import java.time.LocalDate
import java.time.LocalTime
import java.time.Period
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Textos en español de Colombia, como el resto de la app. */
val SpanishLocale: Locale = Locale.forLanguageTag("es-CO")
val BogotaZone: ZoneId = ZoneId.of("America/Bogota")

fun today(): LocalDate = LocalDate.now(BogotaZone)

/** "5:00 p. m." */
fun formatTime(time: LocalTime): String =
    time.format(DateTimeFormatter.ofPattern("h:mm a", Locale.US))
        .replace("AM", "a. m.")
        .replace("PM", "p. m.")

fun RoutineDto.timeLabel(): String =
    runCatching { formatTime(LocalTime.parse(scheduledTime.take(5))) }.getOrDefault(scheduledTime.take(5))

/** Una rutina cuenta como hecha si su registro del día está completado. */
fun RoutineDto.isDone(): Boolean = status?.uppercase() in setOf("COMPLETADA", "COMPLETED", "HECHA", "DONE")

fun frequencyLabel(frequency: String?): String = when (frequency?.uppercase()) {
    "DIARIA" -> "Diaria"
    "SEMANAL" -> "Semanal"
    "UNICA" -> "Una sola vez"
    "DIAS_ESPECIFICOS" -> "Días específicos"
    else -> frequency.orEmpty().lowercase().replaceFirstChar { it.uppercase() }
}

/** "Gato", "Perro", "Ave: Canario" → "Canario", "Otro: Conejo" → "Conejo". */
fun speciesLabel(species: String?, feminine: Boolean = false): String {
    val raw = species.orEmpty().trim()
    val upper = raw.uppercase()
    return when {
        upper == "PERRO" -> if (feminine) "Perra" else "Perro"
        upper == "GATO" -> if (feminine) "Gata" else "Gato"
        upper == "AVE" -> "Ave"
        upper == "HAMSTER" -> "Hámster"
        upper == "PEZ" -> "Pez"
        upper == "OTRO" -> "Otro"
        raw.contains(":") -> raw.substringAfter(":").trim().replaceFirstChar { it.uppercase() }
        else -> raw.lowercase().replaceFirstChar { it.uppercase() }
    }
}

fun parseDate(value: String?): LocalDate? = value?.take(10)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }

/** "3 años", "1 año", "5 meses". */
fun ageLabel(birthDate: String?): String? {
    val birth = parseDate(birthDate) ?: return null
    val p = Period.between(birth, today())
    return when {
        p.years >= 1 -> if (p.years == 1) "1 año" else "${p.years} años"
        p.months >= 1 -> if (p.months == 1) "1 mes" else "${p.months} meses"
        else -> "recién llegado"
    }
}

/** "Gato · Mestiza · 3 años" (omite lo que no esté registrado). */
fun PetDto.summary(): String = listOfNotNull(
    speciesLabel(species),
    breed?.takeIf { it.isNotBlank() },
    ageLabel(birthDate)
).joinToString(" · ")

fun weightLabel(weightKg: String?): String? {
    val w = weightKg?.toDoubleOrNull() ?: return null
    val text = if (w % 1.0 == 0.0) w.toInt().toString() else w.toString()
    return "$text kg"
}

/** "2 jun 2023" */
fun shortDate(date: LocalDate): String =
    date.format(DateTimeFormatter.ofPattern("d MMM yyyy", SpanishLocale)).replace(".", "")

/** "martes, 1 de diciembre" */
fun longDayLabel(date: LocalDate): String =
    date.format(DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", SpanishLocale))

/** "diciembre" */
fun monthName(date: LocalDate): String =
    date.format(DateTimeFormatter.ofPattern("LLLL", SpanishLocale))

fun firstName(fullName: String?): String = fullName?.trim()?.split(" ")?.firstOrNull()?.takeIf { it.isNotBlank() } ?: "humano"
