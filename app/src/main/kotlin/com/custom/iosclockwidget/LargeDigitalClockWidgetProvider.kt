package com.custom.iosclockwidget

/** Design 1: Large digital clock — big thin-weight time, no date line. */
class LargeDigitalClockWidgetProvider : BaseClockWidgetProvider() {
    override fun layoutId() = R.layout.widget_large_digital
    override fun providerClass() = LargeDigitalClockWidgetProvider::class.java
    override fun hasDateLine() = false
}
