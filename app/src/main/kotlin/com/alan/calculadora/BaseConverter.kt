package com.alan.calculadora

object BaseConverter {
    fun fromBase(text: String, base: Int): Long {
        require(base == 2 || base == 8 || base == 10 || base == 16) { "Base no soportada" }
        return java.lang.Long.parseLong(text.trim(), base)
    }

    fun toBase(value: Long, base: Int): String {
        require(base == 2 || base == 8 || base == 10 || base == 16) { "Base no soportada" }
        return java.lang.Long.toString(value, base).uppercase()
    }
}
