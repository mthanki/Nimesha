package io.github.mthanki.nimesha.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import io.github.mthanki.nimesha.ui.theme.LocalNimeshaPalette
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Cold-launch cosmic Earth startup animation (pure Compose Canvas, ZERO raster images, NO tagline).
 * Obsidian-and-gold rotating globe framed by Sun & Moon orbital arcs (~1.5s, tap anywhere to skip).
 */
@Composable
fun EarthSplashOverlay(
    onFinished: () -> Unit
) {
    val p = LocalNimeshaPalette.current
    val spin = remember { Animatable(0f) }
    val alpha = remember { Animatable(1f) }
    val scale = remember { Animatable(0.92f) }

    LaunchedEffect(Unit) {
        launch {
            scale.animateTo(1f, animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing))
        }
        launch {
            spin.animateTo(1f, animationSpec = tween(durationMillis = 1550, easing = LinearEasing))
        }
        kotlinx.coroutines.delay(1150L)
        alpha.animateTo(0f, animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { this.alpha = alpha.value }
            .background(Color(0xFF0A0807))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onFinished
            )
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val s = scale.value
                    scaleX = s
                    scaleY = s
                }
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val globeR = minOf(size.width, size.height) * 0.22f
            val rotDeg = spin.value * 115f

            // Subtle deterministic starfield
            val stars = arrayOf(
                0.14f to 0.22f, 0.82f to 0.18f, 0.28f to 0.14f, 0.68f to 0.28f,
                0.12f to 0.64f, 0.88f to 0.58f, 0.24f to 0.78f, 0.76f to 0.74f,
                0.42f to 0.12f, 0.58f to 0.85f, 0.19f to 0.44f, 0.84f to 0.36f,
                0.34f to 0.86f, 0.71f to 0.14f, 0.90f to 0.78f, 0.08f to 0.35f
            )
            stars.forEachIndexed { idx, (fx, fy) ->
                val twinkle = 0.28f + 0.35f * kotlin.math.abs(sin(spin.value * PI * 2.0 + idx).toFloat())
                drawCircle(
                    color = (if (idx % 3 == 0) p.gold else p.textPrimary).copy(alpha = twinkle),
                    radius = (if (idx % 4 == 0) 2.2f else 1.4f).dp.toPx(),
                    center = Offset(size.width * fx, size.height * fy)
                )
            }

            // Soft cosmic radial glow behind globe
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        p.accent.copy(alpha = 0.22f),
                        p.gold.copy(alpha = 0.07f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = globeR * 2.3f
                ),
                radius = globeR * 2.3f,
                center = Offset(cx, cy)
            )

            // Back halves of tilted Sun & Moon orbital arcs
            drawOrbitArc(cx, cy, globeR * 1.62f, globeR * 0.56f, -24f, 180f, 180f, p.gold.copy(alpha = 0.28f), 1.3.dp.toPx())
            drawOrbitArc(cx, cy, globeR * 1.42f, globeR * 0.44f, 22f, 180f, 180f, p.textSecondary.copy(alpha = 0.22f), 1.dp.toPx())

            // Obsidian-and-gold sphere body
            val spherePath = Path().apply {
                addOval(
                    androidx.compose.ui.geometry.Rect(
                        left = cx - globeR, top = cy - globeR, right = cx + globeR, bottom = cy + globeR
                    )
                )
            }
            drawPath(
                path = spherePath,
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF281D13),
                        Color(0xFF16100B),
                        Color(0xFF0A0807)
                    ),
                    center = Offset(cx - globeR * 0.34f, cy - globeR * 0.32f),
                    radius = globeR * 1.4f
                )
            )

            clipPath(spherePath) {
                // Latitude parallels
                for (lat in intArrayOf(-60, -30, 0, 30, 60)) {
                    val latRad = lat * PI / 180.0
                    val y = cy - (globeR * sin(latRad)).toFloat()
                    val halfW = (globeR * cos(latRad)).toFloat()
                    drawLine(
                        color = p.gold.copy(alpha = if (lat == 0) 0.26f else 0.12f),
                        start = Offset(cx - halfW, y),
                        end = Offset(cx + halfW, y),
                        strokeWidth = (if (lat == 0) 1.1f else 0.8f).dp.toPx()
                    )
                }

                // Rotating longitude meridians
                for (k in 0 until 12) {
                    val lonDeg = (k * 30.0 + rotDeg) % 360.0
                    val lonRad = lonDeg * PI / 180.0
                    if (cos(lonRad) > -0.15) {
                        val path = Path()
                        var first = true
                        for (latDeg in -85..85 step 10) {
                            val la = latDeg * PI / 180.0
                            val x = cx + (globeR * cos(la) * sin(lonRad)).toFloat()
                            val y = cy - (globeR * sin(la)).toFloat()
                            if (first) {
                                path.moveTo(x, y); first = false
                            } else {
                                path.lineTo(x, y)
                            }
                        }
                        drawPath(
                            path = path,
                            color = p.gold.copy(alpha = (0.09f + 0.14f * cos(lonRad).toFloat().coerceAtLeast(0f))),
                            style = Stroke(width = 0.8.dp.toPx())
                        )
                    }
                }

                // Stylized minimal continent silhouettes (orthographic lat/lon projection)
                val indiaEurasia = listOf(
                    25.0 to 36.0, 40.0 to 44.0, 62.0 to 56.0, 88.0 to 54.0, 108.0 to 42.0,
                    118.0 to 24.0, 102.0 to 14.0, 86.0 to 22.0, 77.0 to 8.0, 70.0 to 20.0,
                    58.0 to 24.0, 42.0 to 14.0, 34.0 to 28.0
                )
                val africa = listOf(
                    -16.0 to 16.0, 8.0 to 34.0, 32.0 to 30.0, 42.0 to 10.0,
                    36.0 to -22.0, 20.0 to -34.0, 12.0 to -16.0, -4.0 to 4.0
                )
                val americas = listOf(
                    -124.0 to 50.0, -96.0 to 58.0, -72.0 to 42.0, -80.0 to 22.0,
                    -64.0 to 8.0, -44.0 to -12.0, -68.0 to -42.0, -76.0 to -12.0,
                    -96.0 to 14.0, -118.0 to 28.0
                )
                val australia = listOf(
                    114.0 to -22.0, 134.0 to -12.0, 150.0 to -24.0, 144.0 to -38.0, 118.0 to -34.0
                )

                for (poly in listOf(indiaEurasia, africa, americas, australia)) {
                    drawContinent(cx, cy, globeR, poly, rotDeg - 70.0, p.gold.copy(alpha = 0.42f), p.accent.copy(alpha = 0.65f))
                }

                // Subtle terminator shadow for spherical volume
                drawCircle(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0x8A070504)
                        ),
                        start = Offset(cx - globeR * 0.5f, cy - globeR * 0.5f),
                        end = Offset(cx + globeR, cy + globeR)
                    ),
                    radius = globeR,
                    center = Offset(cx, cy)
                )
            }

            // Crisp atmospheric golden rim
            drawCircle(
                color = p.gold.copy(alpha = 0.62f),
                radius = globeR,
                center = Offset(cx, cy),
                style = Stroke(width = 1.4.dp.toPx())
            )

            // Front halves of Sun & Moon orbital arcs + orbiting golden/silver beads
            drawOrbitArc(cx, cy, globeR * 1.62f, globeR * 0.56f, -24f, 0f, 180f, p.gold.copy(alpha = 0.62f), 1.5.dp.toPx())
            drawOrbitArc(cx, cy, globeR * 1.42f, globeR * 0.44f, 22f, 0f, 180f, p.textPrimary.copy(alpha = 0.45f), 1.1.dp.toPx())

            drawOrbitBead(cx, cy, globeR * 1.62f, globeR * 0.56f, -24f, -35f + spin.value * 165f, 5.2.dp.toPx(), p.accent, p.gold)
            drawOrbitBead(cx, cy, globeR * 1.42f, globeR * 0.44f, 22f, 145f - spin.value * 150f, 3.8.dp.toPx(), Color(0xFFE8E2D8), p.textPrimary)
        }
    }
}

private fun DrawScope.drawContinent(
    cx: Float,
    cy: Float,
    radius: Float,
    pointsLonLat: List<Pair<Double, Double>>,
    rotOffsetDeg: Double,
    fillColor: Color,
    strokeColor: Color
) {
    val visible = pointsLonLat.map { (lon, lat) ->
        val lRad = (lon + rotOffsetDeg) * PI / 180.0
        val aRad = lat * PI / 180.0
        Triple(
            cx + (radius * cos(aRad) * sin(lRad)).toFloat(),
            cy - (radius * sin(aRad)).toFloat(),
            cos(aRad) * cos(lRad) // z > 0 = front hemisphere
        )
    }
    if (visible.count { it.third > 0.05 } < 3) return
    val path = Path()
    visible.forEachIndexed { idx, (x, y, _) ->
        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = fillColor)
    drawPath(path = path, color = strokeColor, style = Stroke(width = 0.7.dp.toPx(), cap = StrokeCap.Round))
}

private fun DrawScope.drawOrbitArc(
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float,
    tiltDeg: Float,
    startAngle: Float,
    sweepAngle: Float,
    color: Color,
    strokeWidth: Float
) {
    rotate(degrees = tiltDeg, pivot = Offset(cx, cy)) {
        drawArc(
            color = color,
            startAngle = startAngle,
            sweepAngle = sweepAngle,
            useCenter = false,
            topLeft = Offset(cx - rx, cy - ry),
            size = androidx.compose.ui.geometry.Size(rx * 2f, ry * 2f),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawOrbitBead(
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float,
    tiltDeg: Float,
    angleDeg: Float,
    beadR: Float,
    glowColor: Color,
    coreColor: Color
) {
    val a = angleDeg * PI / 180.0
    val lx = rx * cos(a).toFloat()
    val ly = ry * sin(a).toFloat()
    val t = tiltDeg * PI / 180.0
    val px = cx + (lx * cos(t) - ly * sin(t)).toFloat()
    val py = cy + (lx * sin(t) + ly * cos(t)).toFloat()
    drawCircle(color = glowColor.copy(alpha = 0.30f), radius = beadR * 2.1f, center = Offset(px, py))
    drawCircle(color = coreColor, radius = beadR, center = Offset(px, py))
}
