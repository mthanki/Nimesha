package io.github.mthanki.nimesha.engine

import kotlin.math.PI
import kotlin.math.cos

/**
 * Pure-Kotlin astronomical lunar phase helper derived from geocentric ecliptic elongation
 * (`moonLongitude - sunLongitude`, normalized to `[0, 360)`).
 *
 * - 0°   = Amavasya (New Moon, illumination = 0.0)
 * - 90°  = Shukla Ashtami / First Quarter (illumination = 0.5, right half lit)
 * - 180° = Purnima (Full Moon, illumination = 1.0)
 * - 270° = Krishna Ashtami / Last Quarter (illumination = 0.5, left half lit)
 */
object LunarPhase {
    data class PhaseInfo(
        val elongationDeg: Double,
        val illumination: Double, // 0.0..1.0
        val isWaxing: Boolean
    )

    fun fromElongation(rawElongationDeg: Double): PhaseInfo {
        val norm = ((rawElongationDeg % 360.0) + 360.0) % 360.0
        val rad = norm * PI / 180.0
        val illumination = ((1.0 - cos(rad)) * 0.5).coerceIn(0.0, 1.0)
        val isWaxing = norm < 180.0
        return PhaseInfo(
            elongationDeg = norm,
            illumination = illumination,
            isWaxing = isWaxing
        )
    }
}
