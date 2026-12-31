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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
 * Calm-to-cosmic tap-to-cycle Hero timepiece shared by NowScreen and DeskClockScreen.
 * Default mode is [HeroMode.MUHURTA] — slow, spacious, meditative — and tapping cycles
 * cleanly through Muhurta → Choghadiya & Prahar → Kala → Ghati : Pala → Live Nimesha.
 */
@Composable
fun HeroClockContent(
    snapshot: PanchangSnapshot,
    heroMode: HeroMode,
    timeScale: TimeScale,
    language: Language,
    onCycleHeroMode: () -> Unit,
    onToggleScale: (TimeScale) -> Unit,
    onExplainTime: () -> Unit,
    compactDeskMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val p = LocalNimeshaPalette.current
    val haptic = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }

    val primarySize: TextUnit = if (compactDeskMode) 64.sp else 38.sp
    val dialSize: Dp = if (compactDeskMode) 150.dp else 166.dp

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (heroMode == HeroMode.NIMESHA && !compactDeskMode) {
            M3SegmentedToggle(
                options = listOf(
                    VedicStrings.label("puranic", language),
                    VedicStrings.label("siddhantic", language)
                ),
                selectedIndex = if (timeScale == TimeScale.PURANIC) 0 else 1,
                onSelect = { onToggleScale(if (it == 0) TimeScale.PURANIC else TimeScale.SIDDHANTIC) },
                showIcon = true,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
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
                    fadeIn(tween(240)).togetherWith(fadeOut(tween(180)))
                },
                label = "hero_mode"
            ) { mode ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    when (mode) {
                        HeroMode.MUHURTA -> {
                            val muh = snapshot.currentMuhurta
                            val muhNumber = muh.index + 1
                            val muhName = VedicStrings.muhurta(muh.nameIndex, language)
                            val arcProgress = intervalProgress(snapshot.moment, muh.start, muh.end)
                            CalmArcMeter(
                                progress = arcProgress,
                                accentColor = p.accent,
                                trackColor = p.border.copy(alpha = 0.45f),
                                size = dialSize
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "$muhNumber / 30",
                                        color = p.textPrimary,
                                        fontSize = if (compactDeskMode) 36.sp else 30.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text(
                                        text = if (muh.isDay) VedicStrings.label("day", language) else VedicStrings.label("night", language),
                                        color = p.textSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = muhName,
                                color = p.textPrimary,
                                fontSize = if (compactDeskMode) 32.sp else 28.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            CalmRemainingText(
                                target = muh.end,
                                language = language,
                                color = p.accent,
                                fontSize = 13.sp
                            )
                        }

                        HeroMode.PRAHAR_CHOGHADIYA -> {
                            val chog = snapshot.currentChoghadiya
                            val prahar = snapshot.currentPrahar
                            val cColor = qualityColor(chog.quality)
                            val chogName = VedicStrings.choghadiya(chog.nameIndex, language)
                            val praharIdxInHalf = (prahar.index % 4) + 1
                            val halfLabel = if (prahar.isDay) VedicStrings.label("day", language) else VedicStrings.label("night", language)
                            val arcProgress = intervalProgress(snapshot.moment, chog.start, chog.end)

                            CalmArcMeter(
                                progress = arcProgress,
                                accentColor = cColor,
                                trackColor = p.border.copy(alpha = 0.45f),
                                size = dialSize
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = chogName,
                                        color = cColor,
                                        fontSize = if (compactDeskMode) 30.sp else 26.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    CalmRemainingText(
                                        target = chog.end,
                                        language = language,
                                        color = p.textSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${VedicStrings.label("prahar", language)} $praharIdxInHalf / 4 · $halfLabel",
                                color = p.textPrimary,
                                fontSize = if (compactDeskMode) 22.sp else 18.sp,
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
                            val muhProgress = intervalProgress(snapshot.moment, snapshot.currentMuhurta.start, snapshot.currentMuhurta.end)
                            CalmArcMeter(
                                progress = muhProgress,
                                accentColor = p.gold,
                                trackColor = p.border.copy(alpha = 0.45f),
                                size = if (compactDeskMode) 110.dp else 134.dp
                            ) {
                                Text(
                                    text = "~96s",
                                    color = p.gold,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            LiveVedicPairDigits(
                                ahoratraSunrise = snapshot.ahoratraSunrise,
                                nextSunrise = snapshot.nextSunrise,
                                usePuranicKala = true,
                                color = p.textPrimary,
                                fontSize = if (compactDeskMode) 68.sp else 46.sp,
                                letterSpacing = 2.5.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${VedicStrings.label("muhurta", language)} : ${VedicStrings.label("kala", language)}",
                                color = p.accent,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        HeroMode.GHATI_PALA -> {
                            val ghatiProgress = (snapshot.siddhanticTime.pala.toFloat() / 60f).coerceIn(0.02f, 1f)
                            CalmArcMeter(
                                progress = ghatiProgress,
                                accentColor = p.accent,
                                trackColor = p.border.copy(alpha = 0.45f),
                                size = if (compactDeskMode) 110.dp else 134.dp
                            ) {
                                Text(
                                    text = "~24s",
                                    color = p.accent,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            LiveVedicPairDigits(
                                ahoratraSunrise = snapshot.ahoratraSunrise,
                                nextSunrise = snapshot.nextSunrise,
                                usePuranicKala = false,
                                color = p.textPrimary,
                                fontSize = if (compactDeskMode) 68.sp else 46.sp,
                                letterSpacing = 2.5.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${VedicStrings.label("ghati", language)} : ${VedicStrings.label("pala", language)}",
                                color = p.accent,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        HeroMode.NIMESHA -> {
                            if (!compactDeskMode) {
                                NimeshaClockDial(
                                    ahoratraSunriseMs = snapshot.ahoratraSunrise.toEpochMilli(),
                                    nextSunriseMs = snapshot.nextSunrise.toEpochMilli(),
                                    timeScale = timeScale,
                                    size = 166.dp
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
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onExplainTime)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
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

        Spacer(modifier = Modifier.height(10.dp))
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
                    targetValue = if (isSelected) 16.dp else 6.dp,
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
            text = "$label · $hint",
            color = p.textSecondary.copy(alpha = 0.82f),
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CalmArcMeter(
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

/** Calm minute-granularity remaining readout (updates once every ~15 s — zero frantic flicker!). */
@Composable
private fun CalmRemainingText(
    target: Instant,
    language: Language,
    color: Color,
    fontSize: TextUnit
) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val targetMs = target.toEpochMilli()

    LaunchedEffect(targetMs) {
        while (isActive) {
            val t = System.currentTimeMillis()
            nowMs = t
            if (t >= targetMs) break
            delay(15_000L)
        }
    }

    val remMin = ((targetMs - nowMs).coerceAtLeast(0L) + 59_999L) / 60_000L
    val h = remMin / 60L
    val m = remMin % 60L
    val left = CosmicStrings.leftSuffix(language)
    val label = if (h > 0L) {
        "$h ${CosmicStrings.hrWord(language)} $m ${CosmicStrings.minWord(language)} $left"
    } else {
        "$m ${CosmicStrings.minWord(language)} $left"
    }
    Text(
        text = label,
        color = color,
        fontSize = fontSize,
        fontWeight = FontWeight.Medium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

private fun intervalProgress(now: Instant, start: Instant, end: Instant): Float {
    val total = (end.toEpochMilli() - start.toEpochMilli()).coerceAtLeast(1L).toDouble()
    val elapsed = (now.toEpochMilli() - start.toEpochMilli()).coerceIn(0L, total.toLong()).toDouble()
    return (elapsed / total).toFloat()
}
