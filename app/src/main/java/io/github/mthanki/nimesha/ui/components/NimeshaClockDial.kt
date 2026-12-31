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
import androidx.compose.ui.graphics.Path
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
 * Pure Compose Canvas sacred astronomical dial showing:
 * - Outer 30-Muhurta ring (with Abhijit & Brahma markers)
 * - Middle Kala (or Ghati) progress arc
 * - Inner Kashtha (or Pala) progress sweep
 * - Center Nimesha blink pulse almond / bindu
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
            val midR = outerR * 0.78f
            val innerR = outerR * 0.60f

            // Subtle base halo
            drawCircle(
                color = palette.accent.copy(alpha = 0.05f),
                radius = outerR * 1.04f,
                center = Offset(cx, cy)
            )

            // Outer ring track (30 Muhurtas / 60 Ghatis)
            val tickCount = if (timeScale == TimeScale.PURANIC) 30 else 60
            for (i in 0 until tickCount) {
                val angleRad = (-90.0 + i * (360.0 / tickCount)) * PI / 180.0
                val cosA = cos(angleRad).toFloat()
                val sinA = sin(angleRad).toFloat()
                val isSpecial = timeScale == TimeScale.PURANIC && (i == 7 || i == 28) // Abhijit / Brahma
                val isMajor = i % (tickCount / 6) == 0
                val rIn = when {
                    isSpecial -> outerR - 11.dp.toPx()
                    isMajor -> outerR - 9.dp.toPx()
                    else -> outerR - 5.dp.toPx()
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
                    strokeWidth = if (isActive) 3.2.dp.toPx() else if (isSpecial || isMajor) 2.dp.toPx() else 1.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Outer progress sweep (Ahoratra fraction)
            val outerSweep = (snapshot.puranicTime.ahoratraFraction * 360.0).toFloat()
            drawArc(
                color = palette.border.copy(alpha = 0.45f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(cx - midR, cy - midR),
                size = Size(midR * 2, midR * 2),
                style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                color = palette.accent,
                startAngle = -90f,
                sweepAngle = outerSweep.coerceIn(1f, 360f),
                useCenter = false,
                topLeft = Offset(cx - midR, cy - midR),
                size = Size(midR * 2, midR * 2),
                style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
            )

            // Middle progress arc (Kala / Pala)
            val midFraction = if (timeScale == TimeScale.PURANIC) {
                snapshot.puranicTime.kala / 30f
            } else {
                snapshot.siddhanticTime.pala / 60f
            }
            drawArc(
                color = palette.border.copy(alpha = 0.35f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(cx - innerR, cy - innerR),
                size = Size(innerR * 2, innerR * 2),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                color = palette.gold,
                startAngle = -90f,
                sweepAngle = (midFraction * 360f).coerceAtLeast(1f),
                useCenter = false,
                topLeft = Offset(cx - innerR, cy - innerR),
                size = Size(innerR * 2, innerR * 2),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )

            // Inner Nimesha blink eye motif pulsing softly on each Nimesha (~213 ms) or Vipala (400 ms)
            val pulsePhase = if (timeScale == TimeScale.PURANIC) {
                snapshot.puranicTime.nimeshaProgress
            } else {
                snapshot.siddhanticTime.vipalaProgress
            }
            // Smooth blink envelope: open most of the beat, gently close near boundary
            val blink = 0.55f + 0.45f * sin(pulsePhase * PI).toFloat()
            val eyeW = innerR * 0.66f
            val eyeH = innerR * 0.34f * blink

            val eyePath = Path().apply {
                moveTo(cx - eyeW, cy)
                quadraticTo(cx, cy - eyeH * 1.45f, cx + eyeW, cy)
                quadraticTo(cx, cy + eyeH * 1.45f, cx - eyeW, cy)
                close()
            }
            drawPath(
                path = eyePath,
                color = palette.accent.copy(alpha = 0.14f + 0.14f * blink)
            )
            drawPath(
                path = eyePath,
                color = palette.accent.copy(alpha = 0.78f),
                style = Stroke(width = 1.8.dp.toPx())
            )
            drawCircle(
                color = palette.gold.copy(alpha = 0.65f + 0.35f * blink),
                radius = innerR * 0.14f * (0.85f + 0.15f * blink),
                center = Offset(cx, cy)
            )
            drawCircle(
                color = palette.background,
                radius = innerR * 0.055f,
                center = Offset(cx, cy)
            )
        }
    }
}
