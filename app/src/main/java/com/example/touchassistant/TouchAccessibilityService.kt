package com.example.touchassistant

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Context
import android.graphics.Path
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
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
        vibratePhone(50L)
        showToast("Touch Assistant v2.0 efa mandeha!")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {
        Log.d("TouchAccessibility", "Service Interrupted")
    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null
        isServiceRunning = false
    }

    fun vibratePhone(durationMs: Long = 40L) {
        try {
            val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(durationMs)
            }
        } catch (e: Exception) {
            Log.e("TouchAccessibility", "Vibrate error", e)
        }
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

        vibratePhone(30L)
        dispatchGesture(gesture, null, null)
    }

    /**
     * Kitiho indroa haingana (Double Tap)
     */
    fun doubleClickAt(x: Float, y: Float) {
        clickAt(x, y, 40L)
        mainHandler.postDelayed({
            clickAt(x, y, 40L)
        }, 120L)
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

        vibratePhone(25L)
        dispatchGesture(gesture, null, null)
    }

    /**
     * Mitady soratra eo amin'ny écran ka mikitika azy
     */
    fun findAndClickByText(targetText: String): Boolean {
        val root = rootInActiveWindow ?: return false
        val nodes = root.findAccessibilityNodeInfosByText(targetText)

        if (nodes.isNullOrEmpty()) {
            showToast("Tsy hita ny soratra: "$targetText"")
            return false
        }

        for (node in nodes) {
            if (node.isClickable) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                vibratePhone(40L)
                showToast("Nokitihina: "$targetText"")
                return true
            } else {
                var parent = node.parent
                while (parent != null) {
                    if (parent.isClickable) {
                        parent.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                        vibratePhone(40L)
                        showToast("Nokitihina: "$targetText"")
                        return true
                    }
                    parent = parent.parent
                }
                val bounds = Rect()
                node.getBoundsInScreen(bounds)
                clickAt(bounds.centerX().toFloat(), bounds.centerY().toFloat())
                showToast("Nokitihina (coordinate): "$targetText"")
                return true
            }
        }
        return false
    }

    /**
     * Manatanteraka baiko voasoratra (Script Engine v2.0)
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
                        "DOUBLE_CLICK" -> {
                            val x = parts[1].toFloat()
                            val y = parts[2].toFloat()
                            mainHandler.post { doubleClickAt(x, y) }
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
                        "SCROLL_DOWN" -> {
                            // Swipe up to scroll down
                            val displayMetrics = resources.displayMetrics
                            val cx = (displayMetrics.widthPixels / 2).toFloat()
                            val startY = (displayMetrics.heightPixels * 0.75f)
                            val endY = (displayMetrics.heightPixels * 0.25f)
                            mainHandler.post { swipe(cx, startY, cx, endY, 350L) }
                        }
                        "SCROLL_UP" -> {
                            // Swipe down to scroll up
                            val displayMetrics = resources.displayMetrics
                            val cx = (displayMetrics.widthPixels / 2).toFloat()
                            val startY = (displayMetrics.heightPixels * 0.25f)
                            val endY = (displayMetrics.heightPixels * 0.75f)
                            mainHandler.post { swipe(cx, startY, cx, endY, 350L) }
                        }
                        "SLEEP" -> {
                            val duration = parts[1].toLong()
                            Thread.sleep(duration)
                        }
                        "VIBRATE" -> {
                            val dur = if (parts.size > 1) parts[1].toLong() else 50L
                            mainHandler.post { vibratePhone(dur) }
                        }
                        "BACK" -> {
                            mainHandler.post { performGlobalAction(GLOBAL_ACTION_BACK) }
                        }
                        "HOME" -> {
                            mainHandler.post { performGlobalAction(GLOBAL_ACTION_HOME) }
                        }
                    }
                    Thread.sleep(200)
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
