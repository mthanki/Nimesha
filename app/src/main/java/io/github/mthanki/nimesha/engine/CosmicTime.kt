package io.github.mthanki.nimesha.engine

import java.math.BigInteger
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

enum class HeroMode {
    MUHURTA,
    PRAHAR_CHOGHADIYA,
    KALA,
    GHATI_PALA,
    NIMESHA;

    fun next(): HeroMode = entries[(ordinal + 1) % entries.size]
}

enum class Yuga(val multiplier: Long, val divineYears: Long, val solarYears: Long) {
    SATYA(4L, 4_800L, 1_728_000L),
    TRETA(3L, 3_600L, 1_296_000L),
    DWAPARA(2L, 2_400L, 864_000L),
    KALI(1L, 1_200L, 432_000L)
}

enum class ManvantaraStatus { COMPLETED, CURRENT, FUTURE }

data class ManvantaraInfo(
    val number: Int, // 1..14
    val id: String,
    val status: ManvantaraStatus
)

data class CosmicLadderItem(
    val id: String,
    val title: String,
    val equivalence: String,
    val durationLabel: String,
    val sourceTag: String = "",
    val isCurrent: Boolean = false
)

/**
 * Pure-Kotlin canonical Puranic & Siddhantic cosmic time engine
 * (Surya Siddhanta 1.15–24 & Vishnu Purana 1.3 / 6.3).
 *
 * ZERO hardcoded "5127" — completed Kali Yuga years derive directly from the astronomy
 * engine's Shaka Samvat (which rolls over at Chaitra Shukla Pratipada):
 *   kaliCompletedYears = shakaSamvat + 3179
 */
object CosmicTime {
    const val KALI_OFFSET_FROM_SHAKA = 3_179L

    const val SATYA_YEARS = 1_728_000L
    const val TRETA_YEARS = 1_296_000L
    const val DWAPARA_YEARS = 864_000L
    const val KALI_YEARS = 432_000L
    const val MAHAYUGA_YEARS = SATYA_YEARS + TRETA_YEARS + DWAPARA_YEARS + KALI_YEARS // 4,320,000

    const val MANVANTARAS_PER_KALPA = 14
    const val MAHAYUGAS_PER_MANVANTARA = 71
    const val MANVANTARA_YEARS = MAHAYUGAS_PER_MANVANTARA * MAHAYUGA_YEARS // 306,720,000
    const val MANVANTARA_SANDHI_YEARS = SATYA_YEARS // 1,728,000
    const val MANVANTARA_WITH_SANDHI_YEARS = MANVANTARA_YEARS + MANVANTARA_SANDHI_YEARS // 308,448,000

    // 14 * 71 Mahayugas + 15 * 0.4 Mahayuga Sandhis = 994 + 6 = 1,000 Mahayugas
    const val KALPA_YEARS =
        MANVANTARAS_PER_KALPA * MANVANTARA_YEARS + (MANVANTARAS_PER_KALPA + 1) * MANVANTARA_SANDHI_YEARS // 4,320,000,000

    const val BRAHMA_AHORATRA_YEARS = 2L * KALPA_YEARS // 8,640,000,000
    const val BRAHMA_DAYS_PER_YEAR = 360L
    const val BRAHMA_YEAR_YEARS = BRAHMA_DAYS_PER_YEAR * BRAHMA_AHORATRA_YEARS // 3,110,400,000,000
    const val PARARDHA_YEARS = 50L * BRAHMA_YEAR_YEARS // 155,520,000,000,000
    const val MAHAKALPA_YEARS = 100L * BRAHMA_YEAR_YEARS // 311,040,000,000,000

    // Current position in Shwetavaraha Kalpa prior to Kali Yuga start (Feb 18, 3102 BCE):
    //   Adi-Sandhi (1,728,000)
    // + 6 completed Manvantaras with Sandhis (6 * 308,448,000 = 1,850,688,000)
    // + 27 completed Mahayugas in 7th Manvantara (27 * 4,320,000 = 116,640,000)
    // + Satya + Treta + Dwapara of 28th Mahayuga (3,888,000)
    // = 1,972,944,000 solar years
    const val COMPLETED_MANVANTARAS = 6
    const val CURRENT_MANVANTARA_NUMBER = 7 // Vaivasvata
    const val COMPLETED_MAHAYUGAS_IN_CURRENT_MANVANTARA = 27
    const val CURRENT_MAHAYUGA_NUMBER = 28

    const val KALPA_ELAPSED_BEFORE_KALI =
        MANVANTARA_SANDHI_YEARS +
            COMPLETED_MANVANTARAS * MANVANTARA_WITH_SANDHI_YEARS +
            COMPLETED_MAHAYUGAS_IN_CURRENT_MANVANTARA * MAHAYUGA_YEARS +
            (SATYA_YEARS + TRETA_YEARS + DWAPARA_YEARS) // 1,972,944,000

    // Surya Siddhanta 1.24: 47,400 divine years (17,064,000 solar yrs) of preliminary creation
    const val SRISHTI_PRELIM_DIVINE_YEARS = 47_400L
    const val SRISHTI_PRELIM_YEARS = SRISHTI_PRELIM_DIVINE_YEARS * 360L // 17,064,000
    const val SRISHTI_ELAPSED_BEFORE_KALI = KALPA_ELAPSED_BEFORE_KALI - SRISHTI_PRELIM_YEARS // 1,955,880,000

    const val HUMAN_YEARS_PER_DEVA_YEAR = 360L
    const val HUMAN_DAYS_PER_PITRI_DAY = 30L // 1 lunar month ≈ 29.53 days (classical ratio 1 lunar month)

    val MANVANTARA_IDS = listOf(
        "swayambhuva", "swarochisha", "uttama", "tamasa", "raivata", "chakshusha", "vaivasvata",
        "savarni", "daksha_savarni", "brahma_savarni", "dharma_savarni", "rudra_savarni",
        "deva_savarni", "indra_savarni"
    )

    val KALPA_NIMESHAS: BigInteger =
        BigInteger.valueOf(KALPA_YEARS)
            .multiply(BigInteger.valueOf(365L))
            .multiply(BigInteger.valueOf(VedicTime.NIMESHAS_PER_AHORATRA))

    val MAHAKALPA_NIMESHAS: BigInteger =
        BigInteger.valueOf(MAHAKALPA_YEARS)
            .multiply(BigInteger.valueOf(365L))
            .multiply(BigInteger.valueOf(VedicTime.NIMESHAS_PER_AHORATRA))

    data class CosmicSnapshot(
        val shakaSamvat: Int,
        val kaliCompletedYears: Long,
        val kaliRunningYear: Long,
        val kaliRemainingYears: Long,
        val kaliFraction: Double,
        val yuga: Yuga,
        val mahayugaNumber: Int,
        val manvantaraNumber: Int,
        val manvantaraId: String,
        val kalpaElapsedYears: Long,
        val kalpaRemainingYears: Long,
        val kalpaFraction: Double,
        val srishtiSamvatYears: Long,
        val brahmaYearNumber: Int,         // 51
        val brahmaDayInYear: Int,          // 1
        val isSecondParardha: Boolean,     // true (Dvitiya Parardha)
        val brahmaElapsedYears: Long,
        val brahmaRemainingYears: Long,
        val brahmaFraction: Double,
        val brahmaClockMinutesFrom6Am: Int, // ~329 -> 11:29 AM
        val manvantaras: List<ManvantaraInfo>
    ) {
        fun brahmaClockFormatted(format: ClockFormat = ClockFormat.HOUR_12): String {
            val totalMinutes = (6 * 60 + brahmaClockMinutesFrom6Am).coerceIn(0, 24 * 60 - 1)
            val h24 = totalMinutes / 60
            val m = totalMinutes % 60
            return if (format == ClockFormat.HOUR_24) {
                "%02d:%02d".format(h24, m)
            } else {
                val period = if (h24 < 12) "AM" else "PM"
                val h12 = when {
                    h24 == 0 -> 12
                    h24 > 12 -> h24 - 12
                    else -> h24
                }
                "%d:%02d %s".format(h12, m, period)
            }
        }
    }

    fun compute(shakaSamvat: Int): CosmicSnapshot {
        val kaliCompleted = (shakaSamvat.toLong() + KALI_OFFSET_FROM_SHAKA).coerceIn(0L, KALI_YEARS)
        val kaliRunning = (kaliCompleted + 1L).coerceAtMost(KALI_YEARS)
        val kaliRemaining = (KALI_YEARS - kaliCompleted).coerceAtLeast(0L)
        val kaliFraction = kaliCompleted.toDouble() / KALI_YEARS.toDouble()

        val kalpaElapsed = KALPA_ELAPSED_BEFORE_KALI + kaliCompleted
        val kalpaRemaining = (KALPA_YEARS - kalpaElapsed).coerceAtLeast(0L)
        val kalpaFraction = kalpaElapsed.toDouble() / KALPA_YEARS.toDouble()

        val srishti = SRISHTI_ELAPSED_BEFORE_KALI + kaliCompleted
        val brahmaElapsed = PARARDHA_YEARS + kalpaElapsed
        val brahmaRemaining = (MAHAKALPA_YEARS - brahmaElapsed).coerceAtLeast(0L)
        val brahmaFraction = brahmaElapsed.toDouble() / MAHAKALPA_YEARS.toDouble()

        val brahmaMins = kotlin.math.round(kalpaFraction * 720.0).toInt().coerceIn(0, 719)

        val manvantaras = MANVANTARA_IDS.mapIndexed { idx, id ->
            val num = idx + 1
            val status = when {
                num < CURRENT_MANVANTARA_NUMBER -> ManvantaraStatus.COMPLETED
                num == CURRENT_MANVANTARA_NUMBER -> ManvantaraStatus.CURRENT
                else -> ManvantaraStatus.FUTURE
            }
            ManvantaraInfo(number = num, id = id, status = status)
        }

        return CosmicSnapshot(
            shakaSamvat = shakaSamvat,
            kaliCompletedYears = kaliCompleted,
            kaliRunningYear = kaliRunning,
            kaliRemainingYears = kaliRemaining,
            kaliFraction = kaliFraction,
            yuga = Yuga.KALI,
            mahayugaNumber = CURRENT_MAHAYUGA_NUMBER,
            manvantaraNumber = CURRENT_MANVANTARA_NUMBER,
            manvantaraId = MANVANTARA_IDS[CURRENT_MANVANTARA_NUMBER - 1],
            kalpaElapsedYears = kalpaElapsed,
            kalpaRemainingYears = kalpaRemaining,
            kalpaFraction = kalpaFraction,
            srishtiSamvatYears = srishti,
            brahmaYearNumber = 51,
            brahmaDayInYear = 1,
            isSecondParardha = true,
            brahmaElapsedYears = brahmaElapsed,
            brahmaRemainingYears = brahmaRemaining,
            brahmaFraction = brahmaFraction,
            brahmaClockMinutesFrom6Am = brahmaMins,
            manvantaras = manvantaras
        )
    }

    fun fromSnapshot(snap: PanchangSnapshot): CosmicSnapshot = compute(snap.shakaSamvat)

    fun computeForDate(date: LocalDate, city: City = CityCatalog.DEFAULT_CITY): CosmicSnapshot {
        val zone: ZoneId = city.zoneId
        val noonInstant: Instant = date.atTime(12, 0).atZone(zone).toInstant()
        val snap = PanchangEngine.compute(noonInstant, PanchangSettings(city = city))
        return compute(snap.shakaSamvat)
    }

    /** Formats large Long values with ASCII comma separators (locale-safe). */
    fun formatNumber(value: Long): String = formatNumber(value.toString())

    /** Formats arbitrarily large BigInteger values with comma separators. */
    fun formatNumber(value: BigInteger): String = formatNumber(value.toString())

    private fun formatNumber(raw: String): String {
        val neg = raw.startsWith('-')
        val digits = if (neg) raw.substring(1) else raw
        val sb = StringBuilder(digits.length + digits.length / 3 + 1)
        if (neg) sb.append('-')
        for (i in digits.indices) {
            if (i > 0 && (digits.length - i) % 3 == 0) sb.append(',')
            sb.append(digits[i])
        }
        return sb.toString()
    }

    /** Sanity helper: days elapsed since classical Kali Yuga epoch (Feb 18, 3102 BCE Gregorian proleptic). */
    fun approxKaliDays(date: LocalDate): Long {
        val kaliEpochProleptic = LocalDate.of(-3101, 1, 23) // Julian Feb 18, 3102 BCE ≈ proleptic Gregorian -3101-01-23
        return ChronoUnit.DAYS.between(kaliEpochProleptic, date).coerceAtLeast(0L)
    }
}
