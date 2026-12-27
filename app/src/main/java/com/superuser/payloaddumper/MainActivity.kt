package com.superuser.payloaddumper

import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView

    private val filePicker = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            showSelectedFile(uri)
        } else {
            statusText.text = "Koi file select nahi hui."
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 80, 48, 48)
            setBackgroundColor(Color.parseColor("#121212"))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val title = TextView(this).apply {
            text = "PayloadDumper"
            textSize = 26f
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, 12)
        }

        val subtitle = TextView(this).apply {
            text = "Starter build ready hai. File select karke test karein."
            textSize = 14f
            setTextColor(Color.parseColor("#B0B0B0"))
            setPadding(0, 0, 0, 48)
        }

        val selectBtn = Button(this).apply {
            text = "Select payload.bin / OTA.zip"
            setBackgroundColor(Color.parseColor("#00C853"))
            setTextColor(Color.BLACK)
            setOnClickListener {
                filePicker.launch(arrayOf("*/*"))
            }
        }

        statusText = TextView(this).apply {
            text = "Status: File ka intezaar hai..."
            textSize = 14f
            setTextColor(Color.parseColor("#E0E0E0"))
            setPadding(0, 48, 0, 0)
            gravity = Gravity.START
        }

        val logScroll = ScrollView(this).apply {
            addView(statusText)
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(selectBtn)
        root.addView(logScroll)

        setContentView(root)
    }

    private fun showSelectedFile(uri: Uri) {
        var fileName = "Unknown"
        var fileSizeBytes = 0L

        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (cursor.moveToFirst()) {
                if (nameIdx != -1) fileName = cursor.getString(nameIdx)
                if (sizeIdx != -1) fileSizeBytes = cursor.getLong(sizeIdx)
            }
        }

        val sizeMb = fileSizeBytes / (1024.0 * 1024.0)
        statusText.text = buildString {
            appendLine("File Selected Successfully:")
            appendLine("• Name: $fileName")
            appendLine("• Size: ${"%.2f".format(sizeMb)} MB")
            appendLine("• Next Step: Protobuf + decompression engine add karna baaki hai.")
        }
    }
}
