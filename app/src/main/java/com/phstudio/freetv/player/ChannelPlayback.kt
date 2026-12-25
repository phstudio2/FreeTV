package com.phstudio.freetv.player

import android.app.Activity
import android.content.Intent
import com.phstudio.freetv.playlist.webPlaybackUrl

internal fun Activity.openChannel(
    name: String,
    url: String,
    provider: String? = null,
    headers: Map<String, String> = emptyMap(),
    mimeType: String? = null
) {
    val webUrl = webPlaybackUrl(url)
    val intent = if (webUrl != null) {
        Intent(this, HTMLActivity::class.java).putExtra("Url", webUrl)
    } else {
        Intent(this, PlayerActivity::class.java).apply {
            putExtra("Name", name)
            putExtra("Url", url.trim())
            PlaybackMetadata.put(this, provider, headers, mimeType)
        }
    }
    startActivity(intent)
}
