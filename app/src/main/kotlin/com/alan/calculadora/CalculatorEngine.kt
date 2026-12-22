package com.alan.calculadora

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

class CalculatorEngine {
    private var current = "0"
    private var stored: Double? = null
    private var pendingOperation: String? = null
    private var overwrite = true
    private var lastExpressionValue = ""
    private var lastResultValue = ""
    private var calculationCountValue = 0

    val display: String
        get() = current

    val expression: String
        get() {
            val operation = pendingOperation
            if (operation == null) {
                return ""
            }
            val leftValue = stored
            val left = if (leftValue == null) "" else format(leftValue)
            val right = if (overwrite) "" else current
            return left + " " + operationSymbol(operation) + if (right.isEmpty()) "" else " $right"
        }

    val lastExpression: String
        get() = lastExpressionValue

    val lastResult: String
        get() = lastResultValue

    val calculationCount: Int
        get() = calculationCountValue

    fun inputDigit(digit: Char) {
        if (digit < '0' || digit > '9') {
            throw IllegalArgumentException("Digito no valido")
        }
        if (current == "Error" || overwrite) {
            current = digit.toString()
            overwrite = false
        } else if (current == "0") {
            current = digit.toString()
        } else if (current == "-0") {
            current = "-" + digit
        } else {
            current = current + digit
        }
    }

    fun inputDot() {
        if (current == "Error" || overwrite) {
            current = "0."
            overwrite = false
        } else if (!current.contains(".")) {
            current = current + "."
        }
    }

    fun inputConstant(value: Double) {
        current = format(value)
        overwrite = pendingOperation == null
    }

    fun applyUnary(operation: String) {
        if (current == "Error" || (overwrite && pendingOperation != null)) {
            return
        }
        val hasPendingOperation = pendingOperation != null
        val value = current.toDouble()
        val result = when (operation) {
            "sqrt" -> {
                if (value < 0.0) {
                    showError()
                    return
                }
                Math.sqrt(value)
            }
            "square" -> value * value
            "sin" -> Math.sin(Math.toRadians(value))
            "cos" -> Math.cos(Math.toRadians(value))
            "tan" -> Math.tan(Math.toRadians(value))
            "log" -> {
                if (value <= 0.0) {
                    showError()
                    return
                }
                Math.log10(value)
            }
            else -> throw IllegalStateException("Operacion no valida")
        }
        if (result.isNaN() || result.isInfinite()) {
            showError()
            return
        }
        current = format(result)
        overwrite = !hasPendingOperation
    }

    fun backspace() {
        if (current == "Error" || overwrite) {
            return
        }
        if (current.length == 1 || (current.length == 2 && current.startsWith("-"))) {
            current = "0"
        } else {
            current = current.substring(0, current.length - 1)
        }
    }

    fun clear() {
        current = "0"
        stored = null
        pendingOperation = null
        overwrite = true
    }

    fun percent() {
        if (current == "Error" || (overwrite && pendingOperation != null)) {
            return
        }
        val hasPendingOperation = pendingOperation != null
        current = format(current.toDouble() / 100.0)
        overwrite = !hasPendingOperation
    }

    fun setOperation(operation: String) {
        if (current == "Error") {
            return
        }
        if (pendingOperation != null && !overwrite) {
            if (!evaluate()) {
                return
            }
        } else if (pendingOperation == null || stored == null) {
            stored = current.toDouble()
        }
        pendingOperation = operation
        overwrite = true
    }

    fun pressEquals() {
        if (current == "Error" || pendingOperation == null || overwrite) {
            return
        }
        val currentExpression = expression
        if (evaluate()) {
            lastExpressionValue = currentExpression
            lastResultValue = current
            calculationCountValue++
            pendingOperation = null
            stored = null
            overwrite = true
        }
    }

    fun evaluateExpression(
        expression: String,
        variables: Map<String, Double> = emptyMap(),
        functions: Map<String, UserFunction> = emptyMap()
    ): String {
        return try {
            val result = ExpressionParser(expression, variables, functions).parse()
            if (result.isNaN() || result.isInfinite()) {
                throw IllegalArgumentException("Resultado no válido")
            }
            current = format(result)
            stored = null
            pendingOperation = null
            overwrite = true
            lastExpressionValue = expression
            lastResultValue = current
            calculationCountValue++
            current
        } catch (e: IllegalArgumentException) {
            showError()
            current
        }
    }

    private fun evaluate(): Boolean {
        val right = current.toDouble()
        val leftValue = stored
        val left = if (leftValue == null) right else leftValue
        val result = when (pendingOperation) {
            "+" -> left + right
            "-" -> left - right
            "*" -> left * right
            "/" -> {
                if (right == 0.0) {
                    showError()
                    return false
                }
                left / right
            }
            "^" -> Math.pow(left, right)
            else -> throw IllegalStateException("Operacion no valida")
        }
        if (result.isNaN() || result.isInfinite()) {
            showError()
            return false
        }
        current = format(result)
        stored = result
        overwrite = true
        return true
    }

    private fun showError() {
        current = "Error"
        stored = null
        pendingOperation = null
        overwrite = true
    }

    private fun operationSymbol(operation: String): String {
        return when (operation) {
            "*" -> "×"
            "/" -> "÷"
            "-" -> "−"
            "^" -> "xʸ"
            else -> operation
        }
    }

    private fun format(value: Double): String {
        if (value == 0.0) {
            return "0"
        }
        return BigDecimal(value, MathContext(12, RoundingMode.HALF_UP))
            .stripTrailingZeros()
            .toPlainString()
    }
}
