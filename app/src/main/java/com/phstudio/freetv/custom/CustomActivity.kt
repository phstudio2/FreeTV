package com.phstudio.freetv.custom

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.AdapterView.OnItemClickListener
import android.widget.AdapterView.OnItemLongClickListener
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ListView
import android.widget.SimpleAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.phstudio.freetv.R
import com.phstudio.freetv.data.LogoRepository
import com.phstudio.freetv.player.HTMLActivity
import com.phstudio.freetv.player.PlayerActivity
import com.phstudio.freetv.ui.ChannelImages
import com.phstudio.freetv.ui.registerBackupExport
import com.phstudio.freetv.ui.runBackupAction
import java.io.IOException
import java.io.InputStreamReader

class CustomActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.layout_custom)

        val db = DatabaseHelper(this, null)
        val userList: ArrayList<HashMap<String, Any>> = db.getData(this)
        val lv = findViewById<View>(R.id.lvCustom) as ListView
        db.close()
        val logoCycle = LogoRepository.newCycle()
        val adapter: SimpleAdapter = object : SimpleAdapter(
            this,
            userList,
            R.layout.list_favorite,
            arrayOf("name"),
            intArrayOf(R.id.tvFavorite)
        ) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent)
                val imageView = view.findViewById<ImageView>(R.id.ivFavorite)
                val logoUrl = userList[position]["logo"].toString()

                ChannelImages.load(imageView, listOf(userList[position]["name"], userList[position]["url"],
                    userList[position]["headers"], userList[position]["mime_type"]), logoUrl, logoCycle)

                return view
            }
        }

        lv.adapter = adapter

        lv.onItemClickListener = OnItemClickListener { _, _, pos, _ ->
            userList.getOrNull(pos)?.let { getPos(it) }
        }

        lv.onItemLongClickListener =
            OnItemLongClickListener { _, _, pos, _ ->
                getPos3(pos)
                true
            }


        val btAdd = findViewById<Button>(R.id.btAdd)
        btAdd.setOnClickListener {
            showCustomDialog()
        }

        findViewById<Button>(R.id.btExport).setOnClickListener { exportBackup() }

        val btImport = findViewById<Button>(R.id.btImport)
        btImport.setOnClickListener {
            dialogImportDb()
        }

        val btDelete = findViewById<Button>(R.id.btDelete)
        btDelete.setOnClickListener {
            dialogDeleteDb()
        }

        val tvFavoriteEmpty = findViewById<TextView>(R.id.tvCustomEmpty)
        val ivCustom = findViewById<ImageView>(R.id.ivCustom)

        if (adapter.isEmpty) {
            tvFavoriteEmpty.visibility = View.VISIBLE
            ivCustom.visibility = View.VISIBLE
        } else {
            tvFavoriteEmpty.visibility = View.GONE
            ivCustom.visibility = View.GONE
        }

        tvFavoriteEmpty.setOnClickListener {
            showCustomDialog()
        }
        ivCustom.setOnClickListener {
            showCustomDialog()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode != 1 || resultCode != RESULT_OK) return
        val uri = data?.data
        if (uri == null) {
            Toast.makeText(this, R.string.error, Toast.LENGTH_LONG).show()
            return
        }
        runBackupAction({
            val stream = contentResolver.openInputStream(uri) ?: throw IOException("Missing backup")
            InputStreamReader(stream, Charsets.UTF_8.newDecoder()).use { reader ->
                DatabaseHelper(applicationContext, null).use { it.importCsv(reader) }
            }
        }) {
            Toast.makeText(this, R.string.okay, Toast.LENGTH_SHORT).show()
            restart()
        }
    }

    private fun showCustomDialog() {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.dialog_custom)
        val window = dialog.window
        val layoutParams = window?.attributes
        layoutParams?.width = WindowManager.LayoutParams.MATCH_PARENT
        window?.attributes = layoutParams

        val btOkay = dialog.findViewById<Button>(R.id.btOkay)

        val etName = dialog.findViewById<EditText>(R.id.etName)
        val etLogo = dialog.findViewById<EditText>(R.id.etLogo)
        val etLink = dialog.findViewById<EditText>(R.id.etLink)

        btOkay.setOnClickListener {
            val name = etName.text.toString()
            val logo = etLogo.text.toString()
            val url = etLink.text.toString()
            val db = DatabaseHelper(this, null)
            db.writeToDb(name, logo, url)
            db.close()
            dialog.dismiss()
            restart()
        }

        dialog.show()
    }

    private fun dialogImportDb() {
        val builder: android.app.AlertDialog.Builder = android.app.AlertDialog.Builder(this)
        builder.setTitle(getString(R.string.importText))
        builder.setMessage(getString(R.string.really))
        builder.setPositiveButton(getString(R.string.yes)) { _, _ ->
            val fileIntent = Intent(Intent.ACTION_GET_CONTENT)
            fileIntent.type = "*/*"
            try {
                startActivityForResult(fileIntent, 1)
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(
                    this,
                    getString(R.string.error) + " " + e.toString(),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
        builder.setNegativeButton(
            getString(R.string.no)
        ) { dialog, _ -> dialog.cancel() }
        builder.show()
    }

    private val exportBackup = registerBackupExport(DatabaseHelper.TABLE_NAME) { writer ->
        DatabaseHelper(applicationContext, null).use { it.exportDb(writer) }
    }

    private fun dialogDeleteDb() {
        val builder: android.app.AlertDialog.Builder = android.app.AlertDialog.Builder(this)
        builder.setTitle(getString(R.string.deleteText))
        builder.setMessage(getString(R.string.really))
        builder.setPositiveButton(getString(R.string.yes)) { _, _ ->
            val db = DatabaseHelper(this, null)
            db.deleteAllRec()
            db.close()
            restart()
        }
        builder.setNegativeButton(
            getString(R.string.no)
        ) { dialog, _ -> dialog.cancel() }
        builder.show()
    }

    private fun dialogDeleteRec(pos: Int) {
        val builder: android.app.AlertDialog.Builder = android.app.AlertDialog.Builder(this)
        builder.setTitle(getString(R.string.deleteRec))
        builder.setMessage(getString(R.string.really))
        builder.setPositiveButton(getString(R.string.yes)) { _, _ ->
            getPos2(pos)
        }
        builder.setNegativeButton(
            getString(R.string.no)
        ) { dialog, _ -> dialog.cancel() }
        builder.show()
    }

    private fun getPos(item: Map<String, Any>) {
        val url = item["url"].toString()
        val name = item["name"].toString()

        if (url.contains("youtube") || url.contains("televizeseznam")) {
            val intent = Intent(this@CustomActivity, HTMLActivity::class.java)
            intent.putExtra("Url", url)
            startActivity(intent)
        } else {
            val intent = Intent(this@CustomActivity, PlayerActivity::class.java)
            intent.putExtra("Url", url)
            intent.putExtra("Name", name)

            startActivity(intent)
        }
    }

    @SuppressLint("Range")
    private fun getPos2(pos: Int) {
        val db = DatabaseHelper(this, null)
        val cursor = db.readFromDb()
        cursor!!.moveToPosition(pos)
        val id: String = cursor.getString(cursor.getColumnIndex(DatabaseHelper.ID_COL))
        cursor.close()
        db.deleteRec(id)
        Toast.makeText(
            this,
            getString(R.string.record) + id + getString(R.string.wasDeleted),
            Toast.LENGTH_SHORT
        ).show()
        db.close()
        restart()
    }

    @SuppressLint("Range")
    private fun getPos3(pos: Int) {
        val db = DatabaseHelper(this, null)
        val cursor = db.readFromDb()
        cursor!!.moveToPosition(pos)
        val id: Int = cursor.getInt(cursor.getColumnIndex(DatabaseHelper.ID_COL))
        var name: String = cursor.getString(cursor.getColumnIndex(DatabaseHelper.COL1))
        var logo: String = cursor.getString(cursor.getColumnIndex(DatabaseHelper.COL2))
        var url: String = cursor.getString(cursor.getColumnIndex(DatabaseHelper.COL3))
        cursor.close()
        db.close()

        val dialog = Dialog(this)
        dialog.setContentView(R.layout.dialog_custom)
        val window = dialog.window
        val layoutParams = window?.attributes
        layoutParams?.width = WindowManager.LayoutParams.MATCH_PARENT
        window?.attributes = layoutParams

        val btDelete = dialog.findViewById<Button>(R.id.btDelete)
        btDelete.visibility = View.VISIBLE

        val btOkay = dialog.findViewById<Button>(R.id.btOkay)

        val etName = dialog.findViewById<EditText>(R.id.etName)
        val etLogo = dialog.findViewById<EditText>(R.id.etLogo)
        val etLink = dialog.findViewById<EditText>(R.id.etLink)

        etName.setText(name)
        etLogo.setText(logo)
        etLink.setText(url)

        btOkay.setOnClickListener {
            name = etName.text.toString()
            logo = etLogo.text.toString()
            url = etLink.text.toString()

            db.editToDb(name, logo, url, id)

            db.close()
            dialog.dismiss()
            restart()
        }

        btDelete.setOnClickListener {
            db.close()
            dialog.dismiss()
            dialogDeleteRec(pos)
        }

        dialog.show()
    }

    private fun restart() {
        val intent = intent
        finish()
        startActivity(intent)
    }
}
