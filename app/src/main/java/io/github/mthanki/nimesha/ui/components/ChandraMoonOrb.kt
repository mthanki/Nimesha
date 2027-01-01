package io.github.mthanki.nimesha.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.mthanki.nimesha.engine.LunarPhase
import io.github.mthanki.nimesha.ui.theme.LocalNimeshaPalette
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt

/**
 * Serene, luminous pure-Canvas Chandra (Moon) orb displaying the real live astronomical
 * lunar phase from geocentric Moon–Sun elongation (0° = Amavasya, 90° = waxing half,
 * 180° = Purnima, 270° = waning half).
 *
 * - Zero raster images, zero GC allocations per frame, zero battery/fill meter look.
 * - Adapts naturally to Dark, Light, and Red Night Mode (strict red-on-black zero glare).
 */
@Composable
fun ChandraMoonOrb(
    elongationDeg: Double,
    modifier: Modifier = Modifier,
    size: Dp = 152.dp
) {
    val p = LocalNimeshaPalette.current
    val phase = LunarPhase.fromElongation(elongationDeg)
    val pct = (phase.illumination * 100.0).roundToInt()
    val isDarkBg = (p.background.red + p.background.green + p.background.blue) < 1.5f

    Box(
        modifier = modifier
            .size(size)
            .semantics {
                val side = if (phase.isWaxing) "waxing" else "waning"
                contentDescription = "Moon phase, $pct percent illuminated, $side"
            }
            .drawWithCache {
                val w = this.size.width
                val h = this.size.height
                val cx = w * 0.5f
                val cy = h * 0.5f
                val center = Offset(cx, cy)
                val r = minOf(w, h) * 0.43f

                val orbClip = Path().apply {
                    addOval(Rect(center = center, radius = r))
                }
                val outerRect = Rect(cx - r, cy - r, cx + r, cy + r)

                // Dark Mode uses warm cream p.textPrimary (and turns ruby-red automatically in Red Night Mode!).
                // Light Mode renders a calm twilight slate orb with warm-ivory moonlight.
                val litPrimary = if (isDarkBg) p.textPrimary else Color(0xFFF5EFE2)
                val litShadow = if (isDarkBg) p.textPrimary.copy(alpha = 0.72f) else Color(0xFFD6CCBA)
                val nightBase = if (isDarkBg) p.surfaceElevated else Color(0xFF2B241E)
                val nightDeep = if (isDarkBg) p.background else Color(0xFF1A1511)
                val mariaColor = if (isDarkBg) p.background.copy(alpha = 0.14f) else Color(0xFF6B5F4F).copy(alpha = 0.16f)

                val haloRadius = r * 1.32f
                val haloStrength = (0.08f + 0.16f * phase.illumination.toFloat()).coerceIn(0.08f, 0.24f)
                val moonHalo = Brush.radialGradient(
                    colors = listOf(
                        litPrimary.copy(alpha = haloStrength),
                        litPrimary.copy(alpha = haloStrength * 0.30f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = haloRadius
                )
                val nightBody = Brush.radialGradient(
                    colors = listOf(nightBase, nightDeep),
                    center = Offset(cx - r * 0.15f, cy - r * 0.15f),
                    radius = r * 1.25f
                )
                val litBrush = Brush.radialGradient(
                    colors = listOf(litPrimary, litShadow),
                    center = Offset(cx, cy - r * 0.08f),
                    radius = r * 1.18f
                )

                val elong = phase.elongationDeg
                val litPath = Path()
                val drawFull = elong in 179.4..180.6
                val drawLit = !(elong <= 0.6 || elong >= 359.4)
                if (drawLit && !drawFull) {
                    val rad = elong * PI / 180.0
                    val cosE = cos(rad)
                    val termRx = (r * abs(cosE)).toFloat()
                    litPath.moveTo(cx, cy - r)
                    litPath.arcTo(
                        rect = outerRect,
                        startAngleDegrees = -90f,
                        sweepAngleDegrees = if (phase.isWaxing) 180f else -180f,
                        forceMoveTo = false
                    )
                    if (termRx < 0.7f) {
                        litPath.lineTo(cx, cy - r)
                    } else {
                        val termRect = Rect(cx - termRx, cy - r, cx + termRx, cy + r)
                        val sweep = if (phase.isWaxing) {
                            if (cosE > 0.0) -180f else 180f
                        } else {
                            if (cosE < 0.0) -180f else 180f
                        }
                        litPath.arcTo(
                            rect = termRect,
                            startAngleDegrees = 90f,
                            sweepAngleDegrees = sweep,
                            forceMoveTo = false
                        )
                    }
                    litPath.close()
                }

                // Soft feathered lunar maria washes (pre-cached radial gradients — zero hard edges!)
                val mare1Center = Offset(cx - r * 0.24f, cy - r * 0.20f)
                val mare2Center = Offset(cx + r * 0.26f, cy - r * 0.08f)
                val mare3Center = Offset(cx - r * 0.06f, cy + r * 0.26f)
                val mare1R = r * 0.44f
                val mare2R = r * 0.36f
                val mare3R = r * 0.34f
                val mare1Brush = Brush.radialGradient(
                    colors = listOf(mariaColor, Color.Transparent),
                    center = mare1Center,
                    radius = mare1R
                )
                val mare2Brush = Brush.radialGradient(
                    colors = listOf(mariaColor, Color.Transparent),
                    center = mare2Center,
                    radius = mare2R
                )
                val mare3Brush = Brush.radialGradient(
                    colors = listOf(mariaColor, Color.Transparent),
                    center = mare3Center,
                    radius = mare3R
                )
                val rimStroke = Stroke(width = 1.dp.toPx())
                val rimColor = litPrimary.copy(alpha = if (drawLit) 0.24f else 0.34f)

                onDrawBehind {
                    drawCircle(brush = moonHalo, radius = haloRadius, center = center)

                    clipPath(orbClip) {
                        // Subtle earthshine night-side orb
                        drawCircle(brush = nightBody, radius = r, center = center)

                        // True astronomical lit lunar phase
                        if (drawFull) {
                            drawCircle(brush = litBrush, radius = r, center = center)
                        } else if (drawLit) {
                            drawPath(path = litPath, brush = litBrush)
                        }

                        // Feathered surface washes strictly inside lit region
                        if (drawFull) {
                            drawCircle(brush = mare1Brush, radius = mare1R, center = mare1Center)
                            drawCircle(brush = mare2Brush, radius = mare2R, center = mare2Center)
                            drawCircle(brush = mare3Brush, radius = mare3R, center = mare3Center)
                        } else if (drawLit) {
                            clipPath(litPath) {
                                drawCircle(brush = mare1Brush, radius = mare1R, center = mare1Center)
                                drawCircle(brush = mare2Brush, radius = mare2R, center = mare2Center)
                                drawCircle(brush = mare3Brush, radius = mare3R, center = mare3Center)
                            }
                        }
                    }

                    // Hairline earthshine/ivory rim keeps Amavasya & crescents serene and defined
                    drawCircle(color = rimColor, radius = r, center = center, style = rimStroke)
                }
            }
    )
}
