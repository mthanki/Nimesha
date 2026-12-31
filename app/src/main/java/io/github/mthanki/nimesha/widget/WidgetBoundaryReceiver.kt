package io.github.mthanki.nimesha.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class WidgetBoundaryReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            WidgetScheduler.ACTION_BOUNDARY,
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> WidgetRenderer.updateAllWidgets(context)
        }
    }
}
