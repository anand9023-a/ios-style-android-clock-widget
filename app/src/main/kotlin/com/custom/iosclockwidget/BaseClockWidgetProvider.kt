package com.custom.iosclockwidget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.text.format.DateFormat
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Shared base class for every clock widget in this app.
 *
 * REFRESH STRATEGY — read this before assuming "live per-second ticking":
 * - Android does not let home-screen widgets redraw every second. That is a
 *   platform limitation, not something any app can work around.
 * - `updatePeriodMillis` in the provider XML is only a hint; the OS commonly
 *   ignores anything under ~30 minutes to save battery, so it is set here
 *   but not relied on for minute-level accuracy.
 * - To look "live" at minute resolution without draining the battery, every
 *   widget instance of this app shares one inexact repeating alarm (roughly
 *   once a minute). "Inexact" lets Android batch it with other apps' alarms
 *   instead of waking the device on its own schedule, which is what keeps
 *   battery impact low.
 * - The provider also listens for ACTION_TIME_CHANGED, ACTION_TIMEZONE_CHANGED,
 *   ACTION_DATE_CHANGED, ACTION_BOOT_COMPLETED and ACTION_MY_PACKAGE_REPLACED
 *   so the widget is always correct even if the once-a-minute alarm drifts
 *   by a few seconds (which inexact alarms can do by design).
 * - The one exception is the Analog Clock widget: it uses Android's built-in
 *   AnalogClock view, which updates itself natively and needs no alarm at all.
 */
abstract class BaseClockWidgetProvider : AppWidgetProvider() {

    abstract fun layoutId(): Int
    abstract fun providerClass(): Class<out BaseClockWidgetProvider>
    abstract fun hasDateLine(): Boolean

    companion object {
        private const val ACTION_TICK = "com.custom.iosclockwidget.action.TICK"

        fun scheduleTick(context: Context, providerClass: Class<*>) {
            val pendingIntent = tickPendingIntent(context, providerClass)
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            alarmManager.setInexactRepeating(
                AlarmManager.ELAPSED_REALTIME,
                SystemClock.elapsedRealtime(),
                AlarmManager.INTERVAL_MINUTE,
                pendingIntent
            )
        }

        fun cancelTick(context: Context, providerClass: Class<*>) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            alarmManager.cancel(tickPendingIntent(context, providerClass))
        }

        private fun tickPendingIntent(context: Context, providerClass: Class<*>): PendingIntent {
            val intent = Intent(context, providerClass).apply { action = ACTION_TICK }
            return PendingIntent.getBroadcast(
                context,
                providerClass.name.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        /** "HH:mm" in 24-hour mode, "h:mm a" in 12-hour mode — follows the phone's own setting. */
        fun timeText(context: Context): String {
            val pattern = if (DateFormat.is24HourFormat(context)) "HH:mm" else "h:mm a"
            return SimpleDateFormat(pattern, Locale.getDefault()).format(Calendar.getInstance().time)
        }

        /** e.g. "MONDAY, 22 DEC" — device locale and timezone are used automatically. */
        fun dateText(): String {
            return SimpleDateFormat("EEEE, d MMM", Locale.getDefault())
                .format(Calendar.getInstance().time)
                .uppercase(Locale.getDefault())
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) updateWidget(context, appWidgetManager, id)
        scheduleTick(context, providerClass())
    }

    override fun onEnabled(context: Context) {
        // Called once when the first instance of this widget is placed.
        scheduleTick(context, providerClass())
    }

    override fun onDisabled(context: Context) {
        // Called once when the last instance of this widget is removed.
        cancelTick(context, providerClass())
    }

    override fun onReceive(context: Context, intent: Intent) {
        // Let AppWidgetProvider handle the standard APPWIDGET_* actions first.
        super.onReceive(context, intent)

        when (intent.action) {
            ACTION_TICK,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                val appWidgetManager = AppWidgetManager.getInstance(context)
                val ids = appWidgetManager.getAppWidgetIds(ComponentName(context, providerClass()))
                for (id in ids) updateWidget(context, appWidgetManager, id)
                scheduleTick(context, providerClass())
            }
        }
    }

    protected open fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
        val views = RemoteViews(context.packageName, layoutId())
        views.setTextViewText(R.id.tvTime, timeText(context))
        if (hasDateLine()) {
            views.setTextViewText(R.id.tvDate, dateText())
        }
        views.setOnClickPendingIntent(R.id.widgetRoot, openAppPendingIntent(context))
        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    protected fun openAppPendingIntent(context: Context): PendingIntent {
        val launchIntent = Intent(context, MainActivity::class.java)
        return PendingIntent.getActivity(
            context, 0, launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
