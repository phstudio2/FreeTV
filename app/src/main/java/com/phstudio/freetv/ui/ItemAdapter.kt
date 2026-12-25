package com.phstudio.freetv.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.recyclerview.widget.RecyclerView
import com.phstudio.freetv.R

internal class ItemAdapter(
    private val itemList: List<Triple<String, Int, String>>,
    private val listener: OnItemClickListener,
    private val longClickListener: OnItemLongClickListener,
    private val flagBackground: Boolean = false,
    private val categoryBackground: Boolean = false
) :
    RecyclerView.Adapter<ItemAdapter.MyViewHolder>() {
    interface OnItemClickListener {
        fun onItemClick(position: Int)
    }

    interface OnItemLongClickListener {
        fun onItemLongClick(position: Int): Boolean
    }

    internal inner class MyViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val btItem: Button = view.findViewById(R.id.btItem)

        init {
            btItem.setOnClickListener {
                val index = bindingAdapterPosition
                if (index != RecyclerView.NO_POSITION) listener.onItemClick(index)
            }
            btItem.setOnLongClickListener {
                val index = bindingAdapterPosition
                index != RecyclerView.NO_POSITION && longClickListener.onItemLongClick(index)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_button, parent, false)
        return MyViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val (text, icon) = itemList[position]
        holder.btItem.text = text
        holder.btItem.isFocusable = true
        holder.btItem.isClickable = true

        if (categoryBackground) {
            holder.btItem.setCompoundDrawablesWithIntrinsicBounds(
                CategoryIconDrawable.create(holder.btItem.context, icon), null, null, null
            )
        } else if (flagBackground) {
            holder.btItem.setCompoundDrawablesWithIntrinsicBounds(
                CountryFlagDrawable.create(holder.btItem.context, icon), null, null, null
            )
        } else {
            holder.btItem.setCompoundDrawablesWithIntrinsicBounds(icon, 0, 0, 0)
        }

    }

    override fun getItemCount(): Int {
        return itemList.size
    }
}
