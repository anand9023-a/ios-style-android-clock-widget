package com.custom.iosclockwidget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.widget.RemoteViews

class AnalogCalendarWidgetProvider : BaseClockWidgetProvider() {
    override fun layoutId(): Int = R.layout.widget_analog_calendar
    override fun providerClass(): Class<out BaseClockWidgetProvider> = AnalogCalendarWidgetProvider::class.java
    override fun hasDateLine(): Boolean = false

    override fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
        val views = RemoteViews(context.packageName, layoutId())
        val config = ClockPrefs.load(context, ClockPrefs.ID_ANALOG_CALENDAR)
        views.setImageViewBitmap(R.id.ivClock, ClockBitmapRenderer.renderAnalogCalendar(context, config))
        views.setOnClickPendingIntent(R.id.widgetRoot, openAppPendingIntent(context))
        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
}
