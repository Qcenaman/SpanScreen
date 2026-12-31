package com.qcenaman.spanscreen

import android.app.Activity
import android.content.Context
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.view.View

/** The look's colours as an Android filter, or null when nothing changes. */
fun Look.colorFilter(): ColorFilter? {
    if (saturation == 1f && warmth == 0f) return null
    val m = matrix()
    return ColorMatrixColorFilter(ColorMatrix(floatArrayOf(
        m[0], m[1], m[2], 0f, 0f,
        m[3], m[4], m[5], 0f, 0f,
        m[6], m[7], m[8], 0f, 0f,
        0f, 0f, 0f, 1f, 0f,
    )))
}

/** Fixes this window's brightness (auto-brightness is ignored while it shows), or gives it back to the system. */
fun Activity.applyBrightness(look: Look) {
    window.attributes = window.attributes.apply { screenBrightness = look.brightness }
}

/** The same patches on every screen, to compare them by eye. */
class TestPatternView(context: Context) : View(context) {
    private val paint = Paint()

    fun show(look: Look) {
        paint.colorFilter = look.colorFilter()
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val rows = PATCHES.size / COLUMNS
        val w = width.toFloat() / COLUMNS
        val h = height.toFloat() / rows
        PATCHES.forEachIndexed { i, c ->
            paint.color = c
            val x = (i % COLUMNS) * w
            val y = (i / COLUMNS) * h
            canvas.drawRect(x, y, x + w, y + h, paint)
        }
    }

    private companion object {
        const val COLUMNS = 2
        val PATCHES = intArrayOf(
            0xFFFFFFFF.toInt(), 0xFF808080.toInt(),
            0xFF404040.toInt(), 0xFFE0B090.toInt(),
            0xFFD03030.toInt(), 0xFF30A040.toInt(),
            0xFF3050D0.toInt(), 0xFFE0C030.toInt(),
        )
    }
}
