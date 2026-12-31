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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private const val BASE_YEAR = 1900
private const val MAX_YEAR = 2100
private const val TOTAL_PAGES = (MAX_YEAR - BASE_YEAR + 1) * 12 // 2,412 months

private fun monthToPage(ym: YearMonth): Int =
    ((ym.year.coerceIn(BASE_YEAR, MAX_YEAR) - BASE_YEAR) * 12 + (ym.monthValue - 1)).coerceIn(0, TOTAL_PAGES - 1)

private fun pageToMonth(page: Int): YearMonth =
    YearMonth.of(BASE_YEAR + page / 12, (page % 12) + 1)

private val MONTH_FMT = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)
private val SELECTED_DATE_FMT = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.ENGLISH)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalendarScreen(
    selectedMonth: YearMonth,
    selectedDate: LocalDate,
    monthCache: Map<YearMonth, List<CalendarDaySummary>>,
    prefs: UserPreferences,
    onMonthChanged: (YearMonth) -> Unit,
    onJumpToday: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onExplain: (ExplainerTarget) -> Unit
) {
    val p = LocalNimeshaPalette.current
    val lang = prefs.panchang.language
    val fmt = prefs.panchang.clockFormat
    val zone = prefs.panchang.city.zoneId
    val today = LocalDate.now(zone)
    val scope = rememberCoroutineScope()

    val pagerState = rememberPagerState(
        initialPage = monthToPage(selectedMonth),
        pageCount = { TOTAL_PAGES }
    )
    var showJumpDialog by remember { mutableStateOf(false) }

    // Pre-fetch current & neighbor months when the pager settles (avoids work mid-fling!)
    val visibleMonth = pageToMonth(pagerState.currentPage)
    LaunchedEffect(pagerState.settledPage) {
        onMonthChanged(pageToMonth(pagerState.settledPage))
    }

    val visibleSummaries = monthCache[visibleMonth].orEmpty()
    val maasLabels = remember(visibleSummaries, lang) {
        visibleSummaries
            .map { it.maasIndex to it.isAdhikMaas }
            .distinct()
            .map { (idx, isAdhik) -> VedicStrings.maas(idx, isAdhik, lang) }
    }
    val hasAdhik = visibleSummaries.any { it.isAdhikMaas }

    val selectedMonthSummaries = monthCache[YearMonth.from(selectedDate)].orEmpty()
    val selectedSummary = selectedMonthSummaries.firstOrNull { it.date == selectedDate }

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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = {
                            if (pagerState.currentPage > 0) {
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                            }
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, "Previous month", tint = p.textPrimary)
                    }

                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showJumpDialog = true }
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = MONTH_FMT.format(visibleMonth),
                                color = p.textPrimary,
                                fontSize = 16.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Icon(
                                imageVector = Icons.Outlined.ArrowDropDown,
                                contentDescription = "Jump to month and year",
                                tint = p.accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        if (maasLabels.isNotEmpty()) {
                            Text(
                                text = maasLabels.joinToString(" · "),
                                color = if (hasAdhik) p.gold else p.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = if (hasAdhik) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            if (pagerState.currentPage < TOTAL_PAGES - 1) {
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                            }
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, "Next month", tint = p.textPrimary)
                    }
                }
                FilledTonalButton(
                    onClick = {
                        onJumpToday()
                        val targetPage = monthToPage(YearMonth.from(today))
                        scope.launch { pagerState.animateScrollToPage(targetPage) }
                    },
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = p.surfaceElevated,
                        contentColor = p.accent
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(VedicStrings.label("today", lang), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Smooth HorizontalPager month grid (1900–2100, cached neighbors!)
        item {
            NimeshaCard {
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (d in 0..6) {
                        Text(
                            text = VedicStrings.weekdayShort(d, lang),
                            modifier = Modifier.weight(1f),
                            color = p.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))

                HorizontalPager(
                    state = pagerState,
                    beyondViewportPageCount = 1,
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.fillMaxWidth()
                ) { page ->
                    val pageMonth = pageToMonth(page)
                    val summaries = monthCache[pageMonth]
                    if (summaries == null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(312.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = p.accent, modifier = Modifier.size(26.dp))
                        }
                    } else {
                        val byDate = remember(summaries) { summaries.associateBy { it.date } }
                        val firstDayOfWeek = pageMonth.atDay(1).dayOfWeek.value % 7
                        val totalCells = firstDayOfWeek + pageMonth.lengthOfMonth()
                        val rows = (totalCells + 6) / 7
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 312.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (r in 0 until rows) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    for (c in 0 until 7) {
                                        val cellIdx = r * 7 + c
                                        val dayNum = cellIdx - firstDayOfWeek + 1
                                        if (dayNum < 1 || dayNum > pageMonth.lengthOfMonth()) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        } else {
                                            val date = pageMonth.atDay(dayNum)
                                            DayCell(
                                                dayNum = dayNum,
                                                summary = byDate[date],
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

        // Selected day details (keep 1-tap Tithi / Nakshatra popups!)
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

    if (showJumpDialog) {
        MonthYearJumpDialog(
            initialMonth = visibleMonth,
            title = VedicStrings.label("jump_month_title", lang),
            closeLabel = VedicStrings.label("close", lang),
            onDismiss = { showJumpDialog = false },
            onSelect = { ym ->
                showJumpDialog = false
                onMonthChanged(ym)
                onSelectDate(ym.atDay(1))
                scope.launch { pagerState.scrollToPage(monthToPage(ym)) }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MonthYearJumpDialog(
    initialMonth: YearMonth,
    title: String,
    closeLabel: String,
    onDismiss: () -> Unit,
    onSelect: (YearMonth) -> Unit
) {
    val p = LocalNimeshaPalette.current
    var pickerYear by remember { mutableIntStateOf(initialMonth.year) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = p.surface,
        titleContentColor = p.textPrimary,
        textContentColor = p.textPrimary,
        title = {
            Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { if (pickerYear > BASE_YEAR) pickerYear-- }) {
                        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, "Previous year", tint = p.accent)
                    }
                    Text(
                        text = "$pickerYear",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = p.textPrimary
                    )
                    IconButton(onClick = { if (pickerYear < MAX_YEAR) pickerYear++ }) {
                        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, "Next year", tint = p.accent)
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    for (yr in listOf(1950, 2000, 2026, 2027, 2050)) {
                        FilterChip(
                            selected = pickerYear == yr,
                            onClick = { pickerYear = yr },
                            label = { Text("$yr", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = p.accent.copy(alpha = 0.22f),
                                selectedLabelColor = p.accent,
                                containerColor = p.surfaceContainerHigh,
                                labelColor = p.textSecondary
                            ),
                            border = null
                        )
                    }
                }
                // 3x4 month grid
                for (row in 0 until 4) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (col in 0 until 3) {
                            val mNum = row * 3 + col + 1
                            val mLabel = Month.of(mNum).getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
                            val isCurrent = (pickerYear == initialMonth.year && mNum == initialMonth.monthValue)
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onSelect(YearMonth.of(pickerYear, mNum)) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isCurrent) p.accent.copy(alpha = 0.22f) else p.surfaceContainerHigh
                            ) {
                                Text(
                                    text = mLabel,
                                    color = if (isCurrent) p.accent else p.textPrimary,
                                    fontSize = 12.5.sp,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(closeLabel, color = p.accent)
            }
        }
    )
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
            .heightIn(min = 48.dp)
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
                    fontSize = 11.sp,
                    lineHeight = 12.sp,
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
        Text(text = label, color = p.textSecondary, fontSize = 11.sp, maxLines = 1)
    }
}
