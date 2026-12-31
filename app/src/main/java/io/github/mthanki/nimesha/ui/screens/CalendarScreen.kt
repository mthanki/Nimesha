package io.github.mthanki.nimesha.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.mthanki.nimesha.data.UserPreferences
import io.github.mthanki.nimesha.engine.CalendarDaySummary
import io.github.mthanki.nimesha.engine.GuideTopic
import io.github.mthanki.nimesha.engine.VedicMeanings
import io.github.mthanki.nimesha.engine.VedicStrings
import io.github.mthanki.nimesha.engine.VratType
import io.github.mthanki.nimesha.ui.components.ExplainerTarget
import io.github.mthanki.nimesha.ui.components.KeyValueRow
import io.github.mthanki.nimesha.ui.components.NimeshaCard
import io.github.mthanki.nimesha.ui.components.SectionHeader
import io.github.mthanki.nimesha.ui.components.formatTime
import io.github.mthanki.nimesha.ui.theme.LocalNimeshaPalette
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val MONTH_FMT = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)
private val SELECTED_DATE_FMT = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.ENGLISH)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalendarScreen(
    month: YearMonth,
    selectedDate: LocalDate,
    summaries: List<CalendarDaySummary>,
    loading: Boolean,
    prefs: UserPreferences,
    onShiftMonth: (Long) -> Unit,
    onJumpToday: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onExplain: (ExplainerTarget) -> Unit
) {
    val p = LocalNimeshaPalette.current
    val lang = prefs.panchang.language
    val fmt = prefs.panchang.clockFormat
    val zone = prefs.panchang.city.zoneId
    val today = LocalDate.now(zone)

    val byDate = summaries.associateBy { it.date }
    val selectedSummary = byDate[selectedDate]

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(p.background),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onShiftMonth(-1) }, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, "Previous month", tint = p.textPrimary)
                    }
                    Text(
                        text = MONTH_FMT.format(month),
                        color = p.textPrimary,
                        fontSize = 17.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = { onShiftMonth(1) }, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, "Next month", tint = p.textPrimary)
                    }
                }
                FilledTonalButton(
                    onClick = onJumpToday,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = p.surfaceElevated,
                        contentColor = p.accent
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(VedicStrings.label("today", lang), fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Weekday headers + tonal month grid
        item {
            NimeshaCard {
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (d in 0..6) {
                        Text(
                            text = VedicStrings.weekdayShort(d, lang),
                            modifier = Modifier.weight(1f),
                            color = p.textSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))

                if (loading && summaries.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = p.accent, modifier = Modifier.size(28.dp))
                    }
                } else {
                    val firstDayOfWeek = month.atDay(1).dayOfWeek.value % 7
                    val totalCells = firstDayOfWeek + month.lengthOfMonth()
                    val rows = (totalCells + 6) / 7

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (r in 0 until rows) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                for (c in 0 until 7) {
                                    val cellIdx = r * 7 + c
                                    val dayNum = cellIdx - firstDayOfWeek + 1
                                    if (dayNum < 1 || dayNum > month.lengthOfMonth()) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    } else {
                                        val date = month.atDay(dayNum)
                                        val summary = byDate[date]
                                        DayCell(
                                            dayNum = dayNum,
                                            summary = summary,
                                            isSelected = date == selectedDate,
                                            isToday = date == today,
                                            onClick = { onSelectDate(date) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LegendDot(p.accent, VedicStrings.label("ekadashi", lang))
                    LegendDot(p.gold, VedicStrings.label("purnima", lang))
                    LegendDot(p.neutral, VedicStrings.label("amavasya", lang))
                    LegendDot(p.auspicious, VedicStrings.label("pradosh", lang))
                    LegendDot(p.vermilion, VedicStrings.label("sankashti", lang))
                }
            }
        }

        // Selected day details (tap Tithi or Nakshatra for individual meaning!)
        item {
            if (selectedSummary != null) {
                NimeshaCard(accentBorder = true) {
                    val maas = VedicStrings.maas(selectedSummary.maasIndex, selectedSummary.isAdhikMaas, lang)
                    SectionHeader(
                        title = SELECTED_DATE_FMT.format(selectedDate),
                        trailing = maas,
                        onHelpClick = { onExplain(ExplainerTarget.Topic(GuideTopic.TITHI)) }
                    )
                    KeyValueRow(
                        label = VedicStrings.label("tithi", lang),
                        value = VedicStrings.tithiShort(selectedSummary.tithi, lang),
                        sub = "${VedicStrings.label("until", lang)} ${formatTime(selectedSummary.tithi.end, zone, fmt)}",
                        onClick = { onExplain(ExplainerTarget.Term(VedicMeanings.tithi(selectedSummary.tithi, lang))) }
                    )
                    KeyValueRow(
                        label = VedicStrings.label("nakshatra", lang),
                        value = "${VedicStrings.nakshatra(selectedSummary.nakshatra.index, lang)} (${VedicStrings.label("pada", lang)} ${selectedSummary.nakshatra.pada})",
                        sub = "${VedicStrings.label("until", lang)} ${formatTime(selectedSummary.nakshatra.end, zone, fmt)}",
                        onClick = { onExplain(ExplainerTarget.Term(VedicMeanings.nakshatra(selectedSummary.nakshatra.index, lang))) }
                    )
                    KeyValueRow(
                        label = "${VedicStrings.label("sunrise", lang)} / ${VedicStrings.label("sunset", lang)}",
                        value = "${formatTime(selectedSummary.sunrise, zone, fmt)} / ${formatTime(selectedSummary.sunset, zone, fmt)}",
                        onClick = { onExplain(ExplainerTarget.Topic(GuideTopic.VARA_SUNRISE)) }
                    )
                    if (selectedSummary.vratMarkers.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        selectedSummary.vratMarkers.forEach { m ->
                            val c = when (m.type) {
                                VratType.EKADASHI -> p.accent
                                VratType.PURNIMA, VratType.FESTIVAL -> p.gold
                                VratType.AMAVASYA -> p.neutral
                                VratType.PRADOSH -> p.auspicious
                                VratType.SANKASHTI -> p.vermilion
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 2.dp)
                            ) {
                                Box(modifier = Modifier.size(7.dp).background(c, CircleShape))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = VedicStrings.vratTitle(m.titleKey, lang) +
                                        (m.subtitle?.let { " · $it" } ?: ""),
                                    color = p.textPrimary,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    dayNum: Int,
    summary: CalendarDaySummary?,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalNimeshaPalette.current
    val bg = when {
        isSelected -> p.accent.copy(alpha = 0.22f)
        isToday -> p.surfaceElevated
        else -> Color.Transparent
    }
    val borderColor = when {
        isSelected -> p.accent
        isToday -> p.gold.copy(alpha = 0.6f)
        else -> Color.Transparent
    }
    Surface(
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = if (borderColor != Color.Transparent) BorderStroke(1.dp, borderColor) else null
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 2.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(1.dp, Alignment.CenterVertically)
        ) {
            Text(
                text = "$dayNum",
                color = if (isSelected) p.accent else p.textPrimary,
                fontSize = 12.5.sp,
                lineHeight = 14.sp,
                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal
            )
            if (summary != null) {
                val tTag = if (summary.tithi.index == 14) "P"
                else if (summary.tithi.index == 29) "A"
                else "${summary.tithi.numberInPaksha}"
                Text(
                    text = tTag,
                    color = p.textSecondary,
                    fontSize = 9.sp,
                    lineHeight = 10.sp,
                    maxLines = 1
                )
                Row(
                    modifier = Modifier.height(7.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    summary.vratMarkers.take(3).forEach { m ->
                        val c = when (m.type) {
                            VratType.EKADASHI -> p.accent
                            VratType.PURNIMA, VratType.FESTIVAL -> p.gold
                            VratType.AMAVASYA -> p.neutral
                            VratType.PRADOSH -> p.auspicious
                            VratType.SANKASHTI -> p.vermilion
                        }
                        Box(modifier = Modifier.size(5.dp).background(c, CircleShape))
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    val p = LocalNimeshaPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(6.dp).background(color, CircleShape))
        Spacer(modifier = Modifier.width(3.dp))
        Text(text = label, color = p.textSecondary, fontSize = 10.sp, maxLines = 1)
    }
}
