package com.custom.iosclockwidget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

data class ClockConfig(
    val accentColor: Int,
    val bgOpacity: Int = 100,
    val use24Hour: Boolean = false,
    val showDate: Boolean = true,
    val showBattery: Boolean = true
)

object ClockBitmapRenderer {

    private const val W = 960
    private const val H = 480
    private val DAYS = arrayOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")
    private val BOLD: Typeface = Typeface.create("sans-serif", Typeface.BOLD)
    private val MEDIUM: Typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    private val LIGHT: Typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)

    fun renderAnalogCalendar(context: Context, config: ClockConfig): Bitmap {
        val bitmap = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val now = Calendar.getInstance(Locale.US)
        val accent = config.accentColor or Color.BLACK // force opaque

        val background = fill(Color.argb(alphaOf(config.bgOpacity), 0, 0, 0))
        canvas.drawRoundRect(RectF(0f, 0f, W.toFloat(), H.toFloat()), 56f, 56f, background)

        // Without the calendar, the dial moves to the middle.
        val dialX = if (config.showDate) 242f else W / 2f
        drawDial(canvas, dialX, H / 2f, now, accent)
        if (config.showDate) drawMonth(canvas, now, accent)
        return bitmap
    }

    fun renderGlassDigitalWeek(context: Context, config: ClockConfig, batteryPct: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val now = Calendar.getInstance(Locale.US)
        val accent = config.accentColor or Color.BLACK
        val slab = RectF(5f, 5f, W - 5f, H - 5f)

        drawGlass(canvas, slab, config.bgOpacity)

        if (config.showDate) {
            val date = SimpleDateFormat("EEEE d, MMM yyyy", Locale.US).format(now.time)
            canvas.drawText(date, 56f, 98f, shadowed(text(44f, Color.WHITE, MEDIUM)))
        }

        val pattern = if (config.use24Hour) "HH:mm" else "h:mm"
        val time = SimpleDateFormat(pattern, Locale.US).format(now.time)
        val timePaint = shadowed(text(190f, Color.WHITE, LIGHT))
        val maxWidth = if (config.use24Hour) 590f else 510f
        while (timePaint.measureText(time) > maxWidth && timePaint.textSize > 60f) {
            timePaint.textSize -= 2f
        }
        canvas.drawText(time, 50f, 298f, timePaint)
        if (!config.use24Hour) {
            val amPm = if (now.get(Calendar.AM_PM) == Calendar.AM) "AM" else "PM"
            val x = 50f + timePaint.measureText(time) + 16f
            canvas.drawText(amPm, x, 298f, shadowed(text(42f, Color.WHITE, MEDIUM)))
        }

        if (config.showBattery) drawBattery(canvas, batteryPct.coerceIn(0, 100), accent)
        drawWeek(canvas, mondayIndex(now))
        return bitmap
    }

    private fun drawDial(canvas: Canvas, cx: Float, cy: Float, now: Calendar, accent: Int) {
        val tick = stroke(Color.WHITE, 3f)
        for (i in 0 until 60) {
            val major = i % 5 == 0
            tick.strokeWidth = if (major) 6f else 2f
            tick.alpha = if (major) 255 else 130
            radial(canvas, cx, cy, i * 6f, if (major) 188f else 198f, 210f, tick)
        }

        val number = text(40f, Color.WHITE, BOLD, Paint.Align.CENTER)
        for (n in 1..12) {
            val angle = Math.toRadians(n * 30.0 - 90.0)
            val x = cx + 155f * cos(angle).toFloat()
            val y = cy + 155f * sin(angle).toFloat()
            canvas.drawText(n.toString(), x, centered(y, number), number)
        }

        val minute = now.get(Calendar.MINUTE)
        val hourDegrees = now.get(Calendar.HOUR) * 30f + minute * 0.5f
        radial(canvas, cx, cy, hourDegrees, -18f, 100f, stroke(Color.WHITE, 14f))
        radial(canvas, cx, cy, minute * 6f, -22f, 150f, stroke(Color.WHITE, 9f))
        // Decorative second hand: fixed position, it does not tick.
        radial(canvas, cx, cy, 210f, -34f, 176f, stroke(accent, 4f))
        canvas.drawCircle(cx, cy, 11f, fill(accent))
        canvas.drawCircle(cx, cy, 4f, fill(Color.BLACK))
    }

    private fun drawMonth(canvas: Canvas, now: Calendar, accent: Int) {
        val left = 500f
        val cellW = 61f
        val cellH = 50f
        val gridTop = 145f

        val month = SimpleDateFormat("MMMM", Locale.US).format(now.time).uppercase(Locale.US)
        canvas.drawText(month, left + 14f, 76f, text(42f, accent, BOLD))

        val header = text(20f, Color.argb(150, 255, 255, 255), MEDIUM, Paint.Align.CENTER)
        DAYS.forEachIndexed { i, day ->
            canvas.drawText(day, left + cellW * i + cellW / 2f, 123f, header)
        }

        val first = (now.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, 1) }
        val offset = mondayIndex(first)
        val today = now.get(Calendar.DAY_OF_MONTH)
        val number = text(27f, Color.WHITE, MEDIUM, Paint.Align.CENTER)

        for (day in 1..now.getActualMaximum(Calendar.DAY_OF_MONTH)) {
            val cell = offset + day - 1
            val column = cell % 7
            val x = left + cellW * column + cellW / 2f
            val y = gridTop + cellH * (cell / 7) + cellH / 2f
            if (day == today) {
                canvas.drawCircle(x, y, 24f, fill(accent))
                number.color = contrastOn(accent)
            } else {
                number.color = Color.argb(if (column >= 5) 120 else 255, 255, 255, 255)
            }
            canvas.drawText(day.toString(), x, centered(y, number), number)
        }
    }

    private fun drawGlass(canvas: Canvas, slab: RectF, opacity: Int) {
        val body = fill(Color.BLACK).apply {
            shader = LinearGradient(
                0f, 0f, W.toFloat(), H.toFloat(),
                intArrayOf(
                    Color.argb(215, 70, 82, 100),
                    Color.argb(190, 30, 36, 50),
                    Color.argb(225, 12, 15, 24)
                ),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
            alpha = alphaOf(opacity)
        }
        canvas.drawRoundRect(slab, 56f, 56f, body)

        val sheen = fill(Color.BLACK).apply {
            shader = LinearGradient(
                0f, 0f, 0f, H * 0.5f,
                Color.argb(85, 90, 205, 255), Color.argb(0, 90, 205, 255),
                Shader.TileMode.CLAMP
            )
            alpha = alphaOf(opacity)
        }
        canvas.drawRoundRect(slab, 56f, 56f, sheen)

        val rim = stroke(Color.WHITE, 6f).apply {
            shader = LinearGradient(
                0f, 0f, 0f, H.toFloat(),
                intArrayOf(
                    Color.argb(245, 255, 255, 255),
                    Color.argb(55, 255, 255, 255),
                    Color.argb(190, 255, 255, 255)
                ),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(slab, 56f, 56f, rim)
    }

    private fun drawBattery(canvas: Canvas, pct: Int, accent: Int) {
        val cx = 794f
        val cy = 208f
        val radius = 92f
        val ring = RectF(cx - radius, cy - radius, cx + radius, cy + radius)
        canvas.drawCircle(cx, cy, radius, stroke(Color.argb(60, 255, 255, 255), 18f))
        canvas.drawArc(ring, -90f, pct * 3.6f, false, stroke(accent, 18f))

        val label = shadowed(text(48f, Color.WHITE, BOLD, Paint.Align.CENTER))
        canvas.drawText("$pct%", cx, centered(cy, label), label)
    }

    private fun drawWeek(canvas: Canvas, todayIndex: Int) {
        val left = 42f
        val cellW = (W - left * 2) / 7f
        val cy = 404f
        DAYS.forEachIndexed { i, day ->
            val cx = left + cellW * i + cellW / 2f
            val isToday = i == todayIndex
            if (isToday) {
                val pill = RectF(cx - 50f, cy - 29f, cx + 50f, cy + 29f)
                canvas.drawRoundRect(pill, 29f, 29f, fill(Color.WHITE))
            }
            val color = if (isToday) Color.BLACK else Color.argb(200, 255, 255, 255)
            val label = text(30f, color, if (isToday) BOLD else MEDIUM, Paint.Align.CENTER)
            canvas.drawText(day, cx, centered(cy, label), label)
        }
    }

    // Degrees are clockwise from 12 o'clock.
    private fun radial(
        canvas: Canvas, cx: Float, cy: Float, degrees: Float,
        from: Float, to: Float, paint: Paint
    ) {
        val angle = Math.toRadians(degrees - 90.0)
        val dx = cos(angle).toFloat()
        val dy = sin(angle).toFloat()
        canvas.drawLine(cx + from * dx, cy + from * dy, cx + to * dx, cy + to * dy, paint)
    }

    private fun mondayIndex(calendar: Calendar): Int =
        (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7

    private fun alphaOf(opacity: Int): Int = opacity.coerceIn(0, 100) * 255 / 100

    private fun contrastOn(color: Int): Int {
        val luma = 0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)
        return if (luma > 150) Color.BLACK else Color.WHITE
    }

    private fun centered(y: Float, paint: Paint): Float = y - (paint.ascent() + paint.descent()) / 2f

    private fun fill(color: Int): Paint = Paint(Paint.ANTI_ALIAS_FLAG).also {
        it.style = Paint.Style.FILL
        it.color = color
    }

    private fun stroke(color: Int, width: Float): Paint = Paint(Paint.ANTI_ALIAS_FLAG).also {
        it.style = Paint.Style.STROKE
        it.strokeCap = Paint.Cap.ROUND
        it.strokeWidth = width
        it.color = color
    }

    private fun text(
        size: Float, color: Int, face: Typeface, align: Paint.Align = Paint.Align.LEFT
    ): Paint = fill(color).also {
        it.textSize = size
        it.typeface = face
        it.textAlign = align
    }

    private fun shadowed(paint: Paint): Paint = paint.also {
        it.setShadowLayer(12f, 0f, 4f, Color.argb(140, 0, 0, 0))
    }
}
