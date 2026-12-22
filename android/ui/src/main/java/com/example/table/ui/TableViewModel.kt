package com.example.table.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.table.domain.TableGenerationException
import com.example.table.domain.TableRepository
import com.example.table.domain.TableSize
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TableViewModel(private val tableRepository: TableRepository) : ViewModel() {
    private val mutableUiState = MutableStateFlow<TableUiState>(TableUiState.Idle)
    internal val uiState: StateFlow<TableUiState> = mutableUiState.asStateFlow()

    internal fun startEditing(position: CellPosition) = updateTable { it.copy(editingCell = position) }

    internal fun cancelEditing() = updateTable { it.copy(editingCell = null) }

    internal fun saveCellText(text: String) = updateTable { table ->
        val position = table.editingCell ?: return@updateTable table
        val cells = table.cells.toMutableList()
        val row = cells[position.row].toMutableList()
        row[position.column] = text
        cells[position.row] = row
        table.copy(cells = cells, editingCell = null)
    }

    internal fun toggleCell(position: CellPosition) = updateTable { table ->
        val highlightedCells = if (position in table.highlightedCells) {
            table.highlightedCells.remove(position)
        } else {
            table.highlightedCells.add(position)
        }
        table.copy(highlightedCells = highlightedCells)
    }

    internal fun closeTable() = updateTable { TableUiState.Idle }

    internal fun generate(size: TableSize) {
        val previous = mutableUiState.value
        if (previous != TableUiState.Idle && previous != TableUiState.Failed) return
        if (!mutableUiState.compareAndSet(previous, TableUiState.Loading)) return

        viewModelScope.launch {
            mutableUiState.value = try {
                TableUiState.Ready(tableRepository.generate(size).cells)
            } catch (_: TableGenerationException) {
                TableUiState.Failed
            }
        }
    }

    private inline fun updateTable(update: (TableUiState.Ready) -> TableUiState) {
        mutableUiState.update { state ->
            if (state is TableUiState.Ready) update(state) else state
        }
    }
}
