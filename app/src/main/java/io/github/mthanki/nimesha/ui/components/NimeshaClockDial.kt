package io.github.mthanki.nimesha.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.mthanki.nimesha.engine.TimeScale
import io.github.mthanki.nimesha.engine.VedicTime
import io.github.mthanki.nimesha.ui.theme.LocalNimeshaPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

private const val MORPH_SAMPLES = 48
private const val TWO_PI = 2.0 * PI

/**
 * Precomputed unit-circle & harmonic lookup tables so the morphing corona path
 * needs only 3 sin/cos pairs per frame (zero trig inside the 48-vertex loop!).
 */
private class MorphTables(samples: Int) {
    val ux = FloatArray(samples)
    val uy = FloatArray(samples)
    val sin2 = FloatArray(samples)
    val cos2 = FloatArray(samples)
    val sin3 = FloatArray(samples)
    val cos3 = FloatArray(samples)
    val sin4 = FloatArray(samples)
    val cos4 = FloatArray(samples)

    init {
        for (i in 0 until samples) {
            val theta = TWO_PI * i / samples
            ux[i] = cos(theta).toFloat()
            uy[i] = sin(theta).toFloat()
            sin2[i] = sin(2.0 * theta).toFloat()
            cos2[i] = cos(2.0 * theta).toFloat()
            sin3[i] = sin(3.0 * theta).toFloat()
            cos3[i] = cos(3.0 * theta).toFloat()
            sin4[i] = sin(4.0 * theta).toFloat()
            cos4[i] = cos(4.0 * theta).toFloat()
        }
    }
}

private fun buildClosedHarmonicPath(
    path: Path,
    xs: FloatArray,
    ys: FloatArray,
    cx: Float,
    cy: Float,
    baseR: Float,
    tables: MorphTables,
    a3: Float, c3: Float, s3: Float, // sin(3θ + φ3) = sin3*c3 + cos3*s3
    a4: Float, c4: Float, s4: Float, // cos(4θ - φ4) = cos4*c4 + sin4*s4
    a2: Float, c2: Float, s2: Float, // sin(2θ + φ2) = sin2*c2 + cos2*s2
    invertCos: Boolean = false
) {
    val n = xs.size
    for (i in 0 until n) {
        val h3 = if (invertCos) {
            // cos(3θ - φ3) = cos3*c3 + sin3*s3
            tables.cos3[i] * c3 + tables.sin3[i] * s3
        } else {
            tables.sin3[i] * c3 + tables.cos3[i] * s3
        }
        val h4 = if (invertCos) {
            // sin(4θ + φ4) = sin4*c4 + cos4*s4
            tables.sin4[i] * c4 + tables.cos4[i] * s4
        } else {
            tables.cos4[i] * c4 + tables.sin4[i] * s4
        }
        val h2 = tables.sin2[i] * c2 + tables.cos2[i] * s2
        val r = baseR * (1f + a3 * h3 + a4 * h4 + a2 * h2)
        xs[i] = cx + r * tables.ux[i]
        ys[i] = cy + r * tables.uy[i]
    }

    val last = n - 1
    path.reset()
    path.moveTo((xs[last] + xs[0]) * 0.5f, (ys[last] + ys[0]) * 0.5f)
    for (i in 0 until n) {
        val next = if (i == last) 0 else i + 1
        path.quadraticTo(xs[i], ys[i], (xs[i] + xs[next]) * 0.5f, (ys[i] + ys[next]) * 0.5f)
    }
    path.close()
}

/**
 * 120 Hz VSync-locked sacred astronomical dial:
 * - Reads live clock time & monotonic VSync phase ONLY inside the draw phase — ZERO parent recomposition!
 * - Center solar corona morphs continuously using calm multi-harmonic polar curves (~3.2 s / 1 Kashtha
 *   primary breath + slow 9 s / 13.5 s counter-rotating drifts) and a gentle one-way expanding wave
 *   that fades smoothly to zero before resetting (replacing the jittery 4.7 Hz bounce).
 * - Pre-caches all [Brush] gradients, [Stroke] objects, [Path] buffers, vertex scratch arrays,
 *   and cos/sin tables inside [drawWithCache] — ZERO per-frame GC allocations!
 */
@Composable
fun NimeshaClockDial(
    ahoratraSunriseMs: Long,
    nextSunriseMs: Long,
    timeScale: TimeScale,
    modifier: Modifier = Modifier,
    size: Dp = 166.dp
) {
    val palette = LocalNimeshaPalette.current
    val nowMsState = remember { mutableLongStateOf(System.currentTimeMillis()) }
    val frameNanosState = remember { mutableLongStateOf(0L) }
    val baseNanosState = remember { mutableLongStateOf(0L) }

    // Synchronize directly to display VSync (60/90/120/144 Hz) and stop automatically when off-screen.
    LaunchedEffect(timeScale) {
        while (true) {
            withFrameNanos { frameNs ->
                if (baseNanosState.longValue == 0L) {
                    baseNanosState.longValue = frameNs
                }
                frameNanosState.longValue = frameNs
                nowMsState.longValue = System.currentTimeMillis()
            }
        }
    }

    val tickCount = if (timeScale == TimeScale.PURANIC) 30 else 60
    val outerTrig = remember(tickCount) {
        FloatArray(tickCount * 2) { idx ->
            val i = idx / 2
            val angleRad = (-90.0 + i * (360.0 / tickCount)) * PI / 180.0
            if (idx % 2 == 0) cos(angleRad).toFloat() else sin(angleRad).toFloat()
        }
    }
    val compassTrig = remember {
        FloatArray(16) { idx ->
            val k = idx / 2
            val angleRad = (-90.0 + k * 45.0) * PI / 180.0
            if (idx % 2 == 0) cos(angleRad).toFloat() else sin(angleRad).toFloat()
        }
    }
    val morphTables = remember { MorphTables(MORPH_SAMPLES) }

    Box(
        modifier = modifier
            .size(size)
            .drawWithCache {
                val w = this.size.width
                val h = this.size.height
                val cx = w / 2f
                val cy = h / 2f
                val center = Offset(cx, cy)
                val outerR = minOf(w, h) * 0.46f
                val midR = outerR * 0.79f
                val innerR = outerR * 0.61f
                val coreRingR = innerR * 0.62f

                val ambientBrush = Brush.radialGradient(
                    colors = listOf(palette.accent.copy(alpha = 0.08f), palette.accent.copy(alpha = 0f)),
                    center = center,
                    radius = outerR * 1.08f
                )
                val coronaOuterBrush = Brush.radialGradient(
                    colors = listOf(
                        palette.accent.copy(alpha = 0.34f),
                        palette.accent.copy(alpha = 0.14f),
                        palette.accent.copy(alpha = 0.0f)
                    ),
                    center = center,
                    radius = coreRingR * 0.92f
                )
                val coronaInnerBrush = Brush.radialGradient(
                    colors = listOf(
                        palette.gold.copy(alpha = 0.48f),
                        palette.accent.copy(alpha = 0.22f),
                        palette.gold.copy(alpha = 0.04f)
                    ),
                    center = center,
                    radius = coreRingR * 0.66f
                )
                val binduGlowBrush = Brush.radialGradient(
                    colors = listOf(
                        palette.gold.copy(alpha = 0.56f),
                        palette.accent.copy(alpha = 0.18f),
                        palette.accent.copy(alpha = 0f)
                    ),
                    center = center,
                    radius = coreRingR * 0.42f
                )

                val midStroke = Stroke(width = 4.2.dp.toPx(), cap = StrokeCap.Round)
                val innerStroke = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                val coreRingStroke = Stroke(width = 0.9.dp.toPx())
                val coronaOuterStroke = Stroke(width = 0.95.dp.toPx())
                val coronaInnerStroke = Stroke(width = 0.85.dp.toPx())
                val waveStroke = Stroke(width = 1.05.dp.toPx())

                val midTopLeft = Offset(cx - midR, cy - midR)
                val midSize = Size(midR * 2f, midR * 2f)
                val innerTopLeft = Offset(cx - innerR, cy - innerR)
                val innerSize = Size(innerR * 2f, innerR * 2f)
                val activeTickW = 3.dp.toPx()
                val majorTickW = 1.9.dp.toPx()
                val minorTickW = 1.1.dp.toPx()
                val cardinalW = 1.4.dp.toPx()
                val diagW = 0.9.dp.toPx()
                val rSpecial = outerR - 11.dp.toPx()
                val rMajor = outerR - 8.5.dp.toPx()
                val rMinor = outerR - 4.8.dp.toPx()
                val beadHaloR = 5.5.dp.toPx()
                val beadCoreR = 2.6.dp.toPx()

                val midBgColor = palette.border.copy(alpha = 0.45f)
                val innerBgColor = palette.border.copy(alpha = 0.35f)
                val coreRingColor = palette.gold.copy(alpha = 0.28f)
                val coronaOuterRimColor = palette.accent.copy(alpha = 0.28f)
                val coronaInnerRimColor = palette.gold.copy(alpha = 0.38f)
                val halfDayColor = palette.textSecondary.copy(alpha = 0.55f)
                val beadHaloColor = palette.gold.copy(alpha = 0.32f)
                val coreCenterColor = palette.textPrimary.copy(alpha = 0.90f)

                val morphPathA = Path()
                val morphPathB = Path()
                val xs = FloatArray(MORPH_SAMPLES)
                val ys = FloatArray(MORPH_SAMPLES)

                val durationMs = (nextSunriseMs - ahoratraSunriseMs).coerceAtLeast(1L).toDouble()

                onDrawBehind {
                    val elapsedMs = (nowMsState.longValue - ahoratraSunriseMs).coerceIn(0L, durationMs.toLong() - 1L)
                    val fraction = elapsedMs.toDouble() / durationMs
                    val tSec = ((frameNanosState.longValue - baseNanosState.longValue).coerceAtLeast(0L)) * 1e-9

                    val activeOuterIdx: Int
                    val midFraction: Float
                    val fineFraction: Double

                    if (timeScale == TimeScale.PURANIC) {
                        val exact = fraction * VedicTime.NIMESHAS_PER_AHORATRA.toDouble()
                        val total = floor(exact).toLong().coerceIn(0L, VedicTime.NIMESHAS_PER_AHORATRA - 1L)
                        val sub = (exact - total).coerceIn(0.0, 1.0)
                        val nimesha = (total % 15L)
                        val kashtha = ((total / 15L) % 30L)
                        val kala = ((total / 450L) % 30L)
                        activeOuterIdx = ((total / 13_500L) % 30L).toInt()
                        midFraction = (kala + kashtha / 30f) / 30f
                        fineFraction = (kashtha + (nimesha + sub) / 15.0) / 30.0
                    } else {
                        val exact = fraction * VedicTime.VIPALAS_PER_AHORATRA.toDouble()
                        val total = floor(exact).toLong().coerceIn(0L, VedicTime.VIPALAS_PER_AHORATRA - 1L)
                        val sub = (exact - total).coerceIn(0.0, 1.0)
                        val vipala = (total % 60L)
                        val pala = ((total / 60L) % 60L)
                        activeOuterIdx = ((total / 3_600L) % 60L).toInt()
                        midFraction = (pala + vipala / 60f) / 60f
                        fineFraction = (vipala + sub) / 60.0
                    }

                    // Ambient outer glow
                    drawCircle(brush = ambientBrush, radius = outerR * 1.08f, center = center)

                    // Outer ticks (zero trig!)
                    val majorStep = tickCount / 6
                    for (i in 0 until tickCount) {
                        val cosA = outerTrig[i * 2]
                        val sinA = outerTrig[i * 2 + 1]
                        val isSpecial = timeScale == TimeScale.PURANIC && (i == 7 || i == 28)
                        val isMajor = i % majorStep == 0
                        val rIn = when {
                            isSpecial -> rSpecial
                            isMajor -> rMajor
                            else -> rMinor
                        }
                        val isActive = i == activeOuterIdx
                        val tickColor = when {
                            isActive -> palette.accent
                            isSpecial -> palette.gold
                            i < tickCount / 2 -> halfDayColor
                            else -> palette.border
                        }
                        drawLine(
                            color = tickColor,
                            start = Offset(cx + rIn * cosA, cy + rIn * sinA),
                            end = Offset(cx + outerR * cosA, cy + outerR * sinA),
                            strokeWidth = if (isActive) activeTickW else if (isSpecial || isMajor) majorTickW else minorTickW,
                            cap = StrokeCap.Round
                        )
                    }

                    // Middle arc: Ahoratra progress
                    drawArc(
                        color = midBgColor, startAngle = -90f, sweepAngle = 360f,
                        useCenter = false, topLeft = midTopLeft, size = midSize, style = midStroke
                    )
                    drawArc(
                        color = palette.accent, startAngle = -90f,
                        sweepAngle = (fraction * 360.0).toFloat().coerceIn(1f, 360f),
                        useCenter = false, topLeft = midTopLeft, size = midSize, style = midStroke
                    )

                    // Inner arc: Kala / Pala progress
                    drawArc(
                        color = innerBgColor, startAngle = -90f, sweepAngle = 360f,
                        useCenter = false, topLeft = innerTopLeft, size = innerSize, style = innerStroke
                    )
                    drawArc(
                        color = palette.gold, startAngle = -90f,
                        sweepAngle = (midFraction * 360f).coerceAtLeast(1f),
                        useCenter = false, topLeft = innerTopLeft, size = innerSize, style = innerStroke
                    )

                    // Gliding bead on inner ring (continuous sub-unit motion)
                    val beadRad = (-90.0 + fineFraction * 360.0) * PI / 180.0
                    val beadCenter = Offset(cx + innerR * cos(beadRad).toFloat(), cy + innerR * sin(beadRad).toFloat())
                    drawCircle(color = beadHaloColor, radius = beadHaloR, center = beadCenter)
                    drawCircle(color = palette.gold, radius = beadCoreR, center = beadCenter)

                    // Center astrolabe ring & 8 compass ticks (zero trig!)
                    drawCircle(color = coreRingColor, radius = coreRingR, center = center, style = coreRingStroke)
                    for (k in 0 until 8) {
                        val cosA = compassTrig[k * 2]
                        val sinA = compassTrig[k * 2 + 1]
                        val isCardinal = k % 2 == 0
                        val r0 = coreRingR * (if (isCardinal) 0.56f else 0.72f)
                        val r1 = coreRingR * (if (isCardinal) 1.08f else 0.96f)
                        drawLine(
                            color = palette.gold.copy(alpha = if (isCardinal) 0.62f else 0.34f),
                            start = Offset(cx + r0 * cosA, cy + r0 * sinA),
                            end = Offset(cx + r1 * cosA, cy + r1 * sinA),
                            strokeWidth = if (isCardinal) cardinalW else diagW,
                            cap = StrokeCap.Round
                        )
                    }

                    // Serene continuous morphing solar corona (~3.2 s / 1 Kashtha breath + slow drifts)
                    val breathA = sin(tSec * (TWO_PI / 3.2)).toFloat()
                    val breathB = sin(tSec * (TWO_PI / 3.2) + 1.15).toFloat()
                    val phi1 = tSec * (TWO_PI / 9.0)
                    val phi2 = tSec * (TWO_PI / 13.5)
                    val phi3 = tSec * (TWO_PI / 6.4)
                    val c1 = cos(phi1).toFloat(); val s1 = sin(phi1).toFloat()
                    val c2 = cos(phi2).toFloat(); val s2 = sin(phi2).toFloat()
                    val c3 = cos(phi3).toFloat(); val s3 = sin(phi3).toFloat()

                    // Layer A: outer liquid saffron-amber solar corona
                    buildClosedHarmonicPath(
                        path = morphPathA,
                        xs = xs,
                        ys = ys,
                        cx = cx,
                        cy = cy,
                        baseR = coreRingR * (0.58f + 0.036f * breathA),
                        tables = morphTables,
                        a3 = 0.11f, c3 = c1, s3 = s1,
                        a4 = 0.08f, c4 = c2, s4 = s2,
                        a2 = 0.055f, c2 = c3, s2 = s3,
                        invertCos = false
                    )
                    drawPath(path = morphPathA, brush = coronaOuterBrush)
                    drawPath(path = morphPathA, color = coronaOuterRimColor, style = coronaOuterStroke)

                    // Layer B: counter-drifting golden lotus halo
                    buildClosedHarmonicPath(
                        path = morphPathB,
                        xs = xs,
                        ys = ys,
                        cx = cx,
                        cy = cy,
                        baseR = coreRingR * (0.42f + 0.028f * breathB),
                        tables = morphTables,
                        a3 = 0.12f, c3 = c2, s3 = s2,
                        a4 = 0.075f, c4 = c3, s4 = s3,
                        a2 = 0.06f, c2 = c1, s2 = s1,
                        invertCos = true
                    )
                    drawPath(path = morphPathB, brush = coronaInnerBrush)
                    drawPath(path = morphPathB, color = coronaInnerRimColor, style = coronaInnerStroke)

                    // Calm one-way expanding ripple synced to 1 Kashtha (3.2 s) — fades cleanly to zero
                    val waveP = ((tSec % 3.2) / 3.2).toFloat()
                    val inv = 1f - waveP
                    val ease = 1f - inv * inv
                    val fadeIn = (waveP * 5f).coerceAtMost(1f)
                    val waveAlpha = 0.28f * inv * inv * fadeIn
                    if (waveAlpha > 0.004f) {
                        drawCircle(
                            color = palette.accent.copy(alpha = waveAlpha),
                            radius = coreRingR * (0.28f + 0.66f * ease),
                            center = center,
                            style = waveStroke
                        )
                    }

                    // Steady sacred central bindu (gentle ±2.5% calm breath — zero jitter)
                    val binduScale = 1f + 0.025f * breathA
                    drawCircle(
                        brush = binduGlowBrush,
                        radius = coreRingR * 0.42f * binduScale,
                        center = center
                    )
                    drawCircle(
                        color = palette.accent,
                        radius = coreRingR * 0.19f * binduScale,
                        center = center
                    )
                    drawCircle(
                        color = palette.gold,
                        radius = coreRingR * 0.115f * binduScale,
                        center = center
                    )
                    drawCircle(
                        color = coreCenterColor,
                        radius = coreRingR * 0.044f,
                        center = center
                    )
                }
            }
    )
}
