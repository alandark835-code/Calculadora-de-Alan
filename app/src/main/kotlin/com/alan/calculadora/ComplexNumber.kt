package com.alan.calculadora

data class ComplexNumber(val real: Double, val imaginary: Double) {
    fun add(other: ComplexNumber): ComplexNumber {
        return ComplexNumber(real + other.real, imaginary + other.imaginary)
    }

    fun subtract(other: ComplexNumber): ComplexNumber {
        return ComplexNumber(real - other.real, imaginary - other.imaginary)
    }

    fun multiply(other: ComplexNumber): ComplexNumber {
        return ComplexNumber(
            real * other.real - imaginary * other.imaginary,
            real * other.imaginary + imaginary * other.real
        )
    }

    fun divide(other: ComplexNumber): ComplexNumber {
        val denominator = other.real * other.real + other.imaginary * other.imaginary
        if (denominator == 0.0) {
            throw IllegalArgumentException("División por cero")
        }
        return ComplexNumber(
            (real * other.real + imaginary * other.imaginary) / denominator,
            (imaginary * other.real - real * other.imaginary) / denominator
        )
    }

    fun modulus(): Double {
        return Math.sqrt(real * real + imaginary * imaginary)
    }

    fun argument(): Double {
        return Math.atan2(imaginary, real)
    }

    override fun toString(): String {
        val realPart = FinancialCalculator.format(real)
        val imaginaryPart = FinancialCalculator.format(Math.abs(imaginary))
        return if (imaginary < 0.0) {
            "($realPart - ${imaginaryPart}i)"
        } else {
            "($realPart + ${imaginaryPart}i)"
        }
    }

    companion object {
        fun parse(text: String): ComplexNumber {
            val parts = text.split(",")
            if (parts.size != 2) {
                throw IllegalArgumentException("Número complejo no válido")
            }
            return ComplexNumber(parts[0].trim().toDouble(), parts[1].trim().toDouble())
        }
    }
}
