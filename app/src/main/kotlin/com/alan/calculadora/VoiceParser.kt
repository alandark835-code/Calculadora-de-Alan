package com.alan.calculadora

object VoiceParser {
    fun parse(text: String): String {
        var result = text.lowercase().trim()
        val numbers = listOf(
            "diecisiete" to "17",
            "diecinueve" to "19",
            "dieciséis" to "16",
            "dieciocho" to "18",
            "catorce" to "14",
            "cuatro" to "4",
            "veinte" to "20",
            "quince" to "15",
            "cinco" to "5",
            "siete" to "7",
            "nueve" to "9",
            "trece" to "13",
            "cero" to "0",
            "ocho" to "8",
            "seis" to "6",
            "diez" to "10",
            "doce" to "12",
            "once" to "11",
            "tres" to "3",
            "uno" to "1",
            "dos" to "2"
        )
        for ((word, number) in numbers) {
            result = result.replace(word, number)
        }
        result = result.replace(Regex("\\bmas\\b"), "+")
        result = result.replace(Regex("\\bmenos\\b"), "-")
        result = result.replace(Regex("\\bpor\\b"), "*")
        result = result.replace(Regex("\\bentre\\b"), "/")
        result = result.replace(Regex("\\bigual\\b"), "")
        result = result.replace(Regex("\\s+"), " ")
        return result.trim()
    }
}
