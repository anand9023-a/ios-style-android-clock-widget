package com.custom.iosclockwidget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.Window
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private var editingKey: String? = null
    private val bgMain = Color.parseColor("#0D0D10")
    private val bgCard = Color.parseColor("#18181E")
    private val accentBtn = Color.parseColor("#2A2A35")

    override fun onCreate(savedInstanceState: Bundle?) {
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        super.onCreate(savedInstanceState)
        window.statusBarColor = bgMain
        window.navigationBarColor = bgMain
        showGallery()
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (editingKey != null) showGallery() else super.onBackPressed()
    }

    private fun showGallery() {
        editingKey = null
        val root = makeScrollColumn()

        root.addView(label("Clock Widgets", 26f, Color.WHITE, true), lp(top = 8))
        root.addView(
            label("Live previews — card ya Customize par tap karein.", 14f, Color.parseColor("#9A9AA6")),
            lp(top = 4, bottom = 18)
        )

        root.addView(
            buildCard("StandBy Analog + Calendar", "4×2 · Pure black + monthly grid", ClockPrefs.ID_ANALOG_CALENDAR, AnalogCalendarWidgetProvider::class.java),
            lp(bottom = 16)
        )
        root.addView(
            buildCard("Glass Digital & Week", "4×2 · Glass slab + battery ring", ClockPrefs.ID_GLASS_DIGITAL, GlassDigitalWidgetProvider::class.java),
            lp(bottom = 24)
        )
    }

    private fun buildCard(
        title: String,
        subtitle: String,
        key: String,
        cls: Class<out BaseClockWidgetProvider>
    ): LinearLayout {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rect(bgCard, 20)
            setPadding(dp(14), dp(14), dp(14), dp(14))
            setOnClickListener { showEditor(key) }
        }
        val img = ImageView(this).apply {
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            setImageBitmap(renderBitmap(key, ClockPrefs.load(this@MainActivity, key)))
        }
        card.addView(img, lp())
        card.addView(label(title, 17f, Color.WHITE, true), lp(top = 12))
        card.addView(label(subtitle, 12f, Color.parseColor("#9A9AA6")), lp(top = 2, bottom = 12))

        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val btnEdit = pillButton("Customize", Color.WHITE, Color.BLACK) { showEditor(key) }
        val btnPin = pillButton("Add to Home", accentBtn, Color.WHITE) { pinWidget(cls) }
        row.addView(btnEdit, lpW(1f, end = 6))
        row.addView(btnPin, lpW(1f, start = 6))
        card.addView(row, lp())
        return card
    }

    private fun showEditor(key: String) {
        editingKey = key
        val isGlass = key == ClockPrefs.ID_GLASS_DIGITAL
        var config = ClockPrefs.load(this, key)
        val root = makeScrollColumn()

        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val backBtn = label("← Back", 15f, Color.parseColor("#5AC8FA"), true).apply {
            setPadding(0, dp(6), dp(16), dp(6))
            setOnClickListener { showGallery() }
        }
        topBar.addView(backBtn)
        topBar.addView(label(if (isGlass) "Glass Digital" else "Analog + Calendar", 20f, Color.WHITE, true))
        root.addView(topBar, lp(bottom = 14))

        val preview = ImageView(this).apply {
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            setImageBitmap(renderBitmap(key, config))
        }
        val refresh = { preview.setImageBitmap(renderBitmap(key, config)) }
        root.addView(preview, lp(bottom = 18))

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rect(bgCard, 20)
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }

        panel.addView(label("Accent Color", 14f, Color.WHITE, true), lp(bottom = 10))
        val colorRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val chips = mutableListOf<View>()
        val paintChips = {
            ClockPrefs.ACCENT_PRESETS.forEachIndexed { i, col ->
                val selected = col == (config.accentColor or Color.BLACK)
                chips[i].background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(col)
                    if (selected) setStroke(dp(3), Color.WHITE)
                }
            }
        }
        ClockPrefs.ACCENT_PRESETS.forEach { col ->
            val chip = View(this).apply {
                setOnClickListener {
                    config = config.copy(accentColor = col)
                    paintChips()
                    refresh()
                }
            }
            chips.add(chip)
            val clp = LinearLayout.LayoutParams(dp(38), dp(38)).apply { marginEnd = dp(12) }
            colorRow.addView(chip, clp)
        }
        paintChips()
        panel.addView(colorRow, lp(bottom = 18))

        val opacityLabel = label("Background Opacity: ${config.bgOpacity}%", 14f, Color.WHITE, true)
        panel.addView(opacityLabel, lp(bottom = 6))
        val seek = SeekBar(this).apply {
            max = 100
            progress = config.bgOpacity
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, value: Int, fromUser: Boolean) {
                    config = config.copy(bgOpacity = value)
                    opacityLabel.text = "Background Opacity: $value%"
                    refresh()
                }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
        }
        panel.addView(seek, lp(bottom = 16))

        if (isGlass) {
            panel.addView(makeSwitch("24-Hour Format", config.use24Hour) {
                config = config.copy(use24Hour = it); refresh()
            }, lp(bottom = 10))
        }
        panel.addView(makeSwitch(if (isGlass) "Show Full Date" else "Show Monthly Calendar", config.showDate) {
            config = config.copy(showDate = it); refresh()
        }, lp(bottom = 10))
        if (isGlass) {
            panel.addView(makeSwitch("Show Battery % Ring", config.showBattery) {
                config = config.copy(showBattery = it); refresh()
            }, lp(bottom = 6))
        }

        root.addView(panel, lp(bottom = 18))

        val saveBtn = pillButton("Save & Apply", Color.WHITE, Color.BLACK) {
            ClockPrefs.save(this, key, config)
            val mgr = AppWidgetManager.getInstance(this)
            val cls = if (isGlass) GlassDigitalWidgetProvider::class.java else AnalogCalendarWidgetProvider::class.java
            val ids = mgr.getAppWidgetIds(ComponentName(this, cls))
            if (ids.isNotEmpty()) {
                val provider = if (isGlass) GlassDigitalWidgetProvider() else AnalogCalendarWidgetProvider()
                provider.onUpdate(this, mgr, ids)
                Toast.makeText(this, "Saved & widget updated!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Saved! Add widget to home screen.", Toast.LENGTH_SHORT).show()
            }
            showGallery()
        }
        root.addView(saveBtn, lp(bottom = 24))
    }

    private fun renderBitmap(key: String, config: ClockConfig): Bitmap =
        if (key == ClockPrefs.ID_GLASS_DIGITAL) {
            ClockBitmapRenderer.renderGlassDigitalWeek(this, config, GlassDigitalWidgetProvider.readBatteryPct(this))
        } else {
            ClockBitmapRenderer.renderAnalogCalendar(this, config)
        }

    private fun pinWidget(cls: Class<out BaseClockWidgetProvider>) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = AppWidgetManager.getInstance(this)
            if (mgr.isRequestPinAppWidgetSupported) {
                mgr.requestPinAppWidget(ComponentName(this, cls), null, null)
                return
            }
        }
        Toast.makeText(this, "Home screen par long-press karke Widgets se add karein.", Toast.LENGTH_LONG).show()
    }

    private fun makeScrollColumn(): LinearLayout {
        val scroll = ScrollView(this).apply { setBackgroundColor(bgMain) }
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(24))
        }
        scroll.addView(col)
        setContentView(scroll)
        return col
    }

    private fun makeSwitch(text: String, checked: Boolean, onChange: (Boolean) -> Unit): Switch =
        Switch(this).apply {
            this.text = text
            setTextColor(Color.WHITE)
            textSize = 15f
            isChecked = checked
            setPadding(0, dp(6), 0, dp(6))
            setOnCheckedChangeListener { _, isChecked -> onChange(isChecked) }
        }

    private fun pillButton(text: String, bg: Int, fg: Int, onClick: () -> Unit): Button =
        Button(this).apply {
            this.text = text
            isAllCaps = false
            setTextColor(fg)
            textSize = 14f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            background = rect(bg, 14)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            setOnClickListener { onClick() }
        }

    private fun label(text: String, size: Float, color: Int, bold: Boolean = false): TextView =
        TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }

    private fun rect(color: Int, radiusDp: Int): GradientDrawable = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        setColor(color)
        cornerRadius = dp(radiusDp).toFloat()
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun lp(top: Int = 0, bottom: Int = 0): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(top); bottomMargin = dp(bottom) }

    private fun lpW(weight: Float, start: Int = 0, end: Int = 0): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, weight).apply {
            marginStart = dp(start); marginEnd = dp(end)
        }
}
