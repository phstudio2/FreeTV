package com.phstudio.freetv.data

import android.database.sqlite.SQLiteDatabase

/** Both helpers open the same file and must always use the same schema version. */
object DatabaseSchema {
    const val VERSION = 4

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
    }
}
