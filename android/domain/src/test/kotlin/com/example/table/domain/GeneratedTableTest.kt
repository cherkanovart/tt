package com.example.table.domain

import kotlin.test.Test
import kotlin.test.assertFailsWith

class GeneratedTableTest {
    @Test
    fun typedSizeRejectsDimensionsOutsideTheContract() {
        assertFailsWith<IllegalArgumentException> { TableSize(rows = 1001, columns = 3) }
        assertFailsWith<IllegalArgumentException> { TableSize(rows = 2, columns = 7) }
    }

    @Test
    fun generatedTableRejectsMissingRowsAndRaggedRows() {
        val size = TableSize(rows = 2, columns = 3)

        assertFailsWith<IllegalArgumentException> {
            GeneratedTable(size, listOf(listOf("Apple", "Pear", "Fig")))
        }
        assertFailsWith<IllegalArgumentException> {
            GeneratedTable(size, listOf(listOf("Apple", "Pear", "Fig"), listOf("Kiwi")))
        }
    }
}
