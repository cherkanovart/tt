package com.example.table.ui

import com.example.table.domain.GeneratedTable
import com.example.table.domain.TableGenerationException
import com.example.table.domain.TableRepository
import com.example.table.domain.TableSize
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
class TableViewModelTest {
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
        val size = TableSize(rows = 2, columns = 3)
        val requests = mutableListOf<TableSize>()
        val response = CompletableDeferred<GeneratedTable>()
        val viewModel = TableViewModel(
            TableRepository { requestedSize ->
                requests.add(requestedSize)
                response.await()
            },
        )

        viewModel.generate(size)
        viewModel.generate(size)
        assertEquals(TableUiState.Loading, viewModel.uiState.value)
        runCurrent()
        assertEquals(listOf(size), requests)

        val cells = listOf(listOf("Apple", "Pear", "Fig"), listOf("Kiwi", "Fig", "Lime"))
        response.complete(GeneratedTable(size, cells))
        runCurrent()
        assertEquals(cells, assertIs<TableUiState.Ready>(viewModel.uiState.value).cells)
    }

    @Test
    fun generationCanBeRetriedAfterNetworkFailure() = runTest {
        var attempts = 0
        val cells = listOf(listOf("Apple"))
        val viewModel = TableViewModel(
            TableRepository { size ->
                if (++attempts == 1) throw TableGenerationException()
                GeneratedTable(size, cells)
            },
        )

        viewModel.generate(TableSize(rows = 1, columns = 1))
        runCurrent()
        assertEquals(TableUiState.Failed, viewModel.uiState.value)

        viewModel.generate(TableSize(rows = 1, columns = 1))
        runCurrent()
        assertEquals(cells, assertIs<TableUiState.Ready>(viewModel.uiState.value).cells)
        assertEquals(2, attempts)
    }

    @Test
    fun editKeepsHighlightAndDoesNotCarryOverToTheNextTable() = runTest {
        var requests = 0
        val cells = listOf(listOf("Pear", "Pear"))
        val viewModel = TableViewModel(
            TableRepository { size ->
                requests++
                GeneratedTable(size, cells)
            },
        )
        val position = CellPosition(row = 0, column = 1)

        viewModel.generate(TableSize(rows = 1, columns = 2))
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
        viewModel.generate(TableSize(rows = 1, columns = 2))
        runCurrent()
        val nextTable = assertIs<TableUiState.Ready>(viewModel.uiState.value)
        assertEquals(cells, nextTable.cells)
        assertEquals(emptySet<CellPosition>(), nextTable.highlightedCells)
        assertEquals(null, nextTable.editingCell)
        assertNotEquals(edited.sessionId, nextTable.sessionId)
        assertEquals(2, requests)
    }
}
