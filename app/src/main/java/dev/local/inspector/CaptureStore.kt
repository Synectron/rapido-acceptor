package dev.local.inspector

import android.content.Context
import java.io.File

object CaptureStore {
    const val LIMIT = 100

    private fun prefs(c: Context) = c.getSharedPreferences("capture", Context.MODE_PRIVATE)
    fun file(c: Context) = File(c.filesDir, "snapshots.txt")
    fun count(c: Context) = prefs(c).getInt("count", 0)
    fun isOn(c: Context) = prefs(c).getBoolean("on", false)
    fun setOn(c: Context, on: Boolean) = prefs(c).edit().putBoolean("on", on).apply()

    fun add(c: Context, snapshot: String) {
        val n = count(c) + 1
        file(c).appendText("=== snapshot $n at ${System.currentTimeMillis()} ===\n$snapshot\n")
        prefs(c).edit().putInt("count", n).putBoolean("on", n < LIMIT).apply()
    }

    fun clear(c: Context) {
        file(c).delete()
        prefs(c).edit().putInt("count", 0).apply()
    }
}
