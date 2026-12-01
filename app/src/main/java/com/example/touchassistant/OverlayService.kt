package com.example.touchassistant

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class OverlayService : Service() {

    private var windowManager: WindowManager? = null
    private var overlayView: View? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var isMinimized: Boolean = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        showOverlay()
        initSpeechRecognizer()
    }

    private fun showOverlay() {
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val inflater = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        overlayView = inflater.inflate(R.layout.layout_overlay, null)

        val layoutFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutFlag,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 80
            y = 260
        }

        val moveHandle = overlayView?.findViewById<TextView>(R.id.tvMoveHandle)
        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f

        moveHandle?.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = initialX + (event.rawX - initialTouchX).toInt()
                    params.y = initialY + (event.rawY - initialTouchY).toInt()
                    windowManager?.updateViewLayout(overlayView, params)
                    true
                }
                else -> false
            }
        }

        val btnPlay = overlayView?.findViewById<TextView>(R.id.btnOverlayPlay)
        val btnVoice = overlayView?.findViewById<TextView>(R.id.btnOverlayVoice)
        val btnMinimize = overlayView?.findViewById<TextView>(R.id.btnOverlayMinimize)
        val btnClose = overlayView?.findViewById<TextView>(R.id.btnOverlayClose)

        btnPlay?.setOnClickListener {
            val service = TouchAccessibilityService.instance
            if (service != null) {
                val script = MainActivity.currentScript
                service.executeScript(script)
                Toast.makeText(this, "Manatanteraka baiko...", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Ampodio aloha ny Accessibility Service!", Toast.LENGTH_LONG).show()
            }
        }

        btnVoice?.setOnClickListener {
            startListeningVoice()
        }

        // Minimize / Expand toggle
        btnMinimize?.setOnClickListener {
            isMinimized = !isMinimized
            if (isMinimized) {
                btnPlay?.visibility = View.GONE
                btnVoice?.visibility = View.GONE
                btnClose?.visibility = View.GONE
                btnMinimize.text = "✚"
            } else {
                btnPlay?.visibility = View.VISIBLE
                btnVoice?.visibility = View.VISIBLE
                btnClose?.visibility = View.VISIBLE
                btnMinimize.text = "━"
            }
        }

        btnClose?.setOnClickListener {
            stopSelf()
        }

        windowManager?.addView(overlayView, params)
    }

    private fun initSpeechRecognizer() {
        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onResults(results: android.os.Bundle?) {
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val text = matches?.firstOrNull() ?: return
                        handleVoiceCommand(text)
                    }
                    override fun onReadyForSpeech(params: android.os.Bundle?) {
                        Toast.makeText(applicationContext, "Mitenena...", Toast.LENGTH_SHORT).show()
                    }
                    override fun onError(error: Int) {
                        Toast.makeText(applicationContext, "Tsy nahare feo", Toast.LENGTH_SHORT).show()
                    }
                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {}
                    override fun onPartialResults(partialResults: android.os.Bundle?) {}
                    override fun onEvent(eventType: Int, params: android.os.Bundle?) {}
                })
            }
        }
    }

    private fun startListeningVoice() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        speechRecognizer?.startListening(intent)
    }

    private fun handleVoiceCommand(spokenText: String) {
        val service = TouchAccessibilityService.instance
        if (service == null) {
            Toast.makeText(this, "Ampodio aloha ny Accessibility Service!", Toast.LENGTH_SHORT).show()
            return
        }

        Toast.makeText(this, "Voaray: \"$spokenText\"", Toast.LENGTH_SHORT).show()

        val cleanText = spokenText.lowercase()
        val target = when {
            cleanText.startsWith("clique sur ") -> spokenText.substring(11).trim()
            cleanText.startsWith("cliquer sur ") -> spokenText.substring(12).trim()
            cleanText.startsWith("kitiho ") -> spokenText.substring(7).trim()
            else -> spokenText.trim()
        }

        service.findAndClickByText(target)
    }

    override fun onDestroy() {
        super.onDestroy()
        speechRecognizer?.destroy()
        if (overlayView != null) {
            windowManager?.removeView(overlayView)
        }
    }
}
