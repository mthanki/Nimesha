package io.github.mthanki.nimesha.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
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

/**
 * 120 Hz VSync-locked sacred astronomical dial:
 * - Reads live clock time ONLY inside the draw phase via [withFrameNanos] — ZERO parent recomposition!
 * - Pre-caches all radial [Brush] gradients, [Stroke] objects, and cos/sin tick unit vectors
 *   inside [drawWithCache] — ZERO per-frame allocations!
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

    // Synchronize directly to display VSync (60/90/120/144 Hz) and stop automatically when off-screen.
    LaunchedEffect(timeScale) {
        while (true) {
            withFrameNanos {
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
                val solarAuraBrush = Brush.radialGradient(
                    colors = listOf(
                        palette.gold.copy(alpha = 0.48f),
                        palette.accent.copy(alpha = 0.18f),
                        palette.accent.copy(alpha = 0f)
                    ),
                    center = center,
                    radius = coreRingR * 0.72f
                )
                val midStroke = Stroke(width = 4.2.dp.toPx(), cap = StrokeCap.Round)
                val innerStroke = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                val coreRingStroke = Stroke(width = 0.9.dp.toPx())
                val pulseStroke = Stroke(width = 1.1.dp.toPx())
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
                val halfDayColor = palette.textSecondary.copy(alpha = 0.55f)
                val beadHaloColor = palette.gold.copy(alpha = 0.32f)
                val coreCenterColor = palette.textPrimary.copy(alpha = 0.85f)

                val durationMs = (nextSunriseMs - ahoratraSunriseMs).coerceAtLeast(1L).toDouble()

                onDrawBehind {
                    val elapsedMs = (nowMsState.longValue - ahoratraSunriseMs).coerceIn(0L, durationMs.toLong() - 1L)
                    val fraction = elapsedMs.toDouble() / durationMs

                    val activeOuterIdx: Int
                    val midFraction: Float
                    val fineFraction: Double
                    val pulsePhase: Double

                    if (timeScale == TimeScale.PURANIC) {
                        val exact = fraction * VedicTime.NIMESHAS_PER_AHORATRA.toDouble()
                        val total = floor(exact).toLong().coerceIn(0L, VedicTime.NIMESHAS_PER_AHORATRA - 1L)
                        pulsePhase = (exact - total).coerceIn(0.0, 1.0)
                        val nimesha = (total % 15L)
                        val kashtha = ((total / 15L) % 30L)
                        val kala = ((total / 450L) % 30L)
                        activeOuterIdx = ((total / 13_500L) % 30L).toInt()
                        midFraction = (kala + kashtha / 30f) / 30f
                        fineFraction = (kashtha + nimesha / 15.0) / 30.0
                    } else {
                        val exact = fraction * VedicTime.VIPALAS_PER_AHORATRA.toDouble()
                        val total = floor(exact).toLong().coerceIn(0L, VedicTime.VIPALAS_PER_AHORATRA - 1L)
                        pulsePhase = (exact - total).coerceIn(0.0, 1.0)
                        val vipala = (total % 60L)
                        val pala = ((total / 60L) % 60L)
                        activeOuterIdx = ((total / 3_600L) % 60L).toInt()
                        midFraction = (pala + vipala / 60f) / 60f
                        fineFraction = (vipala + pulsePhase) / 60.0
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

                    // Moving subtle bead on inner ring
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

                    // Calm pulsing ring synced to Nimesha / Vipala beat
                    val breath = 0.5f + 0.5f * sin(pulsePhase * PI).toFloat()
                    drawCircle(
                        color = palette.accent.copy(alpha = 0.38f * (1f - breath * 0.65f)),
                        radius = coreRingR * (0.42f + 0.28f * breath),
                        center = center,
                        style = pulseStroke
                    )
                    drawCircle(
                        brush = solarAuraBrush,
                        radius = coreRingR * 0.72f,
                        center = center
                    )
                    drawCircle(
                        color = palette.accent,
                        radius = coreRingR * 0.20f * (0.94f + 0.10f * breath),
                        center = center
                    )
                    drawCircle(
                        color = palette.gold,
                        radius = coreRingR * 0.12f * (0.95f + 0.08f * breath),
                        center = center
                    )
                    drawCircle(
                        color = coreCenterColor,
                        radius = coreRingR * 0.045f,
                        center = center
                    )
                }
            }
    )
}
