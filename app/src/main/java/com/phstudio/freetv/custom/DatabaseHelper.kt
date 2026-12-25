package com.phstudio.freetv.custom

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.core.database.sqlite.transaction
import com.phstudio.freetv.data.Csv
import com.phstudio.freetv.data.CsvBackup
import com.phstudio.freetv.data.DatabaseSchema
import java.io.BufferedWriter
import java.io.Reader

class DatabaseHelper(context: Context, factory: SQLiteDatabase.CursorFactory?) :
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
        const val TABLE_NAME = "Custom"
        const val ID_COL = "id"
        const val COL1 = "name"
        const val COL2 = "logo"
        const val COL3 = "url"
    }

    override fun onCreate(db: SQLiteDatabase) {
        DatabaseSchema.ensure(db)
    }

    fun getData(): List<Map<String, String>> {
        val columns = arrayOf("id", "name", "logo", "url")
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
    ) {
        val values = ContentValues()
        values.put(COL1, name)
        values.put(COL2, logo)
        values.put(COL3, url)

        val db = this.writableDatabase
        db.insertOrThrow(TABLE_NAME, null, values)
    }

    fun editToDb(
        name: String,
        logo: String,
        url: String,
        id: Int
    ) {
        val values = ContentValues().apply {
            put(ID_COL, id)
            put(COL1, name)
            put(COL2, logo)
            put(COL3, url)
        }

        val db = this.writableDatabase
        val selection = "$ID_COL = ?"
        val selectionArgs = arrayOf(id.toString())

        db.update(TABLE_NAME, values, selection, selectionArgs)
    }

    fun deleteRec(id: String): Int {
        val db = this.writableDatabase
        return db.delete(TABLE_NAME, "ID = ?", arrayOf(id))
    }

    fun deleteAllRec() {
        val db = this.writableDatabase
        db.delete(TABLE_NAME, null, null)
    }

    fun importCsv(reader: Reader) {
        writableDatabase.transaction {
            Csv.readCustom(reader) { name, logo, url ->
                insertOrThrow(TABLE_NAME, null, ContentValues().apply {
                    put(COL1, name)
                    put(COL2, logo)
                    put(COL3, url)
                })
            }
        }
    }

    fun exportDb(writer: BufferedWriter) = CsvBackup.export(
        writer, readableDatabase, TABLE_NAME, arrayOf(ID_COL, COL1, COL2, COL3)
    )
}
