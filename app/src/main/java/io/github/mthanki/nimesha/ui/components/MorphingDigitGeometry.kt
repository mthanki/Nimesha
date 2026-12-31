package io.github.mthanki.nimesha.ui.components

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Pure Kotlin geometric vector stroke definitions for tabular numerals 0–9,
 * arc-length resampled to an identical point count ([POINT_COUNT]) so any digit
 * can morph smoothly into any other digit with zero allocations at draw time.
 *
 * Normalized glyph box: x in [0.0, 1.0], y in [0.0, 1.0]
 * Stroke centerline stays within x in [0.14, 0.88], y in [0.09, 0.91] so rounded
 * bold strokes (~0.135 * height) fit cleanly without clipping.
 */
object MorphingDigitGeometry {
    const val POINT_COUNT = 44

    // Flattened (x, y) pairs of length POINT_COUNT * 2 for each digit 0..9
    private val digits: Array<FloatArray> = Array(10) { d ->
        resample(rawPolyline(d), POINT_COUNT)
    }

    fun points(digit: Int): FloatArray = digits[digit.coerceIn(0, 9)]

    fun lerpInto(from: FloatArray, to: FloatArray, t: Float, out: FloatArray) {
        val inv = 1f - t
        for (i in out.indices) {
            out[i] = from[i] * inv + to[i] * t
        }
    }

    fun lerpValue(a: Float, b: Float, t: Float): Float = a + (b - a) * t

    private class PolyBuilder {
        private val pts = ArrayList<Float>(128)

        fun moveTo(x: Float, y: Float) {
            pts.add(x)
            pts.add(y)
        }

        fun lineTo(x: Float, y: Float) {
            val lastX = pts[pts.size - 2]
            val lastY = pts[pts.size - 1]
            if (hypot((x - lastX).toDouble(), (y - lastY).toDouble()) > 1e-4) {
                pts.add(x)
                pts.add(y)
            }
        }

        /** Appends elliptical arc points; angles in degrees (0 = +x right, 90 = +y down). */
        fun arc(
            cx: Float,
            cy: Float,
            rx: Float,
            ry: Float,
            startDeg: Double,
            sweepDeg: Double,
            steps: Int = 20
        ) {
            for (i in 0..steps) {
                val rad = (startDeg + sweepDeg * i / steps) * PI / 180.0
                val x = cx + (rx * cos(rad)).toFloat()
                val y = cy + (ry * sin(rad)).toFloat()
                if (pts.isEmpty()) moveTo(x, y) else lineTo(x, y)
            }
        }

        fun build(): FloatArray = pts.toFloatArray()
    }

    private fun rawPolyline(digit: Int): FloatArray {
        val b = PolyBuilder()
        when (digit) {
            // 0: crisp stadium loop starting at top center, clockwise
            0 -> {
                val rx = 0.34f
                val ry = 0.30f
                val topCy = 0.39f
                val botCy = 0.61f
                b.arc(0.50f, topCy, rx, ry, -90.0, 90.0, 14)
                b.lineTo(0.84f, botCy)
                b.arc(0.50f, botCy, rx, ry, 0.0, 180.0, 24)
                b.lineTo(0.16f, topCy)
                b.arc(0.50f, topCy, rx, ry, 180.0, 90.0, 14)
            }

            // 1: geometric monospace 1 with top flag and balanced base bar
            1 -> {
                b.moveTo(0.28f, 0.26f)
                b.lineTo(0.52f, 0.10f)
                b.lineTo(0.52f, 0.90f)
                b.lineTo(0.29f, 0.90f)
                b.lineTo(0.75f, 0.90f)
            }

            // 2: arched head, clean diagonal, flat baseline
            2 -> {
                b.arc(0.50f, 0.305f, 0.32f, 0.205f, -162.0, 194.0, 26)
                b.lineTo(0.17f, 0.90f)
                b.lineTo(0.85f, 0.90f)
            }

            // 3: upper bowl slightly narrower than lower bowl for optical balance
            3 -> {
                b.arc(0.49f, 0.295f, 0.31f, 0.195f, -150.0, 245.0, 26)
                b.lineTo(0.43f, 0.49f)
                b.arc(0.50f, 0.695f, 0.34f, 0.205f, -96.0, 250.0, 28)
            }

            // 4: sharp geometric 4 starting from apex, crossbar, short return to stem down
            4 -> {
                b.moveTo(0.66f, 0.10f)
                b.lineTo(0.15f, 0.66f)
                b.lineTo(0.86f, 0.66f)
                b.lineTo(0.66f, 0.66f)
                b.lineTo(0.66f, 0.90f)
            }

            // 5: flat top bar, vertical neck, generous lower circular bowl
            5 -> {
                b.moveTo(0.81f, 0.10f)
                b.lineTo(0.25f, 0.10f)
                b.lineTo(0.21f, 0.46f)
                b.arc(0.50f, 0.66f, 0.34f, 0.24f, -142.0, 290.0, 32)
            }

            // 6: graceful descending arc into rounded closed lower bowl
            6 -> {
                b.moveTo(0.67f, 0.10f)
                b.arc(0.65f, 0.61f, 0.49f, 0.51f, -88.0, -90.0, 18)
                b.arc(0.50f, 0.665f, 0.34f, 0.235f, 180.0, -355.0, 34)
            }

            // 7: bold flat top bar, crisp slanted stem
            7 -> {
                b.moveTo(0.16f, 0.10f)
                b.lineTo(0.85f, 0.10f)
                b.lineTo(0.36f, 0.90f)
            }

            // 8: seamless continuous figure-8 starting at top center
            8 -> {
                b.arc(0.50f, 0.295f, 0.285f, 0.195f, -90.0, 180.0, 20)
                b.arc(0.50f, 0.695f, 0.33f, 0.205f, -90.0, -360.0, 34)
                b.arc(0.50f, 0.295f, 0.285f, 0.195f, 90.0, 180.0, 20)
            }

            // 9: rounded closed upper bowl flowing smoothly into descending stem
            9 -> {
                b.arc(0.50f, 0.335f, 0.34f, 0.235f, 0.0, -355.0, 34)
                b.arc(0.35f, 0.39f, 0.49f, 0.51f, 0.0, 90.0, 18)
            }

            else -> error("Unsupported digit: $digit")
        }
        return b.build()
    }

    /**
     * Uniformly resamples an interleaved (x, y) polyline by cumulative arc length
     * to exactly [targetCount] points.
     */
    private fun resample(src: FloatArray, targetCount: Int): FloatArray {
        val n = src.size / 2
        val cumLen = FloatArray(n)
        var total = 0f
        for (i in 1 until n) {
            val dx = src[i * 2] - src[(i - 1) * 2]
            val dy = src[i * 2 + 1] - src[(i - 1) * 2 + 1]
            total += hypot(dx.toDouble(), dy.toDouble()).toFloat()
            cumLen[i] = total
        }

        val out = FloatArray(targetCount * 2)
        if (total <= 1e-6f) {
            for (i in 0 until targetCount) {
                out[i * 2] = src[0]
                out[i * 2 + 1] = src[1]
            }
            return out
        }

        var seg = 0
        for (i in 0 until targetCount) {
            val dist = total * i / (targetCount - 1)
            while (seg < n - 2 && cumLen[seg + 1] < dist) seg++
            val d0 = cumLen[seg]
            val d1 = cumLen[seg + 1]
            val f = if (d1 - d0 > 1e-6f) ((dist - d0) / (d1 - d0)).coerceIn(0f, 1f) else 0f
            out[i * 2] = src[seg * 2] + (src[(seg + 1) * 2] - src[seg * 2]) * f
            out[i * 2 + 1] = src[seg * 2 + 1] + (src[(seg + 1) * 2 + 1] - src[seg * 2 + 1]) * f
        }
        return out
    }
}
