package io.github.mthanki.nimesha.ui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.mthanki.nimesha.engine.TimeScale
import io.github.mthanki.nimesha.engine.VedicTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.time.Instant

private val DigitMorphEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

/**
 * Isolated leaf composable for the numeric Vedic clock readout.
 * - Renders each digit (0–9) as a crisp, bold, zero-allocation vector stroke path.
 * - Morphs ONLY the individual digit that actually changed (e.g., on 07 → 08, `0` stays
 *   rock-steady while ONLY `7` organically bends into `8`!).
 * - Fast Nimesha / Vipala ones-digit morphs in 148 ms (settles ~65 ms inside the ~213 ms beat);
 *   slower digits glide in 210 ms; steady digits consume ZERO animation frames.
 * - Colons are drawn as matching geometric dots so alignment & weight stay pixel-perfect
 *   across both NowScreen and DeskClockScreen (including Red Night Mode).
 */
@Composable
fun LiveVedicDigits(
    ahoratraSunrise: Instant,
    nextSunrise: Instant,
    timeScale: TimeScale,
    color: Color,
    fontSize: TextUnit,
    letterSpacing: TextUnit = 1.5.sp,
    modifier: Modifier = Modifier
) {
    val riseMs = ahoratraSunrise.toEpochMilli()
    val nextMs = nextSunrise.toEpochMilli()
    val durationMs = (nextMs - riseMs).coerceAtLeast(1L)
    val unitMs = if (timeScale == TimeScale.PURANIC) {
        durationMs.toDouble() / VedicTime.NIMESHAS_PER_AHORATRA.toDouble()
    } else {
        durationMs.toDouble() / VedicTime.VIPALAS_PER_AHORATRA.toDouble()
    }

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(riseMs, nextMs, timeScale) {
        while (isActive) {
            val t = System.currentTimeMillis()
            nowMs = t
            val elapsed = (t - riseMs).coerceAtLeast(0L).toDouble()
            val remMs = (unitMs - (elapsed % unitMs)).toLong().coerceIn(20L, 450L)
            delay(remMs + 2L)
        }
    }

    val density = LocalDensity.current
    val glyphHeight: Dp = with(density) { (fontSize * 0.86f).toDp() }
    val glyphWidth: Dp = glyphHeight * 0.68f
    val strokeWidthDp: Dp = glyphHeight * 0.132f
    val colonWidth: Dp = glyphHeight * 0.25f
    val digitGap: Dp = with(density) {
        (letterSpacing.toDp() * 0.9f).coerceAtLeast(1.dp)
    }

    val description = if (timeScale == TimeScale.PURANIC) {
        val p = VedicTime.toPuranic(Instant.ofEpochMilli(nowMs), ahoratraSunrise, nextSunrise)
        "%02d:%02d:%02d:%02d".format(p.muhurta, p.kala, p.kashtha, p.nimesha)
    } else {
        val s = VedicTime.toSiddhantic(Instant.ofEpochMilli(nowMs), ahoratraSunrise, nextSunrise)
        "%02d:%02d:%02d".format(s.ghati, s.pala, s.vipala)
    }

    Row(
        modifier = modifier.semantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (timeScale == TimeScale.PURANIC) {
            val p = VedicTime.toPuranic(Instant.ofEpochMilli(nowMs), ahoratraSunrise, nextSunrise)
            MorphingPair(p.muhurta, color, glyphWidth, glyphHeight, strokeWidthDp, digitGap, 210)
            MorphingColon(color, colonWidth, glyphHeight, strokeWidthDp)
            MorphingPair(p.kala, color, glyphWidth, glyphHeight, strokeWidthDp, digitGap, 210)
            MorphingColon(color, colonWidth, glyphHeight, strokeWidthDp)
            MorphingPair(p.kashtha, color, glyphWidth, glyphHeight, strokeWidthDp, digitGap, 210)
            MorphingColon(color, colonWidth, glyphHeight, strokeWidthDp)
            MorphingPair(p.nimesha, color, glyphWidth, glyphHeight, strokeWidthDp, digitGap, 148, tensMorphMs = 200)
        } else {
            val s = VedicTime.toSiddhantic(Instant.ofEpochMilli(nowMs), ahoratraSunrise, nextSunrise)
            MorphingPair(s.ghati, color, glyphWidth, glyphHeight, strokeWidthDp, digitGap, 210)
            MorphingColon(color, colonWidth, glyphHeight, strokeWidthDp)
            MorphingPair(s.pala, color, glyphWidth, glyphHeight, strokeWidthDp, digitGap, 210)
            MorphingColon(color, colonWidth, glyphHeight, strokeWidthDp)
            MorphingPair(s.vipala, color, glyphWidth, glyphHeight, strokeWidthDp, digitGap, 175, tensMorphMs = 210)
        }
    }
}

@Composable
private fun MorphingPair(
    value: Int,
    color: Color,
    digitWidth: Dp,
    digitHeight: Dp,
    strokeWidth: Dp,
    gap: Dp,
    onesMorphMs: Int,
    tensMorphMs: Int = onesMorphMs
) {
    val clamped = value.coerceIn(0, 99)
    Row(verticalAlignment = Alignment.CenterVertically) {
        MorphingDigit(
            digit = clamped / 10,
            color = color,
            width = digitWidth,
            height = digitHeight,
            strokeWidth = strokeWidth,
            morphDurationMs = tensMorphMs
        )
        Spacer(modifier = Modifier.width(gap))
        MorphingDigit(
            digit = clamped % 10,
            color = color,
            width = digitWidth,
            height = digitHeight,
            strokeWidth = strokeWidth,
            morphDurationMs = onesMorphMs
        )
    }
}

@Composable
private fun MorphingDigit(
    digit: Int,
    color: Color,
    width: Dp,
    height: Dp,
    strokeWidth: Dp,
    morphDurationMs: Int
) {
    val clamped = digit.coerceIn(0, 9)
    val fromDigitState = remember { mutableIntStateOf(clamped) }
    val toDigitState = remember { mutableIntStateOf(clamped) }
    val progressState = remember { mutableFloatStateOf(1f) }
    val scratchBuf = remember { FloatArray(MorphingDigitGeometry.POINT_COUNT * 2) }
    val snapFromBuf = remember { FloatArray(MorphingDigitGeometry.POINT_COUNT * 2) }
    val useSnapFrom = remember { booleanArrayOf(false) }

    LaunchedEffect(clamped) {
        if (clamped == toDigitState.intValue && progressState.floatValue >= 1f) return@LaunchedEffect
        // If interrupted mid-morph, capture the live blended pose so there is zero jump!
        val currentP = progressState.floatValue
        if (currentP < 1f) {
            val fPts = if (useSnapFrom[0]) snapFromBuf else MorphingDigitGeometry.points(fromDigitState.intValue)
            val tPts = MorphingDigitGeometry.points(toDigitState.intValue)
            MorphingDigitGeometry.lerpInto(fPts, tPts, DigitMorphEasing.transform(currentP), snapFromBuf)
            useSnapFrom[0] = true
        } else {
            fromDigitState.intValue = toDigitState.intValue
            useSnapFrom[0] = false
        }
        toDigitState.intValue = clamped
        progressState.floatValue = 0f

        val durationNs = morphDurationMs * 1_000_000L
        var startNs = 0L
        while (true) {
            val done = withFrameNanos { frameNs ->
                if (startNs == 0L) startNs = frameNs
                val p = ((frameNs - startNs).toFloat() / durationNs.toFloat()).coerceIn(0f, 1f)
                progressState.floatValue = p
                p >= 1f
            }
            if (done) break
        }
    }

    Spacer(
        modifier = Modifier
            .size(width = width, height = height)
            .drawWithCache {
                val w = this.size.width
                val h = this.size.height
                val stroke = Stroke(
                    width = strokeWidth.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
                val path = Path()

                onDrawBehind {
                    val p = progressState.floatValue
                    val pts = if (p >= 1f) {
                        MorphingDigitGeometry.points(toDigitState.intValue)
                    } else {
                        val eased = DigitMorphEasing.transform(p)
                        val fromPts = if (useSnapFrom[0]) snapFromBuf else MorphingDigitGeometry.points(fromDigitState.intValue)
                        val toPts = MorphingDigitGeometry.points(toDigitState.intValue)
                        MorphingDigitGeometry.lerpInto(fromPts, toPts, eased, scratchBuf)
                        scratchBuf
                    }

                    path.reset()
                    path.moveTo(pts[0] * w, pts[1] * h)
                    var idx = 2
                    while (idx < pts.size) {
                        path.lineTo(pts[idx] * w, pts[idx + 1] * h)
                        idx += 2
                    }
                    drawPath(path = path, color = color, style = stroke)
                }
            }
    )
}

@Composable
private fun MorphingColon(
    color: Color,
    width: Dp,
    height: Dp,
    strokeWidth: Dp
) {
    Spacer(
        modifier = Modifier
            .size(width = width, height = height)
            .drawWithCache {
                val cx = this.size.width * 0.5f
                val r = strokeWidth.toPx() * 0.56f
                val topDot = Offset(cx, this.size.height * 0.34f)
                val botDot = Offset(cx, this.size.height * 0.66f)
                onDrawBehind {
                    drawCircle(color = color, radius = r, center = topDot)
                    drawCircle(color = color, radius = r, center = botDot)
                }
            }
    )
}

/**
 * Serene 2-pair morphing readout for slow meditative Hero views:
 * - [usePuranicKala] = true  → `Muhurta : Kala` (shifts gently every ~96 s)
 * - [usePuranicKala] = false → `Ghati : Pala` (shifts gently every ~24 s)
 */
@Composable
fun LiveVedicPairDigits(
    ahoratraSunrise: Instant,
    nextSunrise: Instant,
    usePuranicKala: Boolean,
    color: Color,
    fontSize: TextUnit,
    letterSpacing: TextUnit = 2.sp,
    modifier: Modifier = Modifier
) {
    val riseMs = ahoratraSunrise.toEpochMilli()
    val nextMs = nextSunrise.toEpochMilli()
    val durationMs = (nextMs - riseMs).coerceAtLeast(1L)
    val stepMs = if (usePuranicKala) {
        durationMs.toDouble() / 900.0   // 30 * 30 Kalas (~96 s)
    } else {
        durationMs.toDouble() / 3_600.0 // 60 * 60 Palas (~24 s)
    }

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(riseMs, nextMs, usePuranicKala) {
        while (isActive) {
            val t = System.currentTimeMillis()
            nowMs = t
            val elapsed = (t - riseMs).coerceAtLeast(0L).toDouble()
            val remMs = (stepMs - (elapsed % stepMs)).toLong().coerceIn(500L, 100_000L)
            delay(remMs + 50L)
        }
    }

    val density = LocalDensity.current
    val glyphHeight: Dp = with(density) { (fontSize * 0.86f).toDp() }
    val glyphWidth: Dp = glyphHeight * 0.68f
    val strokeWidthDp: Dp = glyphHeight * 0.132f
    val colonWidth: Dp = glyphHeight * 0.25f
    val digitGap: Dp = with(density) { (letterSpacing.toDp() * 0.9f).coerceAtLeast(1.5.dp) }

    val (first, second) = if (usePuranicKala) {
        val p = VedicTime.toPuranic(Instant.ofEpochMilli(nowMs), ahoratraSunrise, nextSunrise)
        p.muhurta to p.kala
    } else {
        val s = VedicTime.toSiddhantic(Instant.ofEpochMilli(nowMs), ahoratraSunrise, nextSunrise)
        s.ghati to s.pala
    }

    Row(
        modifier = modifier.semantics { contentDescription = "%02d:%02d".format(first, second) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        MorphingPair(first, color, glyphWidth, glyphHeight, strokeWidthDp, digitGap, 240)
        MorphingColon(color, colonWidth, glyphHeight, strokeWidthDp)
        MorphingPair(second, color, glyphWidth, glyphHeight, strokeWidthDp, digitGap, 240)
    }
}

/**
 * Isolated leaf composable for the total Nimeshas / Vipalas counter line.
 */
@Composable
fun LiveVedicCounter(
    ahoratraSunrise: Instant,
    nextSunrise: Instant,
    timeScale: TimeScale,
    unitLabel: String,
    color: Color,
    fontSize: TextUnit = 12.sp,
    modifier: Modifier = Modifier
) {
    val riseMs = ahoratraSunrise.toEpochMilli()
    val nextMs = nextSunrise.toEpochMilli()
    val durationMs = (nextMs - riseMs).coerceAtLeast(1L)
    val unitMs = if (timeScale == TimeScale.PURANIC) {
        durationMs.toDouble() / VedicTime.NIMESHAS_PER_AHORATRA.toDouble()
    } else {
        durationMs.toDouble() / VedicTime.VIPALAS_PER_AHORATRA.toDouble()
    }

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(riseMs, nextMs, timeScale) {
        while (isActive) {
            val t = System.currentTimeMillis()
            nowMs = t
            val elapsed = (t - riseMs).coerceAtLeast(0L).toDouble()
            val remMs = (unitMs - (elapsed % unitMs)).toLong().coerceIn(20L, 450L)
            delay(remMs + 2L)
        }
    }

    val text = if (timeScale == TimeScale.PURANIC) {
        "%,d / 405,000 %s".format(
            VedicTime.toPuranic(Instant.ofEpochMilli(nowMs), ahoratraSunrise, nextSunrise).totalNimeshas,
            unitLabel
        )
    } else {
        "%,d / 216,000 %s".format(
            VedicTime.toSiddhantic(Instant.ofEpochMilli(nowMs), ahoratraSunrise, nextSunrise).totalVipalas,
            unitLabel
        )
    }

    Text(
        text = text,
        color = color,
        fontSize = fontSize,
        fontFamily = FontFamily.Monospace,
        style = TextStyle(fontFeatureSettings = "tnum"),
        maxLines = 1,
        modifier = modifier
    )
}

/**
 * Isolated 1 Hz countdown leaf — ticks strictly inside this single Text node.
 */
@Composable
fun LiveCountdownText(
    target: Instant,
    color: Color,
    fontSize: TextUnit = 12.sp,
    modifier: Modifier = Modifier
) {
    val targetMs = target.toEpochMilli()
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(targetMs) {
        while (isActive) {
            val t = System.currentTimeMillis()
            nowMs = t
            if (t >= targetMs) break
            val nextSecDelay = (1_000L - (t % 1_000L)).coerceIn(100L, 1_000L)
            delay(nextSecDelay)
        }
    }

    Text(
        text = formatDurationShort(Instant.ofEpochMilli(nowMs), target),
        color = color,
        fontSize = fontSize,
        fontFamily = FontFamily.Monospace,
        style = TextStyle(fontFeatureSettings = "tnum"),
        maxLines = 1,
        modifier = modifier
    )
}
