package com.alan.calculadora

object UnitConverter {
    private val lengthFactors = mapOf(
        "mm" to 0.001,
        "cm" to 0.01,
        "m" to 1.0,
        "km" to 1000.0,
        "in" to 0.0254,
        "ft" to 0.3048,
        "yd" to 0.9144,
        "mi" to 1609.344
    )

    private val massFactors = mapOf(
        "mg" to 0.000001,
        "g" to 0.001,
        "kg" to 1.0,
        "t" to 1000.0,
        "lb" to 0.45359237,
        "oz" to 0.028349523125
    )

    fun convertLength(value: Double, from: String, to: String): Double {
        return convertWithFactors(value, from, to, lengthFactors)
    }

    fun convertMass(value: Double, from: String, to: String): Double {
        return convertWithFactors(value, from, to, massFactors)
    }

    fun convertTemperature(value: Double, from: String, to: String): Double {
        val celsius = when (from) {
            "C" -> value
            "F" -> (value - 32.0) * 5.0 / 9.0
            "K" -> value - 273.15
            else -> throw IllegalArgumentException("Unidad de temperatura no válida: $from")
        }
        return when (to) {
            "C" -> celsius
            "F" -> celsius * 9.0 / 5.0 + 32.0
            "K" -> celsius + 273.15
            else -> throw IllegalArgumentException("Unidad de temperatura no válida: $to")
        }
    }

    private fun convertWithFactors(value: Double, from: String, to: String, factors: Map<String, Double>): Double {
        val fromFactor = factors[from] ?: throw IllegalArgumentException("Unidad de origen no válida: $from")
        val toFactor = factors[to] ?: throw IllegalArgumentException("Unidad de destino no válida: $to")
        return value * fromFactor / toFactor
    }
}
