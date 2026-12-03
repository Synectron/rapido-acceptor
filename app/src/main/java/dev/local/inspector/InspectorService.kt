package dev.local.inspector

import android.accessibilityservice.AccessibilityService
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

/** Read-only: this service performs no clicks or gestures. */
class InspectorService : AccessibilityService() {
    private val target = "com.rapido.rider"
    private val handler = Handler(Looper.getMainLooper())
    private var pending = false
    private var last = ""

    private val capture = Runnable {
        pending = false
        if (!CaptureStore.isOn(this)) return@Runnable
        val out = StringBuilder()
        // All windows, in case the offer is drawn as a separate popup.
        for (window in windows) {
            val root = window.root ?: continue
            if (root.packageName?.toString() != target) continue
            out.append("window type=${window.type} layer=${window.layer}\n")
            dump(root, 0, out)
        }
        val snapshot = out.toString()
        if (snapshot.isNotEmpty() && snapshot != last) {
            last = snapshot
            CaptureStore.add(this, snapshot)
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        // Don't restart the timer, or a ticking countdown would delay capture forever.
        if (!pending && CaptureStore.isOn(this)) {
            pending = true
            handler.postDelayed(capture, 400)
        }
    }

    private fun dump(node: AccessibilityNodeInfo, depth: Int, out: StringBuilder) {
        if (depth > 40 || out.length > 100_000) return
        val bounds = Rect().also { node.getBoundsInScreen(it) }
        out.append("  ".repeat(depth + 1))
            .append(node.className)
            .append(" id=").append(node.viewIdResourceName)
            .append(" text=").append(clean(node.text))
            .append(" desc=").append(clean(node.contentDescription))
            .append(" clickable=").append(node.isClickable)
            .append(" enabled=").append(node.isEnabled)
            .append(" visible=").append(node.isVisibleToUser)
            .append(" bounds=").append(bounds.toShortString())
            .append('\n')
        for (i in 0 until node.childCount) {
            node.getChild(i)?.let { dump(it, depth + 1, out) }
        }
    }

    private fun clean(value: CharSequence?) =
        value?.let { "\"" + Redactor.redact(it.toString()).replace("\n", " ") + "\"" } ?: "-"

    override fun onInterrupt() {}

    override fun onDestroy() {
        handler.removeCallbacks(capture)
        super.onDestroy()
    }
}
