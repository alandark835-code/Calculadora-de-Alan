package com.alan.calculadora

class UserFunction(
    val parameter: String,
    val expression: String,
    private val variables: Map<String, Double>,
    private val functions: Map<String, UserFunction>
) {
    fun evaluate(argument: Double): Double {
        val localVariables = HashMap<String, Double>(variables)
        localVariables[parameter] = argument
        return ExpressionParser(expression, localVariables, functions).parse()
    }
}
