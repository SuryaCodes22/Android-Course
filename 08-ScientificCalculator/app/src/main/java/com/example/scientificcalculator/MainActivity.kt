package com.example.scientificcalculator

import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.math.BigDecimal
import java.math.RoundingMode

class MainActivity : AppCompatActivity() {

    private lateinit var tvDisplay: TextView

    private var currentInput = "0"
    private var previousValue = BigDecimal.ZERO
    private var memoryValue = BigDecimal.ZERO
    private var currentOperator = ""
    private var isNewInput = true
    private var isErrorState = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvDisplay = findViewById(R.id.tvDisplay)

        val rootView = findViewById<ViewGroup>(android.R.id.content)
        setupButtonListeners(rootView)
    }

    private fun setupButtonListeners(viewGroup: ViewGroup) {
        for (i in 0 until viewGroup.childCount) {
            val child = viewGroup.getChildAt(i)
            if (child is Button) {
                child.setOnClickListener { onButtonClicked(child) }
            } else if (child is ViewGroup) {
                setupButtonListeners(child)
            }
        }
    }

    private fun onButtonClicked(button: Button) {
        val buttonText = button.text.toString()

        if (isErrorState && buttonText != "C/CE") {
            resetCalculator()
        }

        when (buttonText) {
            "0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "00" -> onDigitClick(buttonText)
            "." -> onDecimalClick()
            "C/CE" -> onClearClick()
            "→" -> onBackspaceClick()
            "+", "-", "×", "÷" -> onOperatorClick(buttonText)
            "=" -> onEqualsClick()
            "+/-" -> onToggleSignClick()
            "%" -> onPercentClick()

            "M+" -> onMemoryAdd()
            "M-" -> onMemorySubtract()
            "◇M" -> onMemoryRecall() // Recall Subtotal
            "*M" -> onMemoryClear()  // Clear Total

        }
    }

    private fun onDigitClick(digit: String) {
        if (isNewInput) {
            currentInput = if (digit == "00") "0" else digit
            isNewInput = false
        } else {
            if (currentInput == "0" && digit != "00") {
                currentInput = digit
            } else if (currentInput != "0") {
                currentInput += digit
            }
        }
        updateDisplay()
    }

    private fun onDecimalClick() {
        if (isNewInput) {
            currentInput = "0."
            isNewInput = false
        } else if (!currentInput.contains(".")) {
            currentInput += "."
        }
        updateDisplay()
    }

    private fun onBackspaceClick() {
        if (isNewInput) return

        if (currentInput.length > 1) {
            currentInput = currentInput.dropLast(1)
            if (currentInput == "-" || currentInput == "-0") {
                currentInput = "0"
                isNewInput = true
            }
        } else {
            currentInput = "0"
            isNewInput = true
        }
        updateDisplay()
    }

    private fun onOperatorClick(operator: String) {
        if (!isNewInput && currentOperator.isNotEmpty()) {
            calculateIntermediate()
        } else {
            previousValue = parseInput(currentInput)
        }
        currentOperator = operator
        isNewInput = true
    }

    private fun onEqualsClick() {
        if (currentOperator.isNotEmpty()) {
            calculateIntermediate()
            currentOperator = ""
            isNewInput = true
        }
    }

    private fun calculateIntermediate() {
        val currentValue = parseInput(currentInput)
        var result = previousValue

        try {
            when (currentOperator) {
                "+" -> result = previousValue.add(currentValue)
                "-" -> result = previousValue.subtract(currentValue)
                "×" -> result = previousValue.multiply(currentValue)
                "÷" -> {
                    if (currentValue.compareTo(BigDecimal.ZERO) == 0) {
                        triggerError()
                        return
                    }
                    result = previousValue.divide(currentValue, 10, RoundingMode.HALF_UP)
                }
            }
        } catch (e: Exception) {
            triggerError()
            return
        }

        previousValue = result
        currentInput = formatResult(result)
        updateDisplay()
    }

    private fun onMemoryAdd() {
        memoryValue = memoryValue.add(parseInput(currentInput))
        isNewInput = true
    }

    private fun onMemorySubtract() {
        memoryValue = memoryValue.subtract(parseInput(currentInput))
        isNewInput = true
    }

    private fun onMemoryRecall() {
        currentInput = formatResult(memoryValue)
        isNewInput = true
        updateDisplay()
    }

    private fun onMemoryClear() {
        memoryValue = BigDecimal.ZERO
    }

    private fun onClearClick() {
        if (currentInput != "0" && !isNewInput) {
            currentInput = "0"
            isNewInput = true
        } else {
            resetCalculator()
        }
        updateDisplay()
    }

    private fun onToggleSignClick() {
        val value = parseInput(currentInput)
        if (value.compareTo(BigDecimal.ZERO) != 0) {
            currentInput = formatResult(value.multiply(BigDecimal("-1")))
            updateDisplay()
        }
    }

    private fun onPercentClick() {
        val value = parseInput(currentInput)
        currentInput = formatResult(value.divide(BigDecimal("100"), 10, RoundingMode.HALF_UP))
        updateDisplay()
    }

    private fun resetCalculator() {
        currentInput = "0"
        previousValue = BigDecimal.ZERO
        currentOperator = ""
        isNewInput = true
        isErrorState = false
    }

    private fun triggerError() {
        currentInput = "Error"
        isErrorState = true
        updateDisplay()
    }

    private fun parseInput(input: String): BigDecimal {
        return try {
            BigDecimal(input)
        } catch (e: Exception) {
            BigDecimal.ZERO
        }
    }

    private fun formatResult(value: BigDecimal): String {
        if (value.compareTo(BigDecimal.ZERO) == 0) return "0"

        var result = value.stripTrailingZeros().toPlainString()

        if (result.length > 15) {
            result = result.substring(0, 15)
        }
        return result
    }

    private fun updateDisplay() {
        tvDisplay.text = currentInput
    }
}