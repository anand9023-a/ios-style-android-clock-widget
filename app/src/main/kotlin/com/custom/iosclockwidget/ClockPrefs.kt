package com.custom.iosclockwidget

import android.content.Context
import android.graphics.Color
import android.text.format.DateFormat

object ClockPrefs {
    private const val PREFS = "clock_widget_prefs"
    const val ID_ANALOG_CALENDAR = "analog_calendar"
    const val ID_GLASS_DIGITAL = "glass_digital"

    val ACCENT_PRESETS = intArrayOf(
        Color.parseColor("#FF5722"),
        Color.parseColor("#5AC8FA"),
        Color.parseColor("#34C759"),
        Color.parseColor("#FFFFFF"),
        Color.parseColor("#AF52DE")
    )
    val ACCENT_NAMES = arrayOf("Orange", "Ice Blue", "Mint", "White", "Violet")

    fun load(context: Context, key: String): ClockConfig {
        val sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val isGlass = key == ID_GLASS_DIGITAL
        val defAccent = if (isGlass) Color.parseColor("#5AC8FA") else Color.parseColor("#FF5722")
        return ClockConfig(
            accentColor = sp.getInt("${key}_accent", defAccent),
            bgOpacity = sp.getInt("${key}_opacity", if (isGlass) 55 else 100),
            use24Hour = sp.getBoolean("${key}_24h", DateFormat.is24HourFormat(context)),
            showDate = sp.getBoolean("${key}_date", true),
            showBattery = sp.getBoolean("${key}_battery", isGlass)
        )
    }

    fun save(context: Context, key: String, c: ClockConfig) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt("${key}_accent", c.accentColor)
            .putInt("${key}_opacity", c.bgOpacity.coerceIn(0, 100))
            .putBoolean("${key}_24h", c.use24Hour)
            .putBoolean("${key}_date", c.showDate)
            .putBoolean("${key}_battery", c.showBattery)
            .apply()
    }
}
