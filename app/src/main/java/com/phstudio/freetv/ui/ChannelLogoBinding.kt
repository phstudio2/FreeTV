package com.phstudio.freetv.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.util.LruCache
import android.view.Gravity
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toDrawable
import com.phstudio.freetv.R
import com.phstudio.freetv.data.LogoRepository

/** One binding per view: keep an image until its replacement has actually decoded. */
internal class ChannelLogoBinding(
    context: Context,
    private val imageSize: Int,
    private val showFailureIcon: Boolean = true,
    private val appearance: (LogoAppearance) -> Unit = {},
    private val show: (Drawable?) -> Unit
) {
    companion object {
        // Decoded images only; persistent files still have no eviction or storage limit.
        // Synchronous cache hits let a newly created row reuse a logo without a placeholder frame.
        private data class Decoded(val bitmap: Bitmap, val appearance: LogoAppearance)
        private val bitmaps = object : LruCache<Pair<String, Int>, Decoded>(4 * 1024 * 1024) {
            override fun sizeOf(key: Pair<String, Int>, value: Decoded) = value.bitmap.byteCount
        }
    }

    private val context = context.applicationContext
    private var row: Any? = null
    private var url: String? = null
    private var previous: String? = null
    private var cycle: LogoRepository.Cycle? = null
    private var generation = 0
    private var request: LogoRepository.Subscription? = null
    private var displayedUrl: String? = null

    fun bind(rowKey: Any, requestedUrl: String, previousUrl: String?, updateCycle: LogoRepository.Cycle) {
        val requested = requestedUrl.trim()
        val fallback = previousUrl.orEmpty().trim()
        if (row == rowKey && url == requested && previous == fallback && cycle === updateCycle) return

        val sameRow = row == rowKey
        cancelRequests()
        val readyBitmap = bitmaps.get(requested to imageSize)
        if (readyBitmap != null) {
            displayedUrl = requested
            showBitmap(readyBitmap)
        } else if (!sameRow) {
            displayedUrl = null
            val previousBitmap = bitmaps.get(fallback to imageSize)
            if (previousBitmap != null) {
                displayedUrl = fallback
                showBitmap(previousBitmap)
            } else {
                // Keep the logo slot's dimensions without flashing a broken-image icon.
                appearance(LogoAppearance.NEUTRAL)
                show(Color.TRANSPARENT.toDrawable())
            }
        }
        row = rowKey
        url = requested
        previous = fallback
        cycle = updateCycle
        if (readyBitmap != null) {
            LogoRepository.get(context).refreshMetadata(requested)
            return
        }
        val currentGeneration = generation
        val workingUrl = displayedUrl ?: fallback
        val size = imageSize
        request = LogoRepository.get(context).load(requested, workingUrl, updateCycle, { key, logo ->
            bitmaps.get(key to size) ?: logo.scaled(size).let { Decoded(it, LogoAppearance.classify(it)) }
        }) { key, decoded ->
            if (generation == currentGeneration) {
                if (decoded != null) {
                    if (bitmaps.get(key to size) !== decoded) bitmaps.put(key to size, decoded)
                    if (key != displayedUrl) {
                        displayedUrl = key
                        showBitmap(decoded)
                    }
                } else if (displayedUrl == null) {
                    showFailure()
                }
            }
        }
    }

    private fun showFailure() {
        appearance(LogoAppearance.NEUTRAL)
        show(if (showFailureIcon) ContextCompat.getDrawable(context, R.drawable.image)
            else Color.TRANSPARENT.toDrawable())
    }

    private fun showBitmap(decoded: Decoded) {
        appearance(decoded.appearance)
        show(decoded.bitmap.toDrawable(context.resources).apply { gravity = Gravity.CENTER })
    }

    private fun cancelRequests() {
        generation++
        request?.cancel()
        request = null
    }

    fun clear() {
        cancelRequests()
        row = null
        url = null
        previous = null
        cycle = null
        displayedUrl = null
        appearance(LogoAppearance.NEUTRAL)
        show(Color.TRANSPARENT.toDrawable())
    }
}
