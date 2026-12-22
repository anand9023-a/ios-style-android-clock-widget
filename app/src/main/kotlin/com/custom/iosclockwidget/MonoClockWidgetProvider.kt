package com.custom.iosclockwidget

/** Design 5: Minimal black-and-white clock — pure black background, white text. */
class MonoClockWidgetProvider : BaseClockWidgetProvider() {
    override fun layoutId() = R.layout.widget_mono_clock
    override fun providerClass() = MonoClockWidgetProvider::class.java
    override fun hasDateLine() = false
}
