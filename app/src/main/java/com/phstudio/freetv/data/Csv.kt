package com.phstudio.freetv.data

/** RFC 4180 quoting, including embedded newlines; accepts legacy unquoted rows. */
object Csv {
    fun row(values: List<String>): String = values.joinToString(",") {
        "\"${it.replace("\"", "\"\"")}\""
    }

    fun read(text: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val row = mutableListOf<String>()
        val field = StringBuilder()
        var quoted = false
        var i = 0
        fun endField() { row.add(field.toString()); field.setLength(0) }
        fun endRow() { endField(); rows.add(row.toList()); row.clear() }
        while (i < text.length) {
            val c = text[i]
            when {
                c == '"' && quoted && i + 1 < text.length && text[i + 1] == '"' -> { field.append('"'); i++ }
                c == '"' && (quoted || field.isEmpty()) -> quoted = !quoted
                c == ',' && !quoted -> endField()
                (c == '\n' || c == '\r') && !quoted -> {
                    endRow()
                    if (c == '\r' && i + 1 < text.length && text[i + 1] == '\n') i++
                }
                else -> field.append(c)
            }
            i++
        }
        if (!quoted && (field.isNotEmpty() || row.isNotEmpty())) endRow()
        return rows
    }
}
