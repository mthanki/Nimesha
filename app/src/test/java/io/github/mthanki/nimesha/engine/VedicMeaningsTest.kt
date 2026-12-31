package io.github.mthanki.nimesha.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class VedicMeaningsTest {

    @Test
    fun allThirtyMuhurtasHaveMeaningsInAllFourLanguages() {
        for (lang in Language.entries) {
            for (i in 0 until 30) {
                val m = VedicMeanings.muhurta(i, lang)
                assertFalse("Muhurta $i title blank ($lang)", m.title.isBlank())
                assertFalse("Muhurta $i deity blank ($lang)", m.deityOrRuler.isBlank())
                assertFalse("Muhurta $i meaning blank ($lang)", m.meaning.isBlank())
                assertFalse("Muhurta $i guidance blank ($lang)", m.guidance.isBlank())
            }
        }
        assertEquals("Pushan", VedicMeanings.muhurta(18, Language.EN).title)
        assertEquals("Night Muhurta", VedicMeanings.muhurta(18, Language.EN).eyebrow)
        assertEquals("Day Muhurta", VedicMeanings.muhurta(7, Language.EN).eyebrow)
        assertEquals(GuideTopic.BRAHMA_ABHIJIT, VedicMeanings.muhurta(28, Language.EN).categoryTopic)
        assertEquals(GuideTopic.BRAHMA_ABHIJIT, VedicMeanings.muhurta(7, Language.EN).categoryTopic)
    }

    @Test
    fun allChoghadiyasNakshatrasTithisHorasPraharsHaveMeanings() {
        for (lang in Language.entries) {
            for (i in 0 until 7) {
                assertFalse(VedicMeanings.choghadiya(i, lang).meaning.isBlank())
                assertFalse(VedicMeanings.choghadiya(i, lang).guidance.isBlank())
                assertFalse(VedicMeanings.hora(i, lang).guidance.isBlank())
            }
            for (i in 0 until 27) {
                assertFalse(VedicMeanings.nakshatra(i, lang).meaning.isBlank())
                assertFalse(VedicMeanings.nakshatra(i, lang).guidance.isBlank())
            }
            for (i in 0 until 15) {
                val shukla = TithiInfo(i, Paksha.SHUKLA, i + 1, java.time.Instant.EPOCH)
                val krishna = TithiInfo(i + 15, Paksha.KRISHNA, i + 1, java.time.Instant.EPOCH)
                assertFalse(VedicMeanings.tithi(shukla, lang).guidance.isBlank())
                assertFalse(VedicMeanings.tithi(krishna, lang).guidance.isBlank())
            }
            for (i in 0 until 8) {
                assertFalse(VedicMeanings.prahar(i, lang).guidance.isBlank())
            }
        }
    }
}
