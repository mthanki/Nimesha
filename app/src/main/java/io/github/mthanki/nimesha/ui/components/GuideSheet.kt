package io.github.mthanki.nimesha.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.mthanki.nimesha.engine.GuideCategory
import io.github.mthanki.nimesha.engine.GuideEntry
import io.github.mthanki.nimesha.engine.GuideTopic
import io.github.mthanki.nimesha.engine.Language
import io.github.mthanki.nimesha.engine.TermMeaning
import io.github.mthanki.nimesha.engine.VedicGuide
import io.github.mthanki.nimesha.engine.VedicStrings
import io.github.mthanki.nimesha.ui.theme.LocalNimeshaPalette

sealed interface ExplainerTarget {
    data object FullGuide : ExplainerTarget
    data class Topic(val topic: GuideTopic) : ExplainerTarget
    data class Term(val meaning: TermMeaning) : ExplainerTarget
}

/**
 * Unified Material 3 ModalBottomSheet with clean single-scroll architecture:
 * - Zero nested/overlapping scroll containers!
 * - `fillMaxHeight(0.88f)` + fixed header + `LazyColumn(Modifier.weight(1f))` so
 *   both inner scrolling and swipe-down-to-dismiss work reliably from anywhere.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GuideBottomSheet(
    language: Language,
    target: ExplainerTarget,
    onNavigateTarget: (ExplainerTarget) -> Unit,
    onDismiss: () -> Unit
) {
    val p = LocalNimeshaPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedCategory by remember { mutableStateOf<GuideCategory?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle(color = p.textSecondary.copy(alpha = 0.45f)) },
        containerColor = p.background,
        contentColor = p.textPrimary
    ) {
        when (target) {
            is ExplainerTarget.Term -> {
                val m = target.meaning
                val qColor = qualityColor(m.quality)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 28.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = qColor.copy(alpha = 0.16f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.size(6.dp).background(qColor, CircleShape))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = qualityLabel(m.quality).uppercase(),
                                    color = qColor,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp
                                )
                            }
                        }
                        Text(
                            text = VedicGuide.categoryLabel(m.categoryTopic.category, language).uppercase(),
                            color = p.textSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.7.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = m.title,
                        color = p.textPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = m.deityOrRuler,
                        color = p.gold,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = p.surface,
                        tonalElevation = 1.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = m.meaning,
                                color = p.textPrimary,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Medium,
                                lineHeight = 19.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = m.guidance,
                                color = p.textSecondary,
                                fontSize = 13.5.sp,
                                lineHeight = 20.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilledTonalButton(
                            onClick = { onNavigateTarget(ExplainerTarget.Topic(m.categoryTopic)) },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = p.accent.copy(alpha = 0.22f),
                                contentColor = p.accent
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Learn more",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = onDismiss,
                            border = BorderStroke(1.dp, p.border)
                        ) {
                            Text(
                                text = VedicStrings.label("close", language),
                                color = p.textSecondary,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            is ExplainerTarget.Topic -> {
                val entry = VedicGuide.entry(target.topic, language)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 28.dp)
                ) {
                    Text(
                        text = VedicGuide.categoryLabel(target.topic.category, language).uppercase(),
                        color = p.accent,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = entry.title,
                        color = p.textPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = p.surface,
                        tonalElevation = 1.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = entry.summary,
                                color = p.gold,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 18.5.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = entry.detail,
                                color = p.textSecondary,
                                fontSize = 13.sp,
                                lineHeight = 19.5.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilledTonalButton(
                            onClick = { onNavigateTarget(ExplainerTarget.FullGuide) },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = p.accent.copy(alpha = 0.22f),
                                contentColor = p.accent
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = VedicStrings.label("view_full_guide", language),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = onDismiss,
                            border = BorderStroke(1.dp, p.border)
                        ) {
                            Text(
                                text = VedicStrings.label("close", language),
                                color = p.textSecondary,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            ExplainerTarget.FullGuide -> {
                val entries = remember(language, selectedCategory) {
                    val all = VedicGuide.allEntries(language)
                    if (selectedCategory == null) all else all.filter { it.topic.category == selectedCategory }
                }
                // Single clean vertical layout: fixed header + non-scrolling FlowRow + ONE LazyColumn(weight(1f)).
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.88f)
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = VedicStrings.label("guide", language),
                        color = p.textPrimary,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = VedicStrings.label("guide_subtitle", language),
                        color = p.textSecondary,
                        fontSize = 12.5.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text(VedicStrings.label("all", language), fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = p.accent.copy(alpha = 0.22f),
                                selectedLabelColor = p.accent,
                                containerColor = p.surfaceElevated,
                                labelColor = p.textSecondary
                            ),
                            border = null
                        )
                        GuideCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(VedicGuide.categoryLabel(cat, language), fontSize = 12.sp) },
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
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(entries, key = { it.topic.name }) { entry ->
                            GuideCard(entry, language)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideCard(entry: GuideEntry, lang: Language) {
    val p = LocalNimeshaPalette.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = p.surface,
        tonalElevation = 1.dp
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
