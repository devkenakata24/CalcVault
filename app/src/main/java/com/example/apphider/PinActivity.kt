package com.example.apphider

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import com.example.apphider.databinding.ActivityPinBinding
import java.util.concurrent.Executor

class PinActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPinBinding
    private lateinit var prefs: PrefsHelper
    private var mode: String = "unlock"
    private var firstPin: String? = null
    private lateinit var executor: Executor
    private lateinit var biometricPrompt: BiometricPrompt
    private lateinit var promptInfo: BiometricPrompt.PromptInfo

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPinBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = PrefsHelper(this)
        mode = intent.getStringExtra("mode") ?: "unlock"

        setupBiometric()

        when (mode) {
            "set" -> {
                binding.title.text = "Set a new PIN"
                binding.btnSubmit.text = "Next"
            }
            "hidden" -> {
                binding.title.text = "Enter PIN or use Biometric"
                tryShowBiometric()
            }
            "unlock_from_calculator" -> {
                binding.title.text = "Enter PIN or use Biometric"
                tryShowBiometric()
            }
            else -> {
                binding.title.text = "Enter PIN or use Biometric"
                tryShowBiometric()
            }
        }

        binding.btnSubmit.setOnClickListener {
            val pin = binding.pinEditText.text?.toString()?.trim() ?: ""

            when (mode) {
                "set" -> handleSetPin(pin)
                "hidden" -> handleUnlockForHidden(pin)
                "unlock_from_calculator" -> handleUnlockFromCalculator(pin)
                else -> handleUnlock(pin)
            }
        }
    }

    private fun setupBiometric() {
        executor = ContextCompat.getMainExecutor(this)

        biometricPrompt = BiometricPrompt(this, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    onBiometricSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    if (errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON &&
                        errorCode != BiometricPrompt.ERROR_USER_CANCELED
                    ) {
                        Toast.makeText(applicationContext, "Biometric error: $errString", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    Toast.makeText(applicationContext, "Biometric failed", Toast.LENGTH_SHORT).show()
                }
            })

        promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(getString(R.string.biometric_prompt_title))
            .setSubtitle(getString(R.string.biometric_prompt_subtitle))
            .setNegativeButtonText("Use PIN")
            .build()
    }

    private fun tryShowBiometric() {
        if (!prefs.isBiometricEnabled()) return
        if (!prefs.hasPin()) return

        val biometricManager = BiometricManager.from(this)
        when (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)) {
            BiometricManager.BIOMETRIC_SUCCESS -> {
                biometricPrompt.authenticate(promptInfo)
            }
            else -> { }
        }
    }

    private fun onBiometricSuccess() {
        when (mode) {
            "hidden" -> {
                startActivity(Intent(this, HiddenAppsActivity::class.java))
                finish()
            }
            "unlock_from_calculator" -> {
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
            else -> {
                finish()
            }
        }
    }

    private fun handleSetPin(pin: String) {
        if (pin.length < 4) {
            Toast.makeText(this, "PIN must be at least 4 digits", Toast.LENGTH_SHORT).show()
            return
        }

        if (firstPin == null) {
            firstPin = pin
            binding.pinEditText.text?.clear()
            binding.title.text = "Confirm PIN"
            binding.btnSubmit.text = "Save"
            Toast.makeText(this, "Enter the same PIN again", Toast.LENGTH_SHORT).show()
        } else {
            if (pin == firstPin) {
                prefs.setPin(pin)
                Toast.makeText(this, "PIN set successfully", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "PINs do not match. Try again.", Toast.LENGTH_SHORT).show()
                firstPin = null
                binding.pinEditText.text?.clear()
                binding.title.text = "Set a new PIN"
                binding.btnSubmit.text = "Next"
            }
        }
    }

    private fun handleUnlock(pin: String) {
        if (pin == prefs.getPin()) {
            finish()
        } else {
            Toast.makeText(this, "Wrong PIN", Toast.LENGTH_SHORT).show()
            binding.pinEditText.text?.clear()
        }
    }

    private fun handleUnlockForHidden(pin: String) {
        if (pin == prefs.getPin()) {
            startActivity(Intent(this, HiddenAppsActivity::class.java))
            finish()
        } else {
            Toast.makeText(this, "Wrong PIN", Toast.LENGTH_SHORT).show()
            binding.pinEditText.text?.clear()
        }
    }

    private fun handleUnlockFromCalculator(pin: String) {
        if (pin == prefs.getPin()) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        } else {
            Toast.makeText(this, "Wrong PIN", Toast.LENGTH_SHORT).show()
            binding.pinEditText.text?.clear()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (mode == "unlock" || mode == "unlock_from_calculator") {
            finishAffinity()
        } else {
            super.onBackPressed()
        }
    }
}
