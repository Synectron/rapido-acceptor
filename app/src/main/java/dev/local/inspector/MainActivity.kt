package dev.local.inspector

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }
        status = TextView(this).apply { textSize = 18f }
        layout.addView(status)
        button(layout, "1. Open Accessibility settings") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        button(layout, "2. Start capture") { CaptureStore.setOn(this, true); refresh() }
        button(layout, "3. Stop capture") { CaptureStore.setOn(this, false); refresh() }
        button(layout, "4. Save to file") { save() }
        button(layout, "Delete captures") {
            CaptureStore.setOn(this, false); CaptureStore.clear(this); refresh()
        }
        setContentView(layout)
    }

    private fun button(parent: LinearLayout, label: String, action: () -> Unit) {
        parent.addView(Button(this).apply { text = label; setOnClickListener { action() } })
    }

    override fun onResume() { super.onResume(); refresh() }

    private fun refresh() {
        val state = if (CaptureStore.isOn(this)) "ON" else "OFF"
        status.text = "Capture: $state\nSnapshots: ${CaptureStore.count(this)} / ${CaptureStore.LIMIT}"
    }

    private fun save() {
        if (!CaptureStore.file(this).exists()) {
            Toast.makeText(this, "Nothing captured yet", Toast.LENGTH_SHORT).show()
            return
        }
        startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "text/plain"
            putExtra(Intent.EXTRA_TITLE, "rapido-snapshots.txt")
        }, 1)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val uri = data?.data ?: return
        if (requestCode != 1 || resultCode != RESULT_OK) return
        val ok = runCatching {
            contentResolver.openOutputStream(uri)!!.use { out ->
                CaptureStore.file(this).inputStream().use { it.copyTo(out) }
            }
        }.isSuccess
        Toast.makeText(this, if (ok) "Saved" else "Save failed", Toast.LENGTH_SHORT).show()
    }
}
