package com.custom.iosclockwidget

import android.app.Activity
import android.os.Bundle

/**
 * Plain launcher/info screen. Tapping any widget on the home screen opens
 * this activity. It does not need AndroidX AppCompat, which keeps the app's
 * dependency footprint (and APK size) small.
 */
class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
    }
}
