package io.github.mthanki.nimesha.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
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
import io.github.mthanki.nimesha.engine.VedicGuide
import io.github.mthanki.nimesha.engine.VedicStrings
import io.github.mthanki.nimesha.ui.theme.LocalNimeshaPalette

/**
 * Focused tap-to-explain sheet (when [focusedTopic] is non-null) OR full searchable-by-category
 * "What does all this mean?" guide (when [focusedTopic] is null).
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GuideBottomSheet(
    language: Language,
    focusedTopic: GuideTopic?,
    onSwitchToFullGuide: () -> Unit,
    onDismiss: () -> Unit
) {
    val p = LocalNimeshaPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedCategory by remember { mutableStateOf<GuideCategory?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = p.background,
        contentColor = p.textPrimary
    ) {
        if (focusedTopic != null) {
            val entry = VedicGuide.entry(focusedTopic, language)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 6.dp)
            ) {
                Text(
                    text = VedicGuide.categoryLabel(focusedTopic.category, language).uppercase(),
                    color = p.accent,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = entry.title,
                    color = p.textPrimary,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = p.surface,
                    border = BorderStroke(1.dp, p.accent.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = entry.summary,
                            color = p.gold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = entry.detail,
                            color = p.textSecondary,
                            fontSize = 13.sp,
                            lineHeight = 19.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PillChip(
                        text = VedicStrings.label("view_full_guide", language),
                        selected = true,
                        onClick = onSwitchToFullGuide
                    )
                    PillChip(
                        text = VedicStrings.label("close", language),
                        selected = false,
                        onClick = onDismiss
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        } else {
            val entries = remember(language, selectedCategory) {
                val all = VedicGuide.allEntries(language)
                if (selectedCategory == null) all else all.filter { it.topic.category == selectedCategory }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 600.dp)
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = VedicStrings.label("guide", language),
                    color = p.textPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = VedicStrings.label("guide_subtitle", language),
                    color = p.textSecondary,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PillChip(
                        text = VedicStrings.label("all", language),
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null }
                    )
                    GuideCategory.entries.forEach { cat ->
                        PillChip(
                            text = VedicGuide.categoryLabel(cat, language),
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(p.background),
                    contentPadding = PaddingValues(bottom = 26.dp),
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

@Composable
private fun GuideCard(entry: GuideEntry, lang: Language) {
    val p = LocalNimeshaPalette.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = p.surface,
        border = BorderStroke(1.dp, p.border)
    ) {
        Column(modifier = Modifier.padding(13.dp)) {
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
                fontSize = 14.sp,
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
                fontSize = 12.sp,
                lineHeight = 17.5.sp
            )
        }
    }
}
