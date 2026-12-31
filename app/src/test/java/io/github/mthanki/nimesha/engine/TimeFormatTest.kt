package io.github.mthanki.nimesha.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime

class TimeFormatTest {

    @Test
    fun twelveHourBoundaryEdgeCases() {
        assertEquals("12:00 AM", TimeFormat.formatLocal(LocalTime.of(0, 0), ClockFormat.HOUR_12))
        assertEquals("12:05 AM", TimeFormat.formatLocal(LocalTime.of(0, 5), ClockFormat.HOUR_12))
        assertEquals("7:20 AM", TimeFormat.formatLocal(LocalTime.of(7, 20), ClockFormat.HOUR_12))
        assertEquals("12:00 PM", TimeFormat.formatLocal(LocalTime.of(12, 0), ClockFormat.HOUR_12))
        assertEquals("12:05 PM", TimeFormat.formatLocal(LocalTime.of(12, 5), ClockFormat.HOUR_12))
        assertEquals("6:04 PM", TimeFormat.formatLocal(LocalTime.of(18, 4), ClockFormat.HOUR_12))
        assertEquals("11:59 PM", TimeFormat.formatLocal(LocalTime.of(23, 59), ClockFormat.HOUR_12))
    }

    @Test
    fun twentyFourHourFormatPreserved() {
        assertEquals("00:05", TimeFormat.formatLocal(LocalTime.of(0, 5), ClockFormat.HOUR_24))
        assertEquals("12:05", TimeFormat.formatLocal(LocalTime.of(12, 5), ClockFormat.HOUR_24))
        assertEquals("18:04", TimeFormat.formatLocal(LocalTime.of(18, 4), ClockFormat.HOUR_24))
    }

    @Test
    fun rangesCompactSameMeridiemAndExplicitCrossMeridiem() {
        assertEquals(
            "7:51–8:44 PM",
            TimeFormat.formatRangeLocal(LocalTime.of(19, 51), LocalTime.of(20, 44), ClockFormat.HOUR_12)
        )
        assertEquals(
            "12:05–12:50 AM",
            TimeFormat.formatRangeLocal(LocalTime.of(0, 5), LocalTime.of(0, 50), ClockFormat.HOUR_12)
        )
        assertEquals(
            "11:38 AM–12:21 PM",
            TimeFormat.formatRangeLocal(LocalTime.of(11, 38), LocalTime.of(12, 21), ClockFormat.HOUR_12)
        )
        assertEquals(
            "11:38–12:21",
            TimeFormat.formatRangeLocal(LocalTime.of(11, 38), LocalTime.of(12, 21), ClockFormat.HOUR_24)
        )
    }

    @Test
    fun guideEntriesPopulatedInAllFourLanguages() {
        for (lang in Language.entries) {
            val entries = VedicGuide.allEntries(lang)
            assertEquals(GuideTopic.entries.size, entries.size)
            for (e in entries) {
                assertFalse("Blank title for ${e.topic} in $lang", e.title.isBlank())
                assertFalse("Blank summary for ${e.topic} in $lang", e.summary.isBlank())
                assertFalse("Blank detail for ${e.topic} in $lang", e.detail.isBlank())
            }
        }
    }

    @Test
    fun gujaratiSamvatsarasHaveNoDevanagariFallback() {
        for (i in 0 until 60) {
            val s = VedicStrings.samvatsara(i, Language.GU)
            val hasDevanagari = s.any { it in '\u0900'..'\u097F' }
            assertTrue("Expected pure Gujarati script for Samvatsara #$i, got '$s'", !hasDevanagari)
        }
        assertEquals("પરાભવ", VedicStrings.samvatsara(39, Language.GU))
    }
}
