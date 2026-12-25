package com.phstudio.freetv.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.recyclerview.widget.RecyclerView
import com.phstudio.freetv.R

internal data class SelectionItem(@StringRes val title: Int, @DrawableRes val icon: Int, val playlist: String)

internal class ItemAdapter(
    private val items: List<SelectionItem>,
    private val type: String,
    private val select: (SelectionItem) -> Unit
) : RecyclerView.Adapter<ItemAdapter.MyViewHolder>() {

    internal inner class MyViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val button: Button = view.findViewById(R.id.btItem)

        init {
            button.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) select(items[position])
            }
            button.setOnLongClickListener { it.performClick() }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = MyViewHolder(
        LayoutInflater.from(parent.context).inflate(R.layout.item_button, parent, false)
    )

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val (title, icon) = items[position]
        with(holder.button) {
            setText(title)
            when (type) {
                "categories" -> setCompoundDrawablesWithIntrinsicBounds(
                    CategoryIconDrawable.create(context, icon), null, null, null
                )
                "countries" -> setCompoundDrawablesWithIntrinsicBounds(
                    CountryFlagDrawable.create(context, icon), null, null, null
                )
                else -> setCompoundDrawablesWithIntrinsicBounds(icon, 0, 0, 0)
            }
        }
    }

    override fun getItemCount() = items.size
}
