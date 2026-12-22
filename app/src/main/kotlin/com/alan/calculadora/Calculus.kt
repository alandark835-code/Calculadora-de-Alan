package com.alan.calculadora

object Calculus {
    fun derivative(
        expression: String,
        variable: String,
        x: Double,
        variables: Map<String, Double>,
        functions: Map<String, UserFunction>
    ): Double {
        val h = 0.000001
        val localVariables = HashMap<String, Double>(variables)
        localVariables[variable] = x + h
        val upper = ExpressionParser(expression, localVariables, functions).parse()
        localVariables[variable] = x - h
        val lower = ExpressionParser(expression, localVariables, functions).parse()
        return (upper - lower) / (2.0 * h)
    }

    fun integral(
        expression: String,
        variable: String,
        from: Double,
        to: Double,
        steps: Int,
        variables: Map<String, Double>,
        functions: Map<String, UserFunction>
    ): Double {
        require(steps > 0) { "Los pasos deben ser mayores que cero" }
        val n = if (steps % 2 == 0) steps else steps + 1
        val h = (to - from) / n
        var sum = 0.0
        for (i in 0..n) {
            val x = from + i * h
            val localVariables = HashMap<String, Double>(variables)
            localVariables[variable] = x
            val value = ExpressionParser(expression, localVariables, functions).parse()
            val coefficient = when {
                i == 0 || i == n -> 1.0
                i % 2 == 0 -> 2.0
                else -> 4.0
            }
            sum += coefficient * value
        }
        return sum * h / 3.0
    }
}
