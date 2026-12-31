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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
 * Serene, anti-anxiety, fixed-height tap-to-cycle Hero timepiece shared by NowScreen & DeskClockScreen.
 * - Default view #1 ([HeroMode.MUHURTA]) shows ONLY Muhurta with calm minute-only remaining text
 *   (no racing `:ss` clock anxiety!). [HeroMode.PRAHAR_CHOGHADIYA] also uses calm minutes only.
 * - Primary focal value sits strictly on the geometric dead-center (cx, cy) of every circle
 *   via [DeadCenterArcContent] — never pushed off-center by sub-labels underneath!
 * - Zero top-right `?` clutter (NowScreen renders a calm centered bottom `? Learn about ...` row).
 */
@Composable
fun HeroClockContent(
    snapshot: PanchangSnapshot,
    heroMode: HeroMode,
    timeScale: TimeScale,
    clockFormat: ClockFormat,
    language: Language,
    onCycleHeroMode: () -> Unit,
    compactDeskMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val p = LocalNimeshaPalette.current
    val haptic = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val zone = snapshot.city.zoneId

    val primarySize: TextUnit = if (compactDeskMode) 64.sp else 36.sp
    val dialSize: Dp = if (compactDeskMode) 144.dp else 158.dp
    val stageHeight: Dp = if (compactDeskMode) 236.dp else 268.dp

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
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
                        // #1: Eternal Witness Sphere — always whole, always full (NO filling/draining, NO m/:ss!)
                        // A single soft golden sun-point glides calmly across the unchanging sky arc.
                        HeroMode.MUHURTA -> {
                            val muh = snapshot.currentMuhurta
                            val muhNumber = muh.index + 1
                            val muhName = VedicStrings.muhurta(muh.nameIndex, language)
                            val halfLabel = if (muh.isDay) VedicStrings.label("day", language) else VedicStrings.label("night", language)

                            MuhurtaWitnessSphere(
                                start = muh.start,
                                end = muh.end,
                                size = dialSize
                            ) {
                                DeadCenterArcContent(
                                    primary = "$muhNumber / 30",
                                    primaryColor = p.textPrimary,
                                    primarySize = if (compactDeskMode) 32.sp else 30.sp,
                                    bottomHint = halfLabel,
                                    bottomColor = p.textSecondary,
                                    bottomOffsetDp = 30.dp
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = muhName,
                                color = p.textPrimary,
                                fontSize = if (compactDeskMode) 30.sp else 27.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = formatRange(muh.start, muh.end, zone, clockFormat),
                                color = p.textSecondary,
                                fontSize = 12.5.sp,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }

                        // #2: Calm Choghadiya & Prahar (minutes left, ZERO :ss!)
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
                                tickEveryMs = 15_000L,
                                accentColor = cColor,
                                trackColor = p.border.copy(alpha = 0.45f),
                                size = dialSize
                            ) { remSec ->
                                val remMin = ((remSec + 59L) / 60L).coerceAtLeast(1L)
                                val sub = if (remMin >= 60L) {
                                    "${remMin / 60L}h ${remMin % 60L}m ${CosmicStrings.leftSuffix(language)}"
                                } else {
                                    "${remMin}m ${CosmicStrings.leftSuffix(language)}"
                                }
                                DeadCenterArcContent(
                                    primary = chogName,
                                    primaryColor = cColor,
                                    primarySize = if (compactDeskMode) 28.sp else 26.sp,
                                    topHint = "${VedicStrings.label("prahar", language)} $praharIdxInHalf / 4",
                                    topColor = p.textSecondary,
                                    bottomHint = sub,
                                    bottomColor = p.textSecondary
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = VedicStrings.prahar(prahar.index, language),
                                color = p.textPrimary,
                                fontSize = if (compactDeskMode) 19.sp else 17.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "$halfLabel · ${formatRange(chog.start, chog.end, zone, clockFormat)}",
                                color = p.textSecondary,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }

                        // #3: Meditative Muhurta : Kala (~96 s per Kala, live creeping arc & dead-center countdown)
                        HeroMode.KALA -> {
                            LiveUnitArc(
                                ahoratraSunrise = snapshot.ahoratraSunrise,
                                nextSunrise = snapshot.nextSunrise,
                                unitsPerAhoratra = 900.0,
                                accentColor = p.gold,
                                trackColor = p.border.copy(alpha = 0.45f),
                                size = if (compactDeskMode) 118.dp else 142.dp
                            ) { remSec ->
                                DeadCenterArcContent(
                                    primary = formatMmSs(remSec),
                                    primaryColor = p.gold,
                                    primarySize = if (compactDeskMode) 26.sp else 28.sp,
                                    bottomHint = CosmicStrings.leftSuffix(language),
                                    bottomColor = p.textSecondary,
                                    bottomOffsetDp = 28.dp
                                )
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
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // #4: Siddhantic Ghati : Pala (~24 s per Pala, live creeping arc & dead-center `17s`)
                        HeroMode.GHATI_PALA -> {
                            LiveUnitArc(
                                ahoratraSunrise = snapshot.ahoratraSunrise,
                                nextSunrise = snapshot.nextSunrise,
                                unitsPerAhoratra = 3_600.0,
                                accentColor = p.accent,
                                trackColor = p.border.copy(alpha = 0.45f),
                                size = if (compactDeskMode) 118.dp else 142.dp
                            ) { remSec ->
                                DeadCenterArcContent(
                                    primary = "${remSec}s",
                                    primaryColor = p.accent,
                                    primarySize = if (compactDeskMode) 28.sp else 30.sp,
                                    bottomHint = CosmicStrings.leftSuffix(language),
                                    bottomColor = p.textSecondary,
                                    bottomOffsetDp = 28.dp
                                )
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
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // #5: Full Live Nimesha (classic concentric bindu dial + liquid vector morphing digits!)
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
                                textAlign = TextAlign.Center,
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
                                    textAlign = TextAlign.Center,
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

/**
 * Pins [primary] to the EXACT geometric center (cx, cy) of the parent circle using [Box],
 * offsetting [topHint] and [bottomHint] symmetrically around it so a sub-label NEVER
 * shifts the focal number/word upward off-center!
 */
@Composable
private fun DeadCenterArcContent(
    primary: String,
    primaryColor: Color,
    primarySize: TextUnit,
    topHint: String? = null,
    topColor: Color = primaryColor,
    bottomHint: String? = null,
    bottomColor: Color = primaryColor,
    topOffsetDp: Dp = (-33).dp,
    bottomOffsetDp: Dp = 30.dp
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (topHint != null) {
            Text(
                text = topHint,
                color = topColor,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .padding(horizontal = 18.dp)
                    .offset(y = topOffsetDp)
            )
        }
        Text(
            text = primary,
            color = primaryColor,
            fontSize = primarySize,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Center,
            style = TextStyle(fontFeatureSettings = "tnum"),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 14.dp)
        )
        if (bottomHint != null) {
            Text(
                text = bottomHint,
                color = bottomColor,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .padding(horizontal = 18.dp)
                    .offset(y = bottomOffsetDp)
            )
        }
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
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Always-whole, always-full luminous obsidian-and-gold Sphere representing the eternal
 * witness (Atman) — NOT a filling/draining resource meter. A soft golden light point
 * glides calmly across a delicate sky arc spanning east → zenith → west over the Muhurta.
 * Pure `drawWithCache` Canvas, zero raster images, zero per-frame allocations.
 */
@Composable
private fun MuhurtaWitnessSphere(
    start: Instant,
    end: Instant,
    size: Dp,
    centerContent: @Composable () -> Unit
) {
    val p = LocalNimeshaPalette.current
    val startMs = start.toEpochMilli()
    val endMs = end.toEpochMilli()
    val totalMs = (endMs - startMs).coerceAtLeast(1L).toDouble()
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(startMs, endMs) {
        while (isActive) {
            val t = System.currentTimeMillis()
            nowMs = t
            if (t >= endMs) break
            delay(15_000L)
        }
    }

    val progress = ((nowMs - startMs).coerceIn(0L, totalMs.toLong()).toDouble() / totalMs).toFloat()

    Box(
        modifier = Modifier
            .size(size)
            .drawWithCache {
                val w = this.size.width
                val h = this.size.height
                val cx = w * 0.5f
                val cy = h * 0.5f
                val center = Offset(cx, cy)
                val r = minOf(w, h) * 0.44f

                val sphereClip = Path().apply {
                    addOval(Rect(center = center, radius = r))
                }
                val outerHalo = Brush.radialGradient(
                    colors = listOf(
                        p.gold.copy(alpha = 0.16f),
                        p.accent.copy(alpha = 0.06f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = r * 1.24f
                )
                val sphereBody = Brush.radialGradient(
                    colors = listOf(
                        p.accent.copy(alpha = 0.24f),
                        p.surfaceElevated,
                        p.background
                    ),
                    center = Offset(cx - r * 0.24f, cy - r * 0.30f),
                    radius = r * 1.48f
                )
                val bottomWarmth = Brush.radialGradient(
                    colors = listOf(
                        p.gold.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy + r * 0.72f),
                    radius = r * 0.90f
                )

                // Delicate ecliptic / sky arc arching serenely above dead-center `23 / 30`
                val p0x = cx - r * 0.78f
                val p0y = cy - r * 0.08f
                val p1x = cx
                val p1y = cy - r * 0.96f
                val p2x = cx + r * 0.78f
                val p2y = cy - r * 0.08f
                val skyArc = Path().apply {
                    moveTo(p0x, p0y)
                    quadraticTo(p1x, p1y, p2x, p2y)
                }

                val skyStroke = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
                val rimStroke = Stroke(width = 1.4.dp.toPx())
                val innerBevelStroke = Stroke(width = 0.9.dp.toPx())
                val skyColor = p.gold.copy(alpha = 0.26f)
                val rimColor = p.gold.copy(alpha = 0.56f)
                val bevelColor = p.textPrimary.copy(alpha = 0.10f)
                val sunHaloColor = p.gold.copy(alpha = 0.20f)
                val sunMidColor = p.accent.copy(alpha = 0.55f)
                val sunCoreColor = p.gold
                val sunHotColor = Color(0xFFFFF6DE)
                val haloR = 16.dp.toPx()
                val midR = 7.5.dp.toPx()
                val coreR = 3.6.dp.toPx()
                val hotR = 1.5.dp.toPx()

                onDrawBehind {
                    // Soft ambient golden aura around the always-whole orb
                    drawCircle(brush = outerHalo, radius = r * 1.24f, center = center)

                    // Solid spherical body + quiet sky arc + gently gliding sun-point (clipped to orb)
                    clipPath(sphereClip) {
                        drawCircle(brush = sphereBody, radius = r, center = center)
                        drawCircle(brush = bottomWarmth, radius = r, center = center)

                        drawPath(path = skyArc, color = skyColor, style = skyStroke)

                        // Quadratic Bezier position along east (0) → zenith (0.5) → west (1)
                        val t = progress.coerceIn(0f, 1f)
                        val inv = 1f - t
                        val sx = inv * inv * p0x + 2f * inv * t * p1x + t * t * p2x
                        val sy = inv * inv * p0y + 2f * inv * t * p1y + t * t * p2y
                        val sunPos = Offset(sx, sy)

                        drawCircle(color = sunHaloColor, radius = haloR, center = sunPos)
                        drawCircle(color = sunMidColor, radius = midR, center = sunPos)
                        drawCircle(color = sunCoreColor, radius = coreR, center = sunPos)
                        drawCircle(color = sunHotColor, radius = hotR, center = sunPos)

                        // Subtle inner glass edge sheen
                        drawCircle(color = bevelColor, radius = r - 1.5.dp.toPx(), center = center, style = innerBevelStroke)
                    }

                    // Complete, unbroken warm-gold outer rim (always whole!)
                    drawCircle(color = rimColor, radius = r, center = center, style = rimStroke)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        centerContent()
    }
}

@Composable
private fun LiveIntervalArc(
    start: Instant,
    end: Instant,
    tickEveryMs: Long = 1_000L,
    accentColor: Color,
    trackColor: Color,
    size: Dp,
    centerContent: @Composable (remainingSec: Long) -> Unit
) {
    val startMs = start.toEpochMilli()
    val endMs = end.toEpochMilli()
    val totalMs = (endMs - startMs).coerceAtLeast(1L).toDouble()
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(startMs, endMs, tickEveryMs) {
        while (isActive) {
            val t = System.currentTimeMillis()
            nowMs = t
            if (t >= endMs) break
            val rem = endMs - t
            delay(minOf(tickEveryMs, rem + 50L).coerceAtLeast(250L))
        }
    }

    val progress = ((nowMs - startMs).coerceIn(0L, totalMs.toLong()).toDouble() / totalMs).toFloat()
    val remSec = ((endMs - nowMs).coerceAtLeast(0L) + 999L) / 1_000L

    ArcMeterFrame(progress = progress, accentColor = accentColor, trackColor = trackColor, size = size) {
        centerContent(remSec)
    }
}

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
