package io.github.mthanki.nimesha.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.SystemClock
import android.widget.RemoteViews
import io.github.mthanki.nimesha.MainActivity
import io.github.mthanki.nimesha.NimeshaApp
import io.github.mthanki.nimesha.R
import io.github.mthanki.nimesha.engine.ChoghadiyaQuality
import io.github.mthanki.nimesha.engine.CosmicStrings
import io.github.mthanki.nimesha.engine.CosmicTime
import io.github.mthanki.nimesha.engine.PanchangEngine
import io.github.mthanki.nimesha.engine.PanchangSettings
import io.github.mthanki.nimesha.engine.PanchangSnapshot
import io.github.mthanki.nimesha.engine.TimeFormat
import io.github.mthanki.nimesha.engine.VedicMeanings
import io.github.mthanki.nimesha.engine.VedicStrings
import kotlinx.coroutines.runBlocking
import java.time.Instant

object WidgetRenderer {
    private val COLOR_BEST = Color.parseColor("#78B87D")
    private val COLOR_GOOD = Color.parseColor("#E7B85A")
    private val COLOR_NEUTRAL = Color.parseColor("#B5BDC9")
    private val COLOR_AVOID = Color.parseColor("#E57463")

    private fun qualityColorInt(quality: ChoghadiyaQuality): Int = when (quality) {
        ChoghadiyaQuality.BEST -> COLOR_BEST
        ChoghadiyaQuality.GOOD -> COLOR_GOOD
        ChoghadiyaQuality.NEUTRAL -> COLOR_NEUTRAL
        ChoghadiyaQuality.AVOID -> COLOR_AVOID
    }

    private fun launchIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun updateAllWidgets(context: Context) {
        val app = context.applicationContext as? NimeshaApp
        val settings: PanchangSettings = runCatching {
            if (app != null) runBlocking { app.preferencesRepository.current().panchang }
            else PanchangSettings()
        }.getOrDefault(PanchangSettings())

        val now = Instant.now()
        val snap = PanchangEngine.compute(now, settings)
        val manager = AppWidgetManager.getInstance(context)

        val compactIds = manager.getAppWidgetIds(ComponentName(context, CompactWidgetProvider::class.java))
        if (compactIds.isNotEmpty()) {
            val rv = buildCompact(context, snap, settings)
            compactIds.forEach { manager.updateAppWidget(it, rv) }
        }

        val fullIds = manager.getAppWidgetIds(ComponentName(context, FullWidgetProvider::class.java))
        if (fullIds.isNotEmpty()) {
            val rv = buildFull(context, snap, settings)
            fullIds.forEach { manager.updateAppWidget(it, rv) }
        }

        val muhurtaIds = manager.getAppWidgetIds(ComponentName(context, MuhurtaWidgetProvider::class.java))
        if (muhurtaIds.isNotEmpty()) {
            val rv = buildMuhurta(context, snap, settings)
            muhurtaIds.forEach { manager.updateAppWidget(it, rv) }
        }

        val chogIds = manager.getAppWidgetIds(ComponentName(context, ChoghadiyaWidgetProvider::class.java))
        if (chogIds.isNotEmpty()) {
            val rv = buildChoghadiya(context, snap, settings)
            chogIds.forEach { manager.updateAppWidget(it, rv) }
        }

        val cosmicIds = manager.getAppWidgetIds(ComponentName(context, CosmicWidgetProvider::class.java))
        if (cosmicIds.isNotEmpty()) {
            val rv = buildCosmic(context, snap, settings)
            cosmicIds.forEach { manager.updateAppWidget(it, rv) }
        }

        val hasAny = compactIds.isNotEmpty() || fullIds.isNotEmpty() ||
            muhurtaIds.isNotEmpty() || chogIds.isNotEmpty() || cosmicIds.isNotEmpty()
        if (hasAny) {
            WidgetScheduler.scheduleNext(context, snap.nextWidgetBoundary)
        } else {
            WidgetScheduler.cancel(context)
        }
    }

    fun buildCompact(
        context: Context,
        snap: PanchangSnapshot,
        settings: PanchangSettings
    ): RemoteViews {
        val lang = settings.language
        val zone = settings.city.zoneId
        val fmt = settings.clockFormat
        val maas = VedicStrings.maas(snap.displayMaasIndex(settings.maasSystem), snap.isAdhikMaas, lang)
        val tithiStr = VedicStrings.tithiShort(snap.tithi, lang)
        val muhurta = VedicStrings.muhurta(snap.currentMuhurta.nameIndex, lang)
        val muhQuality = VedicMeanings.muhurta(snap.currentMuhurta.nameIndex, lang).quality
        val chog = VedicStrings.choghadiya(snap.currentChoghadiya.nameIndex, lang)
        val chogQuality = snap.currentChoghadiya.quality
        val sunStr = "↑ ${TimeFormat.format(snap.ahoratraSunrise, zone, fmt)}  ↓ ${TimeFormat.format(snap.ahoratraSunset, zone, fmt)}"
        val boundaryLbl = VedicStrings.boundaryLabel(snap.nextWidgetBoundaryKind, lang)
            .lowercase().replaceFirstChar { it.uppercase() }

        val remainingMs = (snap.nextWidgetBoundary.toEpochMilli() - snap.moment.toEpochMilli()).coerceAtLeast(1_000L)
        val base = SystemClock.elapsedRealtime() + remainingMs

        return RemoteViews(context.packageName, R.layout.widget_compact).apply {
            setTextViewText(R.id.wc_tithi, "$maas · $tithiStr")
            setTextViewText(R.id.wc_muhurta, muhurta)
            setTextColor(R.id.wc_muhurta, qualityColorInt(muhQuality))
            setTextViewText(R.id.wc_choghadiya, chog)
            setTextColor(R.id.wc_choghadiya, qualityColorInt(chogQuality))
            setTextViewText(R.id.wc_sun, sunStr)
            setTextViewText(R.id.wc_next_label, boundaryLbl)
            setChronometerCountDown(R.id.wc_countdown, true)
            setChronometer(R.id.wc_countdown, base, null, true)
            setOnClickPendingIntent(R.id.widget_compact_root, launchIntent(context))
        }
    }

    fun buildFull(
        context: Context,
        snap: PanchangSnapshot,
        settings: PanchangSettings
    ): RemoteViews {
        val lang = settings.language
        val zone = settings.city.zoneId
        val fmt = settings.clockFormat
        val vs = snap.displayVikramSamvat(settings.samvatSystem)
        val samvatsara = VedicStrings.samvatsara(snap.samvatsaraIndex, lang)
        val ayana = VedicStrings.ayana(snap.ayanaIndex, lang)
        val ritu = VedicStrings.ritu(snap.rituIndex, lang)
        val maas = VedicStrings.maas(snap.displayMaasIndex(settings.maasSystem), snap.isAdhikMaas, lang)
        val tithiStr = VedicStrings.tithiShort(snap.tithi, lang)
        val tithiEnd = TimeFormat.format(snap.tithi.end, zone, fmt)
        val vara = VedicStrings.vara(snap.varaIndex, lang)
        val nak = VedicStrings.nakshatra(snap.nakshatra.index, lang)
        val nakEnd = TimeFormat.format(snap.nakshatra.end, zone, fmt)
        val padaLbl = VedicStrings.label("pada_short", lang)
        val muhurta = VedicStrings.muhurta(snap.currentMuhurta.nameIndex, lang)
        val muhQuality = VedicMeanings.muhurta(snap.currentMuhurta.nameIndex, lang).quality
        val chog = VedicStrings.choghadiya(snap.currentChoghadiya.nameIndex, lang)
        val chogQuality = snap.currentChoghadiya.quality
        val vedicPos = "${VedicStrings.label("kala", lang)} ${snap.puranicTime.kala} · ${VedicStrings.label("ghati", lang)} ${snap.siddhanticTime.ghati}"
        val rahu = "${VedicStrings.label("rahu_kaal", lang)} ${TimeFormat.formatRange(snap.rahuKaal.start, snap.rahuKaal.end, zone, fmt)}"
        val sunStr = "↑ ${TimeFormat.format(snap.ahoratraSunrise, zone, fmt)}  ↓ ${TimeFormat.format(snap.ahoratraSunset, zone, fmt)}"
        val until = VedicStrings.label("until", lang)
        val boundaryLbl = VedicStrings.boundaryLabel(snap.nextWidgetBoundaryKind, lang)
            .lowercase().replaceFirstChar { it.uppercase() }

        val remainingMs = (snap.nextWidgetBoundary.toEpochMilli() - snap.moment.toEpochMilli()).coerceAtLeast(1_000L)
        val base = SystemClock.elapsedRealtime() + remainingMs

        return RemoteViews(context.packageName, R.layout.widget_full).apply {
            setTextViewText(R.id.wf_samvat_line, "${VedicStrings.label("vs_short", lang)} $vs · $samvatsara · $ayana · $ritu")
            setTextViewText(R.id.wf_next_label, boundaryLbl)
            setTextViewText(R.id.wf_tithi_line, "$maas · $tithiStr · $until $tithiEnd")
            setTextViewText(R.id.wf_vara_nak, "$vara · $nak ($padaLbl${snap.nakshatra.pada}) · $until $nakEnd")
            setTextViewText(R.id.wf_muhurta, muhurta)
            setTextColor(R.id.wf_muhurta, qualityColorInt(muhQuality))
            setTextViewText(R.id.wf_choghadiya, chog)
            setTextColor(R.id.wf_choghadiya, qualityColorInt(chogQuality))
            setTextViewText(R.id.wf_vedic_pos, vedicPos)
            setTextViewText(R.id.wf_rahu, rahu)
            setTextViewText(R.id.wf_sun, sunStr)
            setChronometerCountDown(R.id.wf_countdown, true)
            setChronometer(R.id.wf_countdown, base, null, true)
            setOnClickPendingIntent(R.id.widget_full_root, launchIntent(context))
        }
    }

    fun buildMuhurta(
        context: Context,
        snap: PanchangSnapshot,
        settings: PanchangSettings
    ): RemoteViews {
        val lang = settings.language
        val zone = settings.city.zoneId
        val fmt = settings.clockFormat
        val muh = snap.currentMuhurta
        val muhName = VedicStrings.muhurta(muh.nameIndex, lang)
        val muhQuality = VedicMeanings.muhurta(muh.nameIndex, lang).quality
        val half = if (muh.isDay) VedicStrings.label("day", lang) else VedicStrings.label("night", lang)
        val remainingMs = (muh.end.toEpochMilli() - snap.moment.toEpochMilli()).coerceAtLeast(1_000L)
        val base = SystemClock.elapsedRealtime() + remainingMs

        return RemoteViews(context.packageName, R.layout.widget_muhurta).apply {
            setTextViewText(R.id.wm_eyebrow, VedicStrings.label("muhurta", lang).uppercase())
            setTextViewText(R.id.wm_index, "${muh.index + 1} / 30")
            setTextViewText(R.id.wm_name, muhName)
            setTextColor(R.id.wm_name, qualityColorInt(muhQuality))
            setTextViewText(R.id.wm_range, TimeFormat.formatRange(muh.start, muh.end, zone, fmt))
            setTextViewText(R.id.wm_half, "$half · ")
            setChronometerCountDown(R.id.wm_countdown, true)
            setChronometer(R.id.wm_countdown, base, null, true)
            setOnClickPendingIntent(R.id.widget_muhurta_root, launchIntent(context))
        }
    }

    fun buildChoghadiya(
        context: Context,
        snap: PanchangSnapshot,
        settings: PanchangSettings
    ): RemoteViews {
        val lang = settings.language
        val curr = snap.currentChoghadiya
        val currIdx = snap.choghadiyas.indexOfFirst { it.index == curr.index && it.isDay == curr.isDay }.coerceAtLeast(0)
        val next = snap.choghadiyas.getOrNull(currIdx + 1) ?: snap.choghadiyas.first()
        val currName = VedicStrings.choghadiya(curr.nameIndex, lang)
        val nextName = VedicStrings.choghadiya(next.nameIndex, lang)
        val remainingMs = (curr.end.toEpochMilli() - snap.moment.toEpochMilli()).coerceAtLeast(1_000L)
        val base = SystemClock.elapsedRealtime() + remainingMs

        return RemoteViews(context.packageName, R.layout.widget_choghadiya).apply {
            setTextViewText(R.id.wch_eyebrow, VedicStrings.label("choghadiya", lang).uppercase())
            setTextViewText(R.id.wch_name, currName)
            setTextColor(R.id.wch_name, qualityColorInt(curr.quality))
            setTextViewText(R.id.wch_next, "→ $nextName")
            setChronometerCountDown(R.id.wch_countdown, true)
            setChronometer(R.id.wch_countdown, base, null, true)
            setOnClickPendingIntent(R.id.widget_chog_root, launchIntent(context))
        }
    }

    fun buildCosmic(
        context: Context,
        snap: PanchangSnapshot,
        settings: PanchangSettings
    ): RemoteViews {
        val lang = settings.language
        val cosmic = CosmicTime.fromSnapshot(snap)
        val manv = CosmicStrings.manvantaraName(cosmic.manvantaraId, lang)
        val kalpa = CosmicStrings.label("kalpa_name", lang)
        val pct = "%.2f%%".format(cosmic.kalpaFraction * 100.0)
        val srishti = CosmicTime.formatNumber(cosmic.srishtiSamvatYears)

        return RemoteViews(context.packageName, R.layout.widget_cosmic).apply {
            setTextViewText(R.id.wco_kalpa, "$kalpa · $manv (${cosmic.manvantaraNumber}/14)")
            setTextViewText(R.id.wco_yuga, "${CosmicStrings.yugaName(cosmic.yuga, lang)} ${CosmicTime.formatNumber(cosmic.kaliRunningYear)} · $pct · Yr ${cosmic.brahmaYearNumber}")
            setTextViewText(R.id.wco_srishti, "${CosmicStrings.label("srishti_samvat", lang)} $srishti ${CosmicStrings.label("yrs_unit", lang)}")
            setTextViewText(R.id.wco_clock_lbl, CosmicStrings.label("brahma_day_short", lang))
            setTextViewText(R.id.wco_clock, cosmic.brahmaClockFormatted(settings.clockFormat))
            setOnClickPendingIntent(R.id.widget_cosmic_root, launchIntent(context))
        }
    }
}
