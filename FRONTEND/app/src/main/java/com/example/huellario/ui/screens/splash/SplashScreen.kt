package com.example.huellario.ui.screens.splash

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.huellario.ui.components.pets.PetAnim
import com.example.huellario.ui.components.pets.PetDrawContext
import com.example.huellario.ui.components.pets.PetSpecies
import com.example.huellario.ui.components.pets.drawNode
import com.example.huellario.ui.components.pets.keyframes
import com.example.huellario.ui.components.pets.petArt
import com.example.huellario.ui.components.pets.rememberPetClock
import com.example.huellario.ui.components.pets.wave
import com.example.huellario.ui.theme.Fredoka
import com.example.huellario.ui.theme.Huellario
import com.example.huellario.ui.theme.Nunito
import kotlinx.coroutines.delay

private const val SPLASH_MILLIS = 3200L

/**
 * Pantalla de carga: el gatito naranja se dibuja solo, se rellena de color,
 * abre los ojitos y se queda flotando. Al terminar (o al tocar) pasa al login.
 */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val colors = Huellario.colors
    val finish by rememberUpdatedState(onFinished)
    val done = remember { booleanArrayOf(false) }
    fun go() {
        if (!done[0]) {
            done[0] = true
            finish()
        }
    }
    LaunchedEffect(Unit) {
        delay(SPLASH_MILLIS)
        go()
    }

    val clock = rememberPetClock()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClickLabel = "Entrar",
                onClick = { go() }
            )
            .padding(horizontal = 24.dp, vertical = 40.dp)
    ) {
        SplashCat(timeProvider = { clock.value }, modifier = Modifier.size(320.dp))

        Text(
            "Huellario",
            fontFamily = Fredoka,
            fontWeight = FontWeight.Bold,
            fontSize = 58.sp,
            letterSpacing = (-0.5).sp,
            color = colors.title
        )
        Text(
            "el diario de tus peludos",
            fontFamily = Nunito,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            color = colors.muted
        )
        Spacer(Modifier.height(46.dp))
        PawLoader(timeProvider = { clock.value })
        Spacer(Modifier.height(10.dp))
        Text(
            "cargando huellitas…",
            fontFamily = Nunito,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp,
            color = colors.muted
        )
    }
}

/** Tres huellitas que se iluminan una tras otra. */
@Composable
private fun PawLoader(timeProvider: () -> Float) {
    val accent = Huellario.colors.accent
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        repeat(3) { i ->
            Icon(
                Icons.Rounded.Pets,
                contentDescription = null,
                tint = accent,
                modifier = Modifier
                    .size(26.dp)
                    .graphicsLayer {
                        val t = timeProvider() - i * 0.25f
                        val k = keyframes(t, 1.5f, 0f to 0f, 0.3f to 1f, 1f to 0f)
                        alpha = 0.25f + 0.75f * k
                        translationY = -6.dp.toPx() * k
                    }
            )
        }
    }
}

private val orbitPath: Path by lazy {
    PathParser().parsePathString("M150 40 C230 36 268 96 262 150 C256 214 200 262 140 258 C72 254 34 200 40 140 C46 82 92 44 150 40").toPath()
}

private val sparkles: List<Path> by lazy {
    listOf(
        "M58 70 L63 82 L75 86 L63 90 L58 102 L53 90 L41 86 L53 82 Z",
        "M244 60 L248 70 L258 73 L248 76 L244 86 L240 76 L230 73 L240 70 Z",
        "M252 208 L256 217 L265 220 L256 223 L252 232 L248 223 L239 220 L248 217 Z"
    ).map { PathParser().parsePathString(it).toPath() }
}

private val inkColor = Color(0xFF2B2420)

/** Escena del splash dibujada en un lienzo de 300 × 300, como en el boceto. */
@Composable
private fun SplashCat(timeProvider: () -> Float, modifier: Modifier = Modifier) {
    val colors = Huellario.colors
    val art = remember { petArt(PetSpecies.GATO) }
    Canvas(modifier = modifier.semantics { contentDescription = "Gatito naranja que se dibuja solo y flota" }) {
        val t = timeProvider()
        val s = size.width / 300f
        scale(s, s, pivot = Offset.Zero) {
            // Órbita punteada que gira lentamente
            val orbitCenter = orbitPath.getBounds().center
            rotate(degrees = (t / 14f) * 360f, pivot = orbitCenter) {
                drawPath(
                    orbitPath,
                    color = colors.line,
                    alpha = 0.6f,
                    style = Stroke(width = 2.6f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 12f)))
                )
            }
            // Destellos que titilan
            sparkles.forEachIndexed { i, sparkle ->
                val k = wave(t, 1.8f, delay = i * 0.6f)
                val center = sparkle.getBounds().center
                withTransform({
                    rotate(20f * k, pivot = center)
                    scale(0.6f + 0.5f * k, 0.6f + 0.5f * k, pivot = center)
                }) {
                    drawPath(sparkle, colors.accent, alpha = 0.5f + 0.5f * k)
                    drawPath(sparkle, inkColor, alpha = 0.5f + 0.5f * k, style = Stroke(width = 2f, join = StrokeJoin.Round))
                }
            }
            // Sombra que se encoge cuando el gatito sube
            val sh = wave(t, 3.4f)
            val shadowRect = Rect(150f - 52f, 246f - 7f, 150f + 52f, 246f + 7f)
            scale(1f - 0.28f * sh, 1f, pivot = shadowRect.center) {
                drawOval(colors.shadow, topLeft = shadowRect.topLeft, size = shadowRect.size, alpha = 1f - 0.45f * sh)
            }
            // El gatito: contorno que se dibuja (1.8 s, ease-out) y relleno que aparece después
            val drawT = (t / 1.8f).coerceIn(0f, 1f)
            val drawProgress = 1f - (1f - drawT) * (1f - drawT) * (1f - drawT)
            val fillAlpha = ((t - 1.3f) / 0.6f).coerceIn(0f, 1f)
            val eyeTime = (t - 2f).coerceAtLeast(0f)
            val ctx = PetDrawContext(
                time = t,
                eyeTime = eyeTime,
                shadowColor = colors.shadow,
                drawProgress = drawProgress,
                fillAlpha = fillAlpha,
                rootAnimOverride = PetAnim.FLOAT2,
                skipShadow = true
            )
            translate(50f, 26f) {
                art.forEach { drawNode(it, ctx) }
            }
        }
    }
}
