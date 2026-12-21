package com.phstudio.freetv.ui

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.util.LruCache
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.view.Gravity
import androidx.core.content.ContextCompat
import com.phstudio.freetv.R
import com.phstudio.freetv.data.LogoRepository
import com.phstudio.freetv.data.digest
import com.squareup.picasso.Picasso
import com.squareup.picasso.Target
import java.io.File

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
        // Main-thread access lets a newly created row reuse a logo without a placeholder frame.
        private data class Decoded(val bitmap: Bitmap, val appearance: LogoAppearance)
        private val analysis = java.util.concurrent.Executors.newFixedThreadPool(2)
        private val main = android.os.Handler(android.os.Looper.getMainLooper())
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
    private var target: Target? = null
    private var displayedFile: File? = null
    private var displayedUrl: String? = null
    private var pendingFile: File? = null

    fun bind(rowKey: Any, requestedUrl: String, previousUrl: String?, updateCycle: LogoRepository.Cycle) {
        val requested = requestedUrl.trim()
        val fallback = previousUrl.orEmpty().trim()
        if (row == rowKey && url == requested && previous == fallback && cycle === updateCycle) return

        val sameRow = row == rowKey
        cancelRequests()
        val readyBitmap = bitmaps.get(requested to imageSize)
        if (readyBitmap != null) {
            displayedFile = null
            displayedUrl = requested
            showBitmap(readyBitmap)
        } else if (!sameRow) {
            displayedFile = null
            displayedUrl = null
            val previousBitmap = bitmaps.get(fallback to imageSize)
            if (previousBitmap != null) {
                displayedUrl = fallback
                showBitmap(previousBitmap)
            } else {
                // Keep the logo slot's dimensions without flashing a broken-image icon.
                appearance(LogoAppearance.NEUTRAL)
                show(ColorDrawable(Color.TRANSPARENT))
            }
        }
        row = rowKey
        url = requested
        previous = fallback
        cycle = updateCycle
        val currentGeneration = generation
        val workingUrl = displayedUrl ?: fallback
        request = LogoRepository.get(context).load(requested, workingUrl, updateCycle) { file ->
            if (generation == currentGeneration) {
                if (file != null && file != displayedFile && file != pendingFile) {
                    val imageUrl = if (file.name == digest(requested)) requested else workingUrl
                    if (imageUrl == displayedUrl && bitmaps.get(imageUrl to imageSize) != null) {
                        displayedFile = file
                    } else {
                        display(file, imageUrl, currentGeneration)
                    }
                } else if (file == null && displayedUrl == null) {
                    showFailure()
                }
            }
        }
    }

    private fun display(file: File, imageUrl: String, currentGeneration: Int) {
        target?.let { Picasso.get().cancelRequest(it) }
        pendingFile = file
        val nextTarget = object : Target {
            override fun onBitmapLoaded(bitmap: Bitmap, from: Picasso.LoadedFrom) {
                if (generation != currentGeneration || pendingFile != file) return
                analysis.execute {
                    val decoded = Decoded(bitmap, LogoAppearance.classify(bitmap))
                    main.post {
                        if (generation == currentGeneration && pendingFile == file) {
                            displayedFile = file
                            displayedUrl = imageUrl
                            pendingFile = null
                            bitmaps.put(imageUrl to imageSize, decoded)
                            showBitmap(decoded)
                        }
                    }
                }
            }

            // Keep the last successfully displayed image (or initial placeholder) on failure.
            override fun onBitmapFailed(e: Exception?, errorDrawable: Drawable?) {
                if (generation == currentGeneration && pendingFile == file) {
                    pendingFile = null
                    if (displayedUrl == null) showFailure()
                }
            }

            override fun onPrepareLoad(placeHolderDrawable: Drawable?) = Unit
        }
        target = nextTarget // Picasso only holds Targets weakly.
        Picasso.get().load(file).resize(imageSize, imageSize).centerInside().noFade().into(nextTarget)
    }

    private fun showFailure() {
        appearance(LogoAppearance.NEUTRAL)
        show(if (showFailureIcon) ContextCompat.getDrawable(context, R.drawable.image)
            else ColorDrawable(Color.TRANSPARENT))
    }

    private fun showBitmap(decoded: Decoded) {
        appearance(decoded.appearance)
        show(BitmapDrawable(context.resources, decoded.bitmap).apply { gravity = Gravity.CENTER })
    }

    private fun cancelRequests() {
        generation++
        request?.cancel()
        request = null
        target?.let { Picasso.get().cancelRequest(it) }
        target = null
        pendingFile = null
    }

    fun clear() {
        cancelRequests()
        row = null
        url = null
        previous = null
        cycle = null
        displayedFile = null
        displayedUrl = null
        appearance(LogoAppearance.NEUTRAL)
        show(ColorDrawable(Color.TRANSPARENT))
    }
}
