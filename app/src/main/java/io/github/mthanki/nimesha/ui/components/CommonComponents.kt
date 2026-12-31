package io.github.mthanki.nimesha.ui.components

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
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material3.Icon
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

fun formatTimeWithSeconds(instant: Instant, zone: ZoneId, format: ClockFormat = ClockFormat.HOUR_12): String =
    TimeFormat.formatWithSeconds(instant, zone, format)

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
fun NimeshaCard(
    modifier: Modifier = Modifier,
    accentBorder: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val p = LocalNimeshaPalette.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = p.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (accentBorder) p.accent.copy(alpha = 0.45f) else p.border
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            content = content
        )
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
                .let { if (onHelpClick != null) it.clickable(onClick = onHelpClick) else it }
        ) {
            Text(
                text = title.uppercase(),
                color = p.accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.85.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (onHelpClick != null) {
                Spacer(modifier = Modifier.width(5.dp))
                Icon(
                    imageVector = Icons.Outlined.HelpOutline,
                    contentDescription = "Explain $title",
                    tint = p.textSecondary.copy(alpha = 0.72f),
                    modifier = Modifier.size(13.dp)
                )
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = trailing,
                color = p.textSecondary,
                fontSize = 10.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun PillChip(
    text: String,
    selected: Boolean = false,
    accentColor: Color? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val p = LocalNimeshaPalette.current
    val activeColor = accentColor ?: p.accent
    val bg = if (selected) activeColor.copy(alpha = 0.18f) else p.surfaceElevated
    val border = if (selected) activeColor.copy(alpha = 0.6f) else p.border
    val fg = if (selected) activeColor else p.textSecondary

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .let { if (onClick != null) it.clickable(onClick = onClick) else it },
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Text(
            text = text,
            color = fg,
            fontSize = 11.5.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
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
            .let { if (onClick != null) it.clip(RoundedCornerShape(8.dp)).clickable(onClick = onClick) else it }
            .padding(vertical = 4.dp),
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
            Text(
                text = value,
                color = valueColor ?: p.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (sub != null) {
                Text(
                    text = sub,
                    color = p.textSecondary,
                    fontSize = 10.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
