package com.qcenaman.spanscreen

import kotlin.math.abs
import kotlin.math.max

/** How one screen is adjusted so it looks like the others. A negative brightness leaves the system's own. */
data class Look(val brightness: Float, val saturation: Float, val warmth: Float) {

    /** Row-major 3x3 RGB matrix: saturation first, then warmth (never brighter than the original). */
    fun matrix(): FloatArray {
        val s = saturation
        val gains = floatArrayOf(
            1f - STRENGTH * max(0f, -warmth),
            1f - STRENGTH / 3f * abs(warmth),
            1f - STRENGTH * max(0f, warmth),
        )
        return FloatArray(9) { i ->
            val row = i / 3
            val col = i % 3
            gains[row] * (LUMA[col] * (1f - s) + if (row == col) s else 0f)
        }
    }

    fun encode() = "$brightness;$saturation;$warmth"

    companion object {
        const val MIN_BRIGHTNESS = 0.05f
        private const val STRENGTH = 0.3f
        private val LUMA = floatArrayOf(0.213f, 0.715f, 0.072f)

        /** No matching: system brightness, colours untouched. */
        val OFF = Look(-1f, 1f, 0f)

        /** Where every screen starts when matching is on. */
        val START = Look(0.5f, 1f, 0f)

        fun decode(text: String?): Look {
            val v = text?.split(';')?.mapNotNull { it.toFloatOrNull() }
            if (v == null || v.size != 3 || v.any { !it.isFinite() }) return START
            return Look(v[0].coerceIn(MIN_BRIGHTNESS, 1f), v[1].coerceIn(0f, 2f), v[2].coerceIn(-1f, 1f))
        }
    }
}
