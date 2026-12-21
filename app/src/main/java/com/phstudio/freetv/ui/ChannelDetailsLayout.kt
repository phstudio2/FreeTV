package com.phstudio.freetv.ui

import android.content.Context
import android.util.AttributeSet
import android.widget.LinearLayout

/** Keep the logo fixed; let badges move below the name when text needs more room. */
class ChannelDetailsLayout @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : LinearLayout(context, attrs) {
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val stacked = MeasureSpec.getSize(widthMeasureSpec) / resources.displayMetrics.density / resources.configuration.fontScale < 240
        orientation = if (stacked) VERTICAL else HORIZONTAL
        (getChildAt(0).layoutParams as LayoutParams).apply {
            width = if (stacked) LayoutParams.MATCH_PARENT else 0
            weight = if (stacked) 0f else 1f
        }
        (getChildAt(1).layoutParams as LayoutParams).apply {
            marginStart = if (stacked) 0 else (8 * resources.displayMetrics.density).toInt()
            topMargin = if (stacked) (4 * resources.displayMetrics.density).toInt() else 0
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
    }
}
