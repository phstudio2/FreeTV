package com.phstudio.freetv.ui

import android.content.Context
import android.graphics.drawable.Drawable
import androidx.appcompat.content.res.AppCompatResources
import androidx.appcompat.view.ContextThemeWrapper
import androidx.core.graphics.drawable.DrawableCompat
import com.phstudio.freetv.R

/** Header-only styling: flags retain their colors; other symbols sit directly on the toolbar. */
internal object SelectionHeaderIcon {
    fun create(context: Context, type: String?, resource: Int): Drawable? {
        val themed = if (type == "languages" || type == "regions") {
            ContextThemeWrapper(context, R.style.ThemeOverlay_FreeTV_SelectionHeader)
        } else context
        val drawable = AppCompatResources.getDrawable(themed, resource)?.mutate() ?: return null
        return if (type == "categories") {
            DrawableCompat.wrap(drawable).apply { DrawableCompat.setTint(this, android.graphics.Color.WHITE) }
        } else drawable
    }
}
