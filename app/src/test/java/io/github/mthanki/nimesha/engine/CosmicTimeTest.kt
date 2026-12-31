package io.github.mthanki.nimesha.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigInteger
import java.time.LocalDate

class CosmicTimeTest {
    @Test
    fun canonicalIdentitiesAreExact() {
        assertEquals(
            CosmicTime.MAHAYUGA_YEARS,
            CosmicTime.SATYA_YEARS + CosmicTime.TRETA_YEARS + CosmicTime.DWAPARA_YEARS + CosmicTime.KALI_YEARS
        )
        assertEquals(4_320_000L, CosmicTime.MAHAYUGA_YEARS)
        assertEquals(306_720_000L, CosmicTime.MANVANTARA_YEARS)
        assertEquals(1_728_000L, CosmicTime.MANVANTARA_SANDHI_YEARS)
        assertEquals(4_320_000_000L, CosmicTime.KALPA_YEARS)
        assertEquals(1_000L * CosmicTime.MAHAYUGA_YEARS, CosmicTime.KALPA_YEARS)
        assertEquals(8_640_000_000L, CosmicTime.BRAHMA_AHORATRA_YEARS)
        assertEquals(3_110_400_000_000L, CosmicTime.BRAHMA_YEAR_YEARS)
        assertEquals(155_520_000_000_000L, CosmicTime.PARARDHA_YEARS)
        assertEquals(311_040_000_000_000L, CosmicTime.MAHAKALPA_YEARS)
        assertEquals(2L * CosmicTime.PARARDHA_YEARS, CosmicTime.MAHAKALPA_YEARS)
        assertEquals(1_972_944_000L, CosmicTime.KALPA_ELAPSED_BEFORE_KALI)
        assertEquals(1_955_880_000L, CosmicTime.SRISHTI_ELAPSED_BEFORE_KALI)
        assertEquals(17_064_000L, CosmicTime.KALPA_ELAPSED_BEFORE_KALI - CosmicTime.SRISHTI_ELAPSED_BEFORE_KALI)
    }

    @Test
    fun dynamicKaliYugaRolloverFollowsChaitraShuklaPratipada() {
        val ahmedabad = CityCatalog.byId("ahmedabad")

        val jan2026 = CosmicTime.computeForDate(LocalDate.of(2026, 1, 1), ahmedabad)
        assertEquals(5_126L, jan2026.kaliCompletedYears)
        assertEquals(5_127L, jan2026.kaliRunningYear)

        val may2026 = CosmicTime.computeForDate(LocalDate.of(2026, 5, 1), ahmedabad)
        assertEquals(5_127L, may2026.kaliCompletedYears)
        assertEquals(5_128L, may2026.kaliRunningYear)

        val jan2027 = CosmicTime.computeForDate(LocalDate.of(2027, 1, 1), ahmedabad)
        assertEquals(5_127L, jan2027.kaliCompletedYears)
        assertEquals(5_128L, jan2027.kaliRunningYear)
        assertEquals(426_873L, jan2027.kaliRemainingYears)
        assertEquals(1_972_949_127L, jan2027.kalpaElapsedYears)
        assertEquals(1_955_885_127L, jan2027.srishtiSamvatYears)
        assertEquals(155_521_972_949_127L, jan2027.brahmaElapsedYears)
        assertEquals(51, jan2027.brahmaYearNumber)
        assertEquals(1, jan2027.brahmaDayInYear)
        assertTrue(jan2027.isSecondParardha)
        assertEquals("11:29 AM", jan2027.brahmaClockFormatted(ClockFormat.HOUR_12))

        val may2027 = CosmicTime.computeForDate(LocalDate.of(2027, 5, 1), ahmedabad)
        assertEquals(5_128L, may2027.kaliCompletedYears)
        assertEquals(5_129L, may2027.kaliRunningYear)
    }

    @Test
    fun fourteenManvantarasAndVaivasvataActive() {
        val snap = CosmicTime.compute(1948)
        assertEquals(14, snap.manvantaras.size)
        assertEquals("vaivasvata", snap.manvantaras[6].id)
        assertEquals(ManvantaraStatus.CURRENT, snap.manvantaras[6].status)
        assertEquals(6, snap.manvantaras.count { it.status == ManvantaraStatus.COMPLETED })
        assertEquals(7, snap.manvantaras.count { it.status == ManvantaraStatus.FUTURE })
    }

    @Test
    fun bigIntegerCosmicNimeshasAndFormattingNeverOverflow() {
        assertEquals(BigInteger("638604000000000000"), CosmicTime.KALPA_NIMESHAS)
        assertTrue(CosmicTime.MAHAKALPA_NIMESHAS > BigInteger.valueOf(Long.MAX_VALUE))
        assertEquals("311,040,000,000,000", CosmicTime.formatNumber(CosmicTime.MAHAKALPA_YEARS))
        val formattedKalpaNimeshas = CosmicTime.formatNumber(CosmicTime.KALPA_NIMESHAS)
        assertEquals("638,604,000,000,000,000", formattedKalpaNimeshas)
        val formattedMahaNimeshas = CosmicTime.formatNumber(CosmicTime.MAHAKALPA_NIMESHAS)
        assertTrue(formattedMahaNimeshas.contains(","))
        assertTrue(formattedMahaNimeshas.length > 25)
    }

    @Test
    fun allFourLanguagesPopulateCosmicStringsAndLadder() {
        val snap = CosmicTime.compute(1948)
        for (lang in Language.entries) {
            for (mode in HeroMode.entries) {
                assertTrue(CosmicStrings.heroModeTitle(mode, lang).isNotBlank())
            }
            assertTrue(CosmicStrings.label("cosmic_time", lang).isNotBlank())
            assertTrue(CosmicStrings.label("sources_body", lang).isNotBlank())
            val ladder = CosmicStrings.ladder(snap, lang)
            assertEquals(23, ladder.size)
            assertTrue(ladder.all { it.title.isNotBlank() && it.equivalence.isNotBlank() && it.durationLabel.isNotBlank() })
            for (id in CosmicTime.MANVANTARA_IDS) {
                assertTrue(CosmicStrings.manvantaraName(id, lang).isNotBlank())
            }
        }
    }
}
