package com.example.table.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TableSizeValidationTest {
    @Test
    fun boundariesAreAcceptedForEachDimension() {
        assertEquals(1, parseRowCount("1"))
        assertEquals(1000, parseRowCount("1000"))
        assertEquals(1, parseColumnCount("1"))
        assertEquals(6, parseColumnCount("6"))
    }

    @Test
    fun valuesOutsideEachDimensionAreRejected() {
        for (value in listOf("-1", "0", "1001")) {
            assertNull(parseRowCount(value), "Rows accepted $value")
        }
        for (value in listOf("-1", "0", "7", "1000")) {
            assertNull(parseColumnCount(value), "Columns accepted $value")
        }
    }

    @Test
    fun missingFractionalNonnumericAndOverflowingInputAreRejected() {
        for (value in listOf("", " ", "1.5", "one", "2147483648")) {
            assertNull(parseRowCount(value), "Rows accepted $value")
            assertNull(parseColumnCount(value), "Columns accepted $value")
        }
    }
}
