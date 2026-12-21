package com.phstudio.freetv.ui

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.pow

internal enum class LogoAppearance {
    NEUTRAL, LIGHT_LOGO, DARK_LOGO;

    companion object {
        /** Small alpha-weighted sample; transparent padding contributes no luminance. */
        fun classify(bitmap: Bitmap): LogoAppearance {
            var weight = 0.0
            var luminance = 0.0
            var transparent = 0
            val count = 32 * 32
            fun linear(c: Int): Double {
                val s = c / 255.0
                return if (s <= 0.04045) s / 12.92 else ((s + 0.055) / 1.055).pow(2.4)
            }
            for (y in 0 until 32) for (x in 0 until 32) {
                val pixel = bitmap.getPixel(((x + 0.5) * bitmap.width / 32).toInt().coerceAtMost(bitmap.width - 1),
                    ((y + 0.5) * bitmap.height / 32).toInt().coerceAtMost(bitmap.height - 1))
                val alpha = Color.alpha(pixel)
                if (alpha < 240) transparent++
                if (alpha <= 16) continue
                val a = alpha / 255.0
                weight += a
                luminance += a * (0.2126 * linear(Color.red(pixel)) +
                    0.7152 * linear(Color.green(pixel)) + 0.0722 * linear(Color.blue(pixel)))
            }
            if (weight == 0.0 || transparent < count * 0.05) return NEUTRAL
            return when {
                luminance / weight > 0.65 -> LIGHT_LOGO
                luminance / weight < 0.25 -> DARK_LOGO
                else -> NEUTRAL
            }
        }
    }
}
