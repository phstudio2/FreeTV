package com.phstudio.freetv.ui

import android.widget.ImageView
import com.phstudio.freetv.R
import com.phstudio.freetv.data.LogoRepository
import java.lang.ref.WeakReference

object ChannelImages {
    fun load(view: ImageView, rowKey: Any, logoUrl: String, cycle: LogoRepository.Cycle, previousUrl: String? = null) {
        val binding = (view.getTag(R.id.channel_logo_binding) as? ChannelLogoBinding)
            ?: run {
                val reference = WeakReference(view)
                ChannelLogoBinding(view.context, 200) { reference.get()?.setImageDrawable(it) }.also {
                    view.setTag(R.id.channel_logo_binding, it)
                }
            }
        binding.bind(rowKey, logoUrl, previousUrl, cycle)
    }
}
