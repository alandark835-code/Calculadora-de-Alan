package com.alan.calculadora

class ExpressionParser(
    private val input: String,
    private val variables: Map<String, Double> = emptyMap(),
    private val functions: Map<String, UserFunction> = emptyMap()
) {
    private var position = 0

    fun parse(): Double {
        val value = parseExpression()
        skipWhitespace()
        if (position != input.length) {
            throw IllegalArgumentException("Expresión no válida")
        }
        return value
    }

    private fun parseExpression(): Double = parseAddSub()

    private fun parseAddSub(): Double {
        var value = parseMulDiv()
        while (true) {
            skipWhitespace()
            when {
                match('+') -> value += parseMulDiv()
                match('-') -> value -= parseMulDiv()
                else -> return value
            }
        }
    }

    private fun parseMulDiv(): Double {
        var value = parsePower()
        while (true) {
            skipWhitespace()
            when {
                match('*') -> value *= parsePower()
                match('/') -> {
                    val divisor = parsePower()
                    if (divisor == 0.0) {
                        throw IllegalArgumentException("División por cero")
                    }
                    value /= divisor
                }
                else -> return value
            }
        }
    }

    private fun parsePower(): Double {
        val base = parseUnary()
        skipWhitespace()
        if (match('^')) {
            return Math.pow(base, parsePower())
        }
        return base
    }

    private fun parseUnary(): Double {
        skipWhitespace()
        if (match('+')) {
            return parseUnary()
        }
        if (match('-')) {
            return -parseUnary()
        }
        return parsePrimary()
    }

    private fun parsePrimary(): Double {
        skipWhitespace()
        if (match('(')) {
            val value = parseExpression()
            skipWhitespace()
            if (!match(')')) {
                throw IllegalArgumentException("Paréntesis no cerrados")
            }
            return value
        }
        if (position < input.length && input[position].isLetter()) {
            val identifier = parseIdentifier()
            return when (identifier) {
                "pi" -> Math.PI
                "e" -> Math.E
                "sqrt", "sin", "cos", "tan", "log" -> applyFunction(identifier, parsePrimary())
                else -> {
                    val userFunction = functions[identifier]
                    if (userFunction != null) {
                        userFunction.evaluate(parsePrimary())
                    } else {
                        val variableValue = variables[identifier]
                        if (variableValue == null) {
                            throw IllegalArgumentException("Identificador desconocido: $identifier")
                        }
                        variableValue
                    }
                }
            }
        }
        return parseNumber()
    }

    private fun parseIdentifier(): String {
        val start = position
        while (position < input.length && input[position].isLetter()) {
            position++
        }
        return input.substring(start, position)
    }

    private fun parseNumber(): Double {
        val start = position
        var dots = 0
        while (position < input.length) {
            val char = input[position]
            if (char.isDigit()) {
                position++
            } else if (char == '.') {
                dots++
                position++
            } else {
                break
            }
        }
        if (start == position || dots > 1) {
            throw IllegalArgumentException("Número no válido")
        }
        return input.substring(start, position).toDouble()
    }

    private fun applyFunction(name: String, value: Double): Double {
        return when (name) {
            "sqrt" -> {
                if (value < 0.0) {
                    throw IllegalArgumentException("Raíz de negativo")
                }
                Math.sqrt(value)
            }
            "sin" -> Math.sin(Math.toRadians(value))
            "cos" -> Math.cos(Math.toRadians(value))
            "tan" -> Math.tan(Math.toRadians(value))
            "log" -> {
                if (value <= 0.0) {
                    throw IllegalArgumentException("Logaritmo de no positivo")
                }
                Math.log10(value)
            }
            else -> throw IllegalArgumentException("Función desconocida")
        }
    }

    private fun match(char: Char): Boolean {
        skipWhitespace()
        if (position < input.length && input[position] == char) {
            position++
            return true
        }
        return false
    }

    private fun skipWhitespace() {
        while (position < input.length && input[position].isWhitespace()) {
            position++
        }
    }
}
