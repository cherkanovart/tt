package com.example.table

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.table.data.TableRepository
import com.example.table.ui.CellPosition
import com.example.table.ui.TableUiState
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TableSizeViewModel(private val tableRepository: TableRepository) : ViewModel() {
    private val mutableUiState = MutableStateFlow<TableUiState>(TableUiState.Idle)
    val uiState: StateFlow<TableUiState> = mutableUiState.asStateFlow()

    fun startEditing(position: CellPosition) = updateTable { it.copy(editingCell = position) }

    fun cancelEditing() = updateTable { it.copy(editingCell = null) }

    fun saveCellText(text: String) = updateTable { table ->
        val position = table.editingCell ?: return@updateTable table
        val cells = table.cells.toMutableList()
        val row = cells[position.row].toMutableList()
        row[position.column] = text
        cells[position.row] = row
        table.copy(cells = cells, editingCell = null)
    }

    fun toggleCell(position: CellPosition) = updateTable { table ->
        val highlightedCells = if (position in table.highlightedCells) {
            table.highlightedCells.remove(position)
        } else {
            table.highlightedCells.add(position)
        }
        table.copy(highlightedCells = highlightedCells)
    }

    fun closeTable() = updateTable { TableUiState.Idle }

    fun generate(rows: Int, columns: Int) {
        val previous = mutableUiState.value
        if (previous != TableUiState.Idle && previous != TableUiState.Failed) return
        if (!mutableUiState.compareAndSet(previous, TableUiState.Loading)) return

        viewModelScope.launch {
            mutableUiState.value = try {
                TableUiState.Ready(tableRepository.generate(rows, columns))
            } catch (_: IOException) {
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
