package com.phstudio.freetv.ui

import android.content.Context
import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.recyclerview.widget.RecyclerView
import com.phstudio.freetv.R
import com.phstudio.freetv.playlist.ChannelEntry
import com.phstudio.freetv.data.LogoRepository

internal class ItemAdapter2(
    private val context: Context,
    private val itemList: ArrayList<ChannelEntry>,
    private val listener: OnItemClickListener,
    private val longClickListener: OnItemLongClickListener
) : RecyclerView.Adapter<ItemAdapter2.MyViewHolder>() {
    private val logoCycle = LogoRepository.newCycle()

    interface OnItemClickListener {
        fun onItemClick(position: Int)
    }

    interface OnItemLongClickListener {
        fun onItemLongClick(position: Int): Boolean
    }

    internal inner class MyViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val btItem: Button = view.findViewById(R.id.btItem)
        val imageSize = (50 * context.resources.displayMetrics.density).toInt()
        val logoBinding = ChannelLogoBinding(context, imageSize, ::showImage)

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

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder =
        MyViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_button2, parent, false))

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val entry = itemList[position]
        holder.btItem.text = entry.name
        // The identity excludes the logo: URL changes keep this channel's working image.
        val rowKey = listOf(entry.provider, entry.playlist, entry.catalogIdentity, entry.name,
            entry.streamUrl, entry.requestHeaders, entry.mimeType)
        holder.logoBinding.bind(rowKey, entry.logoUrl, entry.previousLogoUrl, logoCycle)
    }

    override fun onViewRecycled(holder: MyViewHolder) {
        holder.logoBinding.clear()
        super.onViewRecycled(holder)
    }

    override fun getItemCount(): Int = itemList.size
}
