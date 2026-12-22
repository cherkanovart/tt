package com.example.table.ui

import java.util.UUID
import kotlinx.collections.immutable.PersistentSet
import kotlinx.collections.immutable.persistentHashSetOf

internal sealed interface TableUiState {
    data object Idle : TableUiState
    data object Loading : TableUiState
    data object Failed : TableUiState
    data class Ready(
        val cells: List<List<String>>,
        val highlightedCells: PersistentSet<CellPosition> = persistentHashSetOf(),
        val editingCell: CellPosition? = null,
        val sessionId: String = UUID.randomUUID().toString(),
    ) : TableUiState
}

internal data class CellPosition(val row: Int, val column: Int)
