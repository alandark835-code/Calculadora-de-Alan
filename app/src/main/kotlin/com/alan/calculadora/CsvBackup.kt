package com.alan.calculadora

object CsvBackup {
    fun toCsv(history: List<String>): String {
        val builder = StringBuilder("calculation\n")
        for (entry in history) {
            builder.append(escape(entry)).append('\n')
        }
        return builder.toString()
    }

    fun fromCsv(text: String): List<String> {
        val result = ArrayList<String>()
        val lines = text.split("\n")
        for (i in 1 until lines.size) {
            val line = lines[i].trim()
            if (line.isNotEmpty()) {
                result.add(unescape(line))
            }
        }
        return result
    }

    private fun escape(value: String): String {
        return if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            "\"" + value.replace("\"", "\"\"") + "\""
        } else {
            value
        }
    }

    private fun unescape(value: String): String {
        val trimmed = value.trim()
        if (trimmed.startsWith("\"") && trimmed.endsWith("\"")) {
            return trimmed.substring(1, trimmed.length - 1).replace("\"\"", "\"")
        }
        return trimmed
    }
}
