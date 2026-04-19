package com.example.englis_cis2203n_exercise04kotlin

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class CalculatorActivity : AppCompatActivity() {
    private var currentInput: String = ""
    private var firstOperand: Double = 0.0
    private var currentOperator: String = ""
    private lateinit var tvDisplay: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calculator)

        tvDisplay = findViewById(R.id.tv_display)

        val buttons = listOf(
            R.id.btn_0 to "0", R.id.btn_1 to "1", R.id.btn_2 to "2", R.id.btn_3 to "3",
            R.id.btn_4 to "4", R.id.btn_5 to "5", R.id.btn_6 to "6", R.id.btn_7 to "7",
            R.id.btn_8 to "8", R.id.btn_9 to "9"
        )

        buttons.forEach { (id, value) ->
            findViewById<Button>(id).setOnClickListener {
                currentInput += value
                tvDisplay.text = currentInput
            }
        }

        val operators = listOf(
            R.id.btn_add to "+", R.id.btn_sub to "-",
            R.id.btn_mul to "*", R.id.btn_div to "/"
        )

        operators.forEach { (id, op) ->
            findViewById<Button>(id).setOnClickListener {
                firstOperand = currentInput.toDoubleOrNull() ?: 0.0
                currentOperator = op
                currentInput = ""
            }
        }

        findViewById<Button>(R.id.btn_equal).setOnClickListener {
            val secondOperand = currentInput.toDoubleOrNull() ?: 0.0
            val result = calculateResult(secondOperand)
            tvDisplay.text = result.toString()
            currentInput = result.toString()
            currentOperator = ""
        }
    }

    private fun calculateResult(secondOperand: Double): Double {
        return when (currentOperator) {
            "+" -> firstOperand + secondOperand
            "-" -> firstOperand - secondOperand
            "*" -> firstOperand * secondOperand
            "/" -> if (secondOperand != 0.0) firstOperand / secondOperand else 0.0
            else -> secondOperand
        }
    }
}
