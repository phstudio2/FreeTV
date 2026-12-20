package com.phstudio.freetv.playlist

data class ChannelEntry(
    val name: String,
    val logoUrl: String,
    val streamUrl: String,
    val channelId: String = "",
    val requestHeaders: Map<String, String> = emptyMap(),
    val mimeType: String? = null,
    val attributes: Map<String, String> = emptyMap(),
    val directives: Map<String, String> = emptyMap()
)
