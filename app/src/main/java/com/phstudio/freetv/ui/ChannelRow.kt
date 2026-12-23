package com.phstudio.freetv.ui

import com.phstudio.freetv.playlist.ChannelEntry
import java.util.Locale

internal data class ChannelCategory(val id: String, val name: String)

/** Presentation only: the original entry remains the authority for playback and favorites. */
internal data class ChannelRow(
    val entry: ChannelEntry,
    val displayName: String,
    val categoryTags: List<ChannelCategory>,
    val resolution: String?,
    val unverified: Boolean,
    val geoBlocked: Boolean,
    val notAlwaysOn: Boolean
) {
    val categoryIds get() = categoryTags.map { it.id }

    companion object {
        val knownCategoryIds = "animation auto business classic comedy cooking culture documentary education entertainment family general interactive kids legislative lifestyle movies music news outdoor public relax religious science series shop sports travel weather".split(" ")
        private val quality = Regex("\\((\\d{3,4}[pi]|[248]K)\\)", RegexOption.IGNORE_CASE)
        private val geo = Regex("\\[Geo-blocked]", RegexOption.IGNORE_CASE)
        private val hours = Regex("\\[Not 24/7]", RegexOption.IGNORE_CASE)
        fun from(entry: ChannelEntry, fallback: String? = null): ChannelRow {
            val categoryTags = entry.groupTitles.distinctBy { it.lowercase(Locale.ROOT) }.map {
                ChannelCategory(it.lowercase(Locale.ROOT), it)
            }.ifEmpty {
                listOfNotNull(fallback?.takeIf { it in knownCategoryIds }
                    ?.let { ChannelCategory(it, label(it)) })
            }
            val resolution = quality.find(entry.name)?.groupValues?.get(1)
            val title = hours.replace(geo.replace(quality.replace(entry.name, ""), ""), "")
                .replace(Regex("\\s+"), " ").trim()
            val unverified = entry.provider != null && entry.provider != "iptv-org"
            return ChannelRow(entry, title, categoryTags, resolution, unverified,
                geo.containsMatchIn(entry.name), hours.containsMatchIn(entry.name))
        }
        fun label(id: String) = id.replaceFirstChar { it.titlecase(Locale.ENGLISH) }
    }
}
