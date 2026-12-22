package com.example.table.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun TableRoute(viewModel: TableViewModel) {
    val stateHolder = rememberSaveableStateHolder()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val table = uiState as? TableUiState.Ready
    BackHandler(enabled = table != null, onBack = viewModel::closeTable)

    Box(Modifier.safeDrawingPadding()) {
        if (table != null) {
            key(table.sessionId) {
                TableScreen(
                    cells = table.cells,
                    highlightedCells = table.highlightedCells,
                    onToggleCell = viewModel::toggleCell,
                    editingCell = table.editingCell,
                    onStartEditing = viewModel::startEditing,
                    onSaveCellText = viewModel::saveCellText,
                    onCancelEditing = viewModel::cancelEditing,
                    onBack = viewModel::closeTable,
                )
            }
        } else {
            stateHolder.SaveableStateProvider("table-size") {
                TableSizeScreen(
                    uiState = uiState,
                    onGenerate = viewModel::generate,
                )
            }
        }
    }
}
