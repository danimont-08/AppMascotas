package com.example.huellario.ui.components.pets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.example.huellario.ui.theme.Huellario
import kotlin.math.PI
import kotlin.math.cos

/** Especies ilustradas de la hoja de personajes. */
enum class PetSpecies(val label: String, eyePhase: Float) {
    GATO("Gatito naranja", 0f),
    PERRO("Perrito con collar", 1.8f),
    AVE("Pajarito amarillo", 3.4f),
    HAMSTER("Hámster", 4.6f),
    CONEJO("Conejito", 0.9f);

    /** Desfase del parpadeo para que no todas abran los ojos a la vez. */
    internal val eyeOffset: Float = eyePhase

    companion object {
        /**
         * Traduce la especie guardada en el backend (PERRO, GATO, AVE, "Ave: Canario", HAMSTER, PEZ, OTRO...)
         * a la ilustración que la representa. Lo que no es perro, gato, ave ni hámster usa el conejito.
         */
        fun fromApi(species: String?): PetSpecies {
            val s = species.orEmpty().trim().uppercase()
            return when {
                s.startsWith("PERRO") -> PERRO
                s.startsWith("GATO") -> GATO
                s.startsWith("AVE") -> AVE
                s.startsWith("HAMSTER") || s.startsWith("HÁMSTER") -> HAMSTER
                else -> CONEJO
            }
        }
    }
}

/** Animación que aplica cada grupo de la ilustración (igual que en el boceto CSS). */
internal enum class PetAnim {
    NONE, BREATHE, TILT, SWISH, WAGTAIL, EAR_L, EAR_R, REAR_L, REAR_R,
    FLUTTER, CREST, HOP2, PAWS2, TWITCH, MARKS, EYES_OPEN, EYES_CLOSED, FLOAT2
}

internal sealed interface PetNode

internal class PetShape(
    val path: Path,
    /** Subtrazos por separado, para dibujar el contorno poco a poco en el splash. */
    val contours: List<Path>,
    val fill: Color?,
    val stroke: Color?,
    val strokeWidth: Float,
    val alpha: Float,
    val shadow: Boolean
) : PetNode

internal class PetGroup(val anim: PetAnim, val children: List<PetNode>) : PetNode {
    /** Centro del grupo (para las animaciones que escalan desde su propio centro). */
    val center: Offset by lazy {
        var bounds: Rect? = null
        fun collect(node: PetNode) {
            when (node) {
                is PetShape -> {
                    val b = node.path.getBounds()
                    bounds = bounds?.let { Rect(minOf(it.left, b.left), minOf(it.top, b.top), maxOf(it.right, b.right), maxOf(it.bottom, b.bottom)) } ?: b
                }
                is PetGroup -> node.children.forEach(::collect)
            }
        }
        children.forEach(::collect)
        bounds?.center ?: Offset(100f, 110f)
    }
}

internal fun g(anim: PetAnim, vararg children: PetNode) = PetGroup(anim, children.toList())

internal fun path(
    d: String,
    fill: Color? = null,
    stroke: Color? = null,
    strokeWidth: Float = 0f,
    alpha: Float = 1f,
    shadow: Boolean = false
): PetShape {
    val parser = PathParser()
    val full = parser.parsePathString(d).toPath()
    val contours = d.split(Regex("(?=M)")).filter { it.isNotBlank() }
        .map { PathParser().parsePathString(it).toPath() }
    return PetShape(full, contours, fill, stroke, strokeWidth, alpha, shadow)
}

internal fun oval(
    cx: Float, cy: Float, rx: Float, ry: Float,
    fill: Color? = null,
    stroke: Color? = null,
    strokeWidth: Float = 0f,
    alpha: Float = 1f,
    shadow: Boolean = false
): PetShape {
    val p = Path().apply { addOval(Rect(cx - rx, cy - ry, cx + rx, cy + ry)) }
    return PetShape(p, listOf(p), fill, stroke, strokeWidth, alpha, shadow)
}

/** Las figuras se construyen una sola vez por especie y se reutilizan en toda la app. */
private val artCache = HashMap<PetSpecies, List<PetNode>>()
internal fun petArt(species: PetSpecies): List<PetNode> = artCache.getOrPut(species) { buildPetArt(species) }

/** Reloj en segundos que avanza con cada cuadro mientras la ilustración está en pantalla. */
@Composable
internal fun rememberPetClock(): State<Float> {
    val time = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        while (true) {
            withFrameNanos { now -> time.floatValue = (now - start) / 1_000_000_000f }
        }
    }
    return time
}

/**
 * Mascota ilustrada y animada (respira, mueve la cola, las orejas y abre los ojitos).
 * Ocupa [size] de ancho y 1.1 × [size] de alto, como en el boceto.
 */
@Composable
fun PetIllustration(
    species: PetSpecies,
    size: Dp,
    modifier: Modifier = Modifier,
    animated: Boolean = true
) {
    val shadowColor = Huellario.colors.shadow
    val clock = if (animated) rememberPetClock() else null
    val art = remember(species) { petArt(species) }
    Canvas(
        modifier = modifier
            .size(size, size * 1.1f)
            .semantics { contentDescription = species.label }
    ) {
        val t = clock?.value ?: 2.2f
        val scale = this.size.width / 200f
        withTransform({ scale(scale, scale, pivot = Offset.Zero) }) {
            val ctx = PetDrawContext(t, t + species.eyeOffset, shadowColor, drawProgress = 1f, fillAlpha = 1f)
            art.forEach { drawNode(it, ctx) }
        }
    }
}

internal class PetDrawContext(
    val time: Float,
    val eyeTime: Float,
    val shadowColor: Color,
    /** 0..1: cuánto del contorno se ha dibujado (1 = completo). */
    val drawProgress: Float,
    /** 0..1: opacidad del relleno (para el efecto de "se dibuja solo"). */
    val fillAlpha: Float,
    val rootAnimOverride: PetAnim? = null,
    val skipShadow: Boolean = false
)

internal fun DrawScope.drawNode(node: PetNode, ctx: PetDrawContext, alpha: Float = 1f) {
    when (node) {
        is PetShape -> drawShape(node, ctx, alpha)
        is PetGroup -> {
            val anim = if (node.anim == PetAnim.BREATHE && ctx.rootAnimOverride != null) ctx.rootAnimOverride else node.anim
            var groupAlpha = alpha
            when (anim) {
                PetAnim.EYES_OPEN -> groupAlpha *= eyesOpen(ctx.eyeTime)
                PetAnim.EYES_CLOSED -> groupAlpha *= 1f - eyesOpen(ctx.eyeTime)
                PetAnim.MARKS -> groupAlpha *= 0.15f + 0.85f * wave(ctx.time, 2.2f)
                else -> Unit
            }
            if (groupAlpha <= 0.01f) return
            withTransform({ applyAnim(anim, node, ctx.time) }) {
                node.children.forEach { drawNode(it, ctx, groupAlpha) }
            }
        }
    }
}

private fun DrawScope.drawShape(shape: PetShape, ctx: PetDrawContext, alpha: Float) {
    if (shape.shadow) {
        if (!ctx.skipShadow) drawPath(shape.path, ctx.shadowColor, alpha = alpha)
        return
    }
    shape.fill?.let { drawPath(shape.path, it, alpha = (alpha * shape.alpha * ctx.fillAlpha).coerceIn(0f, 1f)) }
    val stroke = shape.stroke ?: return
    val style = Stroke(width = shape.strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    if (ctx.drawProgress >= 1f) {
        drawPath(shape.path, stroke, alpha = alpha * shape.alpha, style = style)
    } else if (ctx.drawProgress > 0f) {
        val measure = PathMeasure()
        shape.contours.forEach { contour ->
            measure.setPath(contour, false)
            val partial = Path()
            if (measure.getSegment(0f, measure.length * ctx.drawProgress, partial, true)) {
                drawPath(partial, stroke, alpha = alpha * shape.alpha, style = style)
            }
        }
    }
}

// ---------- Curvas de animación (equivalentes a los @keyframes del boceto) ----------

/** Onda suave 0 → 1 → 0 con el periodo indicado (ease-in-out). */
internal fun wave(t: Float, period: Float, delay: Float = 0f): Float {
    val phase = ((t - delay) / period) * 2f * PI.toFloat()
    return (1f - cos(phase)) / 2f
}

private fun lerp(a: Float, b: Float, f: Float) = a + (b - a) * f

private fun smooth(f: Float) = f * f * (3f - 2f * f)

/** Interpola fotogramas clave (fracción, valor) con suavizado entre cada par. */
internal fun keyframes(t: Float, period: Float, vararg frames: Pair<Float, Float>): Float {
    val p = ((t % period) + period) % period / period
    for (i in 0 until frames.size - 1) {
        val (f0, v0) = frames[i]
        val (f1, v1) = frames[i + 1]
        if (p in f0..f1) {
            val local = if (f1 == f0) 0f else (p - f0) / (f1 - f0)
            return lerp(v0, v1, smooth(local))
        }
    }
    return frames.last().second
}

/** Ojos: cerrados (sonrisa) gran parte del tiempo, abiertos de 40-68 % y 72-90 % de un ciclo de 6 s. */
internal fun eyesOpen(t: Float): Float = keyframes(
    t, 6f,
    0f to 0f, 0.38f to 0f, 0.40f to 1f, 0.68f to 1f, 0.69f to 0f,
    0.71f to 0f, 0.72f to 1f, 0.90f to 1f, 0.92f to 0f, 1f to 0f
)

private fun androidx.compose.ui.graphics.drawscope.DrawTransform.applyAnim(anim: PetAnim, group: PetGroup, t: Float) {
    when (anim) {
        PetAnim.BREATHE -> {
            val s = wave(t, 3.2f)
            scale(1f - 0.01f * s, 1f + 0.03f * s, pivot = Offset(100f, 206f))
        }
        PetAnim.TILT -> rotate(lerp(-4f, 4f, wave(t, 4.6f)), pivot = Offset(100f, 116f))
        PetAnim.SWISH -> rotate(lerp(-6f, 9f, wave(t, 2.6f)), pivot = Offset(80f, 196f))
        PetAnim.WAGTAIL -> rotate(lerp(-12f, 16f, wave(t, 1.0f)), pivot = Offset(78f, 192f))
        PetAnim.EAR_L -> rotate(9f * wave(t, 2.4f), pivot = Offset(78f, 58f))
        PetAnim.EAR_R -> rotate(-9f * wave(t, 2.4f), pivot = Offset(122f, 58f))
        PetAnim.REAR_L -> rotate(-7f * wave(t, 3.4f), pivot = Offset(90f, 66f))
        PetAnim.REAR_R -> rotate(
            keyframes(t, 3.4f, 0f to 0f, 0.7f to 0f, 0.78f to 14f, 0.86f to -4f, 1f to 0f),
            pivot = Offset(110f, 68f)
        )
        PetAnim.FLUTTER -> rotate(
            keyframes(t, 1.4f, 0f to 0f, 0.6f to 0f, 0.7f to -10f, 0.8f to 2f, 0.9f to -7f, 1f to 0f),
            pivot = Offset(114f, 100f)
        )
        PetAnim.CREST -> rotate(-8f * wave(t, 1.8f), pivot = Offset(108f, 46f))
        PetAnim.HOP2 -> {
            val ty = keyframes(t, 2.4f, 0f to 0f, 0.66f to 0f, 0.76f to -12f, 0.88f to 0f, 1f to 0f)
            val sx = keyframes(t, 2.4f, 0f to 1f, 0.6f to 1f, 0.66f to 1.04f, 0.76f to 0.98f, 0.88f to 1.03f, 1f to 1f)
            val sy = keyframes(t, 2.4f, 0f to 1f, 0.6f to 1f, 0.66f to 0.95f, 0.76f to 1.03f, 0.88f to 0.97f, 1f to 1f)
            translate(0f, ty)
            scale(sx, sy, pivot = Offset(100f, 206f))
        }
        PetAnim.PAWS2 -> translate(0f, -3f * wave(t, 1.8f))
        PetAnim.TWITCH -> {
            val s = keyframes(t, 1.6f, 0f to 1f, 0.7f to 1f, 0.76f to 1.25f, 0.82f to 0.9f, 0.88f to 1.15f, 1f to 1f)
            scale(s, s, pivot = group.center)
        }
        PetAnim.FLOAT2 -> {
            val f = wave(t, 3.6f)
            translate(0f, lerp(6f, -12f, f))
            rotate(lerp(-2f, 2f, f), pivot = Offset(100f, 120f))
        }
        PetAnim.NONE, PetAnim.MARKS, PetAnim.EYES_OPEN, PetAnim.EYES_CLOSED -> Unit
    }
}
