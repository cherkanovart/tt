package com.example.table.domain

data class GeneratedTable(val size: TableSize, val cells: List<List<String>>) {
    init {
        require(cells.size == size.rows && cells.all { it.size == size.columns }) {
            "Table cells must match the requested dimensions"
        }
    }
}
