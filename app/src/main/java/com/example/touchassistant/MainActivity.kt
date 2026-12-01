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
import androidx.appcompat.app.AlertDialog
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

        // Accessibility intent
        findViewById<Button>(R.id.btnEnableAccessibility).setOnClickListener {
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            startActivity(intent)
            Toast.makeText(this, "Tadiavo ny 'Voice Touch Assistant' dia alefaso", Toast.LENGTH_LONG).show()
        }

        // Overlay permission intent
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

        // Fanavaozana 1: Xiaomi / MIUI Restricted Settings Guide
        findViewById<Button>(R.id.btnRestrictedSettingsGuide).setOnClickListener {
            showRestrictedSettingsDialog()
        }

        // Fanavaozana 2: Automation Presets
        findViewById<Button>(R.id.btnPresetAutoScroll).setOnClickListener {
            val script = """// Auto-Scroll Loop
SCROLL_DOWN
SLEEP 1500
SCROLL_DOWN
SLEEP 1500
SCROLL_DOWN"""
            etScript.setText(script)
            Toast.makeText(this, "Preset Auto-Scroll voafantina!", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnPresetRapidClick).setOnClickListener {
            val script = """// Rapid Click (5x) eo amin'ny toerana
CLICK 540 960
SLEEP 150
CLICK 540 960
SLEEP 150
CLICK 540 960
SLEEP 150
CLICK 540 960
SLEEP 150
CLICK 540 960"""
            etScript.setText(script)
            Toast.makeText(this, "Preset Rapid Click voafantina!", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnPresetDoubleTap).setOnClickListener {
            val script = """// Double Tap
DOUBLE_CLICK 540 960"""
            etScript.setText(script)
            Toast.makeText(this, "Preset Double Tap voafantina!", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnPresetSearch).setOnClickListener {
            val script = """// Fikarohana sy Fikitihana
CLICK_TEXT "Search"
SLEEP 800
CLICK 500 800"""
            etScript.setText(script)
            Toast.makeText(this, "Preset Auto-Search voafantina!", Toast.LENGTH_SHORT).show()
        }

        // Fanavaozana 3: Quick Insert Chips Toolbar
        findViewById<Button>(R.id.chipClickXY).setOnClickListener {
            insertTextAtCursor("\nCLICK 500 800")
        }
        findViewById<Button>(R.id.chipClickText).setOnClickListener {
            insertTextAtCursor("\nCLICK_TEXT \"Bouton\"")
        }
        findViewById<Button>(R.id.chipSwipe).setOnClickListener {
            insertTextAtCursor("\nSWIPE 300 1200 300 400 300")
        }
        findViewById<Button>(R.id.chipSleep).setOnClickListener {
            insertTextAtCursor("\nSLEEP 1000")
        }
        findViewById<Button>(R.id.chipBack).setOnClickListener {
            insertTextAtCursor("\nBACK")
        }

        // Test Click button
        findViewById<Button>(R.id.btnTestClick).setOnClickListener {
            val service = TouchAccessibilityService.instance
            if (service == null) {
                Toast.makeText(this, "Ampodio aloha ny Accessibility Service!", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            service.vibratePhone(60L)
            Toast.makeText(this, "Andrana: Mandeha tsara ny Touch Service!", Toast.LENGTH_SHORT).show()
        }

        // Floating Bubble toggle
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

        // Run Script button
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

    private fun insertTextAtCursor(textToInsert: String) {
        val start = Math.max(etScript.selectionStart, 0)
        val end = Math.max(etScript.selectionEnd, 0)
        etScript.text.replace(Math.min(start, end), Math.max(start, end), textToInsert, 0, textToInsert.length)
    }

    private fun showRestrictedSettingsDialog() {
        AlertDialog.Builder(this)
            .setTitle("Fanalana ny 'Paramètre restreint'")
            .setMessage("Raha miteny ny finday (Xiaomi/MIUI/HyperOS/Android 13+) hoe 'Paramètre restreint' rehefa hamelona ny Accessibility:\n\n" +
                    "1. Sokafy ny 'Infos sur l'application' (tsindrio ny bokotra eto ambany)\n" +
                    "2. Tsindrio ireo teboka 3 eo ambony ankavanana\n" +
                    "3. Fidio ny 'Autoriser les paramètres restreints'\n" +
                    "4. Miverena ao amin'ny Accessibilité dia efa azo alefa!")
            .setPositiveButton("Sokafy ny Infos App") { _, _ ->
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.parse("package:$packageName")
                }
                startActivity(intent)
            }
            .setNegativeButton("Mazava", null)
            .show()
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
