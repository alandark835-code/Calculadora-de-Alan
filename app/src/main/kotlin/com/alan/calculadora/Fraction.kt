package com.alan.calculadora

import java.math.BigInteger

class Fraction(numerator: BigInteger, denominator: BigInteger) {
    val numerator: BigInteger
    val denominator: BigInteger

    init {
        require(denominator != BigInteger.ZERO) { "Denominador cero" }
        var n = numerator
        var d = denominator
        if (d < BigInteger.ZERO) {
            n = n.negate()
            d = d.negate()
        }
        val gcd = n.abs().gcd(d.abs())
        if (gcd != BigInteger.ONE) {
            n = n.divide(gcd)
            d = d.divide(gcd)
        }
        this.numerator = n
        this.denominator = d
    }

    fun add(other: Fraction): Fraction {
        return Fraction(
            numerator.multiply(other.denominator).add(other.numerator.multiply(denominator)),
            denominator.multiply(other.denominator)
        )
    }

    fun subtract(other: Fraction): Fraction {
        return add(other.negate())
    }

    fun multiply(other: Fraction): Fraction {
        return Fraction(numerator.multiply(other.numerator), denominator.multiply(other.denominator))
    }

    fun divide(other: Fraction): Fraction {
        require(other.numerator != BigInteger.ZERO) { "División por cero" }
        return Fraction(numerator.multiply(other.denominator), denominator.multiply(other.numerator))
    }

    fun negate(): Fraction {
        return Fraction(numerator.negate(), denominator)
    }

    fun toDouble(): Double {
        return numerator.toDouble() / denominator.toDouble()
    }

    override fun toString(): String {
        return if (denominator == BigInteger.ONE) numerator.toString() else "$numerator/$denominator"
    }

    companion object {
        fun of(numerator: Long, denominator: Long): Fraction {
            return Fraction(BigInteger.valueOf(numerator), BigInteger.valueOf(denominator))
        }

        fun parse(text: String): Fraction {
            val trimmed = text.trim()
            if (trimmed.contains("/")) {
                val parts = trimmed.split("/")
                if (parts.size != 2) {
                    throw IllegalArgumentException("Fracción no válida")
                }
                return Fraction(BigInteger(parts[0].trim()), BigInteger(parts[1].trim()))
            }
            return Fraction(BigInteger(trimmed), BigInteger.ONE)
        }
    }
}
