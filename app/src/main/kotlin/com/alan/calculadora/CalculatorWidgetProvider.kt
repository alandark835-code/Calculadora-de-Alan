package com.alan.calculadora

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class CalculatorWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        updateWidget(context)
    }

    companion object {
        fun updateWidget(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, CalculatorWidgetProvider::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
            val preferences = context.getSharedPreferences("calculadora", Context.MODE_PRIVATE)
            val lastResult = preferences.getString("last_result", "Calculadora de Alan") ?: "Calculadora de Alan"
            val showResult = preferences.getBoolean("widget_show_result", true)
            val widgetColor = Personalization.parseHexColor(preferences.getString("widget_color", "#00696D") ?: "#00696D")
            for (appWidgetId in appWidgetIds) {
                val views = RemoteViews(context.packageName, R.layout.calculator_widget)
                views.setInt(R.id.widget_root, "setBackgroundColor", widgetColor)
                views.setTextViewText(R.id.widget_text, if (showResult) lastResult else "Calculadora de Alan")
                val intent = Intent(context, MainActivity::class.java)
                val pendingIntent = PendingIntent.getActivity(
                    context,
                    0,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_open, pendingIntent)
                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        }
    }
}
