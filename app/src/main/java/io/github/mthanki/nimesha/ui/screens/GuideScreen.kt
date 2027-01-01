package io.github.mthanki.nimesha.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Timelapse
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.mthanki.nimesha.data.UserPreferences
import io.github.mthanki.nimesha.engine.CosmicMeanings
import io.github.mthanki.nimesha.engine.CosmicStrings
import io.github.mthanki.nimesha.engine.CosmicTime
import io.github.mthanki.nimesha.engine.GuideCategory
import io.github.mthanki.nimesha.engine.GuideEntry
import io.github.mthanki.nimesha.engine.GuideTopic
import io.github.mthanki.nimesha.engine.Language
import io.github.mthanki.nimesha.engine.ManvantaraStatus
import io.github.mthanki.nimesha.engine.Paksha
import io.github.mthanki.nimesha.engine.PanchangSnapshot
import io.github.mthanki.nimesha.engine.TermMeaning
import io.github.mthanki.nimesha.engine.TithiInfo
import io.github.mthanki.nimesha.engine.VedicGuide
import io.github.mthanki.nimesha.engine.VedicMeanings
import io.github.mthanki.nimesha.engine.VedicStrings
import io.github.mthanki.nimesha.engine.Yuga
import io.github.mthanki.nimesha.ui.components.CosmicProgressBar
import io.github.mthanki.nimesha.ui.components.ExplainerTarget
import io.github.mthanki.nimesha.ui.components.KeyValueRow
import io.github.mthanki.nimesha.ui.components.qualityColor
import io.github.mthanki.nimesha.ui.theme.LocalNimeshaPalette
import java.time.Instant

private sealed interface GuideDestination {
    data object Hub : GuideDestination
    data class TopicPage(val category: GuideCategory) : GuideDestination
    data class ReferencePage(val refId: String) : GuideDestination
    data object CosmicPage : GuideDestination
}

private data class RefSection(
    val id: String,
    val title: String,
    val entries: List<TermMeaning>
)

/**
 * Clean Hub + Drill-Down Guide tab (zero filter-chip clutter!).
 * - Landing Hub: Search bar + 2×2 M3 Topic Grid + Reference Dictionary grouped rows.
 * - Sub-pages: Focused Topic list or Reference list with back bar & BackHandler.
 * - Search: Flat inline matching concepts + reference terms (1-tap meaning sheet).
 */
@Composable
fun GuideScreen(
    snapshot: PanchangSnapshot,
    prefs: UserPreferences,
    highlightedTopic: GuideTopic?,
    hubResetKey: Int,
    openCosmicKey: Int,
    onClearHighlight: () -> Unit,
    onExplain: (ExplainerTarget) -> Unit
) {
    val p = LocalNimeshaPalette.current
    val lang = prefs.panchang.language
    var query by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf<GuideDestination>(GuideDestination.Hub) }
    val cosmic = remember(snapshot.shakaSamvat) { CosmicTime.fromSnapshot(snapshot) }

    val allTopics = remember(lang) { VedicGuide.allEntries(lang) }
    val allRefSections = remember(lang) {
        listOf(
            RefSection("muhurta", VedicStrings.label("muhurta", lang), (0 until 30).map { VedicMeanings.muhurta(it, lang) }),
            RefSection("choghadiya", VedicStrings.label("choghadiya", lang), (0 until 7).map { VedicMeanings.choghadiya(it, lang) }),
            RefSection("nakshatra", VedicStrings.label("nakshatra", lang), (0 until 27).map { VedicMeanings.nakshatra(it, lang) }),
            RefSection("tithi", VedicStrings.label("tithi", lang), (0 until 15).map { VedicMeanings.tithi(TithiInfo(it, Paksha.SHUKLA, it + 1, Instant.EPOCH), lang) }),
            RefSection("hora", VedicStrings.label("hora", lang), (0 until 7).map { VedicMeanings.hora(it, lang) }),
            RefSection("prahar", VedicStrings.label("prahar", lang), (0 until 8).map { VedicMeanings.prahar(it, lang) })
        )
    }

    // Re-tapping Guide tab in bottom nav returns cleanly to the Hub
    LaunchedEffect(hubResetKey) {
        if (hubResetKey > 0) {
            destination = GuideDestination.Hub
            query = ""
            onClearHighlight()
        }
    }

    // Jumping from a 1-tap popup's "Learn more" opens the exact matching Topic drill-down page!
    LaunchedEffect(highlightedTopic) {
        if (highlightedTopic != null) {
            query = ""
            destination = GuideDestination.TopicPage(highlightedTopic.category)
        }
    }

    // Jumping from NowScreen's Cosmic Time card opens Cosmic Time drill-down directly
    LaunchedEffect(openCosmicKey) {
        if (openCosmicKey > 0) {
            query = ""
            onClearHighlight()
            destination = GuideDestination.CosmicPage
        }
    }

    // System back inside a drill-down returns smoothly to the Guide Hub
    BackHandler(enabled = destination != GuideDestination.Hub) {
        destination = GuideDestination.Hub
        onClearHighlight()
    }

    when (val dest = destination) {
        GuideDestination.CosmicPage -> {
            CosmicGuidePage(
                cosmic = cosmic,
                clockFormat = prefs.panchang.clockFormat,
                lang = lang,
                onExplain = onExplain,
                onBack = { destination = GuideDestination.Hub }
            )
        }

        is GuideDestination.TopicPage -> {
            val catEntries = remember(allTopics, dest.category) {
                allTopics.filter { it.topic.category == dest.category }
            }
            val listState = rememberLazyListState()
            LaunchedEffect(highlightedTopic, dest.category) {
                val idx = catEntries.indexOfFirst { it.topic == highlightedTopic }
                if (idx >= 0) listState.animateScrollToItem(idx)
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(p.background)
                    .padding(horizontal = 14.dp)
            ) {
                SubPageTopBar(
                    title = VedicGuide.categoryLabel(dest.category, lang),
                    countLabel = countLabel(catEntries.size, lang),
                    onBack = {
                        destination = GuideDestination.Hub
                        onClearHighlight()
                    }
                )
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(catEntries, key = { it.topic.name }) { entry ->
                        ConceptCard(
                            entry = entry,
                            lang = lang,
                            highlighted = entry.topic == highlightedTopic
                        )
                    }
                }
            }
        }

        is GuideDestination.ReferencePage -> {
            val section = allRefSections.firstOrNull { it.id == dest.refId } ?: allRefSections.first()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(p.background)
                    .padding(horizontal = 14.dp)
            ) {
                SubPageTopBar(
                    title = "${section.title} (${section.entries.size})",
                    countLabel = null,
                    onBack = { destination = GuideDestination.Hub }
                )
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(section.entries.indices.toList(), key = { "${section.id}_$it" }) { idx ->
                        val term = section.entries[idx]
                        ReferenceTermRow(
                            term = term,
                            onClick = { onExplain(ExplainerTarget.Term(term)) }
                        )
                    }
                }
            }
        }

        GuideDestination.Hub -> {
            val q = query.trim().lowercase()
            val matchingTopics = remember(allTopics, q) {
                if (q.isEmpty()) emptyList()
                else allTopics.filter { e ->
                    e.title.lowercase().contains(q) ||
                        e.summary.lowercase().contains(q) ||
                        e.detail.lowercase().contains(q) ||
                        VedicGuide.entry(e.topic, Language.EN).title.lowercase().contains(q)
                }
            }
            val matchingTerms = remember(allRefSections, q) {
                if (q.isEmpty()) emptyList()
                else allRefSections.flatMap { sec ->
                    sec.entries.filterIndexed { idx, m ->
                        val enName = when (sec.id) {
                            "muhurta" -> VedicStrings.muhurta(idx, Language.EN)
                            "choghadiya" -> VedicStrings.choghadiya(idx, Language.EN)
                            "nakshatra" -> VedicStrings.nakshatra(idx, Language.EN)
                            "hora" -> VedicStrings.hora(idx, Language.EN)
                            "prahar" -> VedicStrings.prahar(idx, Language.EN)
                            else -> m.title
                        }
                        m.title.lowercase().contains(q) ||
                            m.deityOrRuler.lowercase().contains(q) ||
                            m.meaning.lowercase().contains(q) ||
                            m.guidance.lowercase().contains(q) ||
                            enName.lowercase().contains(q)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(p.background)
                    .padding(horizontal = 14.dp)
            ) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = VedicStrings.label("guide", lang),
                    color = p.textPrimary,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = VedicStrings.label("guide_subtitle", lang),
                    color = p.textSecondary,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    placeholder = { Text(VedicStrings.label("search_guide", lang), fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = p.textSecondary) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Clear", tint = p.textSecondary)
                            }
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = p.accent,
                        unfocusedBorderColor = p.border.copy(alpha = 0.65f),
                        focusedContainerColor = p.surface,
                        unfocusedContainerColor = p.surface,
                        focusedTextColor = p.textPrimary,
                        unfocusedTextColor = p.textPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (q.isEmpty()) {
                        // 2×2 M3 Topic Grid
                        item(key = "topic_grid") {
                            val counts = allTopics.groupingBy { it.topic.category }.eachCount()
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    TopicGridCard(
                                        icon = Icons.Outlined.Timelapse,
                                        title = VedicGuide.categoryLabel(GuideCategory.TIME, lang),
                                        subtitle = VedicStrings.label("cat_sub_time", lang),
                                        badge = countLabel(counts[GuideCategory.TIME] ?: 0, lang),
                                        onClick = { destination = GuideDestination.TopicPage(GuideCategory.TIME) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    TopicGridCard(
                                        icon = Icons.Outlined.Schedule,
                                        title = VedicGuide.categoryLabel(GuideCategory.DAY, lang),
                                        subtitle = VedicStrings.label("cat_sub_day", lang),
                                        badge = countLabel(counts[GuideCategory.DAY] ?: 0, lang),
                                        onClick = { destination = GuideDestination.TopicPage(GuideCategory.DAY) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    TopicGridCard(
                                        icon = Icons.Outlined.CalendarMonth,
                                        title = VedicGuide.categoryLabel(GuideCategory.CALENDAR, lang),
                                        subtitle = VedicStrings.label("cat_sub_cal", lang),
                                        badge = countLabel(counts[GuideCategory.CALENDAR] ?: 0, lang),
                                        onClick = { destination = GuideDestination.TopicPage(GuideCategory.CALENDAR) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    TopicGridCard(
                                        icon = Icons.Outlined.Widgets,
                                        title = VedicGuide.categoryLabel(GuideCategory.WIDGETS, lang),
                                        subtitle = VedicStrings.label("cat_sub_widget", lang),
                                        badge = countLabel(counts[GuideCategory.WIDGETS] ?: 0, lang),
                                        onClick = { destination = GuideDestination.TopicPage(GuideCategory.WIDGETS) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        // Featured Cosmic Time banner card (zero chips, zero chevrons)
                        item(key = "cosmic_banner") {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { destination = GuideDestination.CosmicPage },
                                shape = RoundedCornerShape(20.dp),
                                color = p.surface,
                                tonalElevation = 2.dp,
                                border = BorderStroke(1.dp, p.gold.copy(alpha = 0.34f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .background(p.gold.copy(alpha = 0.16f), RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Public,
                                            contentDescription = null,
                                            tint = p.gold,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = CosmicStrings.label("cosmic_time", lang),
                                            color = p.textPrimary,
                                            fontSize = 14.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = CosmicStrings.label("cosmic_subtitle", lang),
                                            color = p.textSecondary,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = p.gold.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = "14",
                                            color = p.gold,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Reference Dictionary header
                        item(key = "ref_title") {
                            Text(
                                text = VedicStrings.label("reference_dict", lang).uppercase(),
                                color = p.accent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.85.sp,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }

                        // Grouped M3 Reference List Card
                        item(key = "ref_group") {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                color = p.surface,
                                tonalElevation = 1.dp
                            ) {
                                Column {
                                    allRefSections.forEachIndexed { idx, sec ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { destination = GuideDestination.ReferencePage(sec.id) }
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .background(p.accent.copy(alpha = 0.14f), RoundedCornerShape(10.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = p.accent,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(
                                                text = sec.title,
                                                color = p.textPrimary,
                                                fontSize = 14.5.sp,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = p.surfaceContainerHigh
                                            ) {
                                                Text(
                                                    text = "${sec.entries.size}",
                                                    color = p.accent,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                        if (idx < allRefSections.lastIndex) {
                                            HorizontalDivider(
                                                color = p.border.copy(alpha = 0.35f),
                                                modifier = Modifier.padding(start = 60.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // Search results (flat inline concepts + reference terms)
                        if (matchingTopics.isEmpty() && matchingTerms.isEmpty()) {
                            item(key = "no_hits") {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = VedicStrings.label("no_results", lang),
                                        color = p.textSecondary,
                                        fontSize = 13.5.sp
                                    )
                                }
                            }
                        } else {
                            items(matchingTopics, key = { "st_${it.topic.name}" }) { entry ->
                                ConceptCard(entry = entry, lang = lang, highlighted = false)
                            }
                            if (matchingTerms.isNotEmpty()) {
                                item(key = "sr_header") {
                                    Text(
                                        text = VedicStrings.label("reference", lang).uppercase(),
                                        color = p.accent,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 0.8.sp,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                                items(matchingTerms.indices.toList(), key = { "sr_$it" }) { idx ->
                                    val term = matchingTerms[idx]
                                    ReferenceTermRow(
                                        term = term,
                                        onClick = { onExplain(ExplainerTarget.Term(term)) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CosmicGuidePage(
    cosmic: CosmicTime.CosmicSnapshot,
    clockFormat: io.github.mthanki.nimesha.engine.ClockFormat,
    lang: Language,
    onExplain: (ExplainerTarget) -> Unit,
    onBack: () -> Unit
) {
    val p = LocalNimeshaPalette.current
    val ladder = remember(cosmic.kaliCompletedYears, lang) { CosmicStrings.ladder(cosmic, lang) }
    val manvName = CosmicStrings.manvantaraName(cosmic.manvantaraId, lang)
    val kalpaNimeshasStr = remember { CosmicTime.formatNumber(CosmicTime.KALPA_NIMESHAS) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(p.background)
            .padding(horizontal = 14.dp)
    ) {
        SubPageTopBar(
            title = CosmicStrings.label("cosmic_time", lang),
            countLabel = cosmic.brahmaClockFormatted(clockFormat),
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Complete Cosmic Address
            item(key = "cosmic_address") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = p.surface,
                    tonalElevation = 2.dp,
                    border = BorderStroke(1.dp, p.gold.copy(alpha = 0.32f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = CosmicStrings.label("section_address", lang).uppercase(),
                            color = p.gold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = CosmicStrings.label("kalpa_name", lang),
                            color = p.textPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = CosmicStrings.label("parardha_second", lang),
                            color = p.textSecondary,
                            fontSize = 12.sp
                        )
                        Text(
                            text = CosmicStrings.label("brahma_age", lang),
                            color = p.gold.copy(alpha = 0.9f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        CosmicProgressBar(
                            title = "${CosmicStrings.yugaName(cosmic.yuga, lang)} (${CosmicTime.formatNumber(cosmic.kaliCompletedYears)} ${CosmicStrings.label("yrs_elapsed", lang)})",
                            trailing = "%.2f%%".format(cosmic.kaliFraction * 100.0),
                            fraction = cosmic.kaliFraction.toFloat(),
                            color = p.accent
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        CosmicProgressBar(
                            title = CosmicStrings.label("kalpa_progress", lang),
                            trailing = "%.2f%%".format(cosmic.kalpaFraction * 100.0),
                            fraction = cosmic.kalpaFraction.toFloat(),
                            color = p.gold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        CosmicProgressBar(
                            title = CosmicStrings.label("brahma_progress", lang),
                            trailing = "%.4f%%".format(cosmic.brahmaFraction * 100.0),
                            fraction = cosmic.brahmaFraction.toFloat(),
                            color = p.auspicious
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        KeyValueRow(
                            label = CosmicStrings.label("brahma_clock", lang),
                            value = cosmic.brahmaClockFormatted(clockFormat),
                            valueColor = p.gold
                        )
                        KeyValueRow(
                            label = CosmicStrings.label("manvantara_short", lang),
                            value = "$manvName (${cosmic.manvantaraNumber}/14)",
                            onClick = {
                                val curr = cosmic.manvantaras.first { it.number == cosmic.manvantaraNumber }
                                onExplain(ExplainerTarget.Term(CosmicMeanings.manvantara(curr, lang)))
                            }
                        )
                        KeyValueRow(
                            label = CosmicStrings.label("mahayuga_short", lang),
                            value = "${cosmic.mahayugaNumber} / 71",
                            onClick = { onExplain(ExplainerTarget.Term(CosmicMeanings.mahayuga(lang))) }
                        )
                        KeyValueRow(
                            label = CosmicStrings.label("kali_progress", lang),
                            value = "${CosmicTime.formatNumber(cosmic.kaliRunningYear)} ${CosmicStrings.label("running_year", lang)}",
                            sub = "${CosmicTime.formatNumber(cosmic.kaliRemainingYears)} ${CosmicStrings.label("yrs_left", lang)}",
                            onClick = { onExplain(ExplainerTarget.Term(CosmicMeanings.yuga(Yuga.KALI, lang))) }
                        )
                        KeyValueRow(
                            label = CosmicStrings.label("srishti_samvat", lang),
                            value = CosmicTime.formatNumber(cosmic.srishtiSamvatYears),
                            onClick = { onExplain(ExplainerTarget.Term(CosmicMeanings.srishtiSamvat(lang))) }
                        )
                        KeyValueRow(
                            label = CosmicStrings.label("kalpa_elapsed", lang),
                            value = CosmicTime.formatNumber(cosmic.kalpaElapsedYears),
                            onClick = { onExplain(ExplainerTarget.Term(CosmicMeanings.kalpa(lang))) }
                        )
                        KeyValueRow(
                            label = CosmicStrings.label("brahma_elapsed", lang),
                            value = CosmicTime.formatNumber(cosmic.brahmaElapsedYears),
                            onClick = { onExplain(ExplainerTarget.Term(CosmicMeanings.mahakalpa(lang))) }
                        )
                    }
                }
            }

            // 2. Unbroken Scale Ladder header
            item(key = "ladder_hdr") {
                Text(
                    text = CosmicStrings.label("section_ladder", lang).uppercase(),
                    color = p.accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.85.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(ladder, key = { "lad_${it.id}" }) { row ->
                val ladderExplain: (() -> Unit)? = when (row.id) {
                    "nimesha", "kashtha", "kala" -> ({ onExplain(ExplainerTarget.Topic(GuideTopic.TIME_PURANIC)) })
                    "muhurta" -> ({ onExplain(ExplainerTarget.Topic(GuideTopic.MUHURTA)) })
                    "satya" -> ({ onExplain(ExplainerTarget.Term(CosmicMeanings.yuga(Yuga.SATYA, lang))) })
                    "treta" -> ({ onExplain(ExplainerTarget.Term(CosmicMeanings.yuga(Yuga.TRETA, lang))) })
                    "dwapara" -> ({ onExplain(ExplainerTarget.Term(CosmicMeanings.yuga(Yuga.DWAPARA, lang))) })
                    "kali" -> ({ onExplain(ExplainerTarget.Term(CosmicMeanings.yuga(Yuga.KALI, lang))) })
                    "mahayuga" -> ({ onExplain(ExplainerTarget.Term(CosmicMeanings.mahayuga(lang))) })
                    "manvantara" -> ({
                        val curr = cosmic.manvantaras.first { it.number == cosmic.manvantaraNumber }
                        onExplain(ExplainerTarget.Term(CosmicMeanings.manvantara(curr, lang)))
                    })
                    "kalpa" -> ({ onExplain(ExplainerTarget.Term(CosmicMeanings.shwetavarahaKalpa(lang))) })
                    "parardha" -> ({ onExplain(ExplainerTarget.Term(CosmicMeanings.parardha(cosmic.isSecondParardha, lang))) })
                    "mahakalpa" -> ({ onExplain(ExplainerTarget.Term(CosmicMeanings.mahakalpa(lang))) })
                    else -> null
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .let { if (ladderExplain != null) it.clickable(onClick = ladderExplain) else it },
                    shape = RoundedCornerShape(16.dp),
                    color = p.surface,
                    tonalElevation = if (row.isCurrent) 3.dp else 1.dp,
                    border = if (row.isCurrent) BorderStroke(1.dp, p.gold.copy(alpha = 0.55f)) else null
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = row.title,
                                color = if (row.isCurrent) p.gold else p.textPrimary,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            if (row.sourceTag.isNotBlank()) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = row.sourceTag,
                                    color = p.textSecondary.copy(alpha = 0.78f),
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = row.equivalence,
                            color = p.textSecondary,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = row.durationLabel,
                            color = if (row.isCurrent) p.accent else p.gold.copy(alpha = 0.9f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // BigInteger Kalpa in Nimeshas card
            item(key = "kalpa_nimeshas") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = p.surface,
                    tonalElevation = 1.dp
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = CosmicStrings.label("kalpa_nimeshas_note", lang),
                            color = p.accent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = kalpaNimeshasStr,
                            color = p.textPrimary,
                            fontSize = 12.5.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // 3. All 14 Manvantaras
            item(key = "manv_hdr") {
                Text(
                    text = CosmicStrings.label("section_manvantaras", lang).uppercase(),
                    color = p.accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.85.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            item(key = "manv_list") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = p.surface,
                    tonalElevation = 1.dp
                ) {
                    Column {
                        cosmic.manvantaras.forEachIndexed { idx, m ->
                            val isCurr = m.status == ManvantaraStatus.CURRENT
                            val badgeColor = when (m.status) {
                                ManvantaraStatus.COMPLETED -> p.textSecondary
                                ManvantaraStatus.CURRENT -> p.gold
                                ManvantaraStatus.FUTURE -> p.neutral
                            }
                            val badgeBg = when (m.status) {
                                ManvantaraStatus.COMPLETED -> p.surfaceContainerHigh
                                ManvantaraStatus.CURRENT -> p.gold.copy(alpha = 0.18f)
                                ManvantaraStatus.FUTURE -> p.surfaceContainerHigh
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (isCurr) p.gold.copy(alpha = 0.08f) else p.surface)
                                    .clickable { onExplain(ExplainerTarget.Term(CosmicMeanings.manvantara(m, lang))) }
                                    .padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "%2d.".format(m.number),
                                    color = if (isCurr) p.gold else p.textSecondary,
                                    fontSize = 12.5.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = if (isCurr) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.width(30.dp)
                                )
                                Text(
                                    text = CosmicStrings.manvantaraName(m.id, lang),
                                    color = if (isCurr) p.gold else p.textPrimary,
                                    fontSize = 13.5.sp,
                                    fontWeight = if (isCurr) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = badgeBg
                                ) {
                                    Text(
                                        text = CosmicStrings.statusLabel(m.status, lang),
                                        color = badgeColor,
                                        fontSize = 11.sp,
                                        fontWeight = if (isCurr) FontWeight.Bold else FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            if (idx < cosmic.manvantaras.lastIndex) {
                                HorizontalDivider(
                                    color = p.border.copy(alpha = 0.3f),
                                    modifier = Modifier.padding(start = 44.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 4. Scholarly Sources & Notes
            item(key = "sources_card") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = p.surface,
                    tonalElevation = 1.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = CosmicStrings.label("section_sources", lang).uppercase(),
                            color = p.accent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = CosmicStrings.label("sources_body", lang),
                            color = p.textSecondary,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}

private fun countLabel(count: Int, lang: Language): String =
    if (count == 1) VedicStrings.label("note_single", lang)
    else "$count ${VedicStrings.label("topics_word", lang)}"

@Composable
private fun SubPageTopBar(
    title: String,
    countLabel: String?,
    onBack: () -> Unit
) {
    val p = LocalNimeshaPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "Back",
                tint = p.textPrimary
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = title,
            color = p.textPrimary,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (countLabel != null) {
            Text(
                text = countLabel,
                color = p.textSecondary,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun TopicGridCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badge: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalNimeshaPalette.current
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = p.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(p.accent.copy(alpha = 0.16f), RoundedCornerShape(11.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = p.accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = badge,
                    color = p.textSecondary,
                    fontSize = 11.5.sp,
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                color = p.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                color = p.textSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ConceptCard(
    entry: GuideEntry,
    lang: Language,
    highlighted: Boolean
) {
    val p = LocalNimeshaPalette.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = p.surface,
        tonalElevation = if (highlighted) 3.dp else 1.dp,
        border = if (highlighted) BorderStroke(1.2.dp, p.accent.copy(alpha = 0.65f)) else null
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = VedicGuide.categoryLabel(entry.topic.category, lang).uppercase(),
                color = p.accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.7.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = entry.title,
                color = p.textPrimary,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = entry.summary,
                color = p.gold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 16.5.sp
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = entry.detail,
                color = p.textSecondary,
                fontSize = 12.5.sp,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
private fun ReferenceTermRow(
    term: TermMeaning,
    onClick: () -> Unit
) {
    val p = LocalNimeshaPalette.current
    val qColor = qualityColor(term.quality)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = p.surface,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(8.dp).background(qColor, CircleShape))
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = term.title,
                    color = p.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = term.deityOrRuler,
                    color = p.textSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
