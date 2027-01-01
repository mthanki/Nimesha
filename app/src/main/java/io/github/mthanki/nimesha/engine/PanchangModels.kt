package io.github.mthanki.nimesha.engine

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

enum class TimeScale { PURANIC, SIDDHANTIC }

enum class MaasSystem { AMANTA, PURNIMANTA }

enum class SamvatSystem { KARTIKADI, CHAITRADI }

enum class EkadashiTradition { SMARTA, VAISHNAVA }

enum class Language(val code: String, val badge: String) {
    EN("en", "EN"),
    HI("hi", "हिं"),
    GU("gu", "गुज"),
    SA("sa", "सं");

    companion object {
        fun fromCode(code: String?): Language =
            entries.firstOrNull { it.code == code } ?: EN
    }
}

enum class Paksha { SHUKLA, KRISHNA }

enum class ChoghadiyaQuality { BEST, GOOD, NEUTRAL, AVOID }

enum class VratType {
    EKADASHI,
    PURNIMA,
    AMAVASYA,
    PRADOSH,
    SANKASHTI,
    FESTIVAL
}

enum class BoundaryKind {
    MUHURTA,
    CHOGHADIYA,
    TITHI,
    NAKSHATRA,
    SUNRISE,
    SUNSET,
    RAHU_START,
    RAHU_END
}

data class City(
    val id: String,
    val name: String,
    val region: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String
) {
    val zoneId: ZoneId get() = ZoneId.of(timeZoneId)
}

data class PanchangSettings(
    val city: City = CityCatalog.DEFAULT_CITY,
    val language: Language = Language.EN,
    val timeScale: TimeScale = TimeScale.PURANIC,
    val maasSystem: MaasSystem = MaasSystem.AMANTA,
    val samvatSystem: SamvatSystem = SamvatSystem.KARTIKADI,
    val ekadashiTradition: EkadashiTradition = EkadashiTradition.SMARTA,
    val clockFormat: ClockFormat = ClockFormat.HOUR_12
)

data class SpanElement(
    val index: Int,
    val start: Instant,
    val end: Instant
)

data class NakshatraInfo(
    val index: Int, // 0..26
    val pada: Int,  // 1..4
    val end: Instant
)

data class TithiInfo(
    val index: Int,         // 0..29 (0..14 Shukla, 15..29 Krishna)
    val paksha: Paksha,
    val numberInPaksha: Int, // 1..15
    val end: Instant
)

data class NamedInterval(
    val index: Int,
    val nameIndex: Int,
    val isDay: Boolean,
    val start: Instant,
    val end: Instant,
    val isAbhijit: Boolean = false,
    val isBrahma: Boolean = false,
    val quality: ChoghadiyaQuality = ChoghadiyaQuality.NEUTRAL
)

data class TimeWindow(
    val start: Instant,
    val end: Instant
) {
    fun contains(instant: Instant): Boolean =
        !instant.isBefore(start) && instant.isBefore(end)
}

data class VratMarker(
    val type: VratType,
    val titleKey: String,
    val subtitle: String? = null,
    val isAdhik: Boolean = false
)

data class PanchangSnapshot(
    val moment: Instant,
    val city: City,
    val vedicDate: LocalDate,        // Local date of the active sunrise (rolls at sunrise, not midnight!)
    val civilDate: LocalDate,
    val ahoratraSunrise: Instant,
    val ahoratraSunset: Instant,
    val nextSunrise: Instant,
    val isDaytime: Boolean,
    val varaIndex: Int,              // 0=Sun..6=Sat (flips at sunrise!)
    val puranicTime: VedicTime.PuranicTime,
    val siddhanticTime: VedicTime.SiddhanticTime,
    val vikramSamvatKartikadi: Int,
    val vikramSamvatChaitradi: Int,
    val shakaSamvat: Int,
    val samvatsaraIndex: Int,        // 0..59
    val ayanaIndex: Int,             // 0=Uttarayana, 1=Dakshinayana
    val rituIndex: Int,              // 0..5
    val amantaMaasIndex: Int,        // 0..11 (0=Chaitra..11=Phalguna)
    val purnimantaMaasIndex: Int,    // 0..11
    val isAdhikMaas: Boolean,
    val isKshayaMaas: Boolean,
    val tithi: TithiInfo,
    val nakshatra: NakshatraInfo,
    val yogaIndex: Int,              // 0..26
    val yogaEnd: Instant,
    val karanaIndex: Int,            // 0..59 raw half-tithi index
    val karanaNameIndex: Int,        // 0..10 (11 named karanas)
    val karanaEnd: Instant,
    val solarRashiIndex: Int,        // 0..11
    val lunarRashiIndex: Int,        // 0..11
    val lunarElongationDeg: Double = 0.0, // 0..360 geocentric Moon-Sun angle (0=Amavasya, 180=Purnima)
    val muhurtas: List<NamedInterval>,         // 30 (15 day + 15 night)
    val currentMuhurta: NamedInterval,
    val brahmaMuhurta: NamedInterval,
    val abhijitMuhurta: NamedInterval,
    val choghadiyas: List<NamedInterval>,      // 16 (8 day + 8 night)
    val currentChoghadiya: NamedInterval,
    val horas: List<NamedInterval>,            // 24 (12 day + 12 night)
    val currentHora: NamedInterval,
    val prahars: List<NamedInterval>,          // 8 (4 day + 4 night)
    val currentPrahar: NamedInterval,
    val rahuKaal: TimeWindow,
    val yamaganda: TimeWindow,
    val gulika: TimeWindow,
    val vratMarkers: List<VratMarker>,
    val nextWidgetBoundary: Instant,
    val nextWidgetBoundaryKind: BoundaryKind = BoundaryKind.MUHURTA
) {
    fun displayMaasIndex(system: MaasSystem): Int =
        if (system == MaasSystem.AMANTA) amantaMaasIndex else purnimantaMaasIndex

    fun displayVikramSamvat(system: SamvatSystem): Int =
        if (system == SamvatSystem.KARTIKADI) vikramSamvatKartikadi else vikramSamvatChaitradi
}

data class CalendarDaySummary(
    val date: LocalDate,
    val sunrise: Instant,
    val sunset: Instant,
    val tithi: TithiInfo,
    val nakshatra: NakshatraInfo,
    val maasIndex: Int,
    val isAdhikMaas: Boolean,
    val vratMarkers: List<VratMarker>
)
