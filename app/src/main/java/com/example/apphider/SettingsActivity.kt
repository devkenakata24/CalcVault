package com.example.apphider

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import android.widget.LinearLayout
import android.widget.TextView

class SettingsActivity : AppCompatActivity() {

    private lateinit var prefs: PrefsHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }

        val toolbar = MaterialToolbar(this).apply {
            title = "Settings"
            setNavigationOnClickListener { finish() }
        }
        layout.addView(toolbar)

        prefs = PrefsHelper(this)

        // Biometric switch
        val biometricSwitch = SwitchCompat(this).apply {
            text = "Enable Biometric Unlock"
            isChecked = prefs.isBiometricEnabled()
            setOnCheckedChangeListener { _, isChecked ->
                prefs.setBiometricEnabled(isChecked)
            }
            setPadding(0, 32, 0, 32)
        }
        layout.addView(biometricSwitch)

        // Current secret code info
        val currentSecret = prefs.getSecretCode() ?: "(not set)"
        val secretInfo = TextView(this).apply {
            text = "Current Secret Code: $currentSecret"
            setPadding(0, 24, 0, 8)
        }
        layout.addView(secretInfo)

        val secretLabel = TextView(this).apply {
            text = "Change Secret Code\n(Calculator-এ এই কোড টাইপ করে = চাপলে অ্যাপ খুলবে)"
            setPadding(0, 8, 0, 8)
        }
        layout.addView(secretLabel)

        val secretEdit = TextInputEditText(this).apply {
            hint = "New Secret Code (min 3 chars)"
            setPadding(16, 16, 16, 16)
        }
        layout.addView(secretEdit)

        val saveSecretBtn = MaterialButton(this).apply {
            text = "Save New Secret Code"
            setOnClickListener {
                val code = secretEdit.text?.toString()?.trim()
                if (code.isNullOrEmpty() || code.length < 3) {
                    Toast.makeText(this@SettingsActivity, "Code too short (min 3)", Toast.LENGTH_SHORT).show()
                } else {
                    prefs.setSecretCode(code)
                    Toast.makeText(this@SettingsActivity, "Secret code updated", Toast.LENGTH_SHORT).show()
                    secretInfo.text = "Current Secret Code: $code"
                    secretEdit.text?.clear()
                }
            }
        }
        layout.addView(saveSecretBtn)

        // Change PIN
        val changePinBtn = MaterialButton(this).apply {
            text = "Change PIN"
            setOnClickListener {
                startActivity(Intent(this@SettingsActivity, PinActivity::class.java).apply {
                    putExtra("mode", "set")
                })
            }
            setPadding(0, 32, 0, 0)
        }
        layout.addView(changePinBtn)

        // Accessibility
        val accessibilityBtn = MaterialButton(this).apply {
            text = "Enable Accessibility Service"
            setOnClickListener {
                try {
                    startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                    Toast.makeText(
                        this@SettingsActivity,
                        "Find 'App Hider' and turn it ON",
                        Toast.LENGTH_LONG
                    ).show()
                } catch (e: Exception) {
                    Toast.makeText(this@SettingsActivity, "Cannot open settings", Toast.LENGTH_SHORT).show()
                }
            }
            setPadding(0, 24, 0, 0)
        }
        layout.addView(accessibilityBtn)

        val infoText = TextView(this).apply {
            text = "\n• Secret Code দিয়ে Calculator থেকে আসল অ্যাপে ঢুকবেন\n• Accessibility Service চালু রাখলে হাইডিং আরও ভালো হয়"
            setPadding(0, 32, 0, 0)
        }
        layout.addView(infoText)

        setContentView(layout)
    }
}
