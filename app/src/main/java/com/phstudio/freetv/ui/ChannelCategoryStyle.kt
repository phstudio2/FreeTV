package com.phstudio.freetv.ui

import android.content.Context
import android.content.res.ColorStateList
import androidx.core.content.ContextCompat
import com.google.android.material.chip.Chip
import com.phstudio.freetv.R

/** The same category colors in rows and filters, with a stronger selected state. */
internal object ChannelCategoryStyle {
    private val palette = intArrayOf(
        R.color.channel_purple, R.color.channel_blue, R.color.channel_green, R.color.channel_amber
    )

    fun color(context: Context, id: String): Int = ContextCompat.getColor(context, when (id) {
        "movies" -> R.color.channel_purple
        "", "news" -> R.color.channel_blue
        "sports" -> R.color.channel_green
        else -> palette[(id.hashCode() and Int.MAX_VALUE) % palette.size]
    })

    fun background(tint: Int, selected: Boolean = false): Int =
        (tint and 0x00FFFFFF) or (if (selected) 0x38000000 else 0x18000000)

    fun applyToFilter(chip: Chip, id: String) {
        val tint = color(chip.context, id)
        val states = arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf())
        chip.setTextColor(tint)
        chip.checkedIconTint = ColorStateList.valueOf(tint)
        chip.chipBackgroundColor = ColorStateList(states, intArrayOf(background(tint, true), background(tint)))
        chip.chipStrokeColor = ColorStateList(states, intArrayOf(tint, android.graphics.Color.TRANSPARENT))
        chip.chipStrokeWidth = chip.resources.displayMetrics.density
        chip.rippleColor = ColorStateList.valueOf(background(tint, true))
    }
}
