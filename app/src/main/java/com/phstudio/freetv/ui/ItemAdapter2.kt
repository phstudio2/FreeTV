package com.phstudio.freetv.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.phstudio.freetv.R
import com.phstudio.freetv.playlist.ChannelEntry
import com.phstudio.freetv.playlist.M3uParser
import com.squareup.picasso.Picasso
import com.squareup.picasso.Target

internal class ItemAdapter2(
    private val context: Context,
    private val itemList: ArrayList<ChannelEntry>,
    private val listener: OnItemClickListener,
    private val longClickListener: OnItemLongClickListener
) : RecyclerView.Adapter<ItemAdapter2.MyViewHolder>() {
    interface OnItemClickListener {
        fun onItemClick(position: Int)
    }

    interface OnItemLongClickListener {
        fun onItemLongClick(position: Int): Boolean
    }

    internal inner class MyViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val btItem: Button = view.findViewById(R.id.btItem)
        // Picasso holds Targets weakly. Each holder owns its current request until recycled.
        var imageTarget: Target? = null
        var bindingGeneration = 0
        val imageSize = (50 * context.resources.displayMetrics.density).toInt()

        init {
            val click = View.OnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) listener.onItemClick(position)
            }
            val longClick = View.OnLongClickListener {
                val position = bindingAdapterPosition
                position != RecyclerView.NO_POSITION && longClickListener.onItemLongClick(position)
            }
            btItem.setOnClickListener(click)
            itemView.setOnClickListener(click)
            btItem.setOnLongClickListener(longClick)
            itemView.setOnLongClickListener(longClick)
        }

        fun showImage(drawable: Drawable?) {
            drawable?.setBounds(0, 0, imageSize, imageSize)
            btItem.setCompoundDrawables(drawable, null, null, null)
        }

        fun resetImage() {
            bindingGeneration++
            imageTarget?.let { Picasso.get().cancelRequest(it) }
            imageTarget = null
            showImage(ContextCompat.getDrawable(context, R.drawable.image))
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder =
        MyViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_button2, parent, false))

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val entry = itemList[position]
        holder.resetImage()
        holder.btItem.text = entry.name
        val url = entry.logoUrl.trim()
        if (!M3uParser.isHttpUrl(url)) return
        val generation = holder.bindingGeneration
        val target = object : Target {
            override fun onBitmapLoaded(bitmap: Bitmap, from: Picasso.LoadedFrom) {
                if (holder.bindingGeneration == generation) {
                    holder.showImage(BitmapDrawable(context.resources, bitmap).apply { gravity = Gravity.CENTER })
                }
            }

            override fun onBitmapFailed(e: Exception?, errorDrawable: Drawable?) {
                if (holder.bindingGeneration == generation) {
                    holder.showImage(ContextCompat.getDrawable(context, R.drawable.image))
                }
            }

            override fun onPrepareLoad(placeHolderDrawable: Drawable?) = Unit
        }
        holder.imageTarget = target
        Picasso.get().load(url).resize(holder.imageSize, holder.imageSize).centerInside()
            .noFade().into(target)
    }

    override fun onViewRecycled(holder: MyViewHolder) {
        holder.resetImage()
        super.onViewRecycled(holder)
    }

    override fun getItemCount(): Int = itemList.size
}
