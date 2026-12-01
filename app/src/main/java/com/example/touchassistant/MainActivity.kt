package com.example.touchassistant

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    companion object {
        var currentScript: String = """CLICK_TEXT "Search"
SLEEP 1000
CLICK 500 800"""
    }

    private lateinit var tvAccessibilityStatus: TextView
    private lateinit var tvOverlayStatus: TextView
    private lateinit var etScript: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvAccessibilityStatus = findViewById(R.id.tvAccessibilityStatus)
        tvOverlayStatus = findViewById(R.id.tvOverlayStatus)
        etScript = findViewById(R.id.etScript)

        etScript.setText(currentScript)

        findViewById<Button>(R.id.btnEnableAccessibility).setOnClickListener {
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            startActivity(intent)
            Toast.makeText(this, "Tadiavo ny 'Voice Touch Assistant' dia alefaso", Toast.LENGTH_LONG).show()
        }

        findViewById<Button>(R.id.btnEnableOverlay).setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (!Settings.canDrawOverlays(this)) {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    startActivity(intent)
                } else {
                    Toast.makeText(this, "Efa manana alalana overlay ianao!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        findViewById<Button>(R.id.btnToggleFloatingBubble).setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Omeo alalana Overlay aloha ilay fampiharana!", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            currentScript = etScript.text.toString()
            val intent = Intent(this, OverlayService::class.java)
            startService(intent)
            Toast.makeText(this, "Mandeha ny bokotra mitsinkafona!", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnRunScript).setOnClickListener {
            val service = TouchAccessibilityService.instance
            if (service == null) {
                Toast.makeText(this, "Ampodio aloha ny Accessibility Service ao amin'ny Paramètres!", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            currentScript = etScript.text.toString()
            service.executeScript(currentScript)
            Toast.makeText(this, "Manatanteraka baiko...", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        updateStatuses()
    }

    private fun updateStatuses() {
        val isA11yOn = TouchAccessibilityService.isServiceRunning
        tvAccessibilityStatus.text = if (isA11yOn) {
            "Accessibility Service: ✅ Mandeha tsara"
        } else {
            "Accessibility Service: ❌ Tsy mbola mandeha"
        }

        val hasOverlay = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.canDrawOverlays(this)
        } else true

        tvOverlayStatus.text = if (hasOverlay) {
            "Bokotra mitsinkafona (Overlay): ✅ Ekena"
        } else {
            "Bokotra mitsinkafona (Overlay): ❌ Tsy misy alalana"
        }
    }
}
