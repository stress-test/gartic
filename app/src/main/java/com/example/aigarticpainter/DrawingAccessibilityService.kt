package com.example.aigarticpainter

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent

class DrawingAccessibilityService : AccessibilityService() {
    companion object {
        @Volatile var instance: DrawingAccessibilityService? = null
        @Volatile private var stopRequested = false
        fun stopDrawing() { stopRequested = true }
    }
    private val handler = Handler(Looper.getMainLooper())
    override fun onServiceConnected() { super.onServiceConnected(); instance = this }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() { stopRequested = true }
    override fun onDestroy() { instance = null; super.onDestroy() }

    fun draw(segments: List<Segment>, left: Int, top: Int, width: Int, height: Int, onDone: () -> Unit) {
        stopRequested = false
        var index = 0
        fun next() {
            if (stopRequested || index >= segments.size) { onDone(); return }
            val seg = segments[index++]
            val path = Path()
            val first = seg.points.first()
            path.moveTo(left + first.first * width, top + first.second * height)
            seg.points.drop(1).forEach { path.lineTo(left + it.first * width, top + it.second * height) }
            val gesture = GestureDescription.Builder()
                .addStroke(GestureDescription.StrokeDescription(path, 0, 70))
                .build()
            val accepted = dispatchGesture(gesture, object : GestureResultCallback() {
                override fun onCompleted(gestureDescription: GestureDescription?) { handler.post { next() } }
                override fun onCancelled(gestureDescription: GestureDescription?) { handler.post { next() } }
            }, null)
            if (!accepted) handler.postDelayed({ next() }, 100)
        }
        next()
    }
}
