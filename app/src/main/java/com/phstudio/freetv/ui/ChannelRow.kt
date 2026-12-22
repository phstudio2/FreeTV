package com.phstudio.freetv.ui

import com.phstudio.freetv.playlist.ChannelEntry
import java.util.Locale

/** Presentation only: the original entry remains the authority for playback and favorites. */
internal data class ChannelRow(
    val entry: ChannelEntry,
    val displayName: String,
    val categoryIds: List<String>,
    val resolution: String?,
    val geoBlocked: Boolean,
    val notAlwaysOn: Boolean
) {
    companion object {
        val categories = "animation auto business classic comedy cooking culture documentary education entertainment family general interactive kids legislative lifestyle movies music news outdoor public relax religious science series shop sports travel weather".split(" ")
        private val quality = Regex("\\((\\d{3,4}[pi]|[248]K)\\)", RegexOption.IGNORE_CASE)
        private val geo = Regex("\\[Geo-blocked]", RegexOption.IGNORE_CASE)
        private val hours = Regex("\\[Not 24/7]", RegexOption.IGNORE_CASE)
        fun from(entry: ChannelEntry, fallback: String? = null): ChannelRow {
            val ids = entry.attributes.entries.firstOrNull { it.key.equals("group-title", true) }
                ?.value.orEmpty().split(';').map { it.trim().lowercase(Locale.ROOT) }
                .filter { it in categories }.distinct().ifEmpty { listOfNotNull(fallback?.takeIf { it in categories }) }
            val resolution = quality.find(entry.name)?.groupValues?.get(1)
            val title = hours.replace(geo.replace(quality.replace(entry.name, ""), ""), "")
                .replace(Regex("\\s+"), " ").trim()
            return ChannelRow(entry, title, ids, resolution, geo.containsMatchIn(entry.name), hours.containsMatchIn(entry.name))
        }
        fun label(id: String) = id.replaceFirstChar { it.titlecase(Locale.ENGLISH) }
    }
}
