package com.phstudio.freetv.data

import android.database.sqlite.SQLiteDatabase
import java.io.BufferedWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal object CsvBackup {
    fun suggestedName(table: String, now: Date = Date()): String {
        val timestamp = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US).format(now)
        return "Database_FREETV_${table}_$timestamp.csv"
    }

    fun export(writer: BufferedWriter, db: SQLiteDatabase, table: String, columns: Array<String>) {
        db.query(table, columns, null, null, null, null, "id").use { cursor ->
            writer.write(columns.joinToString(","))
            writer.newLine()
            while (cursor.moveToNext()) {
                writer.write(Csv.row(columns.indices.map { cursor.getString(it).orEmpty() }))
                writer.newLine()
            }
        }
    }
}
