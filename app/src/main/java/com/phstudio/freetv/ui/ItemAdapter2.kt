package com.phstudio.freetv.ui

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import androidx.core.view.ViewCompat
import androidx.core.view.isEmpty
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.ChipGroup
import com.phstudio.freetv.R
import com.phstudio.freetv.data.LogoRepository

internal class ItemAdapter2(
    private val context: Context,
    private val itemList: ArrayList<ChannelRow>,
    private val listener: OnItemClickListener,
    private val longClickListener: OnItemLongClickListener
) : RecyclerView.Adapter<ItemAdapter2.MyViewHolder>() {
    private val logoCycle = LogoRepository.newCycle()
    private fun dp(value: Int) = (value * context.resources.displayMetrics.density).toInt()
    private fun color(id: Int) = ContextCompat.getColor(context, id)

    interface OnItemClickListener { fun onItemClick(position: Int) }
    interface OnItemLongClickListener { fun onItemLongClick(position: Int): Boolean }

    internal inner class MyViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.channelName)
        val categories: ChipGroup = view.findViewById(R.id.channelCategories)
        val badges: LinearLayout = view.findViewById(R.id.channelBadges)
        private val logo: ImageView = view.findViewById(R.id.channelLogo)
        val logoBinding = ChannelLogoBinding(context, dp(48), showFailureIcon = false, appearance = { appearance ->
            (logo.parent as com.google.android.material.card.MaterialCardView).setCardBackgroundColor(color(when (appearance) {
                LogoAppearance.LIGHT_LOGO -> R.color.logo_dark_background
                LogoAppearance.DARK_LOGO -> R.color.logo_light_background
                LogoAppearance.NEUTRAL -> R.color.channel_neutral
            }))
        }) { logo.setImageDrawable(it) }
        init {
            ViewCompat.setScreenReaderFocusable(view, true)
            view.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) listener.onItemClick(position)
            }
            view.setOnLongClickListener {
                val position = bindingAdapterPosition
                position != RecyclerView.NO_POSITION && longClickListener.onItemLongClick(position)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        MyViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_channel, parent, false))

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val row = itemList[position]
        val entry = row.entry
        holder.name.text = row.displayName
        holder.categories.removeAllViews()
        holder.categories.visibility = if (row.categoryTags.isEmpty()) View.GONE else View.VISIBLE
        row.categoryTags.forEach { category ->
            val tint = ChannelCategoryStyle.color(context, category.id)
            // Plain labels avoid Chip's reserved icon space and minimum touch-target insets.
            holder.categories.addView(TextView(context).apply {
                text = CategoryLabels.resolve(context, category)
                textSize = 11f
                gravity = Gravity.CENTER
                includeFontPadding = false
                setPadding(dp(8), dp(3), dp(8), dp(3))
                minHeight = dp(22)
                isClickable = false
                isFocusable = false
                setTextColor(tint)
                background = GradientDrawable().apply {
                    cornerRadius = dp(12).toFloat()
                    setColor(ChannelCategoryStyle.background(tint))
                }
            })
        }

        holder.badges.removeAllViews()
        fun badge(label: String, colorId: Int, icon: Int? = null) {
            val tint = color(colorId)
            holder.badges.addView(TextView(context).apply {
                text = label
                textSize = 11f
                setTextColor(tint)
                setPadding(dp(5), dp(3), dp(5), dp(3))
                background = GradientDrawable().apply { cornerRadius = dp(5).toFloat(); setStroke(dp(1), tint) }
                icon?.let {
                    val drawable = DrawableCompat.wrap(ContextCompat.getDrawable(context, it)!!.mutate())
                    DrawableCompat.setTint(drawable, tint)
                    drawable.setBounds(0, 0, dp(14), dp(14))
                    setCompoundDrawablesRelative(drawable, null, null, null)
                    compoundDrawablePadding = dp(3)
                }
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(3) }
            })
        }
        if (row.unverified) badge(context.getString(R.string.channel_unverified), R.color.channel_purple)
        row.resolution?.let { badge(it, R.color.channel_blue) }
        if (row.geoBlocked) badge(context.getString(R.string.channel_geo_blocked), R.color.channel_red, R.drawable.ic_list_location)
        if (row.notAlwaysOn) badge(context.getString(R.string.channel_not_always_on), R.color.channel_amber, R.drawable.ic_list_clock)
        holder.badges.visibility = if (holder.badges.isEmpty()) View.GONE else View.VISIBLE
        val rowKey = listOf(entry.provider, entry.playlist, entry.catalogIdentity, entry.name,
            entry.streamUrl, entry.requestHeaders, entry.mimeType)
        holder.logoBinding.bind(rowKey, entry.logoUrl, entry.previousLogoUrl, logoCycle)
    }

    override fun onViewRecycled(holder: MyViewHolder) {
        holder.logoBinding.clear()
        super.onViewRecycled(holder)
    }
    override fun getItemCount() = itemList.size
}
