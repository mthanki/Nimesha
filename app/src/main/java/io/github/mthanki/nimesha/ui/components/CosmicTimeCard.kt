package io.github.mthanki.nimesha.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.mthanki.nimesha.engine.ClockFormat
import io.github.mthanki.nimesha.engine.CosmicMeanings
import io.github.mthanki.nimesha.engine.CosmicStrings
import io.github.mthanki.nimesha.engine.CosmicTime
import io.github.mthanki.nimesha.engine.Language
import io.github.mthanki.nimesha.engine.PanchangSnapshot
import io.github.mthanki.nimesha.ui.theme.LocalNimeshaPalette

@Composable
fun CosmicTimeCard(
    snapshot: PanchangSnapshot,
    language: Language,
    clockFormat: ClockFormat,
    onOpenCosmicGuide: () -> Unit,
    onExplain: (ExplainerTarget) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalNimeshaPalette.current
    val cosmic = remember(snapshot.shakaSamvat) { CosmicTime.fromSnapshot(snapshot) }
    val brahmaClock = cosmic.brahmaClockFormatted(clockFormat)
    val manvName = CosmicStrings.manvantaraName(cosmic.manvantaraId, language)
    val activeManv = cosmic.manvantaras.first { it.number == cosmic.manvantaraNumber }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        color = p.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, p.gold.copy(alpha = 0.28f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = CosmicStrings.label("cosmic_time", language).uppercase(),
                    color = p.gold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.85.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onExplain(ExplainerTarget.Term(CosmicMeanings.mahakalpa(language))) }
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = p.gold.copy(alpha = 0.16f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onExplain(ExplainerTarget.Term(CosmicMeanings.parardha(cosmic.isSecondParardha, language))) }
                ) {
                    Text(
                        text = brahmaClock,
                        color = p.gold,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = CosmicStrings.label("kalpa_name", language),
                color = p.textPrimary,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onExplain(ExplainerTarget.Term(CosmicMeanings.shwetavarahaKalpa(language))) }
                    .padding(vertical = 2.dp)
            )
            Text(
                text = "$manvName ${CosmicStrings.label("manvantara_short", language)} (${cosmic.manvantaraNumber}/14) · ${CosmicStrings.label("mahayuga_short", language)} ${cosmic.mahayugaNumber}/71",
                color = p.textSecondary,
                fontSize = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onExplain(ExplainerTarget.Term(CosmicMeanings.manvantara(activeManv, language))) }
                    .padding(vertical = 2.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Kali Yuga
            CosmicProgressBar(
                title = "${CosmicStrings.yugaName(cosmic.yuga, language)} (${CosmicTime.formatNumber(cosmic.kaliCompletedYears)} ${CosmicStrings.label("yrs_elapsed", language)})",
                trailing = "${CosmicTime.formatNumber(cosmic.kaliRemainingYears)} ${CosmicStrings.label("yrs_left", language)}",
                fraction = cosmic.kaliFraction.toFloat(),
                color = p.accent,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onExplain(ExplainerTarget.Term(CosmicMeanings.yuga(cosmic.yuga, language))) }
                    .padding(vertical = 2.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Kalpa (Day of Brahma)
            CosmicProgressBar(
                title = CosmicStrings.label("kalpa_progress", language),
                trailing = "%.2f%%".format(cosmic.kalpaFraction * 100.0),
                fraction = cosmic.kalpaFraction.toFloat(),
                color = p.gold,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onExplain(ExplainerTarget.Term(CosmicMeanings.shwetavarahaKalpa(language))) }
                    .padding(vertical = 2.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Brahma Lifespan (Mahakalpa)
            CosmicProgressBar(
                title = CosmicStrings.label("brahma_age", language),
                trailing = "%.2f%%".format(cosmic.brahmaFraction * 100.0),
                fraction = cosmic.brahmaFraction.toFloat(),
                color = p.auspicious,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onExplain(ExplainerTarget.Term(CosmicMeanings.parardha(cosmic.isSecondParardha, language))) }
                    .padding(vertical = 2.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            KeyValueRow(
                label = CosmicStrings.label("srishti_samvat", language),
                value = "${CosmicTime.formatNumber(cosmic.srishtiSamvatYears)} ${CosmicStrings.label("yrs_unit", language)}",
                valueColor = p.textPrimary,
                onClick = { onExplain(ExplainerTarget.Term(CosmicMeanings.srishtiSamvat(language))) }
            )
            KeyValueRow(
                label = CosmicStrings.label("kalpa_elapsed", language),
                value = "${CosmicTime.formatNumber(cosmic.kalpaElapsedYears)} ${CosmicStrings.label("yrs_unit", language)}",
                valueColor = p.textSecondary,
                onClick = { onExplain(ExplainerTarget.Term(CosmicMeanings.kalpa(language))) }
            )

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = CosmicStrings.label("tap_full_ladder", language),
                color = p.gold.copy(alpha = 0.88f),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenCosmicGuide)
                    .padding(vertical = 4.dp)
            )
        }
    }
}

@Composable
fun CosmicProgressBar(
    title: String,
    trailing: String,
    fraction: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    val p = LocalNimeshaPalette.current
    val clamped = fraction.coerceIn(0.01f, 1f)
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                color = p.textSecondary,
                fontSize = 11.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = trailing,
                color = color,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(p.border.copy(alpha = 0.45f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped)
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(color)
            )
        }
    }
}
