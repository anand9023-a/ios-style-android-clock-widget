package com.custom.iosclockwidget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.widget.RemoteViews

class GlassDigitalWidgetProvider : BaseClockWidgetProvider() {
    override fun layoutId(): Int = R.layout.widget_glass_digital
    override fun providerClass(): Class<out BaseClockWidgetProvider> = GlassDigitalWidgetProvider::class.java
    override fun hasDateLine(): Boolean = false

    override fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
        val views = RemoteViews(context.packageName, layoutId())
        val config = ClockPrefs.load(context, ClockPrefs.ID_GLASS_DIGITAL)
        views.setImageViewBitmap(
            R.id.ivClock,
            ClockBitmapRenderer.renderGlassDigitalWeek(context, config, readBatteryPct(context))
        )
        views.setOnClickPendingIntent(R.id.widgetRoot, openAppPendingIntent(context))
        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    companion object {
        fun readBatteryPct(context: Context): Int {
            val intent = context.applicationContext.registerReceiver(
                null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            )
            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            return if (level >= 0 && scale > 0) (level * 100) / scale else 100
        }
    }
}
