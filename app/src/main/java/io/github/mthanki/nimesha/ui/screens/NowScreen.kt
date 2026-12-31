package io.github.mthanki.nimesha.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.ScreenRotation
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.mthanki.nimesha.data.UserPreferences
import io.github.mthanki.nimesha.engine.EkadashiTradition
import io.github.mthanki.nimesha.engine.MaasSystem
import io.github.mthanki.nimesha.engine.PanchangSnapshot
import io.github.mthanki.nimesha.engine.SamvatSystem
import io.github.mthanki.nimesha.engine.TimeScale
import io.github.mthanki.nimesha.engine.VedicStrings
import io.github.mthanki.nimesha.engine.VratType
import io.github.mthanki.nimesha.ui.components.KeyValueRow
import io.github.mthanki.nimesha.ui.components.NimeshaCard
import io.github.mthanki.nimesha.ui.components.NimeshaClockDial
import io.github.mthanki.nimesha.ui.components.PillChip
import io.github.mthanki.nimesha.ui.components.SectionHeader
import io.github.mthanki.nimesha.ui.components.formatDurationShort
import io.github.mthanki.nimesha.ui.components.formatTime
import io.github.mthanki.nimesha.ui.components.qualityColor
import io.github.mthanki.nimesha.ui.theme.LocalNimeshaPalette

@Composable
fun NowScreen(
    snapshot: PanchangSnapshot,
    prefs: UserPreferences,
    onToggleScale: (TimeScale) -> Unit,
    onCycleLanguage: () -> Unit,
    onOpenCityPicker: () -> Unit,
    onOpenDeskClock: () -> Unit,
    onToggleRedNight: () -> Unit
) {
    val p = LocalNimeshaPalette.current
    val lang = prefs.panchang.language
    val scale = prefs.panchang.timeScale
    val zone = snapshot.city.zoneId

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(p.background),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header row: Brand + City + quick Lang + Red Night + Desk Clock
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = VedicStrings.label("app_name", lang),
                        color = p.textPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clickable(onClick = onOpenCityPicker)
                            .padding(top = 1.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = "City",
                            tint = p.accent,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = snapshot.city.name,
                            color = p.textSecondary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PillChip(
                        text = lang.badge,
                        selected = true,
                        onClick = onCycleLanguage
                    )
                    IconButton(
                        onClick = onToggleRedNight,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Bedtime,
                            contentDescription = "Red Night Mode",
                            tint = if (prefs.redNightMode) p.accent else p.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onOpenDeskClock,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ScreenRotation,
                            contentDescription = "Desk Clock",
                            tint = p.accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Hero Clock Card
        item {
            NimeshaCard(accentBorder = true) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PillChip(
                            text = VedicStrings.label("puranic", lang),
                            selected = scale == TimeScale.PURANIC,
                            onClick = { onToggleScale(TimeScale.PURANIC) }
                        )
                        PillChip(
                            text = VedicStrings.label("siddhantic", lang),
                            selected = scale == TimeScale.SIDDHANTIC,
                            onClick = { onToggleScale(TimeScale.SIDDHANTIC) }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    NimeshaClockDial(
                        snapshot = snapshot,
                        timeScale = scale,
                        size = 168.dp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    val clockText = if (scale == TimeScale.PURANIC) {
                        snapshot.puranicTime.displayFormatted
                    } else {
                        snapshot.siddhanticTime.displayFormatted
                    }
                    Text(
                        text = clockText,
                        color = p.textPrimary,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.5.sp,
                        maxLines = 1
                    )

                    val unitLabels = if (scale == TimeScale.PURANIC) {
                        "${VedicStrings.label("muhurta", lang)} : ${VedicStrings.label("kala", lang)} : ${VedicStrings.label("kashtha", lang)} : ${VedicStrings.label("nimesha", lang)}"
                    } else {
                        "${VedicStrings.label("ghati", lang)} : ${VedicStrings.label("pala", lang)} : ${VedicStrings.label("vipala", lang)}"
                    }
                    Text(
                        text = unitLabels,
                        color = p.accent,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    val pulsePrimary = if (scale == TimeScale.PURANIC) {
                        "${VedicStrings.label("vp_source", lang)} · %.1f ms / ${VedicStrings.label("nimesha", lang)}".format(snapshot.puranicTime.avgNimeshaMs)
                    } else {
                        "${VedicStrings.label("ss_source", lang)} · %.0f ms / ${VedicStrings.label("vipala", lang)}".format(snapshot.siddhanticTime.ahoratraDurationMs / 216_000.0)
                    }
                    val pulseCounter = if (scale == TimeScale.PURANIC) {
                        "%,d / 405,000 ${VedicStrings.label("nimeshas_unit", lang)}".format(snapshot.puranicTime.totalNimeshas)
                    } else {
                        "%,d / 216,000 ${VedicStrings.label("vipalas_unit", lang)}".format(snapshot.siddhanticTime.totalVipalas)
                    }
                    Text(
                        text = pulsePrimary,
                        color = p.textSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = pulseCounter,
                        color = p.textSecondary.copy(alpha = 0.85f),
                        fontSize = 10.5.sp,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = p.border)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "↑ ${VedicStrings.label("sunrise", lang)} ${formatTime(snapshot.ahoratraSunrise, zone)}",
                            color = p.gold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = if (snapshot.isDaytime) VedicStrings.label("day", lang) else VedicStrings.label("night", lang),
                            color = p.textSecondary,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "↓ ${VedicStrings.label("sunset", lang)} ${formatTime(snapshot.ahoratraSunset, zone)}",
                            color = p.vermilion,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    if (snapshot.vedicDate != snapshot.civilDate) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${VedicStrings.label("pre_sunrise_prefix", lang)} ${snapshot.vedicDate} (${VedicStrings.vara(snapshot.varaIndex, lang)})",
                            color = p.gold,
                            fontSize = 10.5.sp,
                            maxLines = 2
                        )
                    }
                }
            }
        }

        // Active Muhurta & Choghadiya compact duo
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = p.surface,
                    border = BorderStroke(1.dp, p.border)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = VedicStrings.label("muhurta", lang).uppercase(),
                            color = p.accent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.7.sp
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = VedicStrings.muhurta(snapshot.currentMuhurta.nameIndex, lang),
                            color = p.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${formatTime(snapshot.currentMuhurta.start, zone)}–${formatTime(snapshot.currentMuhurta.end, zone)} · ${formatDurationShort(snapshot.moment, snapshot.currentMuhurta.end)}",
                            color = p.textSecondary,
                            fontSize = 10.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                val cColor = qualityColor(snapshot.currentChoghadiya.quality)
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = p.surface,
                    border = BorderStroke(1.dp, cColor.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .background(cColor, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = VedicStrings.label("choghadiya", lang).uppercase(),
                                color = cColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.7.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = VedicStrings.choghadiya(snapshot.currentChoghadiya.nameIndex, lang),
                            color = cColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${formatTime(snapshot.currentChoghadiya.start, zone)}–${formatTime(snapshot.currentChoghadiya.end, zone)} · ${formatDurationShort(snapshot.moment, snapshot.currentChoghadiya.end)}",
                            color = p.textSecondary,
                            fontSize = 10.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Samvat & Calendar Era Card
        item {
            val samvatLabel = if (prefs.panchang.samvatSystem == SamvatSystem.KARTIKADI) {
                VedicStrings.label("kartikadi", lang)
            } else {
                VedicStrings.label("chaitradi", lang)
            }
            val maasLabel = if (prefs.panchang.maasSystem == MaasSystem.AMANTA) {
                VedicStrings.label("amanta", lang)
            } else {
                VedicStrings.label("purnimanta", lang)
            }
            NimeshaCard {
                SectionHeader(
                    title = VedicStrings.label("era_header", lang),
                    trailing = "$samvatLabel · $maasLabel"
                )
                val maasName = VedicStrings.maas(
                    snapshot.displayMaasIndex(prefs.panchang.maasSystem),
                    snapshot.isAdhikMaas,
                    lang
                )
                KeyValueRow(
                    label = VedicStrings.label("vikram_samvat", lang),
                    value = "${snapshot.displayVikramSamvat(prefs.panchang.samvatSystem)}",
                    sub = VedicStrings.samvatsara(snapshot.samvatsaraIndex, lang)
                )
                KeyValueRow(
                    label = VedicStrings.label("shaka_samvat", lang),
                    value = "${snapshot.shakaSamvat}"
                )
                KeyValueRow(
                    label = VedicStrings.label("maas", lang),
                    value = maasName,
                    valueColor = if (snapshot.isAdhikMaas) p.gold else p.textPrimary,
                    sub = VedicStrings.paksha(snapshot.tithi.paksha, lang)
                )
                KeyValueRow(
                    label = "${VedicStrings.label("ayana", lang)} · ${VedicStrings.label("ritu", lang)}",
                    value = "${VedicStrings.ayana(snapshot.ayanaIndex, lang)} · ${VedicStrings.ritu(snapshot.rituIndex, lang)}"
                )
            }
        }

        // Core Panchang Elements Card
        item {
            val until = VedicStrings.label("until", lang)
            NimeshaCard {
                SectionHeader(title = VedicStrings.label("panchang", lang), trailing = snapshot.vedicDate.toString())
                KeyValueRow(
                    label = VedicStrings.label("tithi", lang),
                    value = VedicStrings.tithiShort(snapshot.tithi, lang),
                    sub = "$until ${formatTime(snapshot.tithi.end, zone)}"
                )
                KeyValueRow(
                    label = VedicStrings.label("vara", lang),
                    value = VedicStrings.vara(snapshot.varaIndex, lang)
                )
                KeyValueRow(
                    label = VedicStrings.label("nakshatra", lang),
                    value = "${VedicStrings.nakshatra(snapshot.nakshatra.index, lang)} (${VedicStrings.label("pada", lang)} ${snapshot.nakshatra.pada})",
                    sub = "$until ${formatTime(snapshot.nakshatra.end, zone)}"
                )
                KeyValueRow(
                    label = VedicStrings.label("yoga", lang),
                    value = VedicStrings.yoga(snapshot.yogaIndex, lang),
                    sub = "$until ${formatTime(snapshot.yogaEnd, zone)}"
                )
                KeyValueRow(
                    label = VedicStrings.label("karana", lang),
                    value = VedicStrings.karana(snapshot.karanaNameIndex, lang),
                    sub = "$until ${formatTime(snapshot.karanaEnd, zone)}"
                )
                KeyValueRow(
                    label = VedicStrings.label("rashi_sun_moon", lang),
                    value = "${VedicStrings.rashi(snapshot.solarRashiIndex, lang)} / ${VedicStrings.rashi(snapshot.lunarRashiIndex, lang)}"
                )
                KeyValueRow(
                    label = VedicStrings.label("hora", lang),
                    value = VedicStrings.hora(snapshot.currentHora.nameIndex, lang)
                )
                KeyValueRow(
                    label = VedicStrings.label("prahar", lang),
                    value = VedicStrings.prahar(snapshot.currentPrahar.index, lang)
                )
            }
        }

        // Sacred & Caution Windows
        item {
            NimeshaCard {
                SectionHeader(title = VedicStrings.label("sacred_windows", lang))
                KeyValueRow(
                    label = VedicStrings.label("brahma_muhurta", lang),
                    value = "${formatTime(snapshot.brahmaMuhurta.start, zone)}–${formatTime(snapshot.brahmaMuhurta.end, zone)}",
                    valueColor = p.auspicious,
                    dotColor = p.auspicious
                )
                KeyValueRow(
                    label = VedicStrings.label("abhijit_muhurta", lang),
                    value = "${formatTime(snapshot.abhijitMuhurta.start, zone)}–${formatTime(snapshot.abhijitMuhurta.end, zone)}",
                    valueColor = p.gold,
                    dotColor = p.gold
                )
                KeyValueRow(
                    label = VedicStrings.label("rahu_kaal", lang),
                    value = "${formatTime(snapshot.rahuKaal.start, zone)}–${formatTime(snapshot.rahuKaal.end, zone)}",
                    valueColor = p.caution,
                    dotColor = p.caution
                )
                KeyValueRow(
                    label = VedicStrings.label("yamaganda", lang),
                    value = "${formatTime(snapshot.yamaganda.start, zone)}–${formatTime(snapshot.yamaganda.end, zone)}",
                    dotColor = p.caution.copy(alpha = 0.7f)
                )
                KeyValueRow(
                    label = VedicStrings.label("gulika", lang),
                    value = "${formatTime(snapshot.gulika.start, zone)}–${formatTime(snapshot.gulika.end, zone)}",
                    dotColor = p.neutral
                )
            }
        }

        // Vrat & Observances Card
        item {
            val trad = if (prefs.panchang.ekadashiTradition == EkadashiTradition.SMARTA) {
                VedicStrings.label("smarta", lang)
            } else {
                VedicStrings.label("vaishnava", lang)
            }
            NimeshaCard {
                SectionHeader(title = VedicStrings.label("vrat_today", lang), trailing = trad)
                if (snapshot.vratMarkers.isEmpty()) {
                    Text(
                        text = VedicStrings.label("no_vrat", lang),
                        color = p.textSecondary,
                        fontSize = 12.5.sp
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        snapshot.vratMarkers.forEach { m ->
                            val badgeColor = when (m.type) {
                                VratType.EKADASHI -> p.accent
                                VratType.PURNIMA -> p.gold
                                VratType.AMAVASYA -> p.neutral
                                VratType.PRADOSH -> p.auspicious
                                VratType.SANKASHTI -> p.vermilion
                                VratType.FESTIVAL -> p.gold
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(badgeColor, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = VedicStrings.vratTitle(m.titleKey, lang),
                                        color = p.textPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    if (!m.subtitle.isNullOrBlank()) {
                                        Text(
                                            text = m.subtitle,
                                            color = p.textSecondary,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Honest Widget Battery Note
        item {
            NimeshaCard {
                SectionHeader(title = VedicStrings.label("widget_note_title", lang))
                Text(
                    text = VedicStrings.label("widget_note_body", lang),
                    color = p.textSecondary,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp
                )
            }
        }
    }
}
