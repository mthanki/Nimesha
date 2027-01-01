package io.github.mthanki.nimesha.engine

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import kotlin.math.floor

/**
 * Core on-device Panchang & Vedic calendar engine.
 * 100% pure Kotlin, zero Android imports, zero API calls, valid across 1900–2100+.
 */
object PanchangEngine {
    private const val TITHI_SPAN_DEG = 12.0
    private const val KARANA_SPAN_DEG = 6.0
    private const val NAKSHATRA_SPAN_DEG = 360.0 / 27.0
    private const val PADA_SPAN_DEG = 360.0 / 108.0
    private const val YOGA_SPAN_DEG = 360.0 / 27.0

    // 1-indexed eighth-of-day slots indexed by Vara (0=Sun..6=Sat)
    private val RAHU_SLOTS = intArrayOf(8, 2, 7, 5, 6, 4, 3)
    private val YAMAGANDA_SLOTS = intArrayOf(5, 4, 3, 2, 1, 7, 6)
    private val GULIKA_SLOTS = intArrayOf(7, 6, 5, 4, 3, 2, 1)

    // Choghadiya base sequence (0=Udveg, 1=Amrit, 2=Rog, 3=Labh, 4=Shubh, 5=Chal, 6=Kaal)
    // Day cycle order: Udveg -> Chal -> Labh -> Amrit -> Kaal -> Shubh -> Rog
    private val CHOGHADIYA_DAY_CYCLE = intArrayOf(0, 5, 3, 1, 6, 4, 2)
    private val CHOGHADIYA_DAY_START_IDX = intArrayOf(0, 3, 6, 2, 5, 1, 4) // indices into DAY_CYCLE for Sun..Sat

    // Night cycle order: Shubh -> Amrit -> Chal -> Rog -> Kaal -> Labh -> Udveg
    private val CHOGHADIYA_NIGHT_CYCLE = intArrayOf(4, 1, 5, 2, 6, 3, 0)
    private val CHOGHADIYA_NIGHT_START_IDX = intArrayOf(0, 1, 2, 3, 4, 5, 6) // indices into NIGHT_CYCLE for Sun..Sat

    // Hora Chaldean sequence (0=Sun, 1=Venus, 2=Mercury, 3=Moon, 4=Saturn, 5=Jupiter, 6=Mars)
    // Map Vara (Sun=0, Mon=1, Tue=2, Wed=3, Thu=4, Fri=5, Sat=6) -> Chaldean index
    private val VARA_TO_HORA_START = intArrayOf(0, 3, 6, 2, 5, 1, 4)

    fun choghadiyaQuality(nameIndex: Int): ChoghadiyaQuality = when (nameIndex) {
        1 -> ChoghadiyaQuality.BEST      // Amrit
        3, 4 -> ChoghadiyaQuality.GOOD   // Labh, Shubh
        5 -> ChoghadiyaQuality.NEUTRAL   // Chal
        else -> ChoghadiyaQuality.AVOID  // Udveg, Rog, Kaal
    }

    /** DayOfWeek -> 0=Sun..6=Sat */
    fun varaIndexFromDayOfWeek(dayOfWeek: DayOfWeek): Int = when (dayOfWeek) {
        DayOfWeek.SUNDAY -> 0
        DayOfWeek.MONDAY -> 1
        DayOfWeek.TUESDAY -> 2
        DayOfWeek.WEDNESDAY -> 3
        DayOfWeek.THURSDAY -> 4
        DayOfWeek.FRIDAY -> 5
        DayOfWeek.SATURDAY -> 6
    }

    /** Compute full [PanchangSnapshot] for an exact instant and user settings. */
    fun compute(now: Instant, settings: PanchangSettings): PanchangSnapshot {
        val city = settings.city
        val zone = city.zoneId
        val civilDate = now.atZone(zone).toLocalDate()

        val solarToday = SolarEvents.compute(civilDate, city.latitude, city.longitude, zone)
        val vedicDate: LocalDate
        val ahoratraSunrise: Instant
        val ahoratraSunset: Instant
        val nextSunrise: Instant

        if (now.isBefore(solarToday.sunrise)) {
            // Before today's sunrise → still in yesterday's Vedic day (Ahoratra & Vara)!
            val prevDate = civilDate.minusDays(1)
            val solarPrev = SolarEvents.compute(prevDate, city.latitude, city.longitude, zone)
            vedicDate = prevDate
            ahoratraSunrise = solarPrev.sunrise
            ahoratraSunset = solarPrev.sunset
            nextSunrise = solarToday.sunrise
        } else {
            val nextDate = civilDate.plusDays(1)
            val solarNext = SolarEvents.compute(nextDate, city.latitude, city.longitude, zone)
            vedicDate = civilDate
            ahoratraSunrise = solarToday.sunrise
            ahoratraSunset = solarToday.sunset
            nextSunrise = solarNext.sunrise
        }

        val isDaytime = !now.isBefore(ahoratraSunrise) && now.isBefore(ahoratraSunset)
        val varaIndex = varaIndexFromDayOfWeek(vedicDate.dayOfWeek)

        val puranicTime = VedicTime.toPuranic(now, ahoratraSunrise, nextSunrise)
        val siddhanticTime = VedicTime.toSiddhantic(now, ahoratraSunrise, nextSunrise)

        val jdNow = Astronomy.instantToJd(now)
        val tithi = computeTithi(jdNow)
        val nakshatra = computeNakshatra(jdNow)
        val (yogaIndex, yogaEnd) = computeYoga(jdNow)
        val (karanaIndex, karanaNameIndex, karanaEnd) = computeKarana(jdNow)

        val solarRashi = Astronomy.solarRashiIndex(jdNow)
        val lunarRashi = floor(Astronomy.lunarSiderealLongitudeDeg(jdNow) / 30.0).toInt().coerceIn(0, 11)
        val lunarElongationDeg = Astronomy.elongationDeg(jdNow)

        // Maas & Samvat computed from the lunation containing the active Vedic moment (or sunrise)
        val maasInfo = computeMaasInfo(jdNow, tithi.index)
        val samvat = computeSamvat(vedicDate, maasInfo.amantaMaasIndex, jdNow)

        val sunSid = Astronomy.solarSiderealLongitudeDeg(jdNow)
        // Standard Indian Panchang Ayana: Uttarayana = Makara..Mithuna (270°..90°), Dakshinayana = Karkata..Dhanu (90°..270°)
        val ayanaIndex = if (sunSid >= 90.0 && sunSid < 270.0) 1 else 0
        val rituIndex = (maasInfo.amantaMaasIndex / 2).coerceIn(0, 5)

        val muhurtas = buildMuhurtas(ahoratraSunrise, ahoratraSunset, nextSunrise)
        val currentMuhurta = muhurtas.firstOrNull { now >= it.start && now < it.end } ?: muhurtas.last()
        val abhijitMuhurta = muhurtas.first { it.isAbhijit }
        val brahmaMuhurta = muhurtas.first { it.isBrahma }

        val choghadiyas = buildChoghadiyas(varaIndex, ahoratraSunrise, ahoratraSunset, nextSunrise)
        val currentChoghadiya = choghadiyas.firstOrNull { now >= it.start && now < it.end } ?: choghadiyas.last()

        val horas = buildHoras(varaIndex, ahoratraSunrise, ahoratraSunset, nextSunrise)
        val currentHora = horas.firstOrNull { now >= it.start && now < it.end } ?: horas.last()

        val prahars = buildPrahars(ahoratraSunrise, ahoratraSunset, nextSunrise)
        val currentPrahar = prahars.firstOrNull { now >= it.start && now < it.end } ?: prahars.last()

        val rahuKaal = dayEighthWindow(ahoratraSunrise, ahoratraSunset, RAHU_SLOTS[varaIndex])
        val yamaganda = dayEighthWindow(ahoratraSunrise, ahoratraSunset, YAMAGANDA_SLOTS[varaIndex])
        val gulika = dayEighthWindow(ahoratraSunrise, ahoratraSunset, GULIKA_SLOTS[varaIndex])

        val vratMarkers = VratEngine.markersForDay(
            vedicDate = vedicDate,
            city = city,
            tradition = settings.ekadashiTradition,
            cachedSunrise = ahoratraSunrise,
            cachedSunset = ahoratraSunset,
            cachedNextSunrise = nextSunrise
        )

        val candidateBoundaries = listOfNotNull(
            currentMuhurta.end to BoundaryKind.MUHURTA,
            currentChoghadiya.end to BoundaryKind.CHOGHADIYA,
            tithi.end to BoundaryKind.TITHI,
            nakshatra.end to BoundaryKind.NAKSHATRA,
            (if (isDaytime) ahoratraSunset else nextSunrise) to (if (isDaytime) BoundaryKind.SUNSET else BoundaryKind.SUNRISE),
            if (now.isBefore(rahuKaal.start)) rahuKaal.start to BoundaryKind.RAHU_START else null,
            if (now.isBefore(rahuKaal.end)) rahuKaal.end to BoundaryKind.RAHU_END else null
        ).filter { it.first.isAfter(now) }
        val earliestBoundary = candidateBoundaries.minByOrNull { it.first }
        val nextWidgetBoundary = earliestBoundary?.first ?: now.plusSeconds(1800)
        val nextWidgetBoundaryKind = earliestBoundary?.second ?: BoundaryKind.MUHURTA

        return PanchangSnapshot(
            moment = now,
            city = city,
            vedicDate = vedicDate,
            civilDate = civilDate,
            ahoratraSunrise = ahoratraSunrise,
            ahoratraSunset = ahoratraSunset,
            nextSunrise = nextSunrise,
            isDaytime = isDaytime,
            varaIndex = varaIndex,
            puranicTime = puranicTime,
            siddhanticTime = siddhanticTime,
            vikramSamvatKartikadi = samvat.vikramKartikadi,
            vikramSamvatChaitradi = samvat.vikramChaitradi,
            shakaSamvat = samvat.shaka,
            samvatsaraIndex = samvat.samvatsaraIndex,
            ayanaIndex = ayanaIndex,
            rituIndex = rituIndex,
            amantaMaasIndex = maasInfo.amantaMaasIndex,
            purnimantaMaasIndex = maasInfo.purnimantaMaasIndex,
            isAdhikMaas = maasInfo.isAdhik,
            isKshayaMaas = maasInfo.isKshaya,
            tithi = tithi,
            nakshatra = nakshatra,
            yogaIndex = yogaIndex,
            yogaEnd = yogaEnd,
            karanaIndex = karanaIndex,
            karanaNameIndex = karanaNameIndex,
            karanaEnd = karanaEnd,
            solarRashiIndex = solarRashi,
            lunarRashiIndex = lunarRashi,
            lunarElongationDeg = lunarElongationDeg,
            muhurtas = muhurtas,
            currentMuhurta = currentMuhurta,
            brahmaMuhurta = brahmaMuhurta,
            abhijitMuhurta = abhijitMuhurta,
            choghadiyas = choghadiyas,
            currentChoghadiya = currentChoghadiya,
            horas = horas,
            currentHora = currentHora,
            prahars = prahars,
            currentPrahar = currentPrahar,
            rahuKaal = rahuKaal,
            yamaganda = yamaganda,
            gulika = gulika,
            vratMarkers = vratMarkers,
            nextWidgetBoundary = nextWidgetBoundary,
            nextWidgetBoundaryKind = nextWidgetBoundaryKind
        )
    }

    /** Compute Tithi and its exact ending instant for a Julian Day. */
    fun computeTithi(jd: Double): TithiInfo {
        val elong = Astronomy.elongationDeg(jd)
        val idx = floor(elong / TITHI_SPAN_DEG).toInt().coerceIn(0, 29)
        val nextBoundaryDeg = Astronomy.normalize360((idx + 1) * TITHI_SPAN_DEG)
        val endJd = Astronomy.findNextCrossing(
            startJd = jd,
            targetDeg = nextBoundaryDeg,
            stepDays = 0.08,
            maxSearchDays = 2.0,
            angleFn = Astronomy::elongationDeg
        )
        val paksha = if (idx < 15) Paksha.SHUKLA else Paksha.KRISHNA
        val numInPaksha = if (idx < 15) idx + 1 else idx - 14
        return TithiInfo(
            index = idx,
            paksha = paksha,
            numberInPaksha = numInPaksha,
            end = Astronomy.jdToInstant(endJd)
        )
    }

    /** Compute Nakshatra (0..26), Pada (1..4), and Nakshatra end instant. */
    fun computeNakshatra(jd: Double): NakshatraInfo {
        val moonSid = Astronomy.lunarSiderealLongitudeDeg(jd)
        val idx = floor(moonSid / NAKSHATRA_SPAN_DEG).toInt().coerceIn(0, 26)
        val pada = floor((moonSid - idx * NAKSHATRA_SPAN_DEG) / PADA_SPAN_DEG).toInt().coerceIn(0, 3) + 1
        val nextBoundaryDeg = Astronomy.normalize360((idx + 1) * NAKSHATRA_SPAN_DEG)
        val endJd = Astronomy.findNextCrossing(
            startJd = jd,
            targetDeg = nextBoundaryDeg,
            stepDays = 0.08,
            maxSearchDays = 2.0,
            angleFn = Astronomy::lunarSiderealLongitudeDeg
        )
        return NakshatraInfo(
            index = idx,
            pada = pada,
            end = Astronomy.jdToInstant(endJd)
        )
    }

    /** Compute Yoga (0..26) and its end instant. */
    fun computeYoga(jd: Double): Pair<Int, Instant> {
        val sum = Astronomy.yogaSumDeg(jd)
        val idx = floor(sum / YOGA_SPAN_DEG).toInt().coerceIn(0, 26)
        val nextBoundaryDeg = Astronomy.normalize360((idx + 1) * YOGA_SPAN_DEG)
        val endJd = Astronomy.findNextCrossing(
            startJd = jd,
            targetDeg = nextBoundaryDeg,
            stepDays = 0.06,
            maxSearchDays = 2.0,
            angleFn = Astronomy::yogaSumDeg
        )
        return idx to Astronomy.jdToInstant(endJd)
    }

    /** Compute Karana raw index (0..59), named karana index (0..10), and end instant. */
    fun computeKarana(jd: Double): Triple<Int, Int, Instant> {
        val elong = Astronomy.elongationDeg(jd)
        val idx = floor(elong / KARANA_SPAN_DEG).toInt().coerceIn(0, 59)
        val nameIdx = karanaNameIndex(idx)
        val nextBoundaryDeg = Astronomy.normalize360((idx + 1) * KARANA_SPAN_DEG)
        val endJd = Astronomy.findNextCrossing(
            startJd = jd,
            targetDeg = nextBoundaryDeg,
            stepDays = 0.04,
            maxSearchDays = 1.5,
            angleFn = Astronomy::elongationDeg
        )
        return Triple(idx, nameIdx, Astronomy.jdToInstant(endJd))
    }

    /**
     * Named Karana indices:
     * 0=Bava, 1=Balava, 2=Kaulava, 3=Taitila, 4=Garaja, 5=Vanija, 6=Vishti (Bhadra),
     * 7=Shakuni, 8=Chatushpada, 9=Naga, 10=Kimstughna.
     */
    fun karanaNameIndex(rawIndex: Int): Int = when (rawIndex) {
        0 -> 10
        in 1..56 -> (rawIndex - 1) % 7
        57 -> 7
        58 -> 8
        else -> 9
    }

    data class MaasInfo(
        val amantaMaasIndex: Int,      // 0=Chaitra..11=Phalguna
        val purnimantaMaasIndex: Int,  // 0=Chaitra..11=Phalguna
        val isAdhik: Boolean,
        val isKshaya: Boolean,
        val prevNewMoonJd: Double,
        val nextNewMoonJd: Double
    )

    /**
     * Determine Amanta & Purnimanta Maas and detect Adhik Maas automatically by checking
     * whether a sidereal Sankranti occurs between the enclosing New Moons.
     */
    fun computeMaasInfo(jd: Double, tithiIndex: Int): MaasInfo {
        val prevNm = Astronomy.findPreviousCrossing(
            endJd = jd + 0.0001,
            targetDeg = 0.0,
            stepDays = 0.25,
            maxSearchDays = 32.0,
            angleFn = Astronomy::elongationDeg
        )
        val nextNm = Astronomy.findNextCrossing(
            startJd = prevNm + 20.0,
            targetDeg = 0.0,
            stepDays = 0.25,
            maxSearchDays = 15.0,
            angleFn = Astronomy::elongationDeg
        )
        val rashiStart = Astronomy.solarRashiIndex(prevNm)
        val rashiEnd = Astronomy.solarRashiIndex(nextNm)
        val rashiDiff = (rashiEnd - rashiStart + 12) % 12

        val isAdhik = rashiDiff == 0
        val isKshaya = rashiDiff >= 2

        // At New Moon when Sun is in Meena (11), the upcoming lunar month is Chaitra (0).
        // When Sun stays in rashiStart (no Sankranti), Adhik Maas carries the name of (rashiStart + 1) % 12.
        val amantaIndex = (rashiStart + 1) % 12

        // Purnimanta rule:
        //  - Shukla Paksha (0..14): same month as Amanta.
        //  - Krishna Paksha (15..29): takes the upcoming Amanta month name, EXCEPT during an Adhik Maas
        //    (the entire Adhik Amanta lunation stays Adhik M in traditional usage).
        val purnimantaIndex = if (tithiIndex >= 15 && !isAdhik) {
            (amantaIndex + 1) % 12
        } else {
            amantaIndex
        }

        return MaasInfo(
            amantaMaasIndex = amantaIndex,
            purnimantaMaasIndex = purnimantaIndex,
            isAdhik = isAdhik,
            isKshaya = isKshaya,
            prevNewMoonJd = prevNm,
            nextNewMoonJd = nextNm
        )
    }

    data class SamvatInfo(
        val shaka: Int,
        val vikramChaitradi: Int,
        val vikramKartikadi: Int,
        val samvatsaraIndex: Int
    )

    /**
     * Compute Shaka Samvat, Chaitradi Vikram Samvat, Kartikadi (Gujarati) Vikram Samvat,
     * and the 60-year Samvatsara index (0=Prabhava..59=Akshaya; Shaka 1948 = 39 Parabhava).
     */
    fun computeSamvat(vedicDate: LocalDate, amantaMaasIndex: Int, jd: Double): SamvatInfo {
        val year = vedicDate.year
        val sunSid = Astronomy.solarSiderealLongitudeDeg(jd)
        // Determine the solar year anchor (Mesha Sankranti occurs mid-April).
        // Chaitra Shukla 1 precedes Mesha Sankranti by ~1–29 days (in March/April).
        // Specifically:
        //  - Months Magha/Phalguna (10, 11) in Jan–Mar belong to the previous Chaitradi year.
        //  - Months Chaitra..Ashwin (0..6) in Mar–Oct belong to the current year.
        //  - Months Kartika..Pausha (7..9) in Oct–Dec belong to the current year; if Jan (Pausha=9), previous!
        val shaka = when {
            vedicDate.monthValue <= 4 && amantaMaasIndex >= 9 -> year - 79
            vedicDate.monthValue <= 2 && amantaMaasIndex == 8 -> year - 79
            else -> year - 78
        }
        val chaitradiVS = shaka + 135
        // Gujarati Kartikadi Vikram Samvat rolls over at Kartika Shukla 1 (amantaMaasIndex == 7):
        //  - For Chaitra..Ashwin (0..6), Kartikadi trails Chaitradi by 1.
        //  - For Kartika..Phalguna (7..11), Kartikadi equals Chaitradi.
        val kartikadiVS = if (amantaMaasIndex in 7..11) chaitradiVS else chaitradiVS - 1
        // Sanity anchor: use Shaka year directly for Jovian 60-year cycle (South/Panchang standard)
        // Shaka 1947 (2025-26) -> 38 (Vishvavasu), Shaka 1948 (2026-27) -> 39 (Parabhava)
        val samvatsaraIdx = ((shaka + 11) % 60 + 60) % 60
        // Suppress unused-variable warning if future solar-year check added
        if (sunSid < 0.0) error("impossible")
        return SamvatInfo(
            shaka = shaka,
            vikramChaitradi = chaitradiVS,
            vikramKartikadi = kartikadiVS,
            samvatsaraIndex = samvatsaraIdx
        )
    }

    /** Compute 30 named Muhurtas (15 day equal divisions + 15 night equal divisions). */
    fun buildMuhurtas(sunrise: Instant, sunset: Instant, nextSunrise: Instant): List<NamedInterval> {
        val result = ArrayList<NamedInterval>(30)
        val dayStartMs = sunrise.toEpochMilli()
        val dayDurMs = (sunset.toEpochMilli() - dayStartMs).coerceAtLeast(15L)
        for (i in 0 until 15) {
            val s = dayStartMs + (dayDurMs * i) / 15L
            val e = dayStartMs + (dayDurMs * (i + 1)) / 15L
            result.add(
                NamedInterval(
                    index = i,
                    nameIndex = i,
                    isDay = true,
                    start = Instant.ofEpochMilli(s),
                    end = Instant.ofEpochMilli(e),
                    isAbhijit = (i == 7), // 8th daytime Muhurta
                    quality = if (i == 7) ChoghadiyaQuality.BEST else ChoghadiyaQuality.NEUTRAL
                )
            )
        }
        val nightStartMs = sunset.toEpochMilli()
        val nightDurMs = (nextSunrise.toEpochMilli() - nightStartMs).coerceAtLeast(15L)
        for (i in 0 until 15) {
            val s = nightStartMs + (nightDurMs * i) / 15L
            val e = nightStartMs + (nightDurMs * (i + 1)) / 15L
            result.add(
                NamedInterval(
                    index = 15 + i,
                    nameIndex = 15 + i,
                    isDay = false,
                    start = Instant.ofEpochMilli(s),
                    end = Instant.ofEpochMilli(e),
                    isBrahma = (i == 13), // 14th night Muhurta (~96–48 min before sunrise)
                    quality = if (i == 13) ChoghadiyaQuality.BEST else ChoghadiyaQuality.NEUTRAL
                )
            )
        }
        return result
    }

    /** Compute 16 Choghadiya intervals (8 day + 8 night). */
    fun buildChoghadiyas(
        varaIndex: Int,
        sunrise: Instant,
        sunset: Instant,
        nextSunrise: Instant
    ): List<NamedInterval> {
        val result = ArrayList<NamedInterval>(16)
        val dayStartMs = sunrise.toEpochMilli()
        val dayDurMs = (sunset.toEpochMilli() - dayStartMs).coerceAtLeast(8L)
        val dayCycleStart = CHOGHADIYA_DAY_START_IDX[varaIndex]
        for (i in 0 until 8) {
            val nameIdx = CHOGHADIYA_DAY_CYCLE[(dayCycleStart + i) % 7]
            val s = dayStartMs + (dayDurMs * i) / 8L
            val e = dayStartMs + (dayDurMs * (i + 1)) / 8L
            result.add(
                NamedInterval(
                    index = i,
                    nameIndex = nameIdx,
                    isDay = true,
                    start = Instant.ofEpochMilli(s),
                    end = Instant.ofEpochMilli(e),
                    quality = choghadiyaQuality(nameIdx)
                )
            )
        }
        val nightStartMs = sunset.toEpochMilli()
        val nightDurMs = (nextSunrise.toEpochMilli() - nightStartMs).coerceAtLeast(8L)
        val nightCycleStart = CHOGHADIYA_NIGHT_START_IDX[varaIndex]
        for (i in 0 until 8) {
            val nameIdx = CHOGHADIYA_NIGHT_CYCLE[(nightCycleStart + i) % 7]
            val s = nightStartMs + (nightDurMs * i) / 8L
            val e = nightStartMs + (nightDurMs * (i + 1)) / 8L
            result.add(
                NamedInterval(
                    index = 8 + i,
                    nameIndex = nameIdx,
                    isDay = false,
                    start = Instant.ofEpochMilli(s),
                    end = Instant.ofEpochMilli(e),
                    quality = choghadiyaQuality(nameIdx)
                )
            )
        }
        return result
    }

    /** Compute 24 planetary Horas (12 day + 12 night). */
    fun buildHoras(
        varaIndex: Int,
        sunrise: Instant,
        sunset: Instant,
        nextSunrise: Instant
    ): List<NamedInterval> {
        val result = ArrayList<NamedInterval>(24)
        val startLord = VARA_TO_HORA_START[varaIndex]
        val dayStartMs = sunrise.toEpochMilli()
        val dayDurMs = (sunset.toEpochMilli() - dayStartMs).coerceAtLeast(12L)
        for (i in 0 until 12) {
            val s = dayStartMs + (dayDurMs * i) / 12L
            val e = dayStartMs + (dayDurMs * (i + 1)) / 12L
            result.add(
                NamedInterval(
                    index = i,
                    nameIndex = (startLord + i) % 7,
                    isDay = true,
                    start = Instant.ofEpochMilli(s),
                    end = Instant.ofEpochMilli(e)
                )
            )
        }
        val nightStartMs = sunset.toEpochMilli()
        val nightDurMs = (nextSunrise.toEpochMilli() - nightStartMs).coerceAtLeast(12L)
        for (i in 0 until 12) {
            val s = nightStartMs + (nightDurMs * i) / 12L
            val e = nightStartMs + (nightDurMs * (i + 1)) / 12L
            result.add(
                NamedInterval(
                    index = 12 + i,
                    nameIndex = (startLord + 12 + i) % 7,
                    isDay = false,
                    start = Instant.ofEpochMilli(s),
                    end = Instant.ofEpochMilli(e)
                )
            )
        }
        return result
    }

    /** Compute 8 Prahars (4 day + 4 night). */
    fun buildPrahars(sunrise: Instant, sunset: Instant, nextSunrise: Instant): List<NamedInterval> {
        val result = ArrayList<NamedInterval>(8)
        val dayStartMs = sunrise.toEpochMilli()
        val dayDurMs = (sunset.toEpochMilli() - dayStartMs).coerceAtLeast(4L)
        for (i in 0 until 4) {
            val s = dayStartMs + (dayDurMs * i) / 4L
            val e = dayStartMs + (dayDurMs * (i + 1)) / 4L
            result.add(
                NamedInterval(
                    index = i,
                    nameIndex = i,
                    isDay = true,
                    start = Instant.ofEpochMilli(s),
                    end = Instant.ofEpochMilli(e)
                )
            )
        }
        val nightStartMs = sunset.toEpochMilli()
        val nightDurMs = (nextSunrise.toEpochMilli() - nightStartMs).coerceAtLeast(4L)
        for (i in 0 until 4) {
            val s = nightStartMs + (nightDurMs * i) / 4L
            val e = nightStartMs + (nightDurMs * (i + 1)) / 4L
            result.add(
                NamedInterval(
                    index = 4 + i,
                    nameIndex = 4 + i,
                    isDay = false,
                    start = Instant.ofEpochMilli(s),
                    end = Instant.ofEpochMilli(e)
                )
            )
        }
        return result
    }

    private fun dayEighthWindow(sunrise: Instant, sunset: Instant, slot1Based: Int): TimeWindow {
        val s0 = sunrise.toEpochMilli()
        val dur = (sunset.toEpochMilli() - s0).coerceAtLeast(8L)
        val i = (slot1Based - 1).coerceIn(0, 7)
        return TimeWindow(
            start = Instant.ofEpochMilli(s0 + (dur * i) / 8L),
            end = Instant.ofEpochMilli(s0 + (dur * (i + 1)) / 8L)
        )
    }

    /** Compute compact month summaries for the Calendar screen. */
    fun buildMonthSummaries(month: YearMonth, settings: PanchangSettings): List<CalendarDaySummary> {
        val city = settings.city
        val zone: ZoneId = city.zoneId
        val out = ArrayList<CalendarDaySummary>(month.lengthOfMonth())
        for (day in 1..month.lengthOfMonth()) {
            val date = month.atDay(day)
            val solar = SolarEvents.compute(date, city.latitude, city.longitude, zone)
            val nextSolar = SolarEvents.compute(date.plusDays(1), city.latitude, city.longitude, zone)
            val jdRise = Astronomy.instantToJd(solar.sunrise)
            val tithi = computeTithi(jdRise)
            val nakshatra = computeNakshatra(jdRise)
            val maasInfo = computeMaasInfo(jdRise, tithi.index)
            val markers = VratEngine.markersForDay(
                vedicDate = date,
                city = city,
                tradition = settings.ekadashiTradition,
                cachedSunrise = solar.sunrise,
                cachedSunset = solar.sunset,
                cachedNextSunrise = nextSolar.sunrise
            )
            out.add(
                CalendarDaySummary(
                    date = date,
                    sunrise = solar.sunrise,
                    sunset = solar.sunset,
                    tithi = tithi,
                    nakshatra = nakshatra,
                    maasIndex = if (settings.maasSystem == MaasSystem.AMANTA) {
                        maasInfo.amantaMaasIndex
                    } else {
                        maasInfo.purnimantaMaasIndex
                    },
                    isAdhikMaas = maasInfo.isAdhik,
                    vratMarkers = markers
                )
            )
        }
        return out
    }
}
