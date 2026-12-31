package io.github.mthanki.nimesha.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.mthanki.nimesha.engine.ChoghadiyaQuality
import io.github.mthanki.nimesha.engine.ClockFormat
import io.github.mthanki.nimesha.engine.TimeFormat
import io.github.mthanki.nimesha.ui.theme.LocalNimeshaPalette
import java.time.Instant
import java.time.ZoneId

fun formatTime(instant: Instant, zone: ZoneId, format: ClockFormat = ClockFormat.HOUR_12): String =
    TimeFormat.format(instant, zone, format)

fun formatRange(start: Instant, end: Instant, zone: ZoneId, format: ClockFormat = ClockFormat.HOUR_12): String =
    TimeFormat.formatRange(start, end, zone, format)

fun formatDurationShort(from: Instant, to: Instant): String {
    val sec = ((to.toEpochMilli() - from.toEpochMilli()) / 1000L).coerceAtLeast(0L)
    val h = sec / 3600L
    val m = (sec % 3600L) / 60L
    val s = sec % 60L
    return if (h > 0) "%dh %02dm".format(h, m) else "%02d:%02d".format(m, s)
}

@Composable
fun qualityColor(quality: ChoghadiyaQuality): Color {
    val p = LocalNimeshaPalette.current
    return when (quality) {
        ChoghadiyaQuality.BEST -> p.auspicious
        ChoghadiyaQuality.GOOD -> p.gold
        ChoghadiyaQuality.NEUTRAL -> p.neutral
        ChoghadiyaQuality.AVOID -> p.caution
    }
}

@Composable
fun qualityLabel(quality: ChoghadiyaQuality): String = when (quality) {
    ChoghadiyaQuality.BEST -> "Best"
    ChoghadiyaQuality.GOOD -> "Good"
    ChoghadiyaQuality.NEUTRAL -> "Neutral"
    ChoghadiyaQuality.AVOID -> "Caution"
}

/**
 * Genuine Material 3 tonal card tier — clean surfaceContainer separation without
 * repetitive hairline borders on every card. Subtle gold/saffron accent border is
 * reserved strictly for hero/active highlight cards.
 */
@Composable
fun NimeshaCard(
    modifier: Modifier = Modifier,
    accentBorder: Boolean = false,
    elevated: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val p = LocalNimeshaPalette.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = if (elevated) p.surfaceElevated else p.surface,
        tonalElevation = if (accentBorder) 3.dp else 1.dp,
        border = if (accentBorder) BorderStroke(1.dp, p.accent.copy(alpha = 0.36f)) else null
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun M3SegmentedToggle(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    showIcon: Boolean = true,
    compactText: Boolean = false,
    weights: List<Float>? = null
) {
    val p = LocalNimeshaPalette.current
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        options.forEachIndexed { idx, label ->
            val selected = idx == selectedIndex
            val w = weights?.getOrNull(idx) ?: 1f
            SegmentedButton(
                selected = selected,
                onClick = { onSelect(idx) },
                modifier = Modifier.weight(w),
                shape = SegmentedButtonDefaults.itemShape(index = idx, count = options.size),
                icon = if (showIcon) {
                    { SegmentedButtonDefaults.Icon(active = selected) }
                } else {
                    {}
                },
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = p.accent.copy(alpha = 0.22f),
                    activeContentColor = p.accent,
                    activeBorderColor = p.accent.copy(alpha = 0.50f),
                    inactiveContainerColor = p.surfaceElevated,
                    inactiveContentColor = p.textSecondary,
                    inactiveBorderColor = p.border.copy(alpha = 0.7f)
                ),
                label = {
                    Text(
                        text = label,
                        fontSize = if (compactText) 11.5.sp else 12.5.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    trailing: String? = null,
    onHelpClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val p = LocalNimeshaPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(8.dp))
                .let { if (onHelpClick != null) it.clickable(onClick = onHelpClick) else it }
                .padding(vertical = 2.dp)
        ) {
            Text(
                text = title.uppercase(),
                color = p.accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.85.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (onHelpClick != null) {
                Spacer(modifier = Modifier.width(5.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                    contentDescription = "Explain $title",
                    tint = p.textSecondary.copy(alpha = 0.75f),
                    modifier = Modifier.size(14.dp)
                )
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = trailing,
                color = p.textSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun KeyValueRow(
    label: String,
    value: String,
    sub: String? = null,
    valueColor: Color? = null,
    dotColor: Color? = null,
    onClick: (() -> Unit)? = null
) {
    val p = LocalNimeshaPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(0.42f)
        ) {
            if (dotColor != null) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(dotColor, CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = label,
                color = p.textSecondary,
                fontSize = 12.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Column(
            modifier = Modifier.weight(0.58f),
            horizontalAlignment = Alignment.End
        ) {
            AnimatedContent(
                targetState = value,
                contentAlignment = Alignment.CenterEnd,
                transitionSpec = {
                    (slideInVertically(tween(180)) { it / 3 } + fadeIn(tween(150)))
                        .togetherWith(slideOutVertically(tween(140)) { -it / 3 } + fadeOut(tween(120)))
                },
                label = "kv_value"
            ) { v ->
                Text(
                    text = v,
                    color = valueColor ?: p.textPrimary,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (sub != null) {
                Text(
                    text = sub,
                    color = p.textSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
