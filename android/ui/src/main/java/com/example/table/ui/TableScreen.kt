package com.example.table.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.CollectionItemInfo
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.collectionItemInfo
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

private val RowNumberWidth = 56.dp
private val MinCellWidth = 112.dp
private val MaxCellWidth = 300.dp
private val CellSpacing = 1.dp

private val HighlightedCellColor = Color(0xFF176345)

data class CellPosition(val row: Int, val column: Int)

@Composable
fun TableScreen(
    cells: List<List<String>>,
    highlightedCells: Set<CellPosition>,
    onToggleCell: (CellPosition) -> Unit,
    editingCell: CellPosition?,
    onStartEditing: (CellPosition) -> Unit,
    onSaveCellText: (String) -> Unit,
    onCancelEditing: () -> Unit,
    onBack: () -> Unit,
) {
    val columnCount = cells.first().size
    val listState = rememberSaveable(cells.size, saver = tableScrollStateSaver(cells.lastIndex)) {
        LazyListState()
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
            Text(
                text = stringResource(R.string.table_dimensions, cells.size, columnCount),
                style = MaterialTheme.typography.titleLarge,
            )
        }

        BoxWithConstraints(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            val tableWidth = maxWidth.coerceIn(
                RowNumberWidth + (MinCellWidth + CellSpacing) * columnCount,
                RowNumberWidth + (MaxCellWidth + CellSpacing) * columnCount,
            )
            Box(Modifier.horizontalScroll(rememberScrollState())) {
                LazyColumn(
                    modifier = Modifier.width(tableWidth).semantics {
                        collectionInfo = CollectionInfo(rowCount = cells.size, columnCount = columnCount)
                    },
                    state = listState,
                    verticalArrangement = Arrangement.spacedBy(CellSpacing),
                ) {
                    itemsIndexed(cells) { rowIndex, row ->
                        TableRow(
                            rowIndex = rowIndex,
                            values = row,
                            highlightedCells = highlightedCells,
                            onToggleCell = onToggleCell,
                            onStartEditing = onStartEditing,
                        )
                    }
                }
            }
        }
    }
    if (editingCell != null) {
        CellEditDialog(
            initialText = cells[editingCell.row][editingCell.column],
            onSave = onSaveCellText,
            onDismiss = onCancelEditing,
        )
    }
}

private fun tableScrollStateSaver(lastRowIndex: Int) = listSaver<LazyListState, Int>(
    save = { state ->
        // Save the live viewport, even if a fling is still in progress.
        val lastVisibleRow = state.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        if (state.canScrollBackward && lastVisibleRow == lastRowIndex) {
            listOf(lastRowIndex, 0)
        } else {
            listOf(state.firstVisibleItemIndex, state.firstVisibleItemScrollOffset)
        }
    },
    restore = { (index, offset) -> LazyListState(index, offset) },
)

@Composable
private fun TableRow(
    rowIndex: Int,
    values: List<String>,
    highlightedCells: Set<CellPosition>,
    onToggleCell: (CellPosition) -> Unit,
    onStartEditing: (CellPosition) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(CellSpacing)) {
        TableCellContent(
            value = (rowIndex + 1).toString(),
            modifier = Modifier.width(RowNumberWidth),
            isRowNumber = true,
        )
        values.forEachIndexed { columnIndex, value ->
            val position = CellPosition(rowIndex, columnIndex)
            TableCell(
                value = value,
                position = position,
                modifier = Modifier.weight(1f),
                isHighlighted = position in highlightedCells,
                onToggleCell = onToggleCell,
                onStartEditing = onStartEditing,
            )
        }
    }
}

@Composable
private fun TableCell(
    value: String,
    position: CellPosition,
    isHighlighted: Boolean,
    onToggleCell: (CellPosition) -> Unit,
    onStartEditing: (CellPosition) -> Unit,
    modifier: Modifier = Modifier,
) {
    val editLabel = stringResource(R.string.edit_cell)
    val highlightLabel = stringResource(
        if (isHighlighted) R.string.remove_cell_highlight else R.string.highlight_cell,
    )
    val editCell = { onStartEditing(position) }

    TableCellContent(
        value = value,
        modifier = modifier
            .semantics {
                selected = isHighlighted
                collectionItemInfo = CollectionItemInfo(
                    rowIndex = position.row,
                    rowSpan = 1,
                    columnIndex = position.column,
                    columnSpan = 1,
                )
                customActions = listOf(
                    CustomAccessibilityAction(label = editLabel) {
                        editCell()
                        true
                    },
                )
            }
            .combinedClickable(
                onClickLabel = highlightLabel,
                onClick = { onToggleCell(position) },
                onDoubleClick = editCell,
            ),
        isHighlighted = isHighlighted,
    )
}

@Composable
private fun TableCellContent(
    value: String,
    modifier: Modifier,
    isRowNumber: Boolean = false,
    isHighlighted: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val backgroundColor = when {
        isRowNumber -> colors.surfaceContainerHigh
        isHighlighted -> HighlightedCellColor
        else -> colors.surfaceContainer
    }
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .background(backgroundColor),
        contentAlignment = if (isRowNumber) Alignment.Center else Alignment.CenterStart,
    ) {
        Text(
            text = value,
            modifier = Modifier.padding(
                horizontal = if (isRowNumber) 4.dp else 12.dp,
                vertical = 8.dp,
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = if (isHighlighted) Color.White else colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
