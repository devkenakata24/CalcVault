package com.example.apphider

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.apphider.databinding.ActivityCalculatorBinding
import kotlin.math.roundToLong

class CalculatorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCalculatorBinding
    private lateinit var prefs: PrefsHelper

    private var currentInput = "0"
    private var operator: String? = null
    private var firstOperand: Double? = null
    private var justCalculated = false

    private val secretBuffer = StringBuilder()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCalculatorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = PrefsHelper(this)

        // প্রথমবার সেটআপ না হলে সেটআপে পাঠাও
        if (!prefs.isFirstSetupDone() || !prefs.hasSecretCode() || !prefs.hasPin()) {
            startActivity(Intent(this, FirstSetupActivity::class.java))
            finish()
            return
        }

        setupButtons()
        updateDisplay()
    }

    private fun setupButtons() {
        val numberButtons = mapOf(
            binding.btn0 to "0", binding.btn1 to "1", binding.btn2 to "2",
            binding.btn3 to "3", binding.btn4 to "4", binding.btn5 to "5",
            binding.btn6 to "6", binding.btn7 to "7", binding.btn8 to "8",
            binding.btn9 to "9"
        )

        numberButtons.forEach { (btn, digit) ->
            btn.setOnClickListener {
                appendDigit(digit)
                checkSecret(digit)
            }
        }

        binding.btnDot.setOnClickListener {
            if (!currentInput.contains(".")) {
                currentInput += if (currentInput == "0" || justCalculated) "0." else "."
                justCalculated = false
                updateDisplay()
            }
            checkSecret(".")
        }

        binding.btnClear.setOnClickListener {
            currentInput = "0"
            operator = null
            firstOperand = null
            justCalculated = false
            secretBuffer.clear()
            updateDisplay()
        }

        binding.btnSign.setOnClickListener {
            if (currentInput != "0") {
                currentInput = if (currentInput.startsWith("-")) {
                    currentInput.substring(1)
                } else {
                    "-$currentInput"
                }
                updateDisplay()
            }
        }

        binding.btnPercent.setOnClickListener {
            val value = currentInput.toDoubleOrNull() ?: return@setOnClickListener
            currentInput = formatResult(value / 100.0)
            updateDisplay()
        }

        binding.btnPlus.setOnClickListener { setOperator("+"); checkSecret("+") }
        binding.btnMinus.setOnClickListener { setOperator("−"); checkSecret("−") }
        binding.btnMultiply.setOnClickListener { setOperator("×"); checkSecret("×") }
        binding.btnDivide.setOnClickListener { setOperator("÷"); checkSecret("÷") }

        binding.btnEqual.setOnClickListener {
            calculate()
            checkSecret("=")
        }
    }

    private fun appendDigit(digit: String) {
        if (justCalculated || currentInput == "0") {
            currentInput = digit
            justCalculated = false
        } else {
            currentInput += digit
        }
        updateDisplay()
    }

    private fun setOperator(op: String) {
        val value = currentInput.toDoubleOrNull() ?: return
        if (firstOperand != null && operator != null && !justCalculated) {
            calculate()
        }
        firstOperand = currentInput.toDoubleOrNull()
        operator = op
        justCalculated = true
    }

    private fun calculate() {
        val second = currentInput.toDoubleOrNull() ?: return
        val first = firstOperand ?: return
        val op = operator ?: return

        val result = when (op) {
            "+" -> first + second
            "−" -> first - second
            "×" -> first * second
            "÷" -> if (second != 0.0) first / second else {
                Toast.makeText(this, "Cannot divide by zero", Toast.LENGTH_SHORT).show()
                return
            }
            else -> return
        }

        currentInput = formatResult(result)
        firstOperand = null
        operator = null
        justCalculated = true
        updateDisplay()
    }

    private fun formatResult(value: Double): String {
        return if (value == value.roundToLong().toDouble()) {
            value.roundToLong().toString()
        } else {
            String.format("%.8f", value).trimEnd('0').trimEnd('.')
        }
    }

    private fun updateDisplay() {
        binding.display.text = currentInput
    }

    private fun checkSecret(input: String) {
        val secret = prefs.getSecretCode() ?: return   // কোনো কোড সেট না থাকলে কিছু করবে না

        secretBuffer.append(input)
        if (secretBuffer.length > 20) {
            secretBuffer.delete(0, secretBuffer.length - 20)
        }

        if (secretBuffer.toString().endsWith(secret)) {
            secretBuffer.clear()
            openRealApp()
        }
    }

    private fun openRealApp() {
        startActivity(Intent(this, PinActivity::class.java).apply {
            putExtra("mode", "unlock_from_calculator")
        })
    }
}
