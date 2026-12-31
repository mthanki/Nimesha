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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.mthanki.nimesha.data.UserPreferences
import io.github.mthanki.nimesha.engine.NamedInterval
import io.github.mthanki.nimesha.engine.PanchangSnapshot
import io.github.mthanki.nimesha.engine.VedicMeanings
import io.github.mthanki.nimesha.engine.VedicStrings
import io.github.mthanki.nimesha.ui.components.ExplainerTarget
import io.github.mthanki.nimesha.ui.components.M3SegmentedToggle
import io.github.mthanki.nimesha.ui.components.formatRange
import io.github.mthanki.nimesha.ui.components.formatTime
import io.github.mthanki.nimesha.ui.components.qualityColor
import io.github.mthanki.nimesha.ui.theme.LocalNimeshaPalette

@Composable
fun TimelineScreen(
    snapshot: PanchangSnapshot,
    prefs: UserPreferences,
    onExplain: (ExplainerTarget) -> Unit
) {
    val p = LocalNimeshaPalette.current
    val lang = prefs.panchang.language
    val fmt = prefs.panchang.clockFormat
    val zone = snapshot.city.zoneId
    var selectedTab by remember { mutableIntStateOf(0) }

    val list = when (selectedTab) {
        0 -> snapshot.muhurtas
        1 -> snapshot.choghadiyas
        2 -> snapshot.horas
        else -> snapshot.prahars
    }
    val dayItems = remember(list) { list.filter { it.isDay } }
    val nightItems = remember(list) { list.filter { !it.isDay } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(p.background)
            .padding(horizontal = 14.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = VedicStrings.label("tab_timeline", lang),
            color = p.textPrimary,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "${snapshot.city.name} · ${snapshot.vedicDate} (${VedicStrings.vara(snapshot.varaIndex, lang)})",
            color = p.textSecondary,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(10.dp))

        M3SegmentedToggle(
            options = listOf(
                VedicStrings.label("muhurta", lang),
                VedicStrings.label("choghadiya", lang),
                VedicStrings.label("hora", lang),
                VedicStrings.label("prahar", lang)
            ),
            selectedIndex = selectedTab,
            onSelect = { selectedTab = it },
            showIcon = false,
            compactText = true,
            weights = listOf(1.02f, 1.38f, 0.74f, 0.86f)
        )

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            item {
                Text(
                    text = "${VedicStrings.label("day", lang).uppercase()} · ↑ ${formatTime(snapshot.ahoratraSunrise, zone, fmt)} – ↓ ${formatTime(snapshot.ahoratraSunset, zone, fmt)}",
                    color = p.gold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                )
            }
            items(dayItems, key = { "d_${selectedTab}_${it.index}" }) { item ->
                TimelineRow(item, selectedTab, snapshot, prefs, onExplain)
            }
            item {
                Text(
                    text = "${VedicStrings.label("night", lang).uppercase()} · ↓ ${formatTime(snapshot.ahoratraSunset, zone, fmt)} – ↑ ${formatTime(snapshot.nextSunrise, zone, fmt)}",
                    color = p.accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)
                )
            }
            items(nightItems, key = { "n_${selectedTab}_${it.index}" }) { item ->
                TimelineRow(item, selectedTab, snapshot, prefs, onExplain)
            }
        }
    }
}

@Composable
private fun TimelineRow(
    item: NamedInterval,
    tab: Int,
    snapshot: PanchangSnapshot,
    prefs: UserPreferences,
    onExplain: (ExplainerTarget) -> Unit
) {
    val p = LocalNimeshaPalette.current
    val lang = prefs.panchang.language
    val zone = snapshot.city.zoneId
    val isNow = !snapshot.moment.isBefore(item.start) && snapshot.moment.isBefore(item.end)
    val qColor = when (tab) {
        0 -> if (item.isAbhijit) p.gold else if (item.isBrahma) p.auspicious else p.accent
        1 -> qualityColor(item.quality)
        else -> p.accent
    }
    val title = when (tab) {
        0 -> VedicStrings.muhurta(item.nameIndex, lang)
        1 -> VedicStrings.choghadiya(item.nameIndex, lang)
        2 -> VedicStrings.hora(item.nameIndex, lang)
        else -> VedicStrings.prahar(item.index, lang)
    }

    val badge = when {
        tab == 0 && item.isAbhijit -> VedicStrings.label("abhijit_badge", lang)
        tab == 0 && item.isBrahma -> VedicStrings.label("brahma_badge", lang)
        isNow -> VedicStrings.label("now_badge", lang)
        else -> null
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable {
                val meaning = when (tab) {
                    0 -> VedicMeanings.muhurta(item.nameIndex, lang)
                    1 -> VedicMeanings.choghadiya(item.nameIndex, lang)
                    2 -> VedicMeanings.hora(item.nameIndex, lang)
                    else -> VedicMeanings.prahar(item.index, lang)
                }
                onExplain(ExplainerTarget.Term(meaning))
            },
        shape = RoundedCornerShape(16.dp),
        color = if (isNow) qColor.copy(alpha = 0.14f) else p.surface,
        tonalElevation = if (isNow) 2.dp else 1.dp,
        border = if (isNow) BorderStroke(1.dp, qColor.copy(alpha = 0.55f)) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(if (isNow || tab == 1 || item.isAbhijit || item.isBrahma) qColor else p.border, CircleShape)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = if (isNow) qColor else p.textPrimary,
                    fontSize = 13.5.sp,
                    fontWeight = if (isNow) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (badge != null) {
                    Text(
                        text = badge,
                        color = qColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    )
                }
            }
            Text(
                text = formatRange(item.start, item.end, zone, prefs.panchang.clockFormat),
                color = if (isNow) p.textPrimary else p.textSecondary,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                maxLines = 1
            )
        }
    }
}
