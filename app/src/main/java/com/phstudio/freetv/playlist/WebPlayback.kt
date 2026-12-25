package com.phstudio.freetv.playlist

private val webHosts = listOf(
    "youtube.com", "www.youtube.com", "m.youtube.com", "music.youtube.com",
    "youtu.be", "www.youtu.be",
    "youtube-nocookie.com", "www.youtube-nocookie.com",
    "televizeseznam.cz", "www.televizeseznam.cz"
)

/** Returns an absolute WebView URL, or null for native playback. */
internal fun webPlaybackUrl(input: String): String? {
    val value = input.trim()
    val url = when {
        value.startsWith("https://", ignoreCase = true) -> value
        value.startsWith("http://", ignoreCase = true) -> value
        value.startsWith("//") -> "https:$value"
        else -> "https://$value"
    }
    val address = url.substringAfter("://")
    // Require a complete host, so youtube.com.example.org and youtube.com@other never match.
    return url.takeIf {
        webHosts.any { host ->
            address.startsWith(host, ignoreCase = true) &&
                (address.length == host.length || address[host.length] in "/?#")
        }
    }
}
