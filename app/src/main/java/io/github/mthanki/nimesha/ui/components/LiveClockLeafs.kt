package io.github.mthanki.nimesha.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import io.github.mthanki.nimesha.engine.TimeScale
import io.github.mthanki.nimesha.engine.VedicTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.time.Instant

/**
 * Isolated leaf composable for the numeric Vedic clock readout.
 * - Uses tabular figures (`tnum`) so digit width NEVER jitters.
 * - Animates ONLY the individual pair of digits that actually changed with a snappy
 *   GPU-friendly vertical roll (115 ms, clip=false to keep fast), while sleeping right
 *   until the next Nimesha (~213 ms) or Vipala (~400 ms) boundary — zero leak to parent!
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

    val digitStyle = remember(color, fontSize, letterSpacing) {
        TextStyle(
            color = color,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = letterSpacing,
            fontFeatureSettings = "tnum"
        )
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (timeScale == TimeScale.PURANIC) {
            val p = VedicTime.toPuranic(Instant.ofEpochMilli(nowMs), ahoratraSunrise, nextSunrise)
            RollingPair(p.muhurta, digitStyle)
            Text(":", style = digitStyle)
            RollingPair(p.kala, digitStyle)
            Text(":", style = digitStyle)
            RollingPair(p.kashtha, digitStyle)
            Text(":", style = digitStyle)
            RollingPair(p.nimesha, digitStyle)
        } else {
            val s = VedicTime.toSiddhantic(Instant.ofEpochMilli(nowMs), ahoratraSunrise, nextSunrise)
            RollingPair(s.ghati, digitStyle)
            Text(":", style = digitStyle)
            RollingPair(s.pala, digitStyle)
            Text(":", style = digitStyle)
            RollingPair(s.vipala, digitStyle)
        }
    }
}

@Composable
private fun RollingPair(value: Int, style: TextStyle) {
    AnimatedContent(
        targetState = value,
        transitionSpec = {
            (slideInVertically(animationSpec = tween(115, easing = FastOutSlowInEasing)) { it / 2 } +
                fadeIn(animationSpec = tween(95)))
                .togetherWith(
                    slideOutVertically(animationSpec = tween(115, easing = FastOutSlowInEasing)) { -it / 2 } +
                        fadeOut(animationSpec = tween(85))
                )
                .using(SizeTransform(clip = false))
        },
        label = "vedic_pair"
    ) { v ->
        Text(
            text = "%02d".format(v),
            style = style,
            maxLines = 1
        )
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
