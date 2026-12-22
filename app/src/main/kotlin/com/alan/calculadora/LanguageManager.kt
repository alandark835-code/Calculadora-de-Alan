package com.alan.calculadora

object LanguageManager {
    fun translate(language: String, key: String): String {
        return if (language == "en") english(key) else spanish(key)
    }

    private fun english(key: String): String {
        return when (key) {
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
            "menu_expression" -> "Complete expression"
            "menu_finance" -> "Finance"
            "menu_statistics" -> "Statistics"
            "menu_permutations" -> "Permutations"
            "menu_converter" -> "Converter"
            "menu_fractions" -> "Fractions"
            "menu_bases" -> "Number bases"
            "menu_complex" -> "Complex numbers"
            "menu_matrices" -> "Matrices"
            "menu_variables" -> "Variables"
            "menu_calculus" -> "Calculus"
            "menu_graph" -> "Graph"
            "menu_voice" -> "Voice"
            "menu_export" -> "Export"
            "menu_import" -> "Import"
            "menu_language" -> "Language"
            "menu_themes" -> "Themes"
            "menu_presentation" -> "Presentation"
            "menu_auto_theme" -> "Automatic theme"
            "menu_lock" -> "Lock"
            "menu_customize" -> "Customize"
            "menu_equations" -> "Equations"
            "menu_system" -> "2x2 system"
            "menu_roots" -> "Numerical roots"
            "menu_regression" -> "Regression"
            "menu_export_csv" -> "Export CSV"
            "menu_import_csv" -> "Import CSV"
            "menu_export_graph" -> "Export graph"
            else -> key
        }
    }

    private fun spanish(key: String): String {
        return when (key) {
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
            "menu_expression" -> "Expresión completa"
            "menu_finance" -> "Finanzas"
            "menu_statistics" -> "Estadística"
            "menu_permutations" -> "Permutaciones"
            "menu_converter" -> "Conversor"
            "menu_fractions" -> "Fracciones"
            "menu_bases" -> "Bases"
            "menu_complex" -> "Complejos"
            "menu_matrices" -> "Matrices"
            "menu_variables" -> "Variables"
            "menu_calculus" -> "Cálculo"
            "menu_graph" -> "Gráfica"
            "menu_voice" -> "Voz"
            "menu_export" -> "Exportar"
            "menu_import" -> "Importar"
            "menu_language" -> "Idioma"
            "menu_themes" -> "Temas"
            "menu_presentation" -> "Presentación"
            "menu_auto_theme" -> "Tema automático"
            "menu_lock" -> "Bloqueo"
            "menu_customize" -> "Personalizar"
            "menu_equations" -> "Ecuaciones"
            "menu_system" -> "Sistema 2x2"
            "menu_roots" -> "Raíces numéricas"
            "menu_regression" -> "Regresión"
            "menu_export_csv" -> "Exportar CSV"
            "menu_import_csv" -> "Importar CSV"
            "menu_export_graph" -> "Exportar gráfica"
            else -> key
        }
    }
}
