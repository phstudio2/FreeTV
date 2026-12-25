package com.phstudio.freetv.playlist

import java.net.URI

object M3uParser {
    fun isHttpUrl(value: String): Boolean = try {
        val uri = URI(value)
        (uri.scheme.equals("http", true) || uri.scheme.equals("https", true)) && !uri.host.isNullOrEmpty()
    } catch (_: Exception) { false }

    fun mimeType(value: String?): String? = when (value?.trim()?.lowercase()) {
        "hls", "m3u8", "application/x-mpegurl", "application/vnd.apple.mpegurl" -> "application/x-mpegURL"
        "mpd", "dash", "application/dash+xml" -> "application/dash+xml"
        else -> null
    }

    fun parse(text: String): List<ChannelEntry> {
        val entries = mutableListOf<ChannelEntry>()
        var attributes = emptyMap<String, String>()
        val directives = linkedMapOf<String, String>()
        var name = ""
        fun reset() { attributes = emptyMap(); directives.clear(); name = "" }
        text.lineSequence().forEach { raw ->
            val line = raw.trim().removePrefix("\uFEFF").trim()
            when {
                line.startsWith("#EXTINF:", true) -> {
                    reset()
                    val info = line.substringAfter(':')
                    var quote: Char? = null
                    val separator = info.indexOfFirst { c ->
                        if (c == '"' || c == '\'') {
                            if (quote == null) quote = c else if (quote == c) quote = null
                        }
                        c == ',' && quote == null
                    }
                    val metadata = if (separator >= 0) info.substring(0, separator) else info
                    name = if (separator >= 0) info.substring(separator + 1) else ""
                    attributes = Regex("""([\w-]+)\s*=\s*(?:"([^"]*)"|'([^']*)'|([^\s]+))""")
                        .findAll(metadata).associate { match ->
                            match.groupValues[1] to (match.groups[2]?.value ?: match.groups[3]?.value ?: match.groupValues[4])
                        }
                }
                line.startsWith("#EXTVLCOPT:", true) || line.startsWith("#KODIPROP:", true) -> {
                    val directive = line.substringAfter(':')
                    if ('=' in directive) directives[directive.substringBefore('=').trim().lowercase()] = directive.substringAfter('=').trim()
                }
                line.isEmpty() || line.startsWith('#') -> Unit
                else -> {
                    val streamUrl = if (isHttpUrl(line)) line else webPlaybackUrl(line)
                    if (streamUrl != null) {
                        fun attribute(key: String) = attributes.entries
                            .firstOrNull { it.key.equals(key, true) }?.value.orEmpty()
                        val headers = linkedMapOf<String, String>()
                        fun apply(values: Map<String, String>) {
                            values.forEach { (key, value) ->
                                val header = when (key.lowercase()) {
                                    "http-user-agent" -> "User-Agent"
                                    "http-referrer", "http-referer" -> "Referer"
                                    else -> null
                                }
                                if (header != null) {
                                    headers.remove(header)
                                    if (value.isNotBlank() && '\r' !in value && '\n' !in value) headers[header] = value
                                }
                            }
                        }
                        apply(attributes)
                        apply(directives)
                        val mime = (attributes.entries + directives.entries).mapNotNull { (key, value) ->
                            if (key.lowercase() in setOf("http-content-type", "content-type", "mime-type", "mimetype", "inputstream.adaptive.manifest_type", "inputstream.adaptive.mime_type")) mimeType(value) else null
                        }.lastOrNull()
                        entries.add(ChannelEntry(
                            name = name.ifBlank { attribute("tvg-name").ifBlank { line } },
                            logoUrl = attribute("tvg-logo"),
                            streamUrl = streamUrl,
                            channelId = attribute("tvg-id"),
                            requestHeaders = headers,
                            mimeType = mime,
                            attributes = attributes,
                            groupTitles = attribute("group-title").split(';').map { it.trim() }.filter { it.isNotEmpty() },
                            directives = directives.toMap()
                        ))
                    }
                    reset()
                }
            }
        }
        return entries
    }
}
