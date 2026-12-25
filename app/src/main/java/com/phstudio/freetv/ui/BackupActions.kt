package com.phstudio.freetv.ui

import android.app.Activity
import android.content.ActivityNotFoundException
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import com.phstudio.freetv.R
import com.phstudio.freetv.data.CsvBackup
import java.io.BufferedWriter
import java.io.IOException
import java.util.concurrent.Executors

private val storageWorker = Executors.newSingleThreadExecutor()

internal fun <T> Activity.runStorageAction(action: () -> T, onSuccess: (T) -> Unit) {
    storageWorker.execute {
        val result = try {
            action()
        } catch (_: Exception) {
            runOnUiThread {
                if (!isFinishing && !isDestroyed) {
                    Toast.makeText(this, R.string.error, Toast.LENGTH_LONG).show()
                }
            }
            return@execute
        }
        runOnUiThread {
            if (!isFinishing && !isDestroyed) onSuccess(result)
        }
    }
}

internal fun ComponentActivity.registerBackupExport(
    table: String,
    export: (BufferedWriter) -> Unit
): () -> Unit {
    val picker = registerForActivityResult(CreateDocument("text/csv")) { uri ->
        if (uri == null) return@registerForActivityResult
        runStorageAction({
            val stream = contentResolver.openOutputStream(uri, "wt") ?: throw IOException("Cannot open backup")
            stream.bufferedWriter(Charsets.UTF_8).use(export)
        }) {
            Toast.makeText(this, R.string.export_complete, Toast.LENGTH_SHORT).show()
        }
    }
    return {
        try {
            picker.launch(CsvBackup.suggestedName(table))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.notSupported, Toast.LENGTH_SHORT).show()
        }
    }
}
