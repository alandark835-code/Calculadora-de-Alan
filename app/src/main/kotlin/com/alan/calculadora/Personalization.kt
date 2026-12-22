package com.alan.calculadora

object Personalization {
    fun parseHexColor(hex: String): Int {
        val clean = hex.trim().removePrefix("#")
        require(clean.length == 6 || clean.length == 8) { "Color hexadecimal no válido" }
        val value = clean.toLong(16).toInt()
        return if (clean.length == 6) value or 0xFF000000.toInt() else value
    }

    fun colorToHex(color: Int): String {
        val hex = Integer.toHexString(color and 0xFFFFFF).uppercase()
        return "#" + "0".repeat(6 - hex.length) + hex
    }

    fun columns(count: Int): Int {
        require(count in 2..4) { "Columnas no válidas" }
        return count
    }
}
