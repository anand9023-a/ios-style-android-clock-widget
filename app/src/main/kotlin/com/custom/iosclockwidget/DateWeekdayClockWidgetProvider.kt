package com.custom.iosclockwidget

/** Design 4: Clock with date and weekday, e.g. "MONDAY, 22 DEC" underneath the time. */
class DateWeekdayClockWidgetProvider : BaseClockWidgetProvider() {
    override fun layoutId() = R.layout.widget_date_weekday
    override fun providerClass() = DateWeekdayClockWidgetProvider::class.java
    override fun hasDateLine() = true
}
