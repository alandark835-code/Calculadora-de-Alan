package com.alan.calculadora

object EquationSolver {
    fun solveLinear(a: Double, b: Double, c: Double): Double {
        require(a != 0.0) { "El coeficiente principal no puede ser cero" }
        return (c - b) / a
    }

    fun solveQuadratic(a: Double, b: Double, c: Double): List<Double> {
        require(a != 0.0) { "El coeficiente principal no puede ser cero" }
        val discriminant = b * b - 4.0 * a * c
        if (discriminant < 0.0) {
            return emptyList()
        }
        if (discriminant == 0.0) {
            return listOf(-b / (2.0 * a))
        }
        val root = Math.sqrt(discriminant)
        return listOf((-b - root) / (2.0 * a), (-b + root) / (2.0 * a)).sorted()
    }

    fun solveSystem2(a1: Double, b1: Double, c1: Double, a2: Double, b2: Double, c2: Double): Pair<Double, Double> {
        val determinant = a1 * b2 - a2 * b1
        require(determinant != 0.0) { "El sistema no tiene solución única" }
        val x = (c1 * b2 - c2 * b1) / determinant
        val y = (a1 * c2 - a2 * c1) / determinant
        return x to y
    }

    fun numericalRoots(
        expression: String,
        variable: String,
        from: Double,
        to: Double,
        steps: Int,
        variables: Map<String, Double>,
        functions: Map<String, UserFunction>
    ): List<Double> {
        require(steps > 1) { "Se necesitan al menos dos pasos" }
        val result = ArrayList<Double>()
        val h = (to - from) / steps
        var previousX = from
        var previousY = evaluate(expression, variable, previousX, variables, functions)
        for (i in 1..steps) {
            val x = from + i * h
            val y = evaluate(expression, variable, x, variables, functions)
            if (previousY == 0.0) {
                result.add(previousX)
            }
            if (y == 0.0 || (previousY < 0.0 && y > 0.0) || (previousY > 0.0 && y < 0.0)) {
                val root = bisect(expression, variable, previousX, x, variables, functions)
                var duplicate = false
                for (existing in result) {
                    if (Math.abs(existing - root) < 0.001) {
                        duplicate = true
                    }
                }
                if (!duplicate) {
                    result.add(root)
                }
            }
            previousX = x
            previousY = y
        }
        val sorted = result.sorted()
        val clustered = ArrayList<Double>()
        for (root in sorted) {
            if (clustered.isEmpty() || Math.abs(root - clustered[clustered.lastIndex]) >= 0.001) {
                clustered.add(root)
            }
        }
        return clustered
    }

    private fun evaluate(
        expression: String,
        variable: String,
        x: Double,
        variables: Map<String, Double>,
        functions: Map<String, UserFunction>
    ): Double {
        val localVariables = HashMap<String, Double>(variables)
        localVariables[variable] = x
        return ExpressionParser(expression, localVariables, functions).parse()
    }

    private fun bisect(
        expression: String,
        variable: String,
        from: Double,
        to: Double,
        variables: Map<String, Double>,
        functions: Map<String, UserFunction>
    ): Double {
        var left = from
        var right = to
        var leftValue = evaluate(expression, variable, left, variables, functions)
        for (i in 0 until 100) {
            val middle = (left + right) / 2.0
            val middleValue = evaluate(expression, variable, middle, variables, functions)
            if (Math.abs(middleValue) < 0.000001 || Math.abs(right - left) < 0.000001) {
                return middle
            }
            if ((leftValue < 0.0 && middleValue > 0.0) || (leftValue > 0.0 && middleValue < 0.0)) {
                right = middle
            } else {
                left = middle
                leftValue = middleValue
            }
        }
        return (left + right) / 2.0
    }
}
