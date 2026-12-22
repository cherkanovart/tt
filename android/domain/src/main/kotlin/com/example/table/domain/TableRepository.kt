package com.example.table.domain

fun interface TableRepository {
    @Throws(TableGenerationException::class)
    suspend fun generate(size: TableSize): GeneratedTable
}

class TableGenerationException(cause: Throwable? = null) :
    Exception("Could not generate the table", cause)
