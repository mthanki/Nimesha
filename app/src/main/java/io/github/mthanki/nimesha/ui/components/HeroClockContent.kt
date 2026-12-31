package io.github.mthanki.nimesha.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.mthanki.nimesha.engine.ClockFormat
import io.github.mthanki.nimesha.engine.CosmicStrings
import io.github.mthanki.nimesha.engine.HeroMode
import io.github.mthanki.nimesha.engine.Language
import io.github.mthanki.nimesha.engine.PanchangSnapshot
import io.github.mthanki.nimesha.engine.TimeScale
import io.github.mthanki.nimesha.engine.VedicStrings
import io.github.mthanki.nimesha.ui.theme.LocalNimeshaPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.time.Instant

/**
 * Serene, fixed-height tap-to-cycle Hero timepiece shared by NowScreen and DeskClockScreen.
 * - Fixed content height prevents ANY vertical jump or card resize when cycling across all 5 views.
 * - No top segmented bar (Puranic/Siddhantic lives cleanly in Settings!).
 * - Every slow view (Muhurta, Choghadiya/Prahar, Kala, Ghati:Pala) features a live 1 Hz creeping
 *   progress arc and countdown so every mode feels calm AND visibly alive.
 * - Subtle top-right `?` button (48 dp target) opens the explainer for the active hero mode.
 */
@Composable
fun HeroClockContent(
    snapshot: PanchangSnapshot,
    heroMode: HeroMode,
    timeScale: TimeScale,
    clockFormat: ClockFormat,
    language: Language,
    onCycleHeroMode: () -> Unit,
    onExplainActiveMode: () -> Unit,
    compactDeskMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val p = LocalNimeshaPalette.current
    val haptic = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val zone = snapshot.city.zoneId

    val primarySize: TextUnit = if (compactDeskMode) 64.sp else 36.sp
    val dialSize: Dp = if (compactDeskMode) 144.dp else 156.dp
    val stageHeight: Dp = if (compactDeskMode) 236.dp else 274.dp

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Main tappable fixed-height stage (zero vertical shift between modes!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(stageHeight)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(
                        interactionSource = interaction,
                        indication = null
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onCycleHeroMode()
                    },
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = heroMode,
                    transitionSpec = {
                        fadeIn(tween(220)).togetherWith(fadeOut(tween(160)))
                    },
                    contentAlignment = Alignment.Center,
                    label = "hero_mode"
                ) { mode ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        when (mode) {
                            HeroMode.MUHURTA -> {
                                val muh = snapshot.currentMuhurta
                                val muhNumber = muh.index + 1
                                val muhName = VedicStrings.muhurta(muh.nameIndex, language)
                                LiveIntervalArc(
                                    start = muh.start,
                                    end = muh.end,
                                    accentColor = p.accent,
                                    trackColor = p.border.copy(alpha = 0.45f),
                                    size = dialSize
                                ) { remSec ->
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "$muhNumber / 30",
                                            color = p.textPrimary,
                                            fontSize = if (compactDeskMode) 34.sp else 28.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            style = TextStyle(fontFeatureSettings = "tnum")
                                        )
                                        Text(
                                            text = if (muh.isDay) VedicStrings.label("day", language) else VedicStrings.label("night", language),
                                            color = p.textSecondary,
                                            fontSize = 12.sp
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = formatMmSs(remSec),
                                            color = p.accent,
                                            fontSize = 12.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.SemiBold,
                                            style = TextStyle(fontFeatureSettings = "tnum")
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = muhName,
                                    color = p.textPrimary,
                                    fontSize = if (compactDeskMode) 30.sp else 27.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = formatRange(muh.start, muh.end, zone, clockFormat),
                                    color = p.textSecondary,
                                    fontSize = 12.5.sp,
                                    maxLines = 1
                                )
                            }

                            HeroMode.PRAHAR_CHOGHADIYA -> {
                                val chog = snapshot.currentChoghadiya
                                val prahar = snapshot.currentPrahar
                                val cColor = qualityColor(chog.quality)
                                val chogName = VedicStrings.choghadiya(chog.nameIndex, language)
                                val praharIdxInHalf = (prahar.index % 4) + 1
                                val halfLabel = if (prahar.isDay) VedicStrings.label("day", language) else VedicStrings.label("night", language)

                                LiveIntervalArc(
                                    start = chog.start,
                                    end = chog.end,
                                    accentColor = cColor,
                                    trackColor = p.border.copy(alpha = 0.45f),
                                    size = dialSize
                                ) { remSec ->
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = chogName,
                                            color = cColor,
                                            fontSize = if (compactDeskMode) 28.sp else 25.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = formatMmSsOrHm(remSec),
                                            color = p.textSecondary,
                                            fontSize = 12.sp,
                                            fontFamily = FontFamily.Monospace,
                                            style = TextStyle(fontFeatureSettings = "tnum")
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "${VedicStrings.label("prahar", language)} $praharIdxInHalf / 4 · $halfLabel",
                                    color = p.textPrimary,
                                    fontSize = if (compactDeskMode) 20.sp else 18.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = VedicStrings.prahar(prahar.index, language),
                                    color = p.textSecondary,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            HeroMode.KALA -> {
                                LiveUnitArc(
                                    ahoratraSunrise = snapshot.ahoratraSunrise,
                                    nextSunrise = snapshot.nextSunrise,
                                    unitsPerAhoratra = 900.0, // 30 * 30 Kalas (~96 s each)
                                    accentColor = p.gold,
                                    trackColor = p.border.copy(alpha = 0.45f),
                                    size = if (compactDeskMode) 118.dp else 142.dp
                                ) { remSec ->
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = formatMmSs(remSec),
                                            color = p.gold,
                                            fontSize = if (compactDeskMode) 24.sp else 26.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            style = TextStyle(fontFeatureSettings = "tnum")
                                        )
                                        Text(
                                            text = CosmicStrings.leftSuffix(language),
                                            color = p.textSecondary,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                LiveVedicPairDigits(
                                    ahoratraSunrise = snapshot.ahoratraSunrise,
                                    nextSunrise = snapshot.nextSunrise,
                                    usePuranicKala = true,
                                    color = p.textPrimary,
                                    fontSize = if (compactDeskMode) 60.sp else 44.sp,
                                    letterSpacing = 2.5.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${VedicStrings.label("muhurta", language)} : ${VedicStrings.label("kala", language)} · ~96 s / ${VedicStrings.label("kala", language)}",
                                    color = p.accent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            HeroMode.GHATI_PALA -> {
                                LiveUnitArc(
                                    ahoratraSunrise = snapshot.ahoratraSunrise,
                                    nextSunrise = snapshot.nextSunrise,
                                    unitsPerAhoratra = 3_600.0, // 60 * 60 Palas (~24 s each)
                                    accentColor = p.accent,
                                    trackColor = p.border.copy(alpha = 0.45f),
                                    size = if (compactDeskMode) 118.dp else 142.dp
                                ) { remSec ->
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "${remSec}s",
                                            color = p.accent,
                                            fontSize = if (compactDeskMode) 24.sp else 26.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            style = TextStyle(fontFeatureSettings = "tnum")
                                        )
                                        Text(
                                            text = CosmicStrings.leftSuffix(language),
                                            color = p.textSecondary,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                LiveVedicPairDigits(
                                    ahoratraSunrise = snapshot.ahoratraSunrise,
                                    nextSunrise = snapshot.nextSunrise,
                                    usePuranicKala = false,
                                    color = p.textPrimary,
                                    fontSize = if (compactDeskMode) 60.sp else 44.sp,
                                    letterSpacing = 2.5.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${VedicStrings.label("ghati", language)} : ${VedicStrings.label("pala", language)} · ~24 s / ${VedicStrings.label("pala", language)}",
                                    color = p.accent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            HeroMode.NIMESHA -> {
                                if (!compactDeskMode) {
                                    NimeshaClockDial(
                                        ahoratraSunriseMs = snapshot.ahoratraSunrise.toEpochMilli(),
                                        nextSunriseMs = snapshot.nextSunrise.toEpochMilli(),
                                        timeScale = timeScale,
                                        size = 154.dp
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                                LiveVedicDigits(
                                    ahoratraSunrise = snapshot.ahoratraSunrise,
                                    nextSunrise = snapshot.nextSunrise,
                                    timeScale = timeScale,
                                    color = p.textPrimary,
                                    fontSize = primarySize,
                                    letterSpacing = if (compactDeskMode) 3.sp else 1.5.sp
                                )
                                val unitLabels = if (timeScale == TimeScale.PURANIC) {
                                    "${VedicStrings.label("muhurta", language)} : ${VedicStrings.label("kala", language)} : ${VedicStrings.label("kashtha", language)} : ${VedicStrings.label("nimesha", language)}"
                                } else {
                                    "${VedicStrings.label("ghati", language)} : ${VedicStrings.label("pala", language)} : ${VedicStrings.label("vipala", language)}"
                                }
                                Text(
                                    text = unitLabels,
                                    color = p.accent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!compactDeskMode) {
                                    val pulsePrimary = if (timeScale == TimeScale.PURANIC) {
                                        "${VedicStrings.label("vp_source", language)} · %.1f ms / ${VedicStrings.label("nimesha", language)}".format(snapshot.puranicTime.avgNimeshaMs)
                                    } else {
                                        "${VedicStrings.label("ss_source", language)} · %.0f ms / ${VedicStrings.label("vipala", language)}".format(snapshot.siddhanticTime.ahoratraDurationMs / 216_000.0)
                                    }
                                    val counterUnit = if (timeScale == TimeScale.PURANIC) {
                                        VedicStrings.label("nimeshas_unit", language)
                                    } else {
                                        VedicStrings.label("vipalas_unit", language)
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = pulsePrimary,
                                        color = p.textSecondary,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    LiveVedicCounter(
                                        ahoratraSunrise = snapshot.ahoratraSunrise,
                                        nextSunrise = snapshot.nextSunrise,
                                        timeScale = timeScale,
                                        unitLabel = counterUnit,
                                        color = p.textSecondary.copy(alpha = 0.85f),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Subtle top-right `?` explainer icon (48dp touch target, zero conflict with dial tap!)
            if (!compactDeskMode) {
                IconButton(
                    onClick = onExplainActiveMode,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                        contentDescription = "Explain ${CosmicStrings.heroModeTitle(heroMode, language)}",
                        tint = p.textSecondary.copy(alpha = 0.72f),
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        HeroModeDots(
            selected = heroMode,
            label = CosmicStrings.heroModeTitle(heroMode, language),
            hint = CosmicStrings.heroModeHint(language),
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCycleHeroMode()
            }
        )
    }
}

@Composable
private fun HeroModeDots(
    selected: HeroMode,
    label: String,
    hint: String,
    onClick: () -> Unit
) {
    val p = LocalNimeshaPalette.current
    val idx = selected.ordinal + 1
    val total = HeroMode.entries.size
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HeroMode.entries.forEach { mode ->
                val isSelected = mode == selected
                val dotW by animateDpAsState(
                    targetValue = if (isSelected) 18.dp else 6.dp,
                    animationSpec = tween(200),
                    label = "hero_dot_w"
                )
                val dotColor by animateColorAsState(
                    targetValue = if (isSelected) p.accent else p.border,
                    animationSpec = tween(200),
                    label = "hero_dot_c"
                )
                Box(
                    modifier = Modifier
                        .size(width = dotW, height = 6.dp)
                        .background(dotColor, CircleShape)
                )
            }
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = "$idx/$total · $label · $hint",
            color = p.textSecondary.copy(alpha = 0.85f),
            fontSize = 11.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Isolated 1 Hz live arc meter for bounded intervals (Muhurta, Choghadiya).
 * Updates ONLY this leaf node — zero parent recomposition!
 */
@Composable
private fun LiveIntervalArc(
    start: Instant,
    end: Instant,
    accentColor: Color,
    trackColor: Color,
    size: Dp,
    centerContent: @Composable (remainingSec: Long) -> Unit
) {
    val startMs = start.toEpochMilli()
    val endMs = end.toEpochMilli()
    val totalMs = (endMs - startMs).coerceAtLeast(1L).toDouble()
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(startMs, endMs) {
        while (isActive) {
            val t = System.currentTimeMillis()
            nowMs = t
            if (t >= endMs) break
            delay((1_000L - (t % 1_000L)).coerceIn(120L, 1_000L))
        }
    }

    val progress = ((nowMs - startMs).coerceIn(0L, totalMs.toLong()).toDouble() / totalMs).toFloat()
    val remSec = ((endMs - nowMs).coerceAtLeast(0L) + 999L) / 1_000L

    ArcMeterFrame(progress = progress, accentColor = accentColor, trackColor = trackColor, size = size) {
        centerContent(remSec)
    }
}

/**
 * Isolated 1 Hz live arc meter for repeating Vedic sub-units (Kala ~96 s, Pala ~24 s).
 * Continuously creeps forward and counts down second-by-second so the arc is visibly alive!
 */
@Composable
private fun LiveUnitArc(
    ahoratraSunrise: Instant,
    nextSunrise: Instant,
    unitsPerAhoratra: Double,
    accentColor: Color,
    trackColor: Color,
    size: Dp,
    centerContent: @Composable (remainingSec: Long) -> Unit
) {
    val riseMs = ahoratraSunrise.toEpochMilli()
    val nextMs = nextSunrise.toEpochMilli()
    val unitMs = ((nextMs - riseMs).coerceAtLeast(1L).toDouble()) / unitsPerAhoratra
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(riseMs, nextMs, unitsPerAhoratra) {
        while (isActive) {
            val t = System.currentTimeMillis()
            nowMs = t
            delay((1_000L - (t % 1_000L)).coerceIn(120L, 1_000L))
        }
    }

    val elapsed = (nowMs - riseMs).coerceAtLeast(0L).toDouble()
    val posInUnit = elapsed % unitMs
    val progress = (posInUnit / unitMs).toFloat()
    val remSec = (((unitMs - posInUnit).coerceAtLeast(0.0) + 999.0) / 1_000.0).toLong()

    ArcMeterFrame(progress = progress, accentColor = accentColor, trackColor = trackColor, size = size) {
        centerContent(remSec)
    }
}

@Composable
private fun ArcMeterFrame(
    progress: Float,
    accentColor: Color,
    trackColor: Color,
    size: Dp,
    content: @Composable () -> Unit
) {
    val clamped = progress.coerceIn(0.015f, 1f)
    Box(
        modifier = Modifier
            .size(size)
            .drawWithCache {
                val strokeW = 7.dp.toPx()
                val pad = strokeW * 0.7f
                val arcSize = Size(this.size.width - pad * 2f, this.size.height - pad * 2f)
                val topLeft = Offset(pad, pad)
                val stroke = Stroke(width = strokeW, cap = StrokeCap.Round)
                val haloStroke = Stroke(width = strokeW * 1.9f, cap = StrokeCap.Round)
                val haloColor = accentColor.copy(alpha = 0.14f)

                onDrawBehind {
                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = stroke
                    )
                    val sweep = clamped * 360f
                    drawArc(
                        color = haloColor,
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = haloStroke
                    )
                    drawArc(
                        color = accentColor,
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = stroke
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

private fun formatMmSs(sec: Long): String {
    val s = sec.coerceAtLeast(0L)
    return "%d:%02d".format(s / 60L, s % 60L)
}

private fun formatMmSsOrHm(sec: Long): String {
    val s = sec.coerceAtLeast(0L)
    return if (s >= 3_600L) {
        "%dh %02dm".format(s / 3_600L, (s % 3_600L) / 60L)
    } else {
        "%d:%02d".format(s / 60L, s % 60L)
    }
}
