package com.phstudio.freetv.custom

import android.app.Dialog
import android.content.ActivityNotFoundException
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
import androidx.activity.result.contract.ActivityResultContracts.GetContent
import com.phstudio.freetv.R
import com.phstudio.freetv.data.LogoRepository
import com.phstudio.freetv.player.openChannel
import com.phstudio.freetv.ui.ChannelImages
import com.phstudio.freetv.ui.EdgeToEdgeActivity
import com.phstudio.freetv.ui.registerBackupExport
import com.phstudio.freetv.ui.runStorageAction
import java.io.IOException
import java.io.InputStreamReader

class CustomActivity : EdgeToEdgeActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.layout_custom)

        loadChannels()
    }

    private fun loadChannels() {
        runStorageAction({ DatabaseHelper(applicationContext, null).use { it.getData() } }, ::showChannels)
    }

    private fun showChannels(userList: List<Map<String, String>>) {
        val lv = findViewById<View>(R.id.lvCustom) as ListView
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
            userList.getOrNull(pos)?.let { playChannel(it) }
        }

        lv.onItemLongClickListener =
            OnItemLongClickListener { _, _, pos, _ ->
                showCustomDialog(userList[pos])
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

    private val exportBackup = registerBackupExport(DatabaseHelper.TABLE_NAME) { writer ->
        DatabaseHelper(applicationContext, null).use { it.exportDb(writer) }
    }

    private val importBackup = registerForActivityResult(GetContent()) { uri ->
        if (uri == null) return@registerForActivityResult
        runStorageAction({
            val stream = contentResolver.openInputStream(uri) ?: throw IOException("Missing backup")
            InputStreamReader(stream, Charsets.UTF_8.newDecoder()).use { reader ->
                DatabaseHelper(applicationContext, null).use { it.importCsv(reader) }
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
                DatabaseHelper(applicationContext, null).use { it.deleteAllRec() }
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
                DatabaseHelper(applicationContext, null).use { it.deleteRec(id) }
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

        openChannel(name, url)
    }

    private fun showCustomDialog(item: Map<String, String>? = null) {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.dialog_custom)
        dialog.window?.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT)
        val name = dialog.findViewById<EditText>(R.id.etName)
        val logo = dialog.findViewById<EditText>(R.id.etLogo)
        val link = dialog.findViewById<EditText>(R.id.etLink)
        val id = item?.getValue("id")
        if (item != null && id != null) {
            name.setText(item["name"])
            logo.setText(item["logo"])
            link.setText(item["url"])
            dialog.findViewById<Button>(R.id.btDelete).apply {
                visibility = View.VISIBLE
                setOnClickListener {
                    dialog.dismiss()
                    dialogDeleteRec(id)
                }
            }
        }
        dialog.findViewById<Button>(R.id.btOkay).setOnClickListener {
            val title = name.text.toString()
            val logoUrl = logo.text.toString()
            val url = link.text.toString()
            dialog.dismiss()
            runStorageAction({
                DatabaseHelper(applicationContext, null).use { db ->
                    if (id == null) db.writeToDb(title, logoUrl, url)
                    else db.editToDb(title, logoUrl, url, id.toInt())
                }
            }) { loadChannels() }
        }
        dialog.show()
    }
}
