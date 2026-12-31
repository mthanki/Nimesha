package io.github.mthanki.nimesha.engine

import java.time.Instant
import kotlin.math.floor

/**
 * Vishnu Purana 1.3 Puranic time scale AND Surya Siddhanta Siddhantic time scale.
 *
 * Vishnu Purana 1.3:
 *  - 15 Nimeshas  = 1 Kashtha
 *  - 30 Kashthas  = 1 Kala
 *  - 30 Kalas     = 1 Muhurta
 *  - 30 Muhurtas  = 1 Ahoratra (local sunrise to next local sunrise)
 *  - Total        = 15 * 30 * 30 * 30 = 405,000 Nimeshas / Ahoratra (~213.33 ms on a 24 h day)
 *
 * Surya Siddhanta:
 *  - 60 Vipalas = 1 Pala
 *  - 60 Palas   = 1 Ghati
 *  - 60 Ghatis  = 1 Ahoratra
 *  - Total      = 60 * 60 * 60 = 216,000 Vipalas / Ahoratra (400 ms on a 24 h day)
 */
object VedicTime {
    const val NIMESHAS_PER_KASHTHA = 15L
    const val KASHTHAS_PER_KALA = 30L
    const val KALAS_PER_MUHURTA = 30L
    const val MUHURTAS_PER_AHORATRA = 30L

    const val NIMESHAS_PER_KALA = NIMESHAS_PER_KASHTHA * KASHTHAS_PER_KALA // 450
    const val NIMESHAS_PER_MUHURTA = NIMESHAS_PER_KALA * KALAS_PER_MUHURTA // 13,500
    const val NIMESHAS_PER_AHORATRA = NIMESHAS_PER_MUHURTA * MUHURTAS_PER_AHORATRA // 405,000

    const val VIPALAS_PER_PALA = 60L
    const val PALAS_PER_GHATI = 60L
    const val GHATIS_PER_AHORATRA = 60L

    const val VIPALAS_PER_GHATI = VIPALAS_PER_PALA * PALAS_PER_GHATI // 3,600
    const val VIPALAS_PER_AHORATRA = VIPALAS_PER_GHATI * GHATIS_PER_AHORATRA // 216,000

    data class PuranicTime(
        val muhurta: Int,     // 0..29
        val kala: Int,        // 0..29
        val kashtha: Int,     // 0..29
        val nimesha: Int,     // 0..14
        val totalNimeshas: Long,
        val nimeshaProgress: Double, // 0.0..1.0 within current Nimesha blink
        val ahoratraFraction: Double,
        val ahoratraDurationMs: Long
    ) {
        val avgNimeshaMs: Double get() = ahoratraDurationMs.toDouble() / NIMESHAS_PER_AHORATRA.toDouble()
        val displayFormatted: String
            get() = "%02d:%02d:%02d:%02d".format(muhurta, kala, kashtha, nimesha)
    }

    data class SiddhanticTime(
        val ghati: Int,       // 0..59
        val pala: Int,        // 0..59
        val vipala: Int,      // 0..59
        val totalVipalas: Long,
        val vipalaProgress: Double,
        val ahoratraFraction: Double,
        val ahoratraDurationMs: Long
    ) {
        val displayFormatted: String
            get() = "%02d:%02d:%02d".format(ghati, pala, vipala)
    }

    fun toPuranic(
        now: Instant,
        ahoratraSunrise: Instant,
        nextSunrise: Instant
    ): PuranicTime {
        val durationMs = (nextSunrise.toEpochMilli() - ahoratraSunrise.toEpochMilli()).coerceAtLeast(1L)
        val elapsedMs = (now.toEpochMilli() - ahoratraSunrise.toEpochMilli()).coerceIn(0L, durationMs - 1L)
        val fraction = elapsedMs.toDouble() / durationMs.toDouble()
        val exactNimeshas = fraction * NIMESHAS_PER_AHORATRA.toDouble()
        val totalNimeshas = floor(exactNimeshas).toLong().coerceIn(0L, NIMESHAS_PER_AHORATRA - 1L)
        val p = fromTotalNimeshas(totalNimeshas)
        return p.copy(
            nimeshaProgress = (exactNimeshas - totalNimeshas).coerceIn(0.0, 1.0),
            ahoratraFraction = fraction,
            ahoratraDurationMs = durationMs
        )
    }

    fun fromTotalNimeshas(totalNimeshas: Long): PuranicTime {
        val clamped = totalNimeshas.coerceIn(0L, NIMESHAS_PER_AHORATRA - 1L)
        val nimesha = (clamped % NIMESHAS_PER_KASHTHA).toInt()
        val kashtha = ((clamped / NIMESHAS_PER_KASHTHA) % KASHTHAS_PER_KALA).toInt()
        val kala = ((clamped / NIMESHAS_PER_KALA) % KALAS_PER_MUHURTA).toInt()
        val muhurta = ((clamped / NIMESHAS_PER_MUHURTA) % MUHURTAS_PER_AHORATRA).toInt()
        return PuranicTime(
            muhurta = muhurta,
            kala = kala,
            kashtha = kashtha,
            nimesha = nimesha,
            totalNimeshas = clamped,
            nimeshaProgress = 0.0,
            ahoratraFraction = clamped.toDouble() / NIMESHAS_PER_AHORATRA.toDouble(),
            ahoratraDurationMs = 86_400_000L
        )
    }

    fun toTotalNimeshas(muhurta: Int, kala: Int, kashtha: Int, nimesha: Int): Long {
        return ((muhurta.toLong() * KALAS_PER_MUHURTA + kala.toLong()) * KASHTHAS_PER_KALA + kashtha.toLong()) *
            NIMESHAS_PER_KASHTHA + nimesha.toLong()
    }

    fun toSiddhantic(
        now: Instant,
        ahoratraSunrise: Instant,
        nextSunrise: Instant
    ): SiddhanticTime {
        val durationMs = (nextSunrise.toEpochMilli() - ahoratraSunrise.toEpochMilli()).coerceAtLeast(1L)
        val elapsedMs = (now.toEpochMilli() - ahoratraSunrise.toEpochMilli()).coerceIn(0L, durationMs - 1L)
        val fraction = elapsedMs.toDouble() / durationMs.toDouble()
        val exactVipalas = fraction * VIPALAS_PER_AHORATRA.toDouble()
        val totalVipalas = floor(exactVipalas).toLong().coerceIn(0L, VIPALAS_PER_AHORATRA - 1L)
        val s = fromTotalVipalas(totalVipalas)
        return s.copy(
            vipalaProgress = (exactVipalas - totalVipalas).coerceIn(0.0, 1.0),
            ahoratraFraction = fraction,
            ahoratraDurationMs = durationMs
        )
    }

    fun fromTotalVipalas(totalVipalas: Long): SiddhanticTime {
        val clamped = totalVipalas.coerceIn(0L, VIPALAS_PER_AHORATRA - 1L)
        val vipala = (clamped % VIPALAS_PER_PALA).toInt()
        val pala = ((clamped / VIPALAS_PER_PALA) % PALAS_PER_GHATI).toInt()
        val ghati = ((clamped / VIPALAS_PER_GHATI) % GHATIS_PER_AHORATRA).toInt()
        return SiddhanticTime(
            ghati = ghati,
            pala = pala,
            vipala = vipala,
            totalVipalas = clamped,
            vipalaProgress = 0.0,
            ahoratraFraction = clamped.toDouble() / VIPALAS_PER_AHORATRA.toDouble(),
            ahoratraDurationMs = 86_400_000L
        )
    }

    fun toTotalVipalas(ghati: Int, pala: Int, vipala: Int): Long {
        return (ghati.toLong() * PALAS_PER_GHATI + pala.toLong()) * VIPALAS_PER_PALA + vipala.toLong()
    }
}
