package com.phstudio.freetv.data

import android.content.ContentValues
import android.content.Context
import android.graphics.BitmapFactory
import android.os.Handler
import android.os.Looper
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
        @Volatile private var cancelled = false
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
    private val directory = File(context.filesDir, "channel_logos")
    private val workers = Executors.newFixedThreadPool(3)
    // Local images must not queue behind slow network responses.
    private val readers = Executors.newFixedThreadPool(2)
    private val main = Handler(Looper.getMainLooper())
    private val lock = Any()
    private val flights = mutableMapOf<String, MutableList<(File?) -> Unit>>()
    private var recovered = false
    @Suppress("DEPRECATION")
    private val userAgent = "FreeTV/${context.packageManager.getPackageInfo(context.packageName, 0).versionName} (Android; https://github.com/phstudio2/FreeTV)"
    private val client = OkHttpClient.Builder().connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true).followSslRedirects(true).build()

    init { workers.execute { runCatching { recover() } } }

    @Synchronized private fun recover() {
        if (recovered) return
        if (!directory.isDirectory && !directory.mkdirs()) throw IOException("Cannot create logo directory")
        directory.listFiles()?.filter { it.name.endsWith(".part") }?.forEach { it.delete() }
        store.writableDatabase.execSQL("UPDATE LogoAsset SET status='FAILED', error='Interrupted download' WHERE status='DOWNLOADING'")
        recovered = true
    }

    private fun valid(file: File): Boolean {
        if (!file.isFile || file.length() !in 1..MAX_BYTES) return false
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0 ||
            bounds.outWidth.toLong() * bounds.outHeight > 40_000_000L) return false
        val options = BitmapFactory.Options().apply { inSampleSize = 1 }
        while (bounds.outWidth / options.inSampleSize > 512 || bounds.outHeight / options.inSampleSize > 512) {
            options.inSampleSize *= 2
        }
        val bitmap = BitmapFactory.decodeFile(file.path, options) ?: return false
        bitmap.recycle()
        return true
    }

    private fun cached(url: String): File? {
        if (url.isBlank()) return null
        val file = File(directory, digest(url))
        val ready = store.readableDatabase.rawQuery("SELECT status FROM LogoAsset WHERE url=?", arrayOf(url)).use {
            it.moveToFirst() && it.getString(0) == "READY"
        }
        if (!ready) return null
        if (valid(file)) return file
        store.writableDatabase.execSQL("UPDATE LogoAsset SET status='FAILED', error='Missing or invalid file' WHERE url=?", arrayOf(url))
        return null
    }

    /** May emit the previous local image first, then the validated replacement. All callbacks run on main. */
    fun load(requestedUrl: String, previousUrl: String?, cycle: Cycle, callback: (File?) -> Unit): Subscription {
        val subscription = Subscription()
        val url = requestedUrl.trim()
        val previous = previousUrl.orEmpty().trim()
        // State is confined to main: a delayed fallback must not overwrite a replacement.
        var replacementDelivered = false
        var replacementFinished = false
        val hasFallback = previous.isNotEmpty() && previous != url
        var fallbackFinished = !hasFallback
        var fallbackDelivered = false
        fun deliver(file: File?, replacement: Boolean) {
            main.post {
                subscription.deliver {
                    if (replacement) {
                        replacementFinished = true
                        if (file != null) {
                            replacementDelivered = true
                            callback(file)
                        }
                    } else {
                        fallbackFinished = true
                        if (file != null && !replacementDelivered) {
                            fallbackDelivered = true
                            callback(file)
                        }
                    }
                    if (replacementFinished && fallbackFinished && !replacementDelivered && !fallbackDelivered) callback(null)
                }
            }
        }
        readers.execute {
            // Resolve the requested local asset before considering an older image. Otherwise
            // opening a screen can briefly show the old logo even when the new one is ready.
            val local = runCatching { recover(); cached(url) }.getOrNull()
            if (local != null) {
                consumerReady(url, local)
                deliver(local, true)
            } else {
                if (hasFallback) {
                    val fallback = runCatching { cached(previous) }.getOrNull()
                    deliver(fallback, false)
                }
                val consumer: (File?) -> Unit = { file -> deliver(file, true) }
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
                            val file = runCatching {
                                recover()
                                cached(url)?.also { consumerReady(url, it) } ?: download(url)
                            }.getOrNull()
                            val consumers = synchronized(lock) { flights.remove(url).orEmpty().toList() }
                            consumers.forEach { it(file) }
                        }
                    }
                }
            }
        }
        return subscription
    }

    private fun consumerReady(url: String, file: File) {
        // A usable local image can still be displayed if updating catalog metadata fails.
        runCatching { store.logoReady(url, file.name, file.length()) }
    }

    private fun download(url: String): File? {
        if (!M3uParser.isHttpUrl(url)) return null
        val destination = File(directory, digest(url))
        var temp: File? = null
        try {
            store.writableDatabase.insertWithOnConflict("LogoAsset", null, ContentValues().apply {
                put("url", url); put("status", "DOWNLOADING"); put("last_attempt", System.currentTimeMillis())
            }, android.database.sqlite.SQLiteDatabase.CONFLICT_REPLACE)
            temp = File.createTempFile("download-", ".part", directory)
            client.newCall(Request.Builder().url(url).header("User-Agent", userAgent).build()).execute().use { response ->
                if (!response.isSuccessful) throw IOException("HTTP ${response.code()}")
                val body = response.body() ?: throw IOException("Empty response")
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
            if (!valid(temp)) SvgLogoRenderer.convert(temp)
            if (!valid(temp)) throw IOException("Unsupported or invalid image")
            if (!temp.renameTo(destination)) throw IOException("Cannot commit logo file")
            store.logoReady(url, destination.name, destination.length())
            return destination
        } catch (e: Exception) {
            runCatching {
                store.writableDatabase.execSQL("UPDATE LogoAsset SET status='FAILED', last_result=?, error=? WHERE url=?",
                    arrayOf(System.currentTimeMillis(), e.javaClass.simpleName, url))
            }
            return null
        } finally { temp?.delete() }
    }
}
