package io.github.mthanki.nimesha.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.mthanki.nimesha.data.UserPreferences
import io.github.mthanki.nimesha.engine.NamedInterval
import io.github.mthanki.nimesha.engine.PanchangSnapshot
import io.github.mthanki.nimesha.engine.VedicStrings
import io.github.mthanki.nimesha.ui.components.PillChip
import io.github.mthanki.nimesha.ui.components.formatRange
import io.github.mthanki.nimesha.ui.components.formatTime
import io.github.mthanki.nimesha.ui.components.qualityColor
import io.github.mthanki.nimesha.ui.theme.LocalNimeshaPalette

@Composable
fun TimelineScreen(
    snapshot: PanchangSnapshot,
    prefs: UserPreferences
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
    val dayItems = list.filter { it.isDay }
    val nightItems = list.filter { !it.isDay }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(p.background)
            .padding(horizontal = 14.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = VedicStrings.label("tab_timeline", lang),
            color = p.textPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "${snapshot.city.name} · ${snapshot.vedicDate} (${VedicStrings.vara(snapshot.varaIndex, lang)})",
            color = p.textSecondary,
            fontSize = 11.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PillChip(VedicStrings.label("muhurta", lang), selected = selectedTab == 0, onClick = { selectedTab = 0 })
            PillChip(VedicStrings.label("choghadiya", lang), selected = selectedTab == 1, onClick = { selectedTab = 1 })
            PillChip(VedicStrings.label("hora", lang), selected = selectedTab == 2, onClick = { selectedTab = 2 })
            PillChip(VedicStrings.label("prahar", lang), selected = selectedTab == 3, onClick = { selectedTab = 3 })
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item {
                Text(
                    text = "${VedicStrings.label("day", lang).uppercase()} · ↑ ${formatTime(snapshot.ahoratraSunrise, zone, fmt)} – ↓ ${formatTime(snapshot.ahoratraSunset, zone, fmt)}",
                    color = p.gold,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.6.sp,
                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                )
            }
            items(dayItems, key = { "d_${selectedTab}_${it.index}" }) { item ->
                TimelineRow(item, selectedTab, snapshot, prefs)
            }
            item {
                Text(
                    text = "${VedicStrings.label("night", lang).uppercase()} · ↓ ${formatTime(snapshot.ahoratraSunset, zone, fmt)} – ↑ ${formatTime(snapshot.nextSunrise, zone, fmt)}",
                    color = p.accent,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.6.sp,
                    modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)
                )
            }
            items(nightItems, key = { "n_${selectedTab}_${it.index}" }) { item ->
                TimelineRow(item, selectedTab, snapshot, prefs)
            }
        }
    }
}

@Composable
private fun TimelineRow(
    item: NamedInterval,
    tab: Int,
    snapshot: PanchangSnapshot,
    prefs: UserPreferences
) {
    val p = LocalNimeshaPalette.current
    val lang = prefs.panchang.language
    val fmt = prefs.panchang.clockFormat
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
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = if (isNow) qColor.copy(alpha = 0.14f) else p.surface,
        border = BorderStroke(1.dp, if (isNow) qColor.copy(alpha = 0.65f) else p.border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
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
                    fontSize = 13.sp,
                    fontWeight = if (isNow) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (badge != null) {
                    Text(
                        text = badge,
                        color = qColor,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    )
                }
            }
            Text(
                text = formatRange(item.start, item.end, zone, prefs.panchang.clockFormat),
                color = if (isNow) p.textPrimary else p.textSecondary,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                maxLines = 1
            )
        }
    }
}
