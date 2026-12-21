package com.phstudio.freetv.data

import android.database.sqlite.SQLiteDatabase

/** Both helpers open the same file and must always use the same schema version. */
object DatabaseSchema {
    const val VERSION = 5

    fun ensure(db: SQLiteDatabase) {
        for (table in listOf("Favorite", "Custom")) {
            db.execSQL("CREATE TABLE IF NOT EXISTS $table (id INTEGER PRIMARY KEY, name TEXT, logo TEXT, url TEXT)")
        }
        val columns = mutableSetOf<String>()
        db.rawQuery("PRAGMA table_info(Favorite)", null).use { cursor ->
            while (cursor.moveToNext()) columns.add(cursor.getString(cursor.getColumnIndexOrThrow("name")))
        }
        if ("headers" !in columns) db.execSQL("ALTER TABLE Favorite ADD COLUMN headers TEXT NOT NULL DEFAULT '{}'")
        if ("mime_type" !in columns) db.execSQL("ALTER TABLE Favorite ADD COLUMN mime_type TEXT NOT NULL DEFAULT ''")
        for (column in listOf("provider", "playlist", "channel_identity", "replacement_logo")) {
            if (column !in columns) db.execSQL("ALTER TABLE Favorite ADD COLUMN $column TEXT")
        }
        db.execSQL("""CREATE TABLE IF NOT EXISTS CatalogChannel (
            provider TEXT NOT NULL, identity TEXT NOT NULL, tvg_id TEXT NOT NULL,
            PRIMARY KEY(provider, identity))""")
        db.execSQL("""CREATE TABLE IF NOT EXISTS PlaylistEntry (
            provider TEXT NOT NULL, playlist TEXT NOT NULL, position INTEGER NOT NULL,
            identity TEXT NOT NULL, occurrence INTEGER NOT NULL, variant TEXT NOT NULL,
            name TEXT NOT NULL, stream_url TEXT NOT NULL, headers TEXT NOT NULL, mime_type TEXT NOT NULL,
            logo_url TEXT NOT NULL, previous_logo TEXT NOT NULL,
            PRIMARY KEY(provider, playlist, position))""")
        db.execSQL("CREATE INDEX IF NOT EXISTS playlist_identity ON PlaylistEntry(provider, playlist, identity)")
        db.execSQL("""CREATE TABLE IF NOT EXISTS LogoAsset (
            url TEXT PRIMARY KEY, filename TEXT, status TEXT NOT NULL, byte_size INTEGER NOT NULL DEFAULT 0,
            last_attempt INTEGER, last_result INTEGER, error TEXT)""")
    }
}
