package com.phstudio.freetv.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.phstudio.freetv.playlist.ChannelEntry
import com.phstudio.freetv.player.PlaybackMetadata
import org.json.JSONArray
import java.security.MessageDigest

internal fun digest(value: String): String = MessageDigest.getInstance("SHA-256")
    .digest(value.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }

internal data class FavoriteStreamMetadata(val streamUrl: String, val headers: String)

internal fun reconciledFavoriteHeaders(
    provider: String,
    favoriteUrl: String,
    entries: List<FavoriteStreamMetadata>,
): String? = if (provider == "iptv-org") {
    entries.filter { it.streamUrl == favoriteUrl }.singleOrNull()?.headers
} else null

/** One long-lived helper, also used by the application logo repository. */
class CatalogStore private constructor(context: Context) :
    SQLiteOpenHelper(context.applicationContext, "PH studio", null, DatabaseSchema.VERSION) {
    override fun onCreate(db: SQLiteDatabase) = DatabaseSchema.ensure(db)
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = DatabaseSchema.ensure(db)

    companion object {
        @Volatile private var instance: CatalogStore? = null
        fun get(context: Context): CatalogStore = instance ?: synchronized(this) {
            instance ?: CatalogStore(context).also { instance = it }
        }
        fun provider(source: String): String = when {
            source.startsWith("https://iptv-org.github.io/") -> "iptv-org"
            source.startsWith("https://raw.githubusercontent.com/Free-TV/") -> "free-tv"
            source.startsWith("https://raw.githubusercontent.com/jnk22/") -> "kodinerds"
            source.startsWith("internal:") -> "freetv-manual"
            else -> source
        }
    }

    private fun fingerprint(vararg fields: String) = digest(JSONArray(fields.toList()).toString())

    fun synchronize(source: String, entries: List<ChannelEntry>): List<ChannelEntry> {
        val provider = provider(source)
        val db = writableDatabase
        val result = ArrayList<ChannelEntry>()
        db.beginTransaction()
        try {
            val previous = mutableMapOf<String, String>()
            db.rawQuery("SELECT variant, occurrence, previous_logo, logo_url FROM PlaylistEntry WHERE provider=? AND playlist=?", arrayOf(provider, source)).use { c ->
                while (c.moveToNext()) {
                    previous[c.getString(0) + ":" + c.getInt(1)] = c.getString(2).ifBlank { c.getString(3) }
                }
            }
            db.delete("PlaylistEntry", "provider=? AND playlist=?", arrayOf(provider, source))
            val occurrences = mutableMapOf<String, Int>()
            entries.forEachIndexed { position, entry ->
                val headers = PlaybackMetadata.encode(entry.requestHeaders)
                val headerFingerprint = JSONArray(entry.requestHeaders.toSortedMap().map { (key, value) -> JSONArray(listOf(key, value)) }).toString()
                val identity = if (entry.channelId.isNotBlank()) "id:" + entry.channelId.trim()
                    else "fp:" + fingerprint(provider, entry.name, entry.streamUrl, headerFingerprint, entry.mimeType.orEmpty())
                val variant = fingerprint(identity, entry.streamUrl, headerFingerprint, entry.mimeType.orEmpty())
                val occurrence = occurrences[variant] ?: 0
                occurrences[variant] = occurrence + 1
                val logo = entry.logoUrl.trim()
                val oldLogo = previous["$variant:$occurrence"].orEmpty()
                db.insertWithOnConflict("CatalogChannel", null, ContentValues().apply {
                    put("provider", provider); put("identity", identity); put("tvg_id", entry.channelId)
                }, SQLiteDatabase.CONFLICT_IGNORE)
                db.insertOrThrow("PlaylistEntry", null, ContentValues().apply {
                    put("provider", provider); put("playlist", source); put("position", position)
                    put("identity", identity); put("variant", variant); put("occurrence", occurrence)
                    put("name", entry.name); put("stream_url", entry.streamUrl); put("headers", headers)
                    put("mime_type", entry.mimeType.orEmpty()); put("logo_url", logo); put("previous_logo", oldLogo)
                })
                result.add(entry.copy(logoUrl = logo, provider = provider, playlist = source,
                    catalogIdentity = identity, previousLogoUrl = oldLogo))
            }
            linkLegacyFavorites(db)
            updateFavorites(db, provider, source)
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
        return result
    }

    private fun linkLegacyFavorites(db: SQLiteDatabase) {
        db.rawQuery("SELECT id, name, url, logo FROM Favorite WHERE channel_identity IS NULL", null).use { f ->
            while (f.moveToNext()) {
                db.rawQuery("SELECT provider, playlist, identity FROM PlaylistEntry WHERE name=? AND stream_url=? AND logo_url=?",
                    arrayOf(f.getString(1), f.getString(2), f.getString(3))).use { c ->
                    if (c.count == 1 && c.moveToFirst()) {
                        db.update("Favorite", ContentValues().apply {
                            put("provider", c.getString(0)); put("playlist", c.getString(1)); put("channel_identity", c.getString(2))
                        }, "id=?", arrayOf(f.getString(0)))
                    }
                }
            }
        }
    }

    private fun updateFavorites(db: SQLiteDatabase, provider: String, source: String) {
        db.rawQuery("SELECT id, channel_identity, url, headers, mime_type FROM Favorite WHERE provider=? AND playlist=? AND channel_identity IS NOT NULL",
            arrayOf(provider, source)).use { f ->
            while (f.moveToNext()) {
                val all = mutableListOf<Pair<Boolean, String>>()
                val streamMetadata = mutableListOf<FavoriteStreamMetadata>()
                db.rawQuery("SELECT stream_url, headers, mime_type, logo_url FROM PlaylistEntry WHERE provider=? AND playlist=? AND identity=?",
                    arrayOf(provider, source, f.getString(1))).use { c ->
                    while (c.moveToNext()) {
                        streamMetadata.add(FavoriteStreamMetadata(c.getString(0), c.getString(1)))
                        all.add((c.getString(0) == f.getString(2) &&
                            PlaybackMetadata.decode(c.getString(1)) == PlaybackMetadata.decode(f.getString(3)) &&
                            c.getString(2) == f.getString(4)) to c.getString(3))
                    }
                }
                val exact = all.filter { it.first }
                val candidates = if (exact.isNotEmpty()) exact else if (f.getString(1).startsWith("id:")) all else emptyList()
                val urls = candidates.map { it.second }.distinct()
                val replacement = urls.singleOrNull()?.takeIf { it.isNotBlank() }
                val refreshedHeaders = reconciledFavoriteHeaders(provider, f.getString(2), streamMetadata)
                db.update("Favorite", ContentValues().apply {
                    put("replacement_logo", replacement)
                    if (refreshedHeaders != null) put("headers", refreshedHeaders)
                }, "id=?", arrayOf(f.getString(0)))
            }
        }
    }

    fun logoReady(url: String, filename: String, bytes: Long) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.execSQL("UPDATE LogoAsset SET filename=?, status='READY', byte_size=?, last_result=?, error=NULL WHERE url=?",
                arrayOf(filename, bytes, System.currentTimeMillis(), url))
            db.execSQL("UPDATE PlaylistEntry SET previous_logo=? WHERE logo_url=?", arrayOf(url, url))
            // The predicate protects favorites whose requested replacement changed during the download.
            db.execSQL("UPDATE Favorite SET logo=? WHERE replacement_logo=?", arrayOf(url, url))
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
    }
}
