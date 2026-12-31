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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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

private enum class GuideFilter { ALL, TIME, DAY, CALENDAR, REFERENCE, WIDGETS }

private data class ReferenceSection(
    val id: String,
    val title: String,
    val count: Int,
    val entries: List<TermMeaning>
)

/**
 * Dedicated 5th bottom-nav tab: full offline Vedic & Panchang reference hub.
 * Single silky LazyColumn with real-time search, category FilterChips,
 * 20 concept cards, and 6 interactive collapsible Reference accordions
 * (tapping any term opens its 1-tap meaning sheet!).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GuideScreen(
    prefs: UserPreferences,
    highlightedTopic: GuideTopic?,
    onClearHighlight: () -> Unit,
    onExplain: (ExplainerTarget) -> Unit
) {
    val p = LocalNimeshaPalette.current
    val lang = prefs.panchang.language
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(GuideFilter.ALL) }
    var expandedRefs by remember { mutableStateOf(setOf("choghadiya")) }
    val listState = rememberLazyListState()

    val allTopics = remember(lang) { VedicGuide.allEntries(lang) }
    val allRefSections = remember(lang) {
        listOf(
            ReferenceSection(
                "muhurta",
                VedicStrings.label("muhurta", lang) + " (30)",
                30,
                (0 until 30).map { VedicMeanings.muhurta(it, lang) }
            ),
            ReferenceSection(
                "choghadiya",
                VedicStrings.label("choghadiya", lang) + " (7)",
                7,
                (0 until 7).map { VedicMeanings.choghadiya(it, lang) }
            ),
            ReferenceSection(
                "nakshatra",
                VedicStrings.label("nakshatra", lang) + " (27)",
                27,
                (0 until 27).map { VedicMeanings.nakshatra(it, lang) }
            ),
            ReferenceSection(
                "tithi",
                VedicStrings.label("tithi", lang) + " (15)",
                15,
                (0 until 15).map { VedicMeanings.tithi(TithiInfo(it, Paksha.SHUKLA, it + 1, Instant.EPOCH), lang) }
            ),
            ReferenceSection(
                "hora",
                VedicStrings.label("hora", lang) + " (7)",
                7,
                (0 until 7).map { VedicMeanings.hora(it, lang) }
            ),
            ReferenceSection(
                "prahar",
                VedicStrings.label("prahar", lang) + " (8)",
                8,
                (0 until 8).map { VedicMeanings.prahar(it, lang) }
            )
        )
    }

    // Jump straight to the highlighted topic when navigated from a 1-tap popup's "Learn more"
    LaunchedEffect(highlightedTopic) {
        if (highlightedTopic != null) {
            query = ""
            filter = when (highlightedTopic.category) {
                GuideCategory.TIME -> GuideFilter.TIME
                GuideCategory.DAY -> GuideFilter.DAY
                GuideCategory.CALENDAR -> GuideFilter.CALENDAR
                GuideCategory.WIDGETS -> GuideFilter.WIDGETS
            }
            val idx = allTopics.filter { it.topic.category == highlightedTopic.category }
                .indexOfFirst { it.topic == highlightedTopic }
            if (idx >= 0) {
                listState.animateScrollToItem(idx + 1)
            }
        }
    }

    val q = query.trim().lowercase()
    val filteredTopics = remember(allTopics, filter, q) {
        if (filter == GuideFilter.REFERENCE) emptyList()
        else allTopics.filter { entry ->
            val catOk = when (filter) {
                GuideFilter.ALL -> true
                GuideFilter.TIME -> entry.topic.category == GuideCategory.TIME
                GuideFilter.DAY -> entry.topic.category == GuideCategory.DAY
                GuideFilter.CALENDAR -> entry.topic.category == GuideCategory.CALENDAR
                GuideFilter.WIDGETS -> entry.topic.category == GuideCategory.WIDGETS
                GuideFilter.REFERENCE -> false
            }
            val qOk = q.isEmpty() ||
                entry.title.lowercase().contains(q) ||
                entry.summary.lowercase().contains(q) ||
                entry.detail.lowercase().contains(q) ||
                VedicGuide.entry(entry.topic, Language.EN).title.lowercase().contains(q)
            catOk && qOk
        }
    }

    val filteredRefs = remember(allRefSections, filter, q) {
        if (filter != GuideFilter.ALL && filter != GuideFilter.REFERENCE) emptyList()
        else allRefSections.mapNotNull { sec ->
            if (q.isEmpty()) sec
            else {
                val hits = sec.entries.filterIndexed { idx, m ->
                    val enMatch = when (sec.id) {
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
                        enMatch.lowercase().contains(q)
                }
                if (hits.isEmpty()) null else sec.copy(entries = hits, count = hits.size)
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
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = query,
            onValueChange = {
                query = it
                if (highlightedTopic != null) onClearHighlight()
            },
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
                unfocusedBorderColor = p.border.copy(alpha = 0.7f),
                focusedContainerColor = p.surface,
                unfocusedContainerColor = p.surface,
                focusedTextColor = p.textPrimary,
                unfocusedTextColor = p.textPrimary
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            val chips = listOf(
                GuideFilter.ALL to VedicStrings.label("all", lang),
                GuideFilter.TIME to VedicGuide.categoryLabel(GuideCategory.TIME, lang),
                GuideFilter.DAY to VedicGuide.categoryLabel(GuideCategory.DAY, lang),
                GuideFilter.CALENDAR to VedicGuide.categoryLabel(GuideCategory.CALENDAR, lang),
                GuideFilter.REFERENCE to VedicStrings.label("reference", lang),
                GuideFilter.WIDGETS to VedicGuide.categoryLabel(GuideCategory.WIDGETS, lang)
            )
            chips.forEach { (f, label) ->
                FilterChip(
                    selected = filter == f,
                    onClick = {
                        filter = f
                        if (highlightedTopic != null) onClearHighlight()
                    },
                    label = { Text(label, fontSize = 11.5.sp, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = p.accent.copy(alpha = 0.22f),
                        selectedLabelColor = p.accent,
                        containerColor = p.surfaceElevated,
                        labelColor = p.textSecondary
                    ),
                    border = null
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredTopics, key = { "topic_${it.topic.name}" }) { entry ->
                ConceptCard(
                    entry = entry,
                    lang = lang,
                    highlighted = entry.topic == highlightedTopic
                )
            }

            if (filteredRefs.isNotEmpty()) {
                item(key = "ref_header") {
                    Text(
                        text = VedicStrings.label("reference", lang).uppercase(),
                        color = p.accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.9.sp,
                        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                    )
                }

                items(filteredRefs, key = { "ref_${it.id}" }) { section ->
                    val expanded = (section.id in expandedRefs) || q.isNotEmpty()
                    ReferenceAccordion(
                        section = section,
                        expanded = expanded,
                        onToggle = {
                            expandedRefs = if (expanded) expandedRefs - section.id else expandedRefs + section.id
                        },
                        onSelectTerm = { onExplain(ExplainerTarget.Term(it)) }
                    )
                }
            }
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
private fun ReferenceAccordion(
    section: ReferenceSection,
    expanded: Boolean,
    onToggle: () -> Unit,
    onSelectTerm: (TermMeaning) -> Unit
) {
    val p = LocalNimeshaPalette.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = p.surface,
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 15.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = section.title,
                    color = p.textPrimary,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = p.accent
                )
            }
            if (expanded) {
                HorizontalDivider(color = p.border.copy(alpha = 0.45f))
                section.entries.forEachIndexed { idx, term ->
                    val qColor = qualityColor(term.quality)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectTerm(term) }
                            .padding(horizontal = 15.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .background(qColor, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = term.title,
                                color = p.textPrimary,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = term.deityOrRuler,
                                color = p.textSecondary,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (idx < section.entries.lastIndex) {
                        HorizontalDivider(
                            color = p.border.copy(alpha = 0.28f),
                            modifier = Modifier.padding(start = 32.dp)
                        )
                    }
                }
            }
        }
    }
}
