package com.custom.iosclockwidget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.widget.RemoteViews

/**
 * Design 3: Analog clock.
 *
 * This uses Android's built-in <AnalogClock> view, which is one of the small
 * set of views RemoteViews supports directly inside a widget. It ticks itself
 * using the system clock, so — unlike the other four designs — it needs no
 * alarm or manual refresh logic at all, which also makes it the lowest-battery
 * design in this app.
 *
 * Note: this currently renders with Android's default analog clock face
 * (plain dial + hands), not a custom iPhone-style face. Drawing a convincing
 * custom dial/hands for AnalogClock requires precisely sized drawables that
 * can really only be verified by looking at the rendered widget on a device —
 * something that can't be confirmed sight-unseen. Once you've installed the
 * APK and can see how it looks, a custom face can be added as a follow-up.
 */
class AnalogClockWidgetProvider : BaseClockWidgetProvider() {
    override fun layoutId() = R.layout.widget_analog_clock
    override fun providerClass() = AnalogClockWidgetProvider::class.java
    override fun hasDateLine() = false

    override fun onEnabled(context: Context) {
        // AnalogClock updates itself; no tick alarm needed for this widget.
    }

    override fun onDisabled(context: Context) {
        // Nothing to cancel — no alarm was scheduled for this widget.
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) updateWidget(context, appWidgetManager, id)
    }

    override fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
        val views = RemoteViews(context.packageName, layoutId())
        views.setOnClickPendingIntent(R.id.widgetRoot, openAppPendingIntent(context))
        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
}
