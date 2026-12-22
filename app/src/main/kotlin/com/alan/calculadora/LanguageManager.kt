package com.alan.calculadora

object LanguageManager {
    fun translate(language: String, key: String): String {
        return if (language == "en") {
            when (key) {
                "history" -> "History"
                "scientific" -> "Scientific"
                "basic" -> "Basic"
                "light" -> "Light"
                "dark" -> "Dark"
                "copy" -> "Copy"
                "more" -> "More"
                "calculate" -> "Calculate"
                "cancel" -> "Cancel"
                "close" -> "Close"
                else -> key
            }
        } else {
            when (key) {
                "history" -> "Historial"
                "scientific" -> "Científica"
                "basic" -> "Básica"
                "light" -> "Claro"
                "dark" -> "Oscuro"
                "copy" -> "Copiar"
                "more" -> "Más"
                "calculate" -> "Calcular"
                "cancel" -> "Cancelar"
                "close" -> "Cerrar"
                else -> key
            }
        }
    }
}
