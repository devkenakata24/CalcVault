package com.example.apphider

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.view.Gravity
import android.widget.ScrollView

class FirstSetupActivity : AppCompatActivity() {

    private lateinit var prefs: PrefsHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        prefs = PrefsHelper(this)

        // Already set up? Go to calculator
        if (prefs.isFirstSetupDone() && prefs.hasPin() && prefs.hasSecretCode()) {
            startActivity(Intent(this, CalculatorActivity::class.java))
            finish()
            return
        }

        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 64, 48, 48)
        }

        val title = TextView(this).apply {
            text = "Welcome – First Setup"
            textSize = 22f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 32)
        }
        root.addView(title)

        val info = TextView(this).apply {
            text = "এই অ্যাপটি Calculator হিসেবে ডিসগাইজ করা।\n\nপ্রথমে একটি PIN এবং একটি Secret Code সেট করুন।\nSecret Code দিয়ে Calculator থেকে আসল অ্যাপে ঢুকতে পারবেন।"
            textSize = 15f
            setPadding(0, 0, 0, 32)
        }
        root.addView(info)

        // PIN
        val pinLabel = TextView(this).apply {
            text = "1. Set PIN (4-6 digits)"
            textSize = 16f
            setPadding(0, 16, 0, 8)
        }
        root.addView(pinLabel)

        val pinLayout = TextInputLayout(this).apply {
            hint = "PIN"
            endIconMode = TextInputLayout.END_ICON_PASSWORD_TOGGLE
        }
        val pinEdit = TextInputEditText(this).apply {
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD
            maxLines = 1
        }
        pinLayout.addView(pinEdit)
        root.addView(pinLayout)

        val pinConfirmLayout = TextInputLayout(this).apply {
            hint = "Confirm PIN"
            endIconMode = TextInputLayout.END_ICON_PASSWORD_TOGGLE
            setPadding(0, 16, 0, 0)
        }
        val pinConfirmEdit = TextInputEditText(this).apply {
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD
            maxLines = 1
        }
        pinConfirmLayout.addView(pinConfirmEdit)
        root.addView(pinConfirmLayout)

        // Secret Code
        val secretLabel = TextView(this).apply {
            text = "2. Set Secret Code\n(Calculator-এ এই কোড টাইপ করে = চাপলে অ্যাপ খুলবে)\nউদাহরণ: 8888=  বা  99+99="
            textSize = 16f
            setPadding(0, 40, 0, 8)
        }
        root.addView(secretLabel)

        val secretLayout = TextInputLayout(this).apply {
            hint = "Secret Code (at least 3 characters)"
        }
        val secretEdit = TextInputEditText(this).apply {
            maxLines = 1
        }
        secretLayout.addView(secretEdit)
        root.addView(secretLayout)

        val saveBtn = MaterialButton(this).apply {
            text = "Save & Continue"
            setPadding(0, 48, 0, 0)
            setOnClickListener {
                val pin = pinEdit.text?.toString()?.trim() ?: ""
                val pinConfirm = pinConfirmEdit.text?.toString()?.trim() ?: ""
                val secret = secretEdit.text?.toString()?.trim() ?: ""

                when {
                    pin.length < 4 -> {
                        Toast.makeText(this@FirstSetupActivity, "PIN কমপক্ষে ৪ সংখ্যার হতে হবে", Toast.LENGTH_SHORT).show()
                    }
                    pin != pinConfirm -> {
                        Toast.makeText(this@FirstSetupActivity, "PIN মিলছে না", Toast.LENGTH_SHORT).show()
                    }
                    secret.length < 3 -> {
                        Toast.makeText(this@FirstSetupActivity, "Secret Code কমপক্ষে ৩ অক্ষরের হতে হবে", Toast.LENGTH_SHORT).show()
                    }
                    else -> {
                        prefs.setPin(pin)
                        prefs.setSecretCode(secret)
                        prefs.setFirstSetupDone(true)
                        Toast.makeText(this@FirstSetupActivity, "সেটআপ সম্পন্ন! এখন Calculator খুলবে।", Toast.LENGTH_LONG).show()
                        startActivity(Intent(this@FirstSetupActivity, CalculatorActivity::class.java))
                        finish()
                    }
                }
            }
        }
        root.addView(saveBtn)

        scroll.addView(root)
        setContentView(scroll)
    }

    override fun onBackPressed() {
        // সেটআপ শেষ না হলে অ্যাপ বন্ধ
        finishAffinity()
    }
}
