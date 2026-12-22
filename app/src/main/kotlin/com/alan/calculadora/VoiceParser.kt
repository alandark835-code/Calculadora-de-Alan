package com.alan.calculadora

object VoiceParser {
    fun parse(text: String): String {
        var result = text.lowercase().trim()
        val numbers = listOf(
            "cincuenta" to "50",
            "treinta" to "30",
            "cuarenta" to "40",
            "sesenta" to "60",
            "setenta" to "70",
            "ochenta" to "80",
            "noventa" to "90",
            "cien" to "100",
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
        result = result.replace(Regex("\\bveces\\b"), "*")
        result = result.replace(Regex("\\bdividido\\b"), "/")
        result = result.replace("más", "+")
        result = result.replace(Regex("\\bpunto\\b"), ".")
        result = result.replace(Regex("\\bnegativo\\b"), "-")
        result = result.replace(Regex("\\bigual\\b"), "")
        result = result.replace(Regex("\\s*\\.\\s*"), ".")
        result = result.replace(Regex("\\s+"), " ")
        return result.trim()
    }
}
