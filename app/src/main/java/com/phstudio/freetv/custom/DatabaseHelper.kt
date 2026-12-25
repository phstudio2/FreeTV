package com.phstudio.freetv.custom

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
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

    @SuppressLint("Recycle", "Range", "DiscouragedApi")
    fun getData(context: Context): ArrayList<HashMap<String, Any>> {
        val db = this.writableDatabase
        val userList: ArrayList<HashMap<String, Any>> = ArrayList()
        val cursor = db.rawQuery("SELECT name, logo, url FROM $TABLE_NAME", null)

        while (cursor.moveToNext()) {
            val user: HashMap<String, Any> = HashMap()
            user["name"] = cursor.getString(cursor.getColumnIndex(COL1))
            user["logo"] = cursor.getString(cursor.getColumnIndex(COL2))
            user["url"] = cursor.getString(cursor.getColumnIndex(COL3))
            userList.add(user)
        }
        cursor.close()
        db.close()
        return userList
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
        db.insert(TABLE_NAME, null, values)
        db.close()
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
        db.close()
    }

    fun readFromDb(): Cursor? {
        val db = this.readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_NAME", null)
    }

    fun getSum(): Int {
        val countQuery = "SELECT  * FROM $TABLE_NAME"
        val db = this.readableDatabase
        val cursor = db.rawQuery(countQuery, null)
        val count = cursor.count
        cursor.close()
        db.close()
        return count
    }

    fun deleteRec(id: String): Int {
        val db = this.writableDatabase
        return db.delete(TABLE_NAME, "ID = ?", arrayOf(id))
    }

    fun deleteAllRec() {
        val db = this.writableDatabase
        db.delete(TABLE_NAME, null, null)
        db.close()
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
