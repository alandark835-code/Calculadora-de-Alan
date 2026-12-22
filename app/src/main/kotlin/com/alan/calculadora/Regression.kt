package com.alan.calculadora

data class RegressionResult(val slope: Double, val intercept: Double, val rSquared: Double)

object Regression {
    fun linear(xs: List<Double>, ys: List<Double>): RegressionResult {
        require(xs.size == ys.size && xs.size >= 2) { "Se necesitan al menos dos pares de valores" }
        val n = xs.size
        var sumX = 0.0
        var sumY = 0.0
        var sumXY = 0.0
        var sumXX = 0.0
        for (i in xs.indices) {
            sumX += xs[i]
            sumY += ys[i]
            sumXY += xs[i] * ys[i]
            sumXX += xs[i] * xs[i]
        }
        val denominator = n * sumXX - sumX * sumX
        require(denominator != 0.0) { "Los valores de x no pueden ser todos iguales" }
        val slope = (n * sumXY - sumX * sumY) / denominator
        val intercept = (sumY - slope * sumX) / n
        val meanY = sumY / n
        var totalSquares = 0.0
        var residualSquares = 0.0
        for (i in xs.indices) {
            val predicted = slope * xs[i] + intercept
            totalSquares += (ys[i] - meanY) * (ys[i] - meanY)
            residualSquares += (ys[i] - predicted) * (ys[i] - predicted)
        }
        val rSquared = if (totalSquares == 0.0) 1.0 else 1.0 - residualSquares / totalSquares
        return RegressionResult(slope, intercept, rSquared)
    }

    fun confidenceInterval(values: List<Double>, z: Double = 1.96): Pair<Double, Double> {
        require(values.isNotEmpty()) { "Debes ingresar al menos un valor" }
        val mean = StatisticsCalculator.mean(values)
        val standardDeviation = StatisticsCalculator.standardDeviation(values, false)
        val margin = z * standardDeviation / Math.sqrt(values.size.toDouble())
        return (mean - margin) to (mean + margin)
    }
}
