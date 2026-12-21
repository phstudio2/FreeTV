package com.phstudio.freetv.ui

import android.content.Context
import android.graphics.drawable.Drawable
import android.graphics.drawable.LayerDrawable
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import com.phstudio.freetv.R

/** Match language tiles while keeping the source icons unchanged for other screens. */
internal object CategoryIconDrawable {
    fun create(context: Context, resource: Int): Drawable {
        val background = requireNotNull(ContextCompat.getDrawable(context, R.drawable.category_icon_background))
        val icon = DrawableCompat.wrap(requireNotNull(ContextCompat.getDrawable(context, resource)).mutate())
        DrawableCompat.setTint(icon, ContextCompat.getColor(context, R.color.language_ink))
        val padding = (8 * context.resources.displayMetrics.density).toInt()
        return object : LayerDrawable(arrayOf(background, icon)) {
            override fun getIntrinsicWidth() = background.intrinsicWidth
            override fun getIntrinsicHeight() = background.intrinsicHeight
        }.apply { setLayerInset(1, padding, padding, padding, padding) }
    }
}
