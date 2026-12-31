package io.github.mthanki.nimesha.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.mthanki.nimesha.engine.PanchangSnapshot
import io.github.mthanki.nimesha.engine.TimeScale
import io.github.mthanki.nimesha.ui.theme.LocalNimeshaPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Pure Compose Canvas sacred astronomical dial:
 * - Outer 30-Muhurta (or 60-Ghati) tick ring with Abhijit & Brahma markers
 * - Middle Ahoratra sweep arc
 * - Inner Kala (or Pala) progress arc with subtle moving Kashtha/Pala bead
 * - Center warm glowing golden bindu / solar core with 8-point compass ticks
 *   and a soft pulsing halo ring synced gently to the Nimesha / Vipala beat.
 */
@Composable
fun NimeshaClockDial(
    snapshot: PanchangSnapshot,
    timeScale: TimeScale,
    modifier: Modifier = Modifier,
    size: Dp = 196.dp
) {
    val palette = LocalNimeshaPalette.current
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val outerR = minOf(w, h) * 0.46f
            val midR = outerR * 0.79f
            val innerR = outerR * 0.61f
            val coreRingR = innerR * 0.62f

            // Subtle ambient outer glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.accent.copy(alpha = 0.08f),
                        palette.accent.copy(alpha = 0.0f)
                    ),
                    center = Offset(cx, cy),
                    radius = outerR * 1.08f
                ),
                radius = outerR * 1.08f,
                center = Offset(cx, cy)
            )

            // Outer ring ticks (30 Muhurtas / 60 Ghatis)
            val tickCount = if (timeScale == TimeScale.PURANIC) 30 else 60
            for (i in 0 until tickCount) {
                val angleRad = (-90.0 + i * (360.0 / tickCount)) * PI / 180.0
                val cosA = cos(angleRad).toFloat()
                val sinA = sin(angleRad).toFloat()
                val isSpecial = timeScale == TimeScale.PURANIC && (i == 7 || i == 28) // Abhijit / Brahma
                val isMajor = i % (tickCount / 6) == 0
                val rIn = when {
                    isSpecial -> outerR - 11.dp.toPx()
                    isMajor -> outerR - 8.5.dp.toPx()
                    else -> outerR - 4.8.dp.toPx()
                }
                val isActive = if (timeScale == TimeScale.PURANIC) {
                    i == snapshot.puranicTime.muhurta
                } else {
                    i == snapshot.siddhanticTime.ghati
                }
                val tickColor = when {
                    isActive -> palette.accent
                    isSpecial -> palette.gold
                    i < tickCount / 2 -> palette.textSecondary.copy(alpha = 0.55f)
                    else -> palette.border
                }
                drawLine(
                    color = tickColor,
                    start = Offset(cx + rIn * cosA, cy + rIn * sinA),
                    end = Offset(cx + outerR * cosA, cy + outerR * sinA),
                    strokeWidth = if (isActive) 3.dp.toPx() else if (isSpecial || isMajor) 1.9.dp.toPx() else 1.1.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Middle arc: Ahoratra progress
            val outerSweep = (snapshot.puranicTime.ahoratraFraction * 360.0).toFloat()
            drawArc(
                color = palette.border.copy(alpha = 0.45f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(cx - midR, cy - midR),
                size = Size(midR * 2, midR * 2),
                style = Stroke(width = 4.2.dp.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                color = palette.accent,
                startAngle = -90f,
                sweepAngle = outerSweep.coerceIn(1f, 360f),
                useCenter = false,
                topLeft = Offset(cx - midR, cy - midR),
                size = Size(midR * 2, midR * 2),
                style = Stroke(width = 4.2.dp.toPx(), cap = StrokeCap.Round)
            )

            // Inner arc: Kala / Pala progress
            val midFraction = if (timeScale == TimeScale.PURANIC) {
                (snapshot.puranicTime.kala + snapshot.puranicTime.kashtha / 30f) / 30f
            } else {
                (snapshot.siddhanticTime.pala + snapshot.siddhanticTime.vipala / 60f) / 60f
            }
            drawArc(
                color = palette.border.copy(alpha = 0.35f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(cx - innerR, cy - innerR),
                size = Size(innerR * 2, innerR * 2),
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                color = palette.gold,
                startAngle = -90f,
                sweepAngle = (midFraction * 360f).coerceAtLeast(1f),
                useCenter = false,
                topLeft = Offset(cx - innerR, cy - innerR),
                size = Size(innerR * 2, innerR * 2),
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
            )

            // Moving subtle bead showing Kashtha / Pala sweep position on inner ring
            val fineAngleDeg = if (timeScale == TimeScale.PURANIC) {
                -90.0 + ((snapshot.puranicTime.kashtha + snapshot.puranicTime.nimesha / 15.0) / 30.0) * 360.0
            } else {
                -90.0 + ((snapshot.siddhanticTime.vipala + snapshot.siddhanticTime.vipalaProgress) / 60.0) * 360.0
            }
            val beadRad = fineAngleDeg * PI / 180.0
            val beadX = cx + innerR * cos(beadRad).toFloat()
            val beadY = cy + innerR * sin(beadRad).toFloat()
            drawCircle(
                color = palette.gold.copy(alpha = 0.32f),
                radius = 5.5.dp.toPx(),
                center = Offset(beadX, beadY)
            )
            drawCircle(
                color = palette.gold,
                radius = 2.6.dp.toPx(),
                center = Offset(beadX, beadY)
            )

            // Center astrolabe hairline ring & 8 sacred compass-lotus ticks
            drawCircle(
                color = palette.gold.copy(alpha = 0.28f),
                radius = coreRingR,
                center = Offset(cx, cy),
                style = Stroke(width = 0.9.dp.toPx())
            )
            for (k in 0 until 8) {
                val a = (-90.0 + k * 45.0) * PI / 180.0
                val isCardinal = k % 2 == 0
                val r0 = coreRingR * (if (isCardinal) 0.56f else 0.72f)
                val r1 = coreRingR * (if (isCardinal) 1.08f else 0.96f)
                drawLine(
                    color = palette.gold.copy(alpha = if (isCardinal) 0.62f else 0.34f),
                    start = Offset(cx + r0 * cos(a).toFloat(), cy + r0 * sin(a).toFloat()),
                    end = Offset(cx + r1 * cos(a).toFloat(), cy + r1 * sin(a).toFloat()),
                    strokeWidth = if (isCardinal) 1.4.dp.toPx() else 0.9.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Calm, hypnotic pulsing halo synced to the Nimesha / Vipala beat
            val pulsePhase = if (timeScale == TimeScale.PURANIC) {
                snapshot.puranicTime.nimeshaProgress
            } else {
                snapshot.siddhanticTime.vipalaProgress
            }
            val breath = 0.5f + 0.5f * sin(pulsePhase * PI).toFloat()

            // Soft outer pulse ring expanding gently
            val pulseR = coreRingR * (0.42f + 0.28f * breath)
            drawCircle(
                color = palette.accent.copy(alpha = 0.38f * (1f - breath * 0.65f)),
                radius = pulseR,
                center = Offset(cx, cy),
                style = Stroke(width = 1.1.dp.toPx())
            )

            // Warm solar radial aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.gold.copy(alpha = 0.42f + 0.16f * breath),
                        palette.accent.copy(alpha = 0.16f + 0.08f * breath),
                        palette.accent.copy(alpha = 0f)
                    ),
                    center = Offset(cx, cy),
                    radius = coreRingR * 0.72f
                ),
                radius = coreRingR * 0.72f,
                center = Offset(cx, cy)
            )

            // Luminous golden bindu core
            drawCircle(
                color = palette.accent,
                radius = coreRingR * 0.20f * (0.94f + 0.10f * breath),
                center = Offset(cx, cy)
            )
            drawCircle(
                color = palette.gold,
                radius = coreRingR * 0.12f * (0.95f + 0.08f * breath),
                center = Offset(cx, cy)
            )
            drawCircle(
                color = palette.textPrimary.copy(alpha = 0.85f),
                radius = coreRingR * 0.045f,
                center = Offset(cx, cy)
            )
        }
    }
}
