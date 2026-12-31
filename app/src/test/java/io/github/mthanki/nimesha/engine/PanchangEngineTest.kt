package io.github.mthanki.nimesha.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime

class PanchangEngineTest {
    private val ahmedabad = CityCatalog.byId("ahmedabad")
    private val settings = PanchangSettings(city = ahmedabad)

    private fun atLocal(date: String, time: String, city: City = ahmedabad): Instant =
        ZonedDateTime.of(LocalDate.parse(date), LocalTime.parse(time), city.zoneId).toInstant()

    @Test
    fun dec31_2026AhmedabadCorePanchang() {
        val snap = PanchangEngine.compute(atLocal("2026-12-31", "09:00:00"), settings)
        // Thursday (Guruvara = 4)
        assertEquals(4, snap.varaIndex)
        // Vikram Samvat 2083 (both Kartikadi & Chaitradi after Nov 2026)
        assertEquals(2083, snap.vikramSamvatKartikadi)
        assertEquals(2083, snap.vikramSamvatChaitradi)
        assertEquals(1948, snap.shakaSamvat)
        assertEquals("Parabhava", VedicStrings.samvatsara(snap.samvatsaraIndex, Language.EN))
        // Amanta = Margashirsha (8), Purnimanta = Pausha (9)
        assertEquals(8, snap.amantaMaasIndex)
        assertEquals(9, snap.purnimantaMaasIndex)
        assertFalse(snap.isAdhikMaas)
        // Krishna Ashtami -> index 22 (15 + 7)
        assertEquals(22, snap.tithi.index)
        assertEquals(Paksha.KRISHNA, snap.tithi.paksha)
        assertEquals(8, snap.tithi.numberInPaksha)
        // Tithi end ~12:32 IST
        val tithiEndLocal = snap.tithi.end.atZone(ahmedabad.zoneId).toLocalTime()
        val tithiExpected = LocalTime.of(12, 32)
        val tithiDiffMin = kotlin.math.abs(Duration.between(tithiExpected, tithiEndLocal).toMinutes())
        assertTrue("Expected Krishna Ashtami end ~12:32 IST, got $tithiEndLocal (diff=${tithiDiffMin}m)", tithiDiffMin <= 5)
        // Nakshatra = Hasta (12) ending ~16:13 IST
        assertEquals(12, snap.nakshatra.index)
        val nakEndLocal = snap.nakshatra.end.atZone(ahmedabad.zoneId).toLocalTime()
        val nakDiffMin = kotlin.math.abs(Duration.between(LocalTime.of(16, 13), nakEndLocal).toMinutes())
        assertTrue("Expected Hasta end ~16:13 IST, got $nakEndLocal (diff=${nakDiffMin}m)", nakDiffMin <= 10)
        // Yoga = Shobhana (4)
        assertEquals(4, snap.yogaIndex)
        // Rahu Kaal Thursday slot 6 (~14:03–15:23)
        val rahuStart = snap.rahuKaal.start.atZone(ahmedabad.zoneId).toLocalTime()
        val rahuEnd = snap.rahuKaal.end.atZone(ahmedabad.zoneId).toLocalTime()
        assertTrue("Rahu start expected ~14:03 got $rahuStart", kotlin.math.abs(Duration.between(LocalTime.of(14, 3), rahuStart).toMinutes()) <= 3)
        assertTrue("Rahu end expected ~15:23 got $rahuEnd", kotlin.math.abs(Duration.between(LocalTime.of(15, 23), rahuEnd).toMinutes()) <= 3)
        // Abhijit Muhurta centered near midday (~12:21–13:03)
        val abhStart = snap.abhijitMuhurta.start.atZone(ahmedabad.zoneId).toLocalTime()
        assertTrue("Abhijit start expected ~12:21 got $abhStart", kotlin.math.abs(Duration.between(LocalTime.of(12, 21), abhStart).toMinutes()) <= 3)
        // Day Choghadiya Thursday: Shubh, Rog, Udveg, Chal, Labh, Amrit, Kaal, Shubh
        val dayChog = snap.choghadiyas.filter { it.isDay }.map { VedicStrings.choghadiya(it.nameIndex, Language.EN) }
        assertEquals(listOf("Shubh", "Rog", "Udveg", "Chal", "Labh", "Amrit", "Kaal", "Shubh"), dayChog)
        // 30 Muhurtas, Brahma is night #14 (index 28)
        assertEquals(30, snap.muhurtas.size)
        assertTrue(snap.brahmaMuhurta.isBrahma)
        assertEquals(28, snap.brahmaMuhurta.index)
        assertTrue(snap.brahmaMuhurta.end.isBefore(snap.nextSunrise))
    }

    @Test
    fun varaFlipsAtSunriseNotMidnight() {
        // 2026-12-31 03:00 IST is BEFORE 07:20 sunrise -> still Wednesday (Budhavara = 3)!
        val beforeRise = PanchangEngine.compute(atLocal("2026-12-31", "03:00:00"), settings)
        assertEquals(LocalDate.of(2026, 12, 30), beforeRise.vedicDate)
        assertEquals(LocalDate.of(2026, 12, 31), beforeRise.civilDate)
        assertEquals(3, beforeRise.varaIndex)

        // 2026-12-31 08:00 IST is AFTER 07:20 sunrise -> Thursday (Guruvara = 4)!
        val afterRise = PanchangEngine.compute(atLocal("2026-12-31", "08:00:00"), settings)
        assertEquals(LocalDate.of(2026, 12, 31), afterRise.vedicDate)
        assertEquals(4, afterRise.varaIndex)
    }

    @Test
    fun makarSankranti2026ExactIngress() {
        val jdStart = Astronomy.instantToJd(atLocal("2026-01-14", "00:00:00"))
        val ingressJd = Astronomy.findNextCrossing(
            startJd = jdStart,
            targetDeg = 270.0,
            stepDays = 0.05,
            maxSearchDays = 2.0,
            angleFn = Astronomy::solarSiderealLongitudeDeg
        )
        val ingressIst = Astronomy.jdToInstant(ingressJd).atZone(ahmedabad.zoneId)
        val expectedIst = ZonedDateTime.of(LocalDate.of(2026, 1, 14), LocalTime.of(15, 7), ahmedabad.zoneId)
        val diffMin = kotlin.math.abs(Duration.between(expectedIst, ingressIst).toMinutes())
        assertTrue(
            "Makar Sankranti 2026 expected ~2026-01-14 15:07 IST, got ${ingressIst.toLocalDateTime()} (diff=${diffMin}m)",
            diffMin <= 15
        )
    }

    @Test
    fun adhikJyeshtha2026AndKartikadiVsChaitradiSplit() {
        // 2026-05-20 is inside Adhik Jyeshtha (May 17 – Jun 15, 2026)
        val adhikShukla = PanchangEngine.compute(atLocal("2026-05-20", "09:00:00"), settings)
        assertTrue("Expected Adhik Maas on 2026-05-20", adhikShukla.isAdhikMaas)
        assertEquals(2, adhikShukla.amantaMaasIndex) // Jyeshtha
        assertEquals(2, adhikShukla.purnimantaMaasIndex)
        assertEquals(Paksha.SHUKLA, adhikShukla.tithi.paksha)
        // Between Chaitra 1 (Mar 19, 2026) and Bestu Varsh (Nov 9, 2026):
        // Chaitradi VS = 2083, Gujarati Kartikadi VS = 2082!
        assertEquals(2083, adhikShukla.vikramSamvatChaitradi)
        assertEquals(2082, adhikShukla.vikramSamvatKartikadi)
        assertEquals(1948, adhikShukla.shakaSamvat)

        // Krishna Paksha of Adhik Jyeshtha (2026-06-05) stays Adhik Jyeshtha
        val adhikKrishna = PanchangEngine.compute(atLocal("2026-06-05", "09:00:00"), settings)
        assertTrue("Expected Adhik Maas on 2026-06-05", adhikKrishna.isAdhikMaas)
        assertEquals(2, adhikKrishna.amantaMaasIndex)
        assertEquals(2, adhikKrishna.purnimantaMaasIndex)
        assertEquals(Paksha.KRISHNA, adhikKrishna.tithi.paksha)

        // 2026-06-20 is Nija Jyeshtha (not Adhik)
        val nija = PanchangEngine.compute(atLocal("2026-06-20", "09:00:00"), settings)
        assertFalse("Expected Nija Jyeshtha on 2026-06-20", nija.isAdhikMaas)
        assertEquals(2, nija.amantaMaasIndex)
    }

    @Test
    fun majorFestivals2026VerifyCalendarMath() {
        // Maha Shivaratri 2026: Feb 15
        val shiva = VratEngine.markersForDay(LocalDate.of(2026, 2, 15), ahmedabad, EkadashiTradition.SMARTA)
        assertTrue("Expected Maha Shivaratri on 2026-02-15, got $shiva", shiva.any { it.titleKey == "maha_shivaratri" })

        // Holika Dahan 2026: Mar 3
        val holi = VratEngine.markersForDay(LocalDate.of(2026, 3, 3), ahmedabad, EkadashiTradition.SMARTA)
        assertTrue("Expected Holika Dahan on 2026-03-03, got $holi", holi.any { it.titleKey == "holika_dahan" })

        // Gudi Padwa / Chaitra Navratri 2026: Mar 19
        val ugadi = VratEngine.markersForDay(LocalDate.of(2026, 3, 19), ahmedabad, EkadashiTradition.SMARTA)
        assertTrue("Expected Chaitra Navratri/Ugadi on 2026-03-19, got $ugadi", ugadi.any { it.titleKey == "gudi_padwa" })

        // Diwali 2026: Nov 8
        val diwali = VratEngine.markersForDay(LocalDate.of(2026, 11, 8), ahmedabad, EkadashiTradition.SMARTA)
        assertTrue("Expected Diwali on 2026-11-08, got $diwali", diwali.any { it.titleKey == "diwali" })
        assertTrue("Expected Amavasya on 2026-11-08, got $diwali", diwali.any { it.type == VratType.AMAVASYA })

        // Bestu Varsh (Gujarati New Year) 2026: Nov 10 (Amavasya ends Nov 9 at 12:31 PM IST!)
        val beforeBestu = PanchangEngine.compute(atLocal("2026-11-09", "09:00:00"), settings)
        assertEquals(2082, beforeBestu.vikramSamvatKartikadi)
        assertEquals(6, beforeBestu.amantaMaasIndex) // Still Ashwin Amavasya

        val newYear = PanchangEngine.compute(atLocal("2026-11-10", "09:00:00"), settings)
        assertEquals(2083, newYear.vikramSamvatKartikadi)
        assertEquals(7, newYear.amantaMaasIndex) // Kartika Shukla Pratipada
        assertTrue("Expected Bestu Varsh on 2026-11-10, got ${newYear.vratMarkers}", newYear.vratMarkers.any { it.titleKey == "bestu_varsh" })
    }

    @Test
    fun dec9And10_2026VriddhiPratipadaVerified() {
        // Real astronomical Vriddhi Tithi: Margashirsha Shukla Pratipada begins
        // Dec 9, 2026 ~06:21 AM IST and ends Dec 10, 2026 ~08:46 AM IST, spanning both sunrises!
        val dec9Solar = SolarEvents.compute(LocalDate.of(2026, 12, 9), ahmedabad.latitude, ahmedabad.longitude, ahmedabad.zoneId)
        val dec10Solar = SolarEvents.compute(LocalDate.of(2026, 12, 10), ahmedabad.latitude, ahmedabad.longitude, ahmedabad.zoneId)

        val t9 = PanchangEngine.computeTithi(Astronomy.instantToJd(dec9Solar.sunrise))
        val t10 = PanchangEngine.computeTithi(Astronomy.instantToJd(dec10Solar.sunrise))
        assertEquals("Dec 9 sunrise should be Shukla Pratipada (index 0)", 0, t9.index)
        assertEquals("Dec 10 sunrise should also be Shukla Pratipada (index 0 - Vriddhi Tithi)", 0, t10.index)

        val endIst = t9.end.atZone(ahmedabad.zoneId).toLocalTime()
        val expectedEnd = LocalTime.of(8, 46)
        val diffMin = kotlin.math.abs(Duration.between(expectedEnd, endIst).toMinutes())
        assertTrue("Expected Shukla Pratipada end ~2026-12-10 08:46 IST, got $endIst (diff=${diffMin}m)", diffMin <= 5)
    }

    @Test
    fun widgetBoundaryKindTracksActualExpiringWindow() {
        // 2026-12-31 21:32 IST in Ahmedabad:
        // Pushan Muhurta ends ~21:37 (5m away), Udveg Choghadiya ends ~23:03 -> must select MUHURTA!
        val at2132 = PanchangEngine.compute(atLocal("2026-12-31", "21:32:00"), settings)
        assertEquals(BoundaryKind.MUHURTA, at2132.nextWidgetBoundaryKind)
        assertEquals("MUHURTA", VedicStrings.boundaryLabel(at2132.nextWidgetBoundaryKind, Language.EN))

        // 2026-12-31 21:20 IST in Ahmedabad:
        // Labh Choghadiya ends ~21:23 (3m away), Pushan Muhurta ends ~21:37 -> must select CHOGHADIYA!
        val at2120 = PanchangEngine.compute(atLocal("2026-12-31", "21:20:00"), settings)
        assertEquals(BoundaryKind.CHOGHADIYA, at2120.nextWidgetBoundaryKind)
        assertEquals("CHOGHADIYA", VedicStrings.boundaryLabel(at2120.nextWidgetBoundaryKind, Language.EN))
    }
}
