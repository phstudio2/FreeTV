package com.phstudio.freetv.data

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.exifinterface.media.ExifInterface
import com.phstudio.freetv.BuildConfig
import com.phstudio.freetv.playlist.M3uParser
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/** URL-addressed, private, permanent raster storage. No HTTP freshness checks. */
class LogoRepository private constructor(context: Context) {
    class Cycle internal constructor() { internal val attempted = mutableSetOf<String>() }
    class Subscription {
        @Volatile var cancelled = false
            private set
        fun cancel() { cancelled = true }
        internal fun deliver(block: () -> Unit) { if (!cancelled) block() }
    }
    companion object {
        private const val MAX_BYTES = 10L * 1024 * 1024
        @Volatile private var instance: LogoRepository? = null
        fun get(context: Context): LogoRepository = instance ?: synchronized(this) {
            instance ?: LogoRepository(context.applicationContext).also { instance = it }
        }
        fun newCycle() = Cycle()
    }

    private val store = CatalogStore.get(context)
    private val directory by lazy { File(context.filesDir, "channel_logos") }
    private val workers = Executors.newFixedThreadPool(3)
    // Local images must not queue behind slow network responses.
    private val readers = Executors.newFixedThreadPool(2)
    private val main = Handler(Looper.getMainLooper())
    private val lock = Any()
    private val flights = mutableMapOf<String, MutableList<(Logo?) -> Unit>>()
    private var recovered = false
    private val userAgent = "FreeTV/${BuildConfig.VERSION_NAME} (Android; https://github.com/phstudio2/FreeTV)"
    private val client = OkHttpClient.Builder().connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true).followSslRedirects(true).build()

    init {
        workers.execute {
            runCatching { recover() }.onFailure { Log.w("Logos", "Recovery failed", it) }
        }
    }

    @Synchronized private fun recover() {
        if (recovered) return
        if (!directory.isDirectory && !directory.mkdirs()) throw IOException("Cannot create logo directory")
        directory.listFiles()?.filter { it.name.endsWith(".part") }?.forEach { it.delete() }
        store.writableDatabase.execSQL("UPDATE LogoAsset SET status='FAILED', error='Interrupted download' WHERE status='DOWNLOADING'")
        recovered = true
    }

    internal class Logo(
        val file: File,
        private val bitmap: Bitmap,
        private val flipped: Boolean,
        private val rotation: Int
    ) {
        fun scaled(size: Int): Bitmap {
            val scale = size.toFloat() / maxOf(bitmap.width, bitmap.height)
            val matrix = Matrix().apply {
                setScale(if (flipped) -scale else scale, scale)
                postRotate(rotation.toFloat())
            }
            return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        }
    }

    // Validate and sample in one pass. Share the result across subscribers of a download.
    private fun decode(file: File, destination: File = file): Logo? {
        if (!file.isFile || file.length() !in 1..MAX_BYTES) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0 ||
            bounds.outWidth.toLong() * bounds.outHeight > 40_000_000L) return null
        val options = BitmapFactory.Options().apply { inSampleSize = 1 }
        while (bounds.outWidth / options.inSampleSize > 512 || bounds.outHeight / options.inSampleSize > 512) {
            options.inSampleSize *= 2
        }
        val bitmap = BitmapFactory.decodeFile(file.path, options) ?: return null
        val exif = try {
            ExifInterface(file)
        } catch (_: IOException) {
            null
        }
        return Logo(destination, bitmap, exif?.isFlipped == true, exif?.rotationDegrees ?: 0)
    }

    private fun cached(url: String): Logo? {
        if (url.isBlank()) return null
        val file = File(directory, digest(url))
        val ready = store.readableDatabase.rawQuery("SELECT status FROM LogoAsset WHERE url=?", arrayOf(url)).use {
            it.moveToFirst() && it.getString(0) == "READY"
        }
        if (!ready) return null
        decode(file)?.let { return it }
        store.writableDatabase.execSQL("UPDATE LogoAsset SET status='FAILED', error='Missing or invalid file' WHERE url=?", arrayOf(url))
        return null
    }

    /** Transform on workers, deliver the optional fallback and then the replacement on main. */
    internal fun <T : Any> load(
        requestedUrl: String,
        previousUrl: String?,
        cycle: Cycle,
        transform: (String, Logo) -> T,
        callback: (String, T?) -> Unit
    ): Subscription {
        val subscription = Subscription()
        val url = requestedUrl.trim()
        val previous = previousUrl.orEmpty().trim()
        // State is confined to main: a delayed fallback must not overwrite a replacement.
        var replacementDelivered = false
        var replacementFinished = false
        val hasFallback = previous.isNotEmpty() && previous != url
        var fallbackFinished = !hasFallback
        var fallbackDelivered = false
        fun deliver(logo: Logo?, replacement: Boolean) {
            if (subscription.cancelled) return
            val key = if (replacement) url else previous
            val image = logo?.let { runCatching { transform(key, it) }.getOrNull() }
            main.post {
                subscription.deliver {
                    if (replacement) {
                        replacementFinished = true
                        if (image != null) {
                            replacementDelivered = true
                            callback(key, image)
                        }
                    } else {
                        fallbackFinished = true
                        if (image != null && !replacementDelivered) {
                            fallbackDelivered = true
                            callback(key, image)
                        }
                    }
                    if (replacementFinished && fallbackFinished && !replacementDelivered && !fallbackDelivered) callback(url, null)
                }
            }
        }
        readers.execute {
            if (subscription.cancelled) return@execute
            // Resolve the requested local asset before considering an older image. Otherwise
            // opening a screen can briefly show the old logo even when the new one is ready.
            val local = runCatching { recover(); cached(url) }.getOrNull()
            if (local != null) {
                consumerReady(url, local.file)
                deliver(local, true)
            } else {
                if (hasFallback) {
                    val fallback = runCatching { cached(previous) }.getOrNull()
                    deliver(fallback, false)
                }
                val consumer: (Logo?) -> Unit = { deliver(it, true) }
                synchronized(lock) {
                    val inFlight = flights[url]
                    if (inFlight != null) {
                        cycle.attempted.add(url)
                        inFlight.add(consumer)
                    } else if (!cycle.attempted.add(url)) {
                        // An attempt can finish between the first disk lookup and joining it.
                        readers.execute { consumer(runCatching { cached(url) }.getOrNull()) }
                    } else {
                        flights[url] = mutableListOf(consumer)
                        workers.execute {
                            val logo = runCatching {
                                recover()
                                cached(url)?.also { consumerReady(url, it.file) } ?: download(url)
                            }.getOrNull()
                            val consumers = synchronized(lock) { flights.remove(url).orEmpty().toList() }
                            consumers.forEach { it(logo) }
                        }
                    }
                }
            }
        }
        return subscription
    }

    // A cached bitmap may have been attached to a newly synchronized playlist or favorite.
    internal fun refreshMetadata(url: String) {
        readers.execute {
            val file = File(directory, digest(url))
            if (file.isFile) consumerReady(url, file)
        }
    }

    private fun consumerReady(url: String, file: File) {
        // A usable local image can still be displayed if updating catalog metadata fails.
        runCatching { store.logoReady(url, file.name, file.length()) }
            .onFailure { Log.w("Logos", "Catalog update failed", it) }
    }

    private fun download(url: String): Logo? {
        if (!M3uParser.isHttpUrl(url)) return null
        val destination = File(directory, digest(url))
        var temp: File? = null
        try {
            store.writableDatabase.insertWithOnConflict("LogoAsset", null, ContentValues().apply {
                put("url", url); put("status", "DOWNLOADING"); put("last_attempt", System.currentTimeMillis())
            }, android.database.sqlite.SQLiteDatabase.CONFLICT_REPLACE)
            temp = File.createTempFile("download-", ".part", directory)
            client.newCall(Request.Builder().url(url).header("User-Agent", userAgent).build()).execute().use { response ->
                if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
                val body = response.body
                if (body.contentLength() > MAX_BYTES) throw IOException("Image too large")
                var bytes = 0L
                body.byteStream().use { input ->
                    temp.outputStream().use { output ->
                        val buffer = ByteArray(8192)
                        while (true) {
                            val read = input.read(buffer)
                            if (read < 0) break
                            bytes += read
                            if (bytes > MAX_BYTES) throw IOException("Image too large")
                            output.write(buffer, 0, read)
                        }
                        output.fd.sync()
                    }
                }
                if (body.contentLength() >= 0 && bytes != body.contentLength()) throw IOException("Incomplete image")
            }
            val logo = decode(temp, destination) ?: run {
                SvgLogoRenderer.convert(temp)
                decode(temp, destination) ?: throw IOException("Unsupported or invalid image")
            }
            if (!temp.renameTo(destination)) throw IOException("Cannot commit logo file")
            store.logoReady(url, destination.name, destination.length())
            return logo
        } catch (e: Exception) {
            runCatching {
                store.writableDatabase.execSQL("UPDATE LogoAsset SET status='FAILED', last_result=?, error=? WHERE url=?",
                    arrayOf<Any>(System.currentTimeMillis(), e.javaClass.simpleName, url))
            }.onFailure { Log.w("Logos", "Failed to record download status", it) }
            return null
        } finally { temp?.delete() }
    }
}
