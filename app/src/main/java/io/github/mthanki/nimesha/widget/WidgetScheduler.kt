package io.github.mthanki.nimesha.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.time.Instant

object WidgetScheduler {
    const val ACTION_BOUNDARY = "io.github.mthanki.nimesha.ACTION_WIDGET_BOUNDARY"
    private const val REQUEST_CODE = 4050

    fun canScheduleExact(context: Context): Boolean {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            am.canScheduleExactAlarms()
        } else {
            true
        }
    }

    private fun pendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, WidgetBoundaryReceiver::class.java).apply {
            action = ACTION_BOUNDARY
        }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    /**
     * Schedule the next widget refresh right after a Muhurta/Choghadiya/Tithi/Sunrise boundary.
     * Falls back cleanly to inexact [AlarmManager.setAndAllowWhileIdle] if exact alarms are denied.
     */
    fun scheduleNext(context: Context, boundary: Instant) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val nowMs = System.currentTimeMillis()
        // Add 2s margin past the boundary so the new state is active on wakeup
        val triggerMs = (boundary.toEpochMilli() + 2_000L).coerceAtLeast(nowMs + 30_000L)
        val pi = pendingIntent(context)
        try {
            if (canScheduleExact(context)) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC, triggerMs, pi)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC, triggerMs, pi)
            }
        } catch (_: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC, triggerMs, pi)
        }
    }

    fun cancel(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pendingIntent(context))
    }
}
