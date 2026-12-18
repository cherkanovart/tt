package com.example.table

import com.example.table.data.TableRepository
import com.example.table.ui.CellPosition
import com.example.table.ui.TableUiState
import java.io.IOException
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class TableSizeViewModelTest {
    @BeforeTest
    fun setMainDispatcher() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun resetMainDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun rapidSubmissionsSendOneRequestWhileLoading() = runTest {
        val requests = mutableListOf<Pair<Int, Int>>()
        val response = CompletableDeferred<List<List<String>>>()
        val viewModel = TableSizeViewModel(
            TableRepository { rows, columns ->
                requests.add(rows to columns)
                response.await()
            },
        )

        viewModel.generate(rows = 2, columns = 3)
        viewModel.generate(rows = 2, columns = 3)
        assertEquals(TableUiState.Loading, viewModel.uiState.value)
        runCurrent()
        assertEquals(listOf(2 to 3), requests)

        val cells = listOf(listOf("Apple", "Pear", "Fig"), listOf("Kiwi", "Fig", "Lime"))
        response.complete(cells)
        runCurrent()
        assertEquals(cells, assertIs<TableUiState.Ready>(viewModel.uiState.value).cells)
    }

    @Test
    fun generationCanBeRetriedAfterNetworkFailure() = runTest {
        var attempts = 0
        val cells = listOf(listOf("Apple"))
        val viewModel = TableSizeViewModel(
            TableRepository { _, _ ->
                if (++attempts == 1) throw IOException("Server unavailable")
                cells
            },
        )

        viewModel.generate(rows = 1, columns = 1)
        runCurrent()
        assertEquals(TableUiState.Failed, viewModel.uiState.value)

        viewModel.generate(rows = 1, columns = 1)
        runCurrent()
        assertEquals(cells, assertIs<TableUiState.Ready>(viewModel.uiState.value).cells)
        assertEquals(2, attempts)
    }

    @Test
    fun editKeepsHighlightAndDoesNotCarryOverToTheNextTable() = runTest {
        var requests = 0
        val cells = listOf(listOf("Pear", "Pear"))
        val viewModel = TableSizeViewModel(
            TableRepository { _, _ ->
                requests++
                cells
            },
        )
        val position = CellPosition(row = 0, column = 1)

        viewModel.generate(rows = 1, columns = 2)
        runCurrent()
        viewModel.toggleCell(position)
        viewModel.startEditing(position)
        viewModel.saveCellText("Fig")

        val edited = assertIs<TableUiState.Ready>(viewModel.uiState.value)
        assertEquals(listOf(listOf("Pear", "Fig")), edited.cells)
        assertEquals(setOf(position), edited.highlightedCells)
        assertEquals(null, edited.editingCell)
        assertEquals(1, requests)

        viewModel.toggleCell(position)
        val unhighlighted = assertIs<TableUiState.Ready>(viewModel.uiState.value)
        assertEquals(emptySet<CellPosition>(), unhighlighted.highlightedCells)
        assertEquals(setOf(position), edited.highlightedCells)
        assertEquals(edited.cells, unhighlighted.cells)

        viewModel.closeTable()
        assertEquals(TableUiState.Idle, viewModel.uiState.value)
        viewModel.generate(rows = 1, columns = 2)
        runCurrent()
        val nextTable = assertIs<TableUiState.Ready>(viewModel.uiState.value)
        assertEquals(cells, nextTable.cells)
        assertEquals(emptySet<CellPosition>(), nextTable.highlightedCells)
        assertEquals(null, nextTable.editingCell)
        assertNotEquals(edited.sessionId, nextTable.sessionId)
        assertEquals(2, requests)
    }
}
