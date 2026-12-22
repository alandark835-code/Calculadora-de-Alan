package com.alan.calculadora

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

object FinancialCalculator {
    fun compoundInterest(principal: Double, annualRatePercent: Double, years: Double): Double {
        require(principal >= 0.0) { "El capital no puede ser negativo" }
        require(years >= 0.0) { "Los años no pueden ser negativos" }
        return principal * Math.pow(1.0 + annualRatePercent / 100.0, years)
    }

    fun loanPayment(principal: Double, annualRatePercent: Double, months: Int): Double {
        require(principal >= 0.0) { "El capital no puede ser negativo" }
        require(months > 0) { "Los meses deben ser mayores que cero" }
        val monthlyRate = annualRatePercent / 100.0 / 12.0
        if (monthlyRate == 0.0) {
            return principal / months
        }
        return principal * monthlyRate / (1.0 - Math.pow(1.0 + monthlyRate, -months.toDouble()))
    }

    fun vat(amount: Double, ratePercent: Double): Double {
        require(amount >= 0.0) { "El monto no puede ser negativo" }
        return amount * (1.0 + ratePercent / 100.0)
    }

    fun tip(amount: Double, tipPercent: Double): Double {
        require(amount >= 0.0) { "El monto no puede ser negativo" }
        return amount * tipPercent / 100.0
    }

    fun format(value: Double): String {
        if (value.isNaN() || value.isInfinite()) {
            return "Error"
        }
        if (value == 0.0) {
            return "0"
        }
        return BigDecimal(value, MathContext(12, RoundingMode.HALF_UP))
            .stripTrailingZeros()
            .toPlainString()
    }
}
