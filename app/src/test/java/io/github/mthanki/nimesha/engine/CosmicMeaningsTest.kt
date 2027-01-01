package io.github.mthanki.nimesha.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CosmicMeaningsTest {
    @Test
    fun allCosmicAndCalendarMeaningsAreNonEmptyAcrossFourLanguages() {
        val snap = CosmicTime.compute(1948)
        assertEquals(14, snap.manvantaras.size)

        for (lang in Language.entries) {
            listOf(
                CosmicMeanings.shwetavarahaKalpa(lang),
                CosmicMeanings.parardha(true, lang),
                CosmicMeanings.parardha(false, lang),
                CosmicMeanings.srishtiSamvat(lang),
                CosmicMeanings.mahayuga(lang),
                CosmicMeanings.kalpa(lang),
                CosmicMeanings.mahakalpa(lang)
            ).forEach { m ->
                assertTrue(m.title.isNotBlank())
                assertTrue(m.deityOrRuler.isNotBlank())
                assertTrue(m.meaning.isNotBlank())
                assertTrue(m.guidance.isNotBlank())
                assertTrue(m.openCosmicGuide)
            }

            snap.manvantaras.forEach { info ->
                val m = CosmicMeanings.manvantara(info, lang)
                assertTrue(m.title.isNotBlank() && m.guidance.isNotBlank())
            }
            Yuga.entries.forEach { y ->
                val m = CosmicMeanings.yuga(y, lang)
                assertTrue(m.title.isNotBlank() && m.meaning.isNotBlank())
            }
            (0..1).forEach { a ->
                assertTrue(CosmicMeanings.ayana(a, lang).meaning.isNotBlank())
            }
            (0..5).forEach { r ->
                assertTrue(CosmicMeanings.ritu(r, lang).meaning.isNotBlank())
            }
            (0..11).forEach { mIdx ->
                assertTrue(CosmicMeanings.maas(mIdx, false, lang).guidance.isNotBlank())
            }
            assertTrue(CosmicMeanings.maas(2, true, lang).guidance.isNotBlank())
            Paksha.entries.forEach { pk ->
                assertTrue(CosmicMeanings.paksha(pk, lang).guidance.isNotBlank())
            }
            (0 until 60).forEach { s ->
                val m = CosmicMeanings.samvatsara(s, lang)
                assertTrue("Samvatsara $s blank in $lang", m.title.isNotBlank() && m.meaning.isNotBlank())
            }
        }
    }
}
