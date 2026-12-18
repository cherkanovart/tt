package com.example.table.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.click
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class TableScreenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun singleTapTogglesOnlyTheTouchedCell() {
        showTable()
        val apple = compose.onNodeWithText("Apple")
        val pear = compose.onNodeWithText("Pear")

        apple.performTouchInput { click() }
        compose.mainClock.advanceTimeBy(400)
        apple.assertIsSelected()
        pear.assertIsNotSelected()
        apple.performTouchInput { click() }
        compose.mainClock.advanceTimeBy(400)
        apple.assertIsNotSelected()
    }

    @Test
    fun doubleTapOpensTheEditorWithoutTogglingTheCell() {
        showTable()
        val pear = compose.onNodeWithText("Pear")
        pear.performTouchInput { click() }
        compose.mainClock.advanceTimeBy(400)
        pear.assertIsSelected()

        pear.performTouchInput { doubleClick() }
        compose.onNodeWithText("Edit cell").assertIsDisplayed()
        compose.onNodeWithText("Cancel").performTouchInput { click() }
        pear.assertIsSelected()
    }

    @Test
    fun cellExposesItsPositionToAccessibilityServices() {
        showTable()
        compose.onNodeWithText("Fig").assert(
            SemanticsMatcher("cell exposes row 2 and column 1") { node ->
                val info = node.config.getOrNull(SemanticsProperties.CollectionItemInfo)
                info?.rowIndex == 1 && info.columnIndex == 0
            },
        )
    }

    @Test
    fun sixColumnsScrollInANarrowWindowAndFitAfterWidening() {
        var width by mutableStateOf(600.dp)
        val cells = List(1000) { row -> List(6) { column -> "R${row + 1}C${column + 1}" } }
        showTable(cells) { width }

        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(cells.lastIndex)
        val first = compose.onNodeWithText("R1000C1")
        val last = compose.onNodeWithText("R1000C6")
        first.assertWidthIsEqualTo(112.dp)
        last.assertIsNotDisplayed()
        compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.HorizontalScrollAxisRange))
            .performTouchInput { swipeLeft() }
        last.assertIsDisplayed()

        compose.runOnIdle { width = 800.dp }
        first.assertIsDisplayed().assertWidthIsEqualTo(115.dp)
        last.assertIsDisplayed().assertWidthIsEqualTo(115.dp)

        compose.runOnIdle { width = 1280.dp }
        last.assertWidthIsEqualTo(195.dp)
    }

    @Test
    fun singleColumnStaysCenteredAndDoesNotStretchAcrossTheTablet() {
        showTable(listOf(listOf("Apple")))

        compose.onNodeWithText("Apple").assertWidthIsEqualTo(300.dp)
        val viewport = compose.onNodeWithTag("viewport").getUnclippedBoundsInRoot()
        val table = compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.CollectionInfo))
            .getUnclippedBoundsInRoot()
        assertEquals((table.left - viewport.left).value, (viewport.right - table.right).value, 1f)
    }

    private fun showTable(
        cells: List<List<String>> = listOf(listOf("Apple", "Pear"), listOf("Fig", "Plum")),
        width: () -> Dp = { 800.dp },
    ) {
        compose.setContent {
            var highlighted by remember { mutableStateOf(emptySet<CellPosition>()) }
            var editing by remember { mutableStateOf<CellPosition?>(null) }
            Box(Modifier.requiredWidth(width()).testTag("viewport")) {
                TableScreen(
                    cells = cells,
                    highlightedCells = highlighted,
                    onToggleCell = { cell ->
                        highlighted = if (cell in highlighted) highlighted - cell else highlighted + cell
                    },
                    editingCell = editing,
                    onStartEditing = { editing = it },
                    onSaveCellText = { editing = null },
                    onCancelEditing = { editing = null },
                    onBack = {},
                )
            }
        }
    }
}
