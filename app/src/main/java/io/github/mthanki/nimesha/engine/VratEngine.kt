package io.github.mthanki.nimesha.engine

import java.time.Instant
import java.time.LocalDate
import kotlin.math.floor

/**
 * Offline rule-based Vrat & major festival marker engine.
 * Covers Ekadashi (Smarta / Vaishnava), Purnima, Amavasya, Pradosh, Sankashti Chaturthi,
 * and key solar/lunar observances. Pure Kotlin, zero tables, works across 1900–2100+.
 */
object VratEngine {
    private const val TITHI_SPAN_DEG = 12.0
    private const val ARUNODAYA_MINUTES = 96L

    private fun tithiAt(instant: Instant): Int {
        val elong = Astronomy.elongationDeg(Astronomy.instantToJd(instant))
        return floor(elong / TITHI_SPAN_DEG).toInt().coerceIn(0, 29)
    }

    private fun isEkadashi(tithi: Int): Boolean = tithi == 10 || tithi == 25
    private fun isDashami(tithi: Int): Boolean = tithi == 9 || tithi == 24
    private fun isDwadashi(tithi: Int): Boolean = tithi == 11 || tithi == 26

    fun markersForDay(
        vedicDate: LocalDate,
        city: City,
        tradition: EkadashiTradition,
        cachedSunrise: Instant? = null,
        cachedSunset: Instant? = null,
        cachedNextSunrise: Instant? = null
    ): List<VratMarker> {
        val zone = city.zoneId
        val solar = if (cachedSunrise != null && cachedSunset != null) {
            SolarEvents.DaySolarTimes(vedicDate, cachedSunrise, cachedSunrise, cachedSunset)
        } else {
            SolarEvents.compute(vedicDate, city.latitude, city.longitude, zone)
        }
        val nextRise = cachedNextSunrise ?: SolarEvents.compute(vedicDate.plusDays(1), city.latitude, city.longitude, zone).sunrise
        val prevSolar = SolarEvents.compute(vedicDate.minusDays(1), city.latitude, city.longitude, zone)

        val rise = solar.sunrise
        val set = solar.sunset
        val midday = Instant.ofEpochMilli((rise.toEpochMilli() + set.toEpochMilli()) / 2L)
        val nishita = Instant.ofEpochMilli((set.toEpochMilli() + nextRise.toEpochMilli()) / 2L)
        val pradosh = set.plusSeconds(48L * 60L)
        val moonriseApprox = set.plusSeconds(90L * 60L)

        val tRise = tithiAt(rise)
        val tPrevRise = tithiAt(prevSolar.sunrise)
        val tNextRise = tithiAt(nextRise)
        val tMidday = tithiAt(midday)
        val tSunset = tithiAt(set)
        val tPradosh = tithiAt(pradosh)
        val tNishita = tithiAt(nishita)
        val tEvening = tithiAt(moonriseApprox)

        val maasRise = PanchangEngine.computeMaasInfo(Astronomy.instantToJd(rise), tRise)
        val markers = mutableListOf<VratMarker>()

        // 1. Ekadashi (Smarta vs Vaishnava)
        val ekadashiOnDay = shouldObserveEkadashi(
            tradition = tradition,
            sunrise = rise,
            prevSunrise = prevSolar.sunrise,
            nextSunrise = nextRise,
            tRise = tRise,
            tPrevRise = tPrevRise,
            tNextRise = tNextRise
        )
        if (ekadashiOnDay != null) {
            val isShukla = ekadashiOnDay == Paksha.SHUKLA
            val maasAtEkadashi = PanchangEngine.computeMaasInfo(
                Astronomy.instantToJd(if (isEkadashi(tRise)) rise else midday),
                if (isShukla) 10 else 25
            )
            val ekaName = ekadashiName(maasAtEkadashi.amantaMaasIndex, isShukla, maasAtEkadashi.isAdhik)
            markers.add(
                VratMarker(
                    type = VratType.EKADASHI,
                    titleKey = "ekadashi",
                    subtitle = ekaName,
                    isAdhik = maasAtEkadashi.isAdhik
                )
            )
        }

        // 2. Purnima (14) — evening/sunset prevalence, fallback to sunrise
        if (tSunset == 14 || tPradosh == 14 || (tRise == 14 && tPrevRise != 14)) {
            markers.add(VratMarker(VratType.PURNIMA, "purnima", isAdhik = maasRise.isAdhik))
        }

        // 3. Amavasya (29) — midday/sunset prevalence, fallback to sunrise
        if (tMidday == 29 || tSunset == 29 || (tRise == 29 && tPrevRise != 29)) {
            markers.add(VratMarker(VratType.AMAVASYA, "amavasya", isAdhik = maasRise.isAdhik))
        }

        // 4. Pradosh Vrat — Trayodashi (12 or 27) during Pradosh Kaal
        if (tPradosh == 12 || tPradosh == 27) {
            val isShukla = tPradosh == 12
            markers.add(
                VratMarker(
                    VratType.PRADOSH,
                    "pradosh",
                    subtitle = if (isShukla) "Shukla" else "Krishna",
                    isAdhik = maasRise.isAdhik
                )
            )
        }

        // 5. Sankashti Chaturthi — Krishna Chaturthi (18) during evening/moonrise
        if (tEvening == 18 || tNishita == 18) {
            markers.add(VratMarker(VratType.SANKASHTI, "sankashti", isAdhik = maasRise.isAdhik))
        }

        // 6. Major solar/lunar festival markers (pure astronomical rules)
        val rashiRise = Astronomy.solarRashiIndex(Astronomy.instantToJd(rise))
        val rashiNextRise = Astronomy.solarRashiIndex(Astronomy.instantToJd(nextRise))
        if (rashiRise == 8 && rashiNextRise == 9) {
            markers.add(VratMarker(VratType.FESTIVAL, "makar_sankranti"))
        }

        if (!maasRise.isAdhik) {
            val m = maasRise.amantaMaasIndex
            // Maha Shivaratri: Magha (10) Amanta Krishna Chaturdashi (28) at Nishita Kaal
            if (m == 10 && tNishita == 28) {
                markers.add(VratMarker(VratType.FESTIVAL, "maha_shivaratri"))
            }
            // Holika Dahan: Phalguna (11) Purnima (14) — first day carrying Purnima at midday
            // (handles early-ending Purnima such as 2026-03-03 ending at 17:07 IST without duplicating)
            // with fallback to Pradosh if a short Purnima starts after midday and ends before next midday.
            val prevMidday = Instant.ofEpochMilli((prevSolar.sunrise.toEpochMilli() + prevSolar.sunset.toEpochMilli()) / 2L)
            val tPrevMidday = tithiAt(prevMidday)
            val nextMidday = Instant.ofEpochMilli((nextRise.toEpochMilli() + SolarEvents.compute(vedicDate.plusDays(1), city.latitude, city.longitude, zone).sunset.toEpochMilli()) / 2L)
            val isHolika = (tMidday == 14 && tPrevMidday != 14) ||
                (tPradosh == 14 && tMidday != 14 && tithiAt(nextMidday) != 14)
            if (m == 11 && isHolika) {
                markers.add(VratMarker(VratType.FESTIVAL, "holika_dahan"))
            }
            // Chaitra Shukla Pratipada (Gudi Padwa / Ugadi / Chaitra Navratri)
            val maasMidday = PanchangEngine.computeMaasInfo(Astronomy.instantToJd(midday), tMidday)
            val isPratipadaDay = (tRise == 0 && tPrevRise != 0) ||
                (tRise == 29 && tMidday == 0 && tNextRise != 0)
            if (!maasMidday.isAdhik && maasMidday.amantaMaasIndex == 0 && isPratipadaDay) {
                markers.add(VratMarker(VratType.FESTIVAL, "gudi_padwa"))
            }
            // Ram Navami: Chaitra (0) Shukla Navami (8) at midday
            if (m == 0 && tMidday == 8) {
                markers.add(VratMarker(VratType.FESTIVAL, "ram_navami"))
            }
            // Akshaya Tritiya: Vaishakha (1) Shukla Tritiya (2) at sunrise/morning
            if (m == 1 && (tRise == 2 || tMidday == 2) && tPrevRise != 2) {
                markers.add(VratMarker(VratType.FESTIVAL, "akshaya_tritiya"))
            }
            // Guru Purnima: Ashadha (3) Purnima (14)
            if (m == 3 && tRise == 14) {
                markers.add(VratMarker(VratType.FESTIVAL, "guru_purnima"))
            }
            // Raksha Bandhan: Shravana (4) Purnima (14) at midday
            if (m == 4 && tMidday == 14) {
                markers.add(VratMarker(VratType.FESTIVAL, "raksha_bandhan"))
            }
            // Janmashtami: Shravana (4) Amanta Krishna Ashtami (22) at Nishita
            if (m == 4 && tNishita == 22) {
                markers.add(VratMarker(VratType.FESTIVAL, "janmashtami"))
            }
            // Ganesh Chaturthi: Bhadrapada (5) Shukla Chaturthi (3) at midday
            if (m == 5 && tMidday == 3) {
                markers.add(VratMarker(VratType.FESTIVAL, "ganesh_chaturthi"))
            }
            // Sharad Navratri: Ashwin (6) Shukla Pratipada (0)
            if (!maasMidday.isAdhik && maasMidday.amantaMaasIndex == 6 && isPratipadaDay) {
                markers.add(VratMarker(VratType.FESTIVAL, "sharad_navratri"))
            }
            // Dussehra: Ashwin (6) Shukla Dashami (9) at afternoon
            if (m == 6 && tMidday == 9) {
                markers.add(VratMarker(VratType.FESTIVAL, "dussehra"))
            }
            // Diwali (Lakshmi Puja): Ashwin (6) Amanta Amavasya (29) at Pradosh Kaal
            if (m == 6 && (tPradosh == 29 || tSunset == 29)) {
                markers.add(VratMarker(VratType.FESTIVAL, "diwali"))
            }
            // Gujarati New Year / Bestu Varsh: Kartika (7) Shukla Pratipada (0)
            if (!maasMidday.isAdhik && maasMidday.amantaMaasIndex == 7 && isPratipadaDay) {
                markers.add(VratMarker(VratType.FESTIVAL, "bestu_varsh"))
            }
        }

        return markers
    }

    private fun shouldObserveEkadashi(
        tradition: EkadashiTradition,
        sunrise: Instant,
        prevSunrise: Instant,
        nextSunrise: Instant,
        tRise: Int,
        tPrevRise: Int,
        tNextRise: Int
    ): Paksha? {
        val arunodaya = sunrise.minusSeconds(ARUNODAYA_MINUTES * 60L)
        val prevArunodaya = prevSunrise.minusSeconds(ARUNODAYA_MINUTES * 60L)
        val tArun = tithiAt(arunodaya)
        val tPrevArun = tithiAt(prevArunodaya)

        return if (tradition == EkadashiTradition.SMARTA) {
            when {
                isEkadashi(tRise) && !isEkadashi(tPrevRise) -> if (tRise == 10) Paksha.SHUKLA else Paksha.KRISHNA
                // Kshaya Ekadashi: begins after today's sunrise and ends before tomorrow's sunrise
                !isEkadashi(tRise) && !isEkadashi(tNextRise) && isEkadashi(tithiAt(sunrise.plusSeconds(12L * 3600L))) -> {
                    val mid = tithiAt(sunrise.plusSeconds(12L * 3600L))
                    if (mid == 10) Paksha.SHUKLA else Paksha.KRISHNA
                }
                else -> null
            }
        } else {
            // Vaishnava: requires pure (Shuddha) Ekadashi free of Dashami vedha at Arunodaya.
            // If yesterday was Dashami-vedha Ekadashi, today (Dwadashi-yukta) is observed.
            val prevHadVedha = isEkadashi(tPrevRise) && isDashami(tPrevArun)
            val todayIsEkadashi = isEkadashi(tRise)
            val todayHasVedha = todayIsEkadashi && isDashami(tArun)

            when {
                prevHadVedha && (isEkadashi(tRise) || isDwadashi(tRise)) -> {
                    if (tPrevRise == 10) Paksha.SHUKLA else Paksha.KRISHNA
                }
                todayIsEkadashi && !todayHasVedha && !isEkadashi(tNextRise) -> {
                    if (tRise == 10) Paksha.SHUKLA else Paksha.KRISHNA
                }
                todayIsEkadashi && !todayHasVedha && isEkadashi(tNextRise) -> {
                    // Two consecutive pure Ekadashi sunrises → Vaishnavas observe the second (next) day.
                    null
                }
                isEkadashi(tPrevRise) && !prevHadVedha && todayIsEkadashi -> {
                    if (tRise == 10) Paksha.SHUKLA else Paksha.KRISHNA
                }
                else -> null
            }
        }
    }

    /** Traditional Ekadashi names indexed by Amanta Maas (0=Chaitra..11=Phalguna). */
    fun ekadashiName(amantaMaasIndex: Int, isShukla: Boolean, isAdhik: Boolean): String {
        if (isAdhik) return if (isShukla) "Padmini Ekadashi" else "Parama Ekadashi"
        return when (amantaMaasIndex) {
            0 -> if (isShukla) "Kamada" else "Varuthini"
            1 -> if (isShukla) "Mohini" else "Apara"
            2 -> if (isShukla) "Nirjala" else "Yogini"
            3 -> if (isShukla) "Devshayani" else "Kamika"
            4 -> if (isShukla) "Shravana Putrada" else "Aja"
            5 -> if (isShukla) "Parsva" else "Indira"
            6 -> if (isShukla) "Pashankusha" else "Rama"
            7 -> if (isShukla) "Devutthana" else "Utpanna"
            8 -> if (isShukla) "Mokshada" else "Saphala"
            9 -> if (isShukla) "Pausha Putrada" else "Shattila"
            10 -> if (isShukla) "Jaya" else "Vijaya"
            else -> if (isShukla) "Amalaki" else "Papamochani"
        } + " Ekadashi"
    }
}
