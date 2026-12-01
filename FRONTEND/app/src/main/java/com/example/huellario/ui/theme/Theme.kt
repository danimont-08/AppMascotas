package com.example.huellario.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val LocalHuellarioColors = staticCompositionLocalOf { CalidoColors }

/** Acceso corto a la paleta activa: `Huellario.colors.accent`. */
object Huellario {
    val colors: HuellarioColors
        @Composable
        @ReadOnlyComposable
        get() = LocalHuellarioColors.current
}

private fun HuellarioColors.toMaterial() = if (isDark) {
    darkColorScheme(
        primary = accent, onPrimary = onAccent,
        primaryContainer = surface2, onPrimaryContainer = text,
        secondary = accent, onSecondary = onAccent,
        secondaryContainer = surface2, onSecondaryContainer = text,
        background = bg, onBackground = text,
        surface = surface, onSurface = text,
        surfaceVariant = surface2, onSurfaceVariant = muted,
        surfaceContainer = surface, surfaceContainerHigh = surface, surfaceContainerLow = bg,
        surfaceContainerHighest = surface2, surfaceContainerLowest = bg,
        outline = line, outlineVariant = line,
        error = danger, onError = onCta
    )
} else {
    lightColorScheme(
        primary = accent, onPrimary = onAccent,
        primaryContainer = surface2, onPrimaryContainer = text,
        secondary = accent, onSecondary = onAccent,
        secondaryContainer = surface2, onSecondaryContainer = text,
        background = bg, onBackground = text,
        surface = surface, onSurface = text,
        surfaceVariant = surface2, onSurfaceVariant = muted,
        surfaceContainer = surface, surfaceContainerHigh = surface, surfaceContainerLow = bg,
        surfaceContainerHighest = surface2, surfaceContainerLowest = bg,
        outline = line, outlineVariant = line,
        error = danger, onError = onCta
    )
}

/**
 * Tema de Huellario. [darkTheme] viene de Ajustes (Oscuro / Claro), no del sistema.
 */
@Composable
fun HuellarioTheme(
    darkTheme: Boolean = ThemeSettings.isDark,
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) CalidoColors else ClaroColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalHuellarioColors provides colors) {
        MaterialTheme(
            colorScheme = colors.toMaterial(),
            typography = Typography,
            content = content
        )
    }
}
