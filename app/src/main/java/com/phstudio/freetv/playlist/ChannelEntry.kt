package com.phstudio.freetv.playlist

data class ChannelEntry(
    val name: String,
    val logoUrl: String,
    val streamUrl: String,
    val channelId: String = "",
    val requestHeaders: Map<String, String> = emptyMap(),
    val mimeType: String? = null,
    val attributes: Map<String, String> = emptyMap(),
    val groupTitles: List<String> = emptyList(),
    val directives: Map<String, String> = emptyMap(),
    val provider: String? = null,
    val playlist: String? = null,
    val catalogIdentity: String? = null,
    val previousLogoUrl: String = ""
)
