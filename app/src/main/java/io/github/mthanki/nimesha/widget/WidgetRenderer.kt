package io.github.mthanki.nimesha.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.widget.RemoteViews
import io.github.mthanki.nimesha.MainActivity
import io.github.mthanki.nimesha.NimeshaApp
import io.github.mthanki.nimesha.R
import io.github.mthanki.nimesha.engine.PanchangEngine
import io.github.mthanki.nimesha.engine.PanchangSettings
import io.github.mthanki.nimesha.engine.VedicStrings
import kotlinx.coroutines.runBlocking
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object WidgetRenderer {
    private val TIME_FMT = DateTimeFormatter.ofPattern("HH:mm")

    private fun formatLocal(instant: Instant, zone: ZoneId): String =
        TIME_FMT.format(instant.atZone(zone))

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

        if (compactIds.isNotEmpty() || fullIds.isNotEmpty()) {
            WidgetScheduler.scheduleNext(context, snap.nextWidgetBoundary)
        } else {
            WidgetScheduler.cancel(context)
        }
    }

    fun buildCompact(
        context: Context,
        snap: io.github.mthanki.nimesha.engine.PanchangSnapshot,
        settings: PanchangSettings
    ): RemoteViews {
        val lang = settings.language
        val zone = settings.city.zoneId
        val maas = VedicStrings.maas(snap.displayMaasIndex(settings.maasSystem), snap.isAdhikMaas, lang)
        val tithiStr = VedicStrings.tithiShort(snap.tithi, lang)
        val muhurta = VedicStrings.muhurta(snap.currentMuhurta.nameIndex, lang)
        val chog = VedicStrings.choghadiya(snap.currentChoghadiya.nameIndex, lang)
        val sunStr = "↑ ${formatLocal(snap.ahoratraSunrise, zone)}  ↓ ${formatLocal(snap.ahoratraSunset, zone)}"

        val remainingMs = (snap.nextWidgetBoundary.toEpochMilli() - snap.moment.toEpochMilli()).coerceAtLeast(1_000L)
        val base = SystemClock.elapsedRealtime() + remainingMs

        return RemoteViews(context.packageName, R.layout.widget_compact).apply {
            setTextViewText(R.id.wc_tithi, "$maas · $tithiStr")
            setTextViewText(R.id.wc_muhurta_chog, "$muhurta · $chog")
            setTextViewText(R.id.wc_sun, sunStr)
            setTextViewText(R.id.wc_next_label, VedicStrings.label("choghadiya", lang).take(6).uppercase())
            setChronometerCountDown(R.id.wc_countdown, true)
            setChronometer(R.id.wc_countdown, base, null, true)
            setOnClickPendingIntent(R.id.widget_compact_root, launchIntent(context))
        }
    }

    fun buildFull(
        context: Context,
        snap: io.github.mthanki.nimesha.engine.PanchangSnapshot,
        settings: PanchangSettings
    ): RemoteViews {
        val lang = settings.language
        val zone = settings.city.zoneId
        val vs = snap.displayVikramSamvat(settings.samvatSystem)
        val samvatsara = VedicStrings.samvatsara(snap.samvatsaraIndex, lang)
        val ayana = VedicStrings.ayana(snap.ayanaIndex, lang)
        val ritu = VedicStrings.ritu(snap.rituIndex, lang)
        val maas = VedicStrings.maas(snap.displayMaasIndex(settings.maasSystem), snap.isAdhikMaas, lang)
        val tithiStr = VedicStrings.tithiShort(snap.tithi, lang)
        val tithiEnd = formatLocal(snap.tithi.end, zone)
        val vara = VedicStrings.vara(snap.varaIndex, lang)
        val nak = VedicStrings.nakshatra(snap.nakshatra.index, lang)
        val nakEnd = formatLocal(snap.nakshatra.end, zone)
        val muhurta = VedicStrings.muhurta(snap.currentMuhurta.nameIndex, lang)
        val chog = VedicStrings.choghadiya(snap.currentChoghadiya.nameIndex, lang)
        val vedicPos = "${VedicStrings.label("kala", lang)} ${snap.puranicTime.kala} · ${VedicStrings.label("ghati", lang)} ${snap.siddhanticTime.ghati}"
        val rahu = "${VedicStrings.label("rahu_kaal", lang)} ${formatLocal(snap.rahuKaal.start, zone)}–${formatLocal(snap.rahuKaal.end, zone)}"
        val sunStr = "↑ ${formatLocal(snap.ahoratraSunrise, zone)}  ↓ ${formatLocal(snap.ahoratraSunset, zone)}"
        val until = VedicStrings.label("until", lang)

        val remainingMs = (snap.nextWidgetBoundary.toEpochMilli() - snap.moment.toEpochMilli()).coerceAtLeast(1_000L)
        val base = SystemClock.elapsedRealtime() + remainingMs

        return RemoteViews(context.packageName, R.layout.widget_full).apply {
            setTextViewText(R.id.wf_samvat_line, "${VedicStrings.label("vs_short", lang)} $vs · $samvatsara · $ayana · $ritu")
            setTextViewText(R.id.wf_tithi_line, "$maas · $tithiStr · $until $tithiEnd")
            setTextViewText(R.id.wf_vara_nak, "$vara · $nak (P${snap.nakshatra.pada}) · $until $nakEnd")
            setTextViewText(R.id.wf_muhurta_chog, "$muhurta · $chog")
            setTextViewText(R.id.wf_vedic_pos, vedicPos)
            setTextViewText(R.id.wf_rahu, rahu)
            setTextViewText(R.id.wf_sun, sunStr)
            setChronometerCountDown(R.id.wf_countdown, true)
            setChronometer(R.id.wf_countdown, base, null, true)
            setOnClickPendingIntent(R.id.widget_full_root, launchIntent(context))
        }
    }
}
