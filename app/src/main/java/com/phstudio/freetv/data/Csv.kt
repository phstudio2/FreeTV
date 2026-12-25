package com.phstudio.freetv.data

import java.io.Reader

/** RFC 4180 quoting, including embedded newlines; accepts legacy unquoted rows. */
object Csv {
    // Leave room for UTF-8 encoding and SQLite cursor overhead on older devices.
    private const val MAX_CUSTOM_ROW_CHARS = 512 * 1024

    fun row(values: List<String>): String = values.joinToString(",") {
        "\"${it.replace("\"", "\"\"")}\""
    }

    fun read(text: String): List<List<String>> = buildList {
        readRows(text.reader()) { add(it) }
    }

    fun readCustom(reader: Reader, insert: (name: String, logo: String, url: String) -> Unit) {
        var count = 0
        var first = true
        readRows(reader, strict = true) { fields ->
            if (fields.size == 1 && fields[0].isBlank()) return@readRows
            val header = first && fields == listOf("id", "name", "logo", "url")
            first = false
            if (header) return@readRows
            require(fields.size == 4 && fields[3].isNotBlank()) { "Invalid channel row" }
            insert(fields[1], fields[2], fields[3])
            count++
        }
        require(count > 0) { "No channels in backup" }
    }

    internal fun readRows(reader: Reader, strict: Boolean = false, consume: (List<String>) -> Unit) {
        val input = reader.buffered()
        val row = mutableListOf<String>()
        val field = StringBuilder()
        var rowLength = 0
        var quoted = false
        var afterQuote = false
        fun endField() {
            row.add(field.toString())
            field.setLength(0)
            afterQuote = false
        }
        fun endRow() {
            endField()
            consume(row.toList())
            row.clear()
            rowLength = 0
        }
        var next = input.read()
        if (next == 0xFEFF) next = input.read()
        while (next != -1) {
            val c = next.toChar()
            next = input.read()
            if (strict) {
                // Bound memory even if a non-CSV document is selected.
                rowLength++
                require(c != '\u0000' && rowLength <= MAX_CUSTOM_ROW_CHARS && row.size < 4)
            }
            when {
                quoted && c == '"' && next == '"'.code -> {
                    field.append('"')
                    next = input.read()
                }
                quoted && c == '"' -> { quoted = false; afterQuote = true }
                quoted -> field.append(c)
                c == ',' -> endField()
                c == '\n' || c == '\r' -> {
                    endRow()
                    if (c == '\r' && next == '\n'.code) next = input.read()
                }
                c == '"' && field.isEmpty() && !afterQuote -> quoted = true
                else -> {
                    require(!strict || (!afterQuote && c != '"')) { "Invalid CSV quoting" }
                    field.append(c)
                }
            }
        }
        require(!strict || !quoted) { "Unclosed CSV field" }
        if (!quoted && (field.isNotEmpty() || row.isNotEmpty() || afterQuote)) endRow()
    }
}
