package com.phstudio.freetv.favorite

import android.content.ContentValues
import android.content.Context
import android.database.DatabaseUtils
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.core.database.sqlite.transaction
import com.phstudio.freetv.data.Csv
import com.phstudio.freetv.data.CsvBackup
import com.phstudio.freetv.data.DatabaseSchema
import com.phstudio.freetv.player.PlaybackMetadata
import java.io.BufferedWriter
import java.io.Reader

class Database(context: Context, factory: SQLiteDatabase.CursorFactory?) :
    SQLiteOpenHelper(context, DATABASE_NAME, factory, DATABASE_VERSION) {

    override fun onOpen(db: SQLiteDatabase?) {
        onCreate(db!!)
    }

    override fun onUpgrade(db: SQLiteDatabase, p1: Int, p2: Int) {
        DatabaseSchema.ensure(db)
    }

    companion object {
        private const val DATABASE_NAME = "PH studio"
        private const val DATABASE_VERSION = DatabaseSchema.VERSION
        const val TABLE_NAME = "Favorite"
        const val ID_COL = "id"
        const val COL1 = "name"
        const val COL2 = "logo"
        const val COL3 = "url"
    }

    override fun onCreate(db: SQLiteDatabase) {
        DatabaseSchema.ensure(db)
    }

    fun getData(): List<Map<String, String>> {
        val columns = arrayOf("id", "name", "logo", "url", "headers", "mime_type", "provider", "replacement_logo")
        return readableDatabase.query(TABLE_NAME, columns, null, null, null, null, ID_COL).use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    add(buildMap {
                        columns.forEachIndexed { index, key -> put(key, cursor.getString(index).orEmpty()) }
                    })
                }
            }
        }
    }

    fun writeToDb(
        name: String,
        logo: String,
        url: String,
        headers: Map<String, String> = emptyMap(),
        mimeType: String? = null,
        provider: String? = null,
        playlist: String? = null,
        channelIdentity: String? = null,
        replacementLogo: String? = null,
    ) {
        val values = ContentValues()
        values.put(COL1, name)
        values.put(COL2, logo)
        values.put(COL3, url)
        values.put("headers", PlaybackMetadata.encode(headers))
        values.put("mime_type", mimeType.orEmpty())
        values.put("provider", provider?.takeIf { it.isNotBlank() })
        values.put("playlist", playlist?.takeIf { it.isNotBlank() })
        values.put("channel_identity", channelIdentity?.takeIf { it.isNotBlank() })
        values.put("replacement_logo", replacementLogo?.takeIf { it.isNotBlank() })

        val db = this.writableDatabase
        db.insertOrThrow(TABLE_NAME, null, values)
    }

    fun getSum(): Long = DatabaseUtils.queryNumEntries(readableDatabase, TABLE_NAME)

    fun importCsv(reader: Reader) {
        writableDatabase.transaction {
            Csv.readRows(reader) { fields ->
                if (fields.size >= 4 && fields.take(4) != listOf("id", "name", "logo", "url")) {
                    writeToDb(fields[1], fields[2], fields[3], PlaybackMetadata.decode(fields.getOrNull(4)),
                        fields.getOrNull(5), fields.getOrNull(6), fields.getOrNull(7), fields.getOrNull(8), fields.getOrNull(9))
                }
            }
        }
    }

    fun deleteRec(id: String): Int {
        val db = this.writableDatabase
        return db.delete(TABLE_NAME, "ID = ?", arrayOf(id))
    }

    fun deleteAllRec() {
        val db = this.writableDatabase
        db.delete(TABLE_NAME, null, null)
    }

    fun exportDb(writer: BufferedWriter) = CsvBackup.export(
        writer, readableDatabase, TABLE_NAME,
        arrayOf(ID_COL, COL1, COL2, COL3, "headers", "mime_type", "provider", "playlist",
            "channel_identity", "replacement_logo")
    )
}
