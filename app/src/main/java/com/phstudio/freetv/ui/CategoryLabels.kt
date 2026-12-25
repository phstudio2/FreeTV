package com.phstudio.freetv.ui

import android.content.Context
import com.phstudio.freetv.R

/** Playlist IDs stay stable. Resolve names with the current screen's resources at bind time. */
internal object CategoryLabels {
    val items = listOf(
        SelectionItem(R.string.animation, R.drawable.animation, "animation"),
        SelectionItem(R.string.auto, R.drawable.auto, "auto"),
        SelectionItem(R.string.business, R.drawable.business, "business"),
        SelectionItem(R.string.classic, R.drawable.classic, "classic"),
        SelectionItem(R.string.comedy, R.drawable.comedy, "comedy"),
        SelectionItem(R.string.cooking, R.drawable.cooking, "cooking"),
        SelectionItem(R.string.culture, R.drawable.culture, "culture"),
        SelectionItem(R.string.documentary, R.drawable.documentary, "documentary"),
        SelectionItem(R.string.education, R.drawable.education, "education"),
        SelectionItem(R.string.entertainment, R.drawable.entertainment, "entertainment"),
        SelectionItem(R.string.family, R.drawable.family, "family"),
        SelectionItem(R.string.general, R.drawable.general, "general"),
        SelectionItem(R.string.interactive, R.drawable.interactive, "interactive"),
        SelectionItem(R.string.kids, R.drawable.kids, "kids"),
        SelectionItem(R.string.legislative, R.drawable.legislative, "legislative"),
        SelectionItem(R.string.lifestyle, R.drawable.lifestyle, "lifestyle"),
        SelectionItem(R.string.movies, R.drawable.movies, "movies"),
        SelectionItem(R.string.music, R.drawable.music, "music"),
        SelectionItem(R.string.news, R.drawable.news, "news"),
        SelectionItem(R.string.outdoor, R.drawable.outdoor, "outdoor"),
        SelectionItem(R.string.category_public, R.drawable.category_public, "public"),
        SelectionItem(R.string.relax, R.drawable.relax, "relax"),
        SelectionItem(R.string.religious, R.drawable.religious, "religious"),
        SelectionItem(R.string.science, R.drawable.science, "science"),
        SelectionItem(R.string.series, R.drawable.series, "series"),
        SelectionItem(R.string.shop, R.drawable.shop, "shop"),
        SelectionItem(R.string.sports, R.drawable.sports, "sports"),
        SelectionItem(R.string.travel, R.drawable.travel, "travel"),
        SelectionItem(R.string.weather, R.drawable.weather, "weather"),
        SelectionItem(R.string.undefined, R.drawable.what, "undefined"),
    )
    private val byId = items.associateBy { it.playlist }
    // Undefined has a label, but is not an inferred category for untagged channels.
    val knownIds = byId.keys - "undefined"

    fun resolve(context: Context, category: ChannelCategory): String {
        if (category.id.isEmpty()) return context.getString(R.string.list_all)
        val item = byId[category.id] ?: return category.name
        return context.getString(item.title)
    }
}
