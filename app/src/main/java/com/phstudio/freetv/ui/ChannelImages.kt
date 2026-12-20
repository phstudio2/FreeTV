package com.phstudio.freetv.ui

import android.widget.ImageView
import com.phstudio.freetv.R
import com.phstudio.freetv.playlist.M3uParser
import com.squareup.picasso.Picasso

object ChannelImages {
    fun load(view: ImageView, logoUrl: String) {
        val picasso = Picasso.get()
        picasso.cancelRequest(view)
        view.setImageResource(R.drawable.image)
        val url = logoUrl.trim()
        if (!M3uParser.isHttpUrl(url)) return
        picasso.load(url).resize(200, 200).centerInside()
            .placeholder(R.drawable.image).error(R.drawable.image).noFade().into(view)
    }
}
