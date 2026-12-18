package com.example.table.domain

val ValidRows = 1..1000
val ValidColumns = 1..6

fun parseRowCount(input: String): Int? =
    input.toIntOrNull()?.takeIf { it in ValidRows }

fun parseColumnCount(input: String): Int? =
    input.toIntOrNull()?.takeIf { it in ValidColumns }
