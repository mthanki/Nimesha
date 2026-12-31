package io.github.mthanki.nimesha.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class VratAndLocalizationTest {
    private val ahmedabad = CityCatalog.byId("ahmedabad")

    @Test
    fun dec2026HasExpectedEkadashisPurnimaAmavasya() {
        val summaries = PanchangEngine.buildMonthSummaries(
            YearMonth.of(2026, 12),
            PanchangSettings(city = ahmedabad, ekadashiTradition = EkadashiTradition.SMARTA)
        )
        assertEquals(31, summaries.size)
        val ekadashis = summaries.filter { s -> s.vratMarkers.any { it.type == VratType.EKADASHI } }
        assertTrue("Expected 2 Ekadashis in Dec 2026, got ${ekadashis.map { it.date }}", ekadashis.size in 2..3)
        // Dec 4 2026 = Utpanna Ekadashi, Dec 20 2026 = Mokshada Ekadashi
        assertTrue("Expected Ekadashi near Dec 4", ekadashis.any { it.date in LocalDate.of(2026, 12, 3)..LocalDate.of(2026, 12, 5) })
        assertTrue("Expected Ekadashi near Dec 20", ekadashis.any { it.date in LocalDate.of(2026, 12, 19)..LocalDate.of(2026, 12, 21) })
        assertTrue(summaries.any { s -> s.vratMarkers.any { it.type == VratType.PURNIMA } })
        assertTrue(summaries.any { s -> s.vratMarkers.any { it.type == VratType.AMAVASYA } })
        assertTrue(summaries.any { s -> s.vratMarkers.any { it.type == VratType.PRADOSH } })
        assertTrue(summaries.any { s -> s.vratMarkers.any { it.type == VratType.SANKASHTI } })
    }

    @Test
    fun allFourLanguagesReturnNonEmptyLabels() {
        for (lang in Language.entries) {
            assertFalse(VedicStrings.label("app_name", lang).isBlank())
            assertFalse(VedicStrings.label("widget_note_body", lang).isBlank())
            assertFalse(VedicStrings.maas(8, isAdhik = false, lang = lang).isBlank())
            assertFalse(VedicStrings.maas(2, isAdhik = true, lang = lang).isBlank())
            assertFalse(VedicStrings.nakshatra(12, lang).isBlank())
            assertFalse(VedicStrings.choghadiya(1, lang).isBlank())
            assertFalse(VedicStrings.muhurta(28, lang).isBlank())
            assertFalse(VedicStrings.vara(4, lang).isBlank())
        }
    }

    @Test
    fun cityCatalogHasMajorIndianAndGlobalCities() {
        assertTrue(CityCatalog.ALL.size >= 40)
        assertEquals("ahmedabad", CityCatalog.DEFAULT_CITY.id)
        for (id in listOf("ahmedabad", "surat", "vadodara", "rajkot", "mumbai", "delhi", "varanasi", "ujjain", "london", "new_york", "singapore", "dubai", "sydney")) {
            assertEquals(id, CityCatalog.byId(id).id)
        }
    }
}
