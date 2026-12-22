package com.alan.calculadora

import java.math.BigInteger

object StatisticsCalculator {
    fun mean(values: List<Double>): Double {
        require(values.isNotEmpty()) { "Debes ingresar al menos un valor" }
        var sum = 0.0
        for (value in values) {
            sum += value
        }
        return sum / values.size
    }

    fun median(values: List<Double>): Double {
        require(values.isNotEmpty()) { "Debes ingresar al menos un valor" }
        val sorted = values.sorted()
        val middle = sorted.size / 2
        return if (sorted.size % 2 == 1) {
            sorted[middle]
        } else {
            (sorted[middle - 1] + sorted[middle]) / 2.0
        }
    }

    fun mode(values: List<Double>): List<Double> {
        require(values.isNotEmpty()) { "Debes ingresar al menos un valor" }
        val frequencies = HashMap<Double, Int>()
        for (value in values) {
            val count = frequencies[value] ?: 0
            frequencies[value] = count + 1
        }
        var max = 0
        for (count in frequencies.values) {
            if (count > max) {
                max = count
            }
        }
        if (max == 1) {
            return emptyList()
        }
        val result = ArrayList<Double>()
        for ((value, count) in frequencies) {
            if (count == max) {
                result.add(value)
            }
        }
        result.sort()
        return result
    }

    fun standardDeviation(values: List<Double>, sample: Boolean): Double {
        require(values.isNotEmpty()) { "Debes ingresar al menos un valor" }
        if (sample && values.size < 2) {
            throw IllegalArgumentException("La desviación muestral necesita al menos dos valores")
        }
        val average = mean(values)
        var sum = 0.0
        for (value in values) {
            val difference = value - average
            sum += difference * difference
        }
        val denominator = if (sample) values.size - 1 else values.size
        return Math.sqrt(sum / denominator)
    }

    fun permutations(n: Int, r: Int): BigInteger {
        require(n >= 0 && r >= 0 && r <= n) { "Valores de n y r no válidos" }
        var result = BigInteger.ONE
        for (i in 0 until r) {
            result = result.multiply(BigInteger.valueOf((n - i).toLong()))
        }
        return result
    }

    fun combinations(n: Int, r: Int): BigInteger {
        require(n >= 0 && r >= 0 && r <= n) { "Valores de n y r no válidos" }
        val k = if (r < n - r) r else n - r
        var result = BigInteger.ONE
        for (i in 1..k) {
            result = result.multiply(BigInteger.valueOf((n - k + i).toLong()))
                .divide(BigInteger.valueOf(i.toLong()))
        }
        return result
    }
}
