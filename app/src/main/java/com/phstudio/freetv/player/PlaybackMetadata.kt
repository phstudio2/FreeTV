package com.phstudio.freetv.player

import android.content.Intent
import com.phstudio.freetv.playlist.M3uParser
import org.json.JSONObject

object PlaybackMetadata {
    const val HEADERS = "RequestHeaders"
    const val MIME_TYPE = "MimeType"

    fun encode(headers: Map<String, String>): String = JSONObject(headers).toString()

    fun decode(json: String?): Map<String, String> = try {
        val objectValue = JSONObject(json ?: "{}")
        objectValue.keys().asSequence().mapNotNull { key ->
            val value = objectValue.opt(key) as? String
            if (value != null && key.matches(Regex("[!#$%&'*+.^_`|~0-9A-Za-z-]+")) && value.none { it == '\r' || it == '\n' }) key to value else null
        }.toMap()
    } catch (_: Exception) { emptyMap() }

    fun playbackHeaders(provider: String?, headers: Map<String, String>): Map<String, String> {
        if (provider != "iptv-org") return emptyMap()
        return listOf("User-Agent", "Referer").mapNotNull { name ->
            headers[name]?.takeIf { it.isNotBlank() && '\r' !in it && '\n' !in it }?.let { name to it }
        }.toMap()
    }

    fun put(intent: Intent, provider: String?, headers: Map<String, String>, mimeType: String?) {
        intent.putExtra(HEADERS, encode(playbackHeaders(provider, headers)))
        intent.putExtra(MIME_TYPE, M3uParser.mimeType(mimeType))
    }
}
