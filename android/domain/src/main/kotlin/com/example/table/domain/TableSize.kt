package com.example.table.domain

val ValidRows = 1..1000
val ValidColumns = 1..6

data class TableSize(val rows: Int, val columns: Int) {
    init {
        require(rows in ValidRows) { "Rows must be in ${ValidRows.first}..${ValidRows.last}" }
        require(columns in ValidColumns) { "Columns must be in ${ValidColumns.first}..${ValidColumns.last}" }
    }
}

fun parseRowCount(input: String): Int? =
    input.toIntOrNull()?.takeIf { it in ValidRows }

fun parseColumnCount(input: String): Int? =
    input.toIntOrNull()?.takeIf { it in ValidColumns }
