package ph.net.debtmate

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import java.text.DecimalFormat

class CalculatorActivity : Activity() {
    private lateinit var tvResult: TextView
    private var firstNumber = 0.0
    private var operation = ""
    private var isNewOperation = true
    private val decimalFormat = DecimalFormat("#.##########")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calculator)

        tvResult = findViewById(R.id.tvResult)

        setupNumberButton(R.id.btn_0, "0")
        setupNumberButton(R.id.btn_1, "1")
        setupNumberButton(R.id.btn_2, "2")
        setupNumberButton(R.id.btn_3, "3")
        setupNumberButton(R.id.btn_4, "4")
        setupNumberButton(R.id.btn_5, "5")
        setupNumberButton(R.id.btn_6, "6")
        setupNumberButton(R.id.btn_7, "7")
        setupNumberButton(R.id.btn_8, "8")
        setupNumberButton(R.id.btn_9, "9")

        setupOperationButton(R.id.btn_plus, "+")
        setupOperationButton(R.id.btn_minus, "-")
        setupOperationButton(R.id.btn_multiply, "×")
        setupOperationButton(R.id.btn_divide, "÷")

        findViewById<Button>(R.id.btn_equals).setOnClickListener { calculateResult() }
        findViewById<Button>(R.id.btn_clear).setOnClickListener { clearCalculator() }
        findViewById<Button>(R.id.btn_back).setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun setupNumberButton(buttonId: Int, number: String) {
        findViewById<Button>(buttonId).setOnClickListener {
            if (isNewOperation) {
                tvResult.text = number
                isNewOperation = false
            } else {
                if (number == "." && tvResult.text.contains(".")) {
                    return@setOnClickListener
                }
                if (tvResult.text == "0" && number != ".") {
                    tvResult.text = number
                } else {
                    tvResult.append(number)
                }
            }
        }
    }

    private fun setupOperationButton(buttonId: Int, op: String) {
        findViewById<Button>(buttonId).setOnClickListener {
            try {
                firstNumber = tvResult.text.toString().toDouble()
                operation = op
                isNewOperation = true
            } catch (e: NumberFormatException) {
                clearCalculator()
            }
        }
    }

    private fun calculateResult() {
        if (operation.isEmpty()) return

        try {
            val secondNumber = tvResult.text.toString().toDouble()
            val result = when (operation) {
                "+" -> firstNumber + secondNumber
                "-" -> firstNumber - secondNumber
                "×" -> firstNumber * secondNumber
                "÷" -> if (secondNumber != 0.0) firstNumber / secondNumber else "Error"
                else -> return
            }

            tvResult.text = if (result is Double) {
                if (result == result.toLong().toDouble()) {
                    result.toLong().toString()
                } else {
                    decimalFormat.format(result)
                }
            } else {
                result.toString()
            }
            operation = ""
            isNewOperation = true
        } catch (e: NumberFormatException) {
            clearCalculator()
        }
    }

    private fun clearCalculator() {
        tvResult.text = "0"
        firstNumber = 0.0
        operation = ""
        isNewOperation = true
    }
}