package io.github.mthanki.nimesha.engine

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

/**
 * NOAA / Meeus solar sunrise, sunset, and solar noon calculator.
 * Uses standard atmospheric refraction + solar semi-diameter zenith = 90.833°.
 * Pure Kotlin, zero Android imports.
 */
object SolarEvents {
    private const val ZENITH_DEG = 90.833
    private const val DEG_TO_RAD = PI / 180.0
    private const val RAD_TO_DEG = 180.0 / PI

    data class DaySolarTimes(
        val date: LocalDate,
        val sunrise: Instant,
        val solarNoon: Instant,
        val sunset: Instant,
        val isPolarFallback: Boolean = false
    )

    fun compute(date: LocalDate, latitude: Double, longitude: Double, zoneId: ZoneId): DaySolarTimes {
        val localNoonInstant = date.atTime(LocalTime.NOON).atZone(zoneId).toInstant()
        val noonJd = Astronomy.instantToJd(localNoonInstant)

        // Two-pass NOAA calculation using UT offset implicitly via initial solar noon
        val eqTime0 = equationOfTimeMinutes(Astronomy.julianCenturiesTT(noonJd))
        val solarNoonUtcMin = 720.0 - 4.0 * longitude - eqTime0
        val dayStartUtc = date.atStartOfDay(java.time.ZoneOffset.UTC).toInstant()
        val solarNoonJd = Astronomy.instantToJd(dayStartUtc) + solarNoonUtcMin / 1440.0

        val riseUtcMin = solveEventMinutesUtc(date, latitude, longitude, isSunrise = true)
        val setUtcMin = solveEventMinutesUtc(date, latitude, longitude, isSunrise = false)

        return if (riseUtcMin == null || setUtcMin == null) {
            // Polar edge case fallback so UI never crashes for high latitudes
            val fallbackRise = date.atTime(6, 0).atZone(zoneId).toInstant()
            val fallbackSet = date.atTime(18, 0).atZone(zoneId).toInstant()
            DaySolarTimes(
                date = date,
                sunrise = fallbackRise,
                solarNoon = Astronomy.jdToInstant(solarNoonJd),
                sunset = fallbackSet,
                isPolarFallback = true
            )
        } else {
            val baseMillis = dayStartUtc.toEpochMilli()
            val riseInstant = Instant.ofEpochMilli(baseMillis + kotlin.math.round(riseUtcMin * 60_000.0).toLong())
            val setInstant = Instant.ofEpochMilli(baseMillis + kotlin.math.round(setUtcMin * 60_000.0).toLong())
            val noonInstant = Instant.ofEpochMilli((riseInstant.toEpochMilli() + setInstant.toEpochMilli()) / 2L)
            DaySolarTimes(
                date = date,
                sunrise = riseInstant,
                solarNoon = noonInstant,
                sunset = setInstant,
                isPolarFallback = false
            )
        }
    }

    private fun solveEventMinutesUtc(
        date: LocalDate,
        latitude: Double,
        longitude: Double,
        isSunrise: Boolean
    ): Double? {
        val dayStartJd = Astronomy.instantToJd(date.atStartOfDay(java.time.ZoneOffset.UTC).toInstant())
        // First pass at 06:00 or 18:00 local solar time
        var estimateMin = 720.0 - 4.0 * longitude + if (isSunrise) -360.0 else 360.0
        repeat(3) {
            val t = Astronomy.julianCenturiesTT(dayStartJd + estimateMin / 1440.0)
            val eqTime = equationOfTimeMinutes(t)
            val declDeg = solarDeclinationDeg(t)
            val haDeg = hourAngleDeg(latitude, declDeg) ?: return null
            estimateMin = if (isSunrise) {
                720.0 - 4.0 * (longitude + haDeg) - eqTime
            } else {
                720.0 - 4.0 * (longitude - haDeg) - eqTime
            }
        }
        return estimateMin
    }

    private fun hourAngleDeg(latitudeDeg: Double, declDeg: Double): Double? {
        val latRad = latitudeDeg * DEG_TO_RAD
        val declRad = declDeg * DEG_TO_RAD
        val cosHa = (cos(ZENITH_DEG * DEG_TO_RAD) / (cos(latRad) * cos(declRad))) -
            tan(latRad) * tan(declRad)
        if (cosHa > 1.0 || cosHa < -1.0) return null
        return acos(cosHa) * RAD_TO_DEG
    }

    private fun solarDeclinationDeg(t: Double): Double {
        val obl = meanObliquityDeg(t)
        val e = obl + 0.00256 * cos((125.04 - 1934.136 * t) * DEG_TO_RAD)
        val l0 = Astronomy.normalize360(280.46646 + 36000.76983 * t + 0.0003032 * t * t)
        val m = Astronomy.normalize360(357.52911 + 35999.05029 * t - 0.0001537 * t * t)
        val c = (1.914602 - 0.004817 * t - 0.000014 * t * t) * sin(m * DEG_TO_RAD) +
            (0.019993 - 0.000101 * t) * sin(2.0 * m * DEG_TO_RAD) +
            0.000289 * sin(3.0 * m * DEG_TO_RAD)
        val lambda = l0 + c - 0.00569 - 0.00478 * sin((125.04 - 1934.136 * t) * DEG_TO_RAD)
        return asin(sin(e * DEG_TO_RAD) * sin(lambda * DEG_TO_RAD)) * RAD_TO_DEG
    }

    private fun equationOfTimeMinutes(t: Double): Double {
        val epsilon = meanObliquityDeg(t) * DEG_TO_RAD
        val l0 = Astronomy.normalize360(280.46646 + 36000.76983 * t + 0.0003032 * t * t) * DEG_TO_RAD
        val e = 0.016708634 - 0.000042037 * t - 0.0000001267 * t * t
        val m = Astronomy.normalize360(357.52911 + 35999.05029 * t - 0.0001537 * t * t) * DEG_TO_RAD
        val y = tan(epsilon * 0.5).let { it * it }
        val eqRad = y * sin(2.0 * l0) -
            2.0 * e * sin(m) +
            4.0 * e * y * sin(m) * cos(2.0 * l0) -
            0.5 * y * y * sin(4.0 * l0) -
            1.25 * e * e * sin(2.0 * m)
        return 4.0 * (eqRad * RAD_TO_DEG)
    }

    private fun meanObliquityDeg(t: Double): Double {
        val seconds = 21.448 - t * (46.8150 + t * (0.00059 - t * 0.001813))
        return 23.0 + (26.0 + seconds / 60.0) / 60.0
    }
}
