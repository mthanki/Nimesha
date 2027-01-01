package io.github.mthanki.nimesha.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LunarPhaseTest {
    @Test
    fun cardinalPhasesAndWaxingFlagsAreExact() {
        val newMoon = LunarPhase.fromElongation(0.0)
        assertEquals(0.0, newMoon.illumination, 1e-6)
        assertTrue(newMoon.isWaxing)

        val firstQuarter = LunarPhase.fromElongation(90.0)
        assertEquals(0.5, firstQuarter.illumination, 1e-6)
        assertTrue(firstQuarter.isWaxing)

        val fullMoon = LunarPhase.fromElongation(180.0)
        assertEquals(1.0, fullMoon.illumination, 1e-6)
        assertFalse(fullMoon.isWaxing)

        val lastQuarter = LunarPhase.fromElongation(270.0)
        assertEquals(0.5, lastQuarter.illumination, 1e-6)
        assertFalse(lastQuarter.isWaxing)

        val wrap = LunarPhase.fromElongation(360.0)
        assertEquals(0.0, wrap.illumination, 1e-6)
        assertEquals(0.0, wrap.elongationDeg, 1e-6)
    }
}
