package io.github.mthanki.nimesha.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.mthanki.nimesha.engine.GuideTopic
import io.github.mthanki.nimesha.engine.Language
import io.github.mthanki.nimesha.engine.TermMeaning
import io.github.mthanki.nimesha.engine.VedicGuide
import io.github.mthanki.nimesha.engine.VedicStrings
import io.github.mthanki.nimesha.ui.theme.LocalNimeshaPalette

sealed interface ExplainerTarget {
    data class Topic(val topic: GuideTopic) : ExplainerTarget
    data class Term(val meaning: TermMeaning) : ExplainerTarget
}

/**
 * Focused 1-tap Material 3 explainer bottom sheet.
 * "Learn more" closes the sheet and navigates straight to the dedicated Guide tab!
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TermExplainerSheet(
    language: Language,
    target: ExplainerTarget,
    onOpenInGuideTab: (GuideTopic, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val p = LocalNimeshaPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
                val eyebrowText = m.eyebrow.ifBlank {
                    VedicGuide.categoryLabel(m.categoryTopic.category, language)
                }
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
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp
                                )
                            }
                        }
                        Text(
                            text = eyebrowText.uppercase(),
                            color = p.textSecondary,
                            fontSize = 11.5.sp,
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
                            onClick = { onOpenInGuideTab(m.categoryTopic, m.openCosmicGuide) },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = p.accent.copy(alpha = 0.22f),
                                contentColor = p.accent
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = VedicStrings.label("learn_more", language),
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
                        fontSize = 12.sp,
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
                            onClick = { onOpenInGuideTab(target.topic, false) },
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
        }
    }
}
