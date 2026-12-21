package com.phstudio.freetv.favorite

import android.Manifest
import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView.OnItemClickListener
import android.widget.AdapterView.OnItemLongClickListener
import android.widget.Button
import android.widget.ImageView
import android.widget.ListView
import android.widget.SimpleAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.phstudio.freetv.R
import com.phstudio.freetv.data.Csv
import com.phstudio.freetv.player.PlaybackMetadata
import com.phstudio.freetv.player.HTMLActivity
import com.phstudio.freetv.player.PlayerActivity
import com.phstudio.freetv.ui.ChannelImages
import com.phstudio.freetv.data.LogoRepository
import java.io.BufferedReader
import java.io.FileNotFoundException
import java.io.IOException
import java.io.InputStreamReader
import java.nio.charset.Charset


class FavoriteActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.layout_favorite)

        val db = Database(this, null)
        val userList: ArrayList<HashMap<String, Any>> = db.getData(this)
        val lv = findViewById<View>(R.id.lvFavorite) as ListView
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
                    userList[position]["headers"], userList[position]["mime_type"]), (userList[position]["replacement_logo"] as? String).orEmpty().ifBlank { logoUrl }, logoCycle, logoUrl)

                return view
            }
        }

        lv.adapter = adapter

        lv.onItemClickListener = OnItemClickListener { _, _, pos, _ ->
            userList.getOrNull(pos)?.let { getPos(it) }
        }

        lv.onItemLongClickListener =
            OnItemLongClickListener { _, _, pos, _ ->
                dialogDeleteRec(pos)
                true
            }
        val btExport = findViewById<Button>(R.id.btExport)
        btExport.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                dialogExportDb()
            }else{
                Toast.makeText(this, getString(R.string.notSupported), Toast.LENGTH_SHORT).show()
            }
        }

        val btImport = findViewById<Button>(R.id.btImport)
        btImport.setOnClickListener {
            dialogImportDb()
        }

        val btDelete = findViewById<Button>(R.id.btDelete)
        btDelete.setOnClickListener {
            dialogDeleteDb()
        }

        val tvFavoriteEmpty = findViewById<TextView>(R.id.tvFavoriteEmpty)
        if (adapter.isEmpty) {
            tvFavoriteEmpty.visibility = View.VISIBLE
        } else {
            tvFavoriteEmpty.visibility = View.GONE
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 1 && resultCode == RESULT_OK) {
            val hereUrl: Uri = data!!.data!!
            val inputStream = this@FavoriteActivity.contentResolver.openInputStream(hereUrl)
            val reader = BufferedReader(InputStreamReader(inputStream, Charset.forName("UTF-8")))
            try {
                reader.use { Csv.read(it.readText().removePrefix("\uFEFF")) }.forEach { item ->
                    if (item.size >= 4 && item.take(4) != listOf("id", "name", "logo", "url")) {
                        val db = Database(this, null)
                        db.writeToDb(item[1], item[2], item[3], PlaybackMetadata.decode(item.getOrNull(4)), item.getOrNull(5),
                            item.getOrNull(6), item.getOrNull(7), item.getOrNull(8), item.getOrNull(9))
                        db.close()
                    }
                }
            } catch (e: FileNotFoundException) {
                Toast.makeText(
                    this,
                    getString(R.string.error) + " " + e.toString(),
                    Toast.LENGTH_SHORT
                ).show()
            } catch (e: IOException) {
                Toast.makeText(
                    this,
                    getString(R.string.error) + " " + e.toString(),
                    Toast.LENGTH_SHORT
                ).show()
            }

            Toast.makeText(this, getString(R.string.okay), Toast.LENGTH_SHORT).show()
            restart()
        }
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

    private fun dialogExportDb() {
        val builder: android.app.AlertDialog.Builder = android.app.AlertDialog.Builder(this)
        builder.setTitle(getString(R.string.exportText))
        builder.setMessage(getString(R.string.really))
        builder.setPositiveButton(getString(R.string.yes)) { _, _ ->
            if (Build.VERSION.SDK_INT >= 33) {
                saveDb14()
            }else{
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    saveDb()
                }
            }
        }
        builder.setNegativeButton(
            getString(R.string.no)
        ) { dialog, _ -> dialog.cancel() }
        builder.show()
    }

    private fun dialogDeleteDb() {
        val builder: android.app.AlertDialog.Builder = android.app.AlertDialog.Builder(this)
        builder.setTitle(getString(R.string.deleteText))
        builder.setMessage(getString(R.string.really))
        builder.setPositiveButton(getString(R.string.yes)) { _, _ ->
            val db = Database(this, null)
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
        val headers = PlaybackMetadata.decode(item["headers"] as? String)
        val mimeType = item["mime_type"] as? String
        val provider = item["provider"] as? String

        if (url.contains("youtube") || url.contains("televizeseznam")) {
            val intent = Intent(this@FavoriteActivity, HTMLActivity::class.java)
            intent.putExtra("Url", url)
            startActivity(intent)
        }else{
            val intent = Intent(this@FavoriteActivity, PlayerActivity::class.java)
            intent.putExtra("Url", url)
            intent.putExtra("Name", name)
            PlaybackMetadata.put(intent, provider, headers, mimeType)
            startActivity(intent)
        }
    }

    @SuppressLint("Range")
    private fun getPos2(pos: Int) {
        val db = Database(this, null)
        val cursor = db.readFromDb()
        cursor!!.moveToPosition(pos)
        val id: String = cursor.getString(cursor.getColumnIndex(Database.ID_COL))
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

    private fun restart() {
        val intent = intent
        finish()
        startActivity(intent)
    }

    private fun saveDb14()
    {
        val export = Database(this@FavoriteActivity, null).exportDb14(this@FavoriteActivity)

        if (export) {
            Toast.makeText(this, getString(R.string.saveOkay), Toast.LENGTH_SHORT).show()
            restart()
        } else {
            Toast.makeText(this, getString(R.string.error), Toast.LENGTH_SHORT).show()
            restart()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, getString(R.string.permission_granted), Toast.LENGTH_SHORT).show()
        }
    }

    private fun isStoragePermissionGranted(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED
                ) {
                    true
                } else {
                    ActivityCompat.requestPermissions(
                        this,
                        arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
                        1
                    )
                    false
                }
        } else {
            true
        }
    }
    @RequiresApi(Build.VERSION_CODES.M)
    private fun saveDb() {
            if (isStoragePermissionGranted()) {
                val export = Database(this@FavoriteActivity, null).exportDb(this@FavoriteActivity)

                if (export) {
                    restart()
                } else {
                    Toast.makeText(this, getString(R.string.error), Toast.LENGTH_SHORT).show()
                    restart()
                }
            }
    }
}
