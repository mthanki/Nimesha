package io.github.mthanki.nimesha.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class VedicTimeTest {

    @Test
    fun puranicConstantsMatchVishnuPurana13() {
        assertEquals(15L, VedicTime.NIMESHAS_PER_KASHTHA)
        assertEquals(30L, VedicTime.KASHTHAS_PER_KALA)
        assertEquals(30L, VedicTime.KALAS_PER_MUHURTA)
        assertEquals(30L, VedicTime.MUHURTAS_PER_AHORATRA)
        assertEquals(405_000L, VedicTime.NIMESHAS_PER_AHORATRA)
        assertEquals(13_500L, VedicTime.NIMESHAS_PER_MUHURTA)
        assertEquals(450L, VedicTime.NIMESHAS_PER_KALA)
    }

    @Test
    fun puranicRoundTripExactAcrossBounds() {
        val samples = listOf(0L, 1L, 14L, 15L, 449L, 450L, 13_499L, 13_500L, 202_500L, 404_998L, 404_999L)
        for (total in samples) {
            val p = VedicTime.fromTotalNimeshas(total)
            assertEquals(total, p.totalNimeshas)
            assertTrue(p.muhurta in 0..29)
            assertTrue(p.kala in 0..29)
            assertTrue(p.kashtha in 0..29)
            assertTrue(p.nimesha in 0..14)
            assertEquals(total, VedicTime.toTotalNimeshas(p.muhurta, p.kala, p.kashtha, p.nimesha))
        }
    }

    @Test
    fun puranicAverageBlinkPulseIs213Ms() {
        val rise = Instant.parse("2026-03-21T01:00:00Z")
        val nextRise = rise.plusSeconds(86_400L)
        val midday = rise.plusSeconds(43_200L)
        val p = VedicTime.toPuranic(midday, rise, nextRise)
        assertEquals(15, p.muhurta)
        assertEquals(0, p.kala)
        assertEquals(0, p.kashtha)
        assertEquals(0, p.nimesha)
        assertEquals(213.3333, p.avgNimeshaMs, 0.01)
    }

    @Test
    fun siddhanticConstantsAndRoundTripExact() {
        assertEquals(216_000L, VedicTime.VIPALAS_PER_AHORATRA)
        val samples = listOf(0L, 59L, 60L, 3_599L, 3_600L, 108_000L, 215_999L)
        for (total in samples) {
            val s = VedicTime.fromTotalVipalas(total)
            assertEquals(total, s.totalVipalas)
            assertTrue(s.ghati in 0..59)
            assertTrue(s.pala in 0..59)
            assertTrue(s.vipala in 0..59)
            assertEquals(total, VedicTime.toTotalVipalas(s.ghati, s.pala, s.vipala))
        }
    }

    @Test
    fun siddhanticMiddayIs30GhatiAndScaleRatioExact() {
        val rise = Instant.parse("2026-06-21T00:25:00Z")
        val nextRise = rise.plusSeconds(86_400L)
        val quarter = rise.plusSeconds(21_600L)
        val p = VedicTime.toPuranic(quarter, rise, nextRise)
        val s = VedicTime.toSiddhantic(quarter, rise, nextRise)
        assertEquals(7, p.muhurta)
        assertEquals(15, p.kala)
        assertEquals(15, s.ghati)
        assertEquals(0, s.pala)
    }
}
