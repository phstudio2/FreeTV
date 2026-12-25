package com.phstudio.freetv.favorite

import android.content.ActivityNotFoundException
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
import androidx.activity.result.contract.ActivityResultContracts.GetContent
import com.phstudio.freetv.R
import com.phstudio.freetv.data.LogoRepository
import com.phstudio.freetv.player.PlaybackMetadata
import com.phstudio.freetv.player.openChannel
import com.phstudio.freetv.ui.ChannelImages
import com.phstudio.freetv.ui.EdgeToEdgeActivity
import com.phstudio.freetv.ui.registerBackupExport
import com.phstudio.freetv.ui.runStorageAction
import java.io.IOException
import java.io.InputStreamReader


class FavoriteActivity : EdgeToEdgeActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.layout_favorite)

        loadChannels()
    }

    private fun loadChannels() {
        runStorageAction({ Database(applicationContext, null).use { it.getData() } }, ::showChannels)
    }

    private fun showChannels(userList: List<Map<String, String>>) {
        val lv = findViewById<View>(R.id.lvFavorite) as ListView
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
                    userList[position]["headers"], userList[position]["mime_type"]), (userList[position]["replacement_logo"]).orEmpty().ifBlank { logoUrl }, logoCycle, logoUrl)

                return view
            }
        }

        lv.adapter = adapter

        lv.onItemClickListener = OnItemClickListener { _, _, pos, _ ->
            userList.getOrNull(pos)?.let { playChannel(it) }
        }

        lv.onItemLongClickListener =
            OnItemLongClickListener { _, _, pos, _ ->
                dialogDeleteRec(userList[pos].getValue("id"))
                true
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

        val tvFavoriteEmpty = findViewById<TextView>(R.id.tvFavoriteEmpty)
        if (adapter.isEmpty) {
            tvFavoriteEmpty.visibility = View.VISIBLE
        } else {
            tvFavoriteEmpty.visibility = View.GONE
        }
    }

    private val exportBackup = registerBackupExport(Database.TABLE_NAME) { writer ->
        Database(applicationContext, null).use { it.exportDb(writer) }
    }

    private val importBackup = registerForActivityResult(GetContent()) { uri ->
        if (uri == null) return@registerForActivityResult
        runStorageAction({
            val stream = contentResolver.openInputStream(uri) ?: throw IOException("Missing backup")
            InputStreamReader(stream, Charsets.UTF_8.newDecoder()).use { reader ->
                Database(applicationContext, null).use { it.importCsv(reader) }
            }
        }) {
            Toast.makeText(this, R.string.okay, Toast.LENGTH_SHORT).show()
            loadChannels()
        }
    }

    private fun dialogImportDb() {
        val builder: android.app.AlertDialog.Builder = android.app.AlertDialog.Builder(this)
        builder.setTitle(getString(R.string.importText))
        builder.setMessage(getString(R.string.really))
        builder.setPositiveButton(getString(R.string.yes)) { _, _ ->
            try {
                importBackup.launch("*/*")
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

    private fun dialogDeleteDb() {
        val builder: android.app.AlertDialog.Builder = android.app.AlertDialog.Builder(this)
        builder.setTitle(getString(R.string.deleteText))
        builder.setMessage(getString(R.string.really))
        builder.setPositiveButton(getString(R.string.yes)) { _, _ ->
            runStorageAction({
                Database(applicationContext, null).use { it.deleteAllRec() }
            }) { loadChannels() }
        }
        builder.setNegativeButton(
            getString(R.string.no)
        ) { dialog, _ -> dialog.cancel() }
        builder.show()
    }

    private fun dialogDeleteRec(id: String) {
        val builder: android.app.AlertDialog.Builder = android.app.AlertDialog.Builder(this)
        builder.setTitle(getString(R.string.deleteRec))
        builder.setMessage(getString(R.string.really))
        builder.setPositiveButton(getString(R.string.yes)) { _, _ ->
            runStorageAction({
                Database(applicationContext, null).use { it.deleteRec(id) }
            }) {
                Toast.makeText(this, getString(R.string.record) + id + getString(R.string.wasDeleted), Toast.LENGTH_SHORT).show()
                loadChannels()
            }
        }
        builder.setNegativeButton(
            getString(R.string.no)
        ) { dialog, _ -> dialog.cancel() }
        builder.show()
    }

    private fun playChannel(item: Map<String, String>) {
        val url = item["url"].toString()
        val name = item["name"].toString()
        val headers = PlaybackMetadata.decode(item["headers"])
        val mimeType = item["mime_type"]
        val provider = item["provider"]

        openChannel(name, url, provider, headers, mimeType)
    }
}
