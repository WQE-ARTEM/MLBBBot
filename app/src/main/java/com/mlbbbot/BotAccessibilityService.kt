package com.mlbbbot

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent

class BotAccessibilityService : AccessibilityService() {
    companion object {
        @Volatile var instance: BotAccessibilityService? = null
        @Volatile var ok = 0
        @Volatile var fail = 0
    }

    override fun onServiceConnected() { instance = this }
    override fun onUnbind(intent: android.content.Intent?): Boolean { instance = null; return super.onUnbind(intent) }
    override fun onAccessibilityEvent(e: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    /** Один жест из нескольких одновременных штрихов (мультитач). */
    fun gesture(strokes: List<GestureDescription.StrokeDescription>) {
        val b = GestureDescription.Builder()
        strokes.forEach { b.addStroke(it) }
        dispatchGesture(b.build(), object : GestureResultCallback() {
            override fun onCompleted(g: GestureDescription?) { ok++ }
            override fun onCancelled(g: GestureDescription?) { fail++ }
        }, null)
    }

    fun tapStroke(x: Float, y: Float, delay: Long = 0, dur: Long = 60): GestureDescription.StrokeDescription {
        val p = Path().apply { moveTo(x, y) }
        return GestureDescription.StrokeDescription(p, delay, dur)
    }

    fun dragStroke(x1: Float, y1: Float, x2: Float, y2: Float, delay: Long, dur: Long): GestureDescription.StrokeDescription {
        val p = Path().apply { moveTo(x1, y1); lineTo(x2, y2) }
        return GestureDescription.StrokeDescription(p, delay, dur)
    }
}
