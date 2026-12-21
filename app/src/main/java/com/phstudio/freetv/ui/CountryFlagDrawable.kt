package com.phstudio.freetv.ui

import android.content.Context
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import androidx.core.content.ContextCompat
import com.phstudio.freetv.R

/** A subtle padded tile keeps white flag sections visible without tinting the flag. */
internal object CountryFlagDrawable {
    fun create(context: Context, resource: Int): Drawable {
        val flag = requireNotNull(ContextCompat.getDrawable(context, resource))
        val density = context.resources.displayMetrics.density
        val padding = (4 * density).toInt()
        val background = GradientDrawable().apply {
            cornerRadius = 8 * density
            setColor(ContextCompat.getColor(context, R.color.country_flag_background))
        }
        return object : LayerDrawable(arrayOf(background, flag)) {
            // Keep the existing 50dp slot; the padding reduces the artwork, not the row space.
            override fun getIntrinsicWidth() = flag.intrinsicWidth
            override fun getIntrinsicHeight() = flag.intrinsicHeight
        }.apply { setLayerInset(1, padding, padding, padding, padding) }
    }
}
