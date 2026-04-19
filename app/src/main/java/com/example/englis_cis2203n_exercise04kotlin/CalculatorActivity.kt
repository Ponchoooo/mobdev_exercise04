package com.example.englis_cis2203n_exercise04kotlin

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class CalculatorActivity : AppCompatActivity() {
    private var currentInput: String = ""
    private var firstOperand: Double = 0.0
    private var currentOperator: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calculator)
    }

    private fun addNumbers(a: Double, b: Double): Double {
        return a + b
    }

    private fun performOperation() {
        val number = currentInput.toDoubleOrNull() ?: 0.0
        // Further logic will go here
    }
}
