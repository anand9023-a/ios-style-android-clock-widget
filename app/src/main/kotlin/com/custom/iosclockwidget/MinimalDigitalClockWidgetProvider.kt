package com.custom.iosclockwidget

/** Design 2: Minimal digital clock — compact, single row, just the time. */
class MinimalDigitalClockWidgetProvider : BaseClockWidgetProvider() {
    override fun layoutId() = R.layout.widget_minimal_digital
    override fun providerClass() = MinimalDigitalClockWidgetProvider::class.java
    override fun hasDateLine() = false
}
