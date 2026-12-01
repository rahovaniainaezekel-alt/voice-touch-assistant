package com.example.touchassistant

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast

class TouchAccessibilityService : AccessibilityService() {

    companion object {
        var instance: TouchAccessibilityService? = null
            private set
        var isServiceRunning: Boolean = false
            private set
    }

    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        isServiceRunning = true
        Log.d("TouchAccessibility", "Accessibility Service Connected")
        showToast("Touch Assistant efa mandeha!")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Listening to events if needed for auto-triggers
    }

    override fun onInterrupt() {
        Log.d("TouchAccessibility", "Service Interrupted")
    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null
        isServiceRunning = false
    }

    /**
     * Kitiho amin'ny toerana voatondro (X sy Y)
     */
    fun clickAt(x: Float, y: Float, durationMs: Long = 50L) {
        val clickPath = Path().apply {
            moveTo(x, y)
        }
        val stroke = GestureDescription.StrokeDescription(clickPath, 0, durationMs)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()

        dispatchGesture(gesture, object : GestureResultCallback() {
            override fun onCompleted(gestureDescription: GestureDescription?) {
                super.onCompleted(gestureDescription)
                Log.d("TouchAccessibility", "Click completed at ($x, $y)")
            }

            override fun onCancelled(gestureDescription: GestureDescription?) {
                super.onCancelled(gestureDescription)
                Log.w("TouchAccessibility", "Click cancelled at ($x, $y)")
            }
        }, null)
    }

    /**
     * Manakisaka eo amin'ny écran (Swipe)
     */
    fun swipe(startX: Float, startY: Float, endX: Float, endY: Float, durationMs: Long = 300L) {
        val swipePath = Path().apply {
            moveTo(startX, startY)
            lineTo(endX, endY)
        }
        val stroke = GestureDescription.StrokeDescription(swipePath, 0, durationMs)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()

        dispatchGesture(gesture, null, null)
    }

    /**
     * Mitady soratra eo amin'ny écran ka mikitika azy
     */
    fun findAndClickByText(targetText: String): Boolean {
        val root = rootInActiveWindow ?: return false
        val nodes = root.findAccessibilityNodeInfosByText(targetText)

        if (nodes.isNullOrEmpty()) {
            showToast("Tsy hita ny soratra: \"$targetText\"")
            return false
        }

        for (node in nodes) {
            if (node.isClickable) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                showToast("Nokitihina ny: \"$targetText\"")
                return true
            } else {
                // Raha ilay ray (parent) no azo kitihina
                var parent = node.parent
                while (parent != null) {
                    if (parent.isClickable) {
                        parent.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                        showToast("Nokitihina ny: \"$targetText\"")
                        return true
                    }
                    parent = parent.parent
                }
                // Raha tsy azo kitihina mivantana dia kitiho amin'ny toerana misy azy (coordinates)
                val bounds = Rect()
                node.getBoundsInScreen(bounds)
                clickAt(bounds.centerX().toFloat(), bounds.centerY().toFloat())
                showToast("Nokitihina tamin'ny toerana ny: \"$targetText\"")
                return true
            }
        }
        return false
    }

    /**
     * Manatanteraka baiko voasoratra (Script Engine)
     */
    fun executeScript(scriptText: String) {
        Thread {
            val lines = scriptText.lines().map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("//") }
            for (line in lines) {
                try {
                    val parts = line.split("\\s+".toRegex())
                    val command = parts[0].uppercase()

                    when (command) {
                        "CLICK" -> {
                            val x = parts[1].toFloat()
                            val y = parts[2].toFloat()
                            mainHandler.post { clickAt(x, y) }
                        }
                        "CLICK_TEXT" -> {
                            val textToFind = line.substringAfter("CLICK_TEXT").trim().removeSurrounding("\"", "\"")
                            mainHandler.post { findAndClickByText(textToFind) }
                        }
                        "SWIPE" -> {
                            val sx = parts[1].toFloat()
                            val sy = parts[2].toFloat()
                            val ex = parts[3].toFloat()
                            val ey = parts[4].toFloat()
                            val dur = if (parts.size > 5) parts[5].toLong() else 300L
                            mainHandler.post { swipe(sx, sy, ex, ey, dur) }
                        }
                        "SLEEP" -> {
                            val duration = parts[1].toLong()
                            Thread.sleep(duration)
                        }
                        "BACK" -> {
                            mainHandler.post { performGlobalAction(GLOBAL_ACTION_BACK) }
                        }
                        "HOME" -> {
                            mainHandler.post { performGlobalAction(GLOBAL_ACTION_HOME) }
                        }
                    }
                    Thread.sleep(200) // fiandrasana kely isaky ny baiko
                } catch (e: Exception) {
                    Log.e("TouchAccessibility", "Error executing line: $line", e)
                }
            }
        }.start()
    }

    private fun showToast(msg: String) {
        mainHandler.post {
            Toast.makeText(applicationContext, msg, Toast.LENGTH_SHORT).show()
        }
    }
}
