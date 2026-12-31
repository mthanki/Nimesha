package io.github.mthanki.nimesha.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context

class ChoghadiyaWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        WidgetRenderer.updateAllWidgets(context)
    }

    override fun onEnabled(context: Context) {
        WidgetRenderer.updateAllWidgets(context)
    }

    override fun onDisabled(context: Context) {
        WidgetRenderer.updateAllWidgets(context)
    }
}
