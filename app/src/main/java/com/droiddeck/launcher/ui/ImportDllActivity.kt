package com.droiddeck.launcher.ui

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import com.droiddeck.launcher.gpu.Lossless
import java.io.File

class ImportDllActivity : ComponentActivity() {
    private val picker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) {
            Toast.makeText(applicationContext, "No file received", Toast.LENGTH_LONG).show()
        } else {
            val status = runCatching {
                val temp = File(cacheDir, "Lossless.dll.pick")
                try {
                    contentResolver.openInputStream(uri)!!.use { input ->
                        temp.outputStream().use { output -> input.copyTo(output) }
                    }
                    Lossless.import(this, temp)
                } finally {
                    temp.delete()
                }
            }.getOrDefault(-99)
            Toast.makeText(applicationContext, Lossless.importMessage(this, status), Toast.LENGTH_LONG).show()
        }
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            runCatching { picker.launch(arrayOf("*/*")) }.onFailure {
                Toast.makeText(applicationContext, "Picker error: ${it.message}", Toast.LENGTH_LONG).show()
                finish()
            }
        }
    }
}
