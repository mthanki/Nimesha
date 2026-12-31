package io.github.mthanki.nimesha.ui

import io.github.mthanki.nimesha.ui.components.MorphingDigitGeometry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MorphingDigitGeometryTest {
    @Test
    fun allTenDigitsShareAlignedPointCountAndFiniteNormalizedBounds() {
        val expectedSize = MorphingDigitGeometry.POINT_COUNT * 2
        for (d in 0..9) {
            val pts = MorphingDigitGeometry.points(d)
            assertEquals("Digit $d size", expectedSize, pts.size)
            var minY = Float.POSITIVE_INFINITY
            var maxY = Float.NEGATIVE_INFINITY
            for (i in pts.indices) {
                val v = pts[i]
                assertTrue("Digit $d coord[$i] finite", v.isFinite())
                assertTrue("Digit $d coord[$i]=$v in [0..1]", v in 0f..1f)
                if (i % 2 == 1) {
                    if (v < minY) minY = v
                    if (v > maxY) maxY = v
                }
            }
            assertTrue("Digit $d vertical span=${maxY - minY} >= 0.75", (maxY - minY) >= 0.75f)
        }
    }

    @Test
    fun lerpEndpointsAndMidpointAreExact() {
        val a = MorphingDigitGeometry.points(7)
        val b = MorphingDigitGeometry.points(8)
        val out = FloatArray(a.size)

        MorphingDigitGeometry.lerpInto(a, b, 0f, out)
        for (i in a.indices) assertEquals(a[i], out[i], 1e-6f)

        MorphingDigitGeometry.lerpInto(a, b, 1f, out)
        for (i in b.indices) assertEquals(b[i], out[i], 1e-6f)

        MorphingDigitGeometry.lerpInto(a, b, 0.5f, out)
        for (i in a.indices) assertEquals((a[i] + b[i]) * 0.5f, out[i], 1e-6f)
    }
}
