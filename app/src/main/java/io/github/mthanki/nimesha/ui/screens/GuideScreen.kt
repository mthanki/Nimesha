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
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Close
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.mthanki.nimesha.data.UserPreferences
import io.github.mthanki.nimesha.engine.GuideCategory
import io.github.mthanki.nimesha.engine.GuideEntry
import io.github.mthanki.nimesha.engine.GuideTopic
import io.github.mthanki.nimesha.engine.Language
import io.github.mthanki.nimesha.engine.Paksha
import io.github.mthanki.nimesha.engine.TermMeaning
import io.github.mthanki.nimesha.engine.TithiInfo
import io.github.mthanki.nimesha.engine.VedicGuide
import io.github.mthanki.nimesha.engine.VedicMeanings
import io.github.mthanki.nimesha.engine.VedicStrings
import io.github.mthanki.nimesha.ui.components.ExplainerTarget
import io.github.mthanki.nimesha.ui.components.qualityColor
import io.github.mthanki.nimesha.ui.theme.LocalNimeshaPalette
import java.time.Instant

private sealed interface GuideDestination {
    data object Hub : GuideDestination
    data class TopicPage(val category: GuideCategory) : GuideDestination
    data class ReferencePage(val refId: String) : GuideDestination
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
    prefs: UserPreferences,
    highlightedTopic: GuideTopic?,
    hubResetKey: Int,
    onClearHighlight: () -> Unit,
    onExplain: (ExplainerTarget) -> Unit
) {
    val p = LocalNimeshaPalette.current
    val lang = prefs.panchang.language
    var query by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf<GuideDestination>(GuideDestination.Hub) }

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

    // System back inside a drill-down returns smoothly to the Guide Hub
    BackHandler(enabled = destination != GuideDestination.Hub) {
        destination = GuideDestination.Hub
        onClearHighlight()
    }

    when (val dest = destination) {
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
                    fontSize = 11.5.sp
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

                        // Reference Dictionary header
                        item(key = "ref_title") {
                            Text(
                                text = VedicStrings.label("reference_dict", lang).uppercase(),
                                color = p.accent,
                                fontSize = 11.sp,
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
                                            Text(
                                                text = "${sec.entries.size}",
                                                color = p.textSecondary,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                                contentDescription = null,
                                                tint = p.textSecondary.copy(alpha = 0.7f),
                                                modifier = Modifier.size(18.dp)
                                            )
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
                                        fontSize = 10.5.sp,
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
                fontSize = 11.5.sp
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
                    fontSize = 10.sp,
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
                fontSize = 11.sp,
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
                fontSize = 9.5.sp,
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
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = p.textSecondary.copy(alpha = 0.65f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
