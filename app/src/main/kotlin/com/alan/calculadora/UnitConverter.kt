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

    private val areaFactors = mapOf(
        "mm2" to 0.000001,
        "cm2" to 0.0001,
        "m2" to 1.0,
        "km2" to 1000000.0,
        "in2" to 0.00064516,
        "ft2" to 0.09290304,
        "acre" to 4046.8564224,
        "ha" to 10000.0
    )

    private val volumeFactors = mapOf(
        "mm3" to 0.000000001,
        "cm3" to 0.000001,
        "m3" to 1.0,
        "km3" to 1000000000.0,
        "in3" to 0.000016387064,
        "ft3" to 0.028316846592,
        "l" to 0.001,
        "gal" to 0.003785411784
    )

    private val speedFactors = mapOf(
        "m/s" to 1.0,
        "km/h" to 1.0 / 3.6,
        "mph" to 0.44704,
        "knot" to 0.5144444444444444
    )

    private val timeFactors = mapOf(
        "ms" to 0.001,
        "s" to 1.0,
        "min" to 60.0,
        "h" to 3600.0,
        "day" to 86400.0
    )

    private val pressureFactors = mapOf(
        "Pa" to 1.0,
        "kPa" to 1000.0,
        "bar" to 100000.0,
        "atm" to 101325.0,
        "psi" to 6894.757293168
    )

    private val energyFactors = mapOf(
        "J" to 1.0,
        "kJ" to 1000.0,
        "cal" to 4.184,
        "kcal" to 4184.0,
        "Wh" to 3600.0,
        "kWh" to 3600000.0
    )

    private val dataFactors = mapOf(
        "B" to 1.0,
        "KB" to 1000.0,
        "MB" to 1000000.0,
        "GB" to 1000000000.0,
        "KiB" to 1024.0,
        "MiB" to 1048576.0,
        "GiB" to 1073741824.0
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

    fun convertArea(value: Double, from: String, to: String): Double {
        return convertWithFactors(value, from, to, areaFactors)
    }

    fun convertVolume(value: Double, from: String, to: String): Double {
        return convertWithFactors(value, from, to, volumeFactors)
    }

    fun convertSpeed(value: Double, from: String, to: String): Double {
        return convertWithFactors(value, from, to, speedFactors)
    }

    fun convertTime(value: Double, from: String, to: String): Double {
        return convertWithFactors(value, from, to, timeFactors)
    }

    fun convertPressure(value: Double, from: String, to: String): Double {
        return convertWithFactors(value, from, to, pressureFactors)
    }

    fun convertEnergy(value: Double, from: String, to: String): Double {
        return convertWithFactors(value, from, to, energyFactors)
    }

    fun convertData(value: Double, from: String, to: String): Double {
        return convertWithFactors(value, from, to, dataFactors)
    }

    private fun convertWithFactors(value: Double, from: String, to: String, factors: Map<String, Double>): Double {
        val fromFactor = factors[from] ?: throw IllegalArgumentException("Unidad de origen no válida: $from")
        val toFactor = factors[to] ?: throw IllegalArgumentException("Unidad de destino no válida: $to")
        return value * fromFactor / toFactor
    }
}
