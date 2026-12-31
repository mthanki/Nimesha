package io.github.mthanki.nimesha.engine

import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class ClockFormat {
    HOUR_12,
    HOUR_24
}

/**
 * Pure Kotlin time formatting helpers supporting 12-hour AM/PM (default) and 24-hour clocks.
 * Compact same-meridiem range formatting keeps narrow 720px screens & widgets crisp.
 */
object TimeFormat {
    private val FMT_24_HM = DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH)
    private val FMT_24_HMS = DateTimeFormatter.ofPattern("HH:mm:ss", Locale.ENGLISH)
    private val FMT_12_HM = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH)
    private val FMT_12_HM_NO_AMPM = DateTimeFormatter.ofPattern("h:mm", Locale.ENGLISH)
    private val FMT_12_HMS = DateTimeFormatter.ofPattern("h:mm:ss a", Locale.ENGLISH)

    fun formatLocal(time: LocalTime, format: ClockFormat): String =
        if (format == ClockFormat.HOUR_12) FMT_12_HM.format(time) else FMT_24_HM.format(time)

    fun format(instant: Instant, zone: ZoneId, format: ClockFormat): String =
        formatLocal(instant.atZone(zone).toLocalTime(), format)

    fun formatWithSeconds(instant: Instant, zone: ZoneId, format: ClockFormat): String {
        val lt = instant.atZone(zone).toLocalTime()
        return if (format == ClockFormat.HOUR_12) FMT_12_HMS.format(lt) else FMT_24_HMS.format(lt)
    }

    fun formatRangeLocal(start: LocalTime, end: LocalTime, format: ClockFormat): String {
        if (format == ClockFormat.HOUR_24) {
            return "${FMT_24_HM.format(start)}–${FMT_24_HM.format(end)}"
        }
        val startIsAm = start.hour < 12
        val endIsAm = end.hour < 12
        return if (startIsAm == endIsAm) {
            val suffix = if (endIsAm) "AM" else "PM"
            "${FMT_12_HM_NO_AMPM.format(start)}–${FMT_12_HM_NO_AMPM.format(end)} $suffix"
        } else {
            "${FMT_12_HM.format(start)}–${FMT_12_HM.format(end)}"
        }
    }

    fun formatRange(start: Instant, end: Instant, zone: ZoneId, format: ClockFormat): String =
        formatRangeLocal(start.atZone(zone).toLocalTime(), end.atZone(zone).toLocalTime(), format)
}
