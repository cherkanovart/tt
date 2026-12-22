package com.example.table.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.table.domain.TableSize
import com.example.table.domain.ValidColumns
import com.example.table.domain.ValidRows
import com.example.table.domain.parseColumnCount
import com.example.table.domain.parseRowCount

@Composable
internal fun TableSizeScreen(
    uiState: TableUiState,
    onGenerate: (TableSize) -> Unit,
) {
    var rows by rememberSaveable { mutableStateOf("") }
    var columns by rememberSaveable { mutableStateOf("") }

    val rowCount by remember { derivedStateOf { parseRowCount(rows) } }
    val columnCount by remember { derivedStateOf { parseColumnCount(columns) } }
    val isLoading = uiState == TableUiState.Loading
    val focusManager = LocalFocusManager.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 440.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Text(
                text = stringResource(R.string.table_size),
                style = MaterialTheme.typography.headlineLarge,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                DimensionField(
                    label = stringResource(R.string.rows),
                    range = ValidRows,
                    value = rows,
                    enabled = !isLoading,
                    isValid = rowCount != null,
                    onValueChange = { rows = it },
                    modifier = Modifier.weight(1f),
                )
                DimensionField(
                    label = stringResource(R.string.columns),
                    range = ValidColumns,
                    value = columns,
                    enabled = !isLoading,
                    isValid = columnCount != null,
                    onValueChange = { columns = it },
                    modifier = Modifier.weight(1f),
                )
            }
            Button(
                onClick = {
                    val requestedRows = rowCount ?: return@Button
                    val requestedColumns = columnCount ?: return@Button
                    focusManager.clearFocus()
                    onGenerate(TableSize(requestedRows, requestedColumns))
                },
                enabled = rowCount != null && columnCount != null && !isLoading,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                val label = if (isLoading) R.string.generating_table else R.string.generate_table
                Text(stringResource(label))
            }
            if (uiState == TableUiState.Failed) {
                Text(
                    text = stringResource(R.string.table_request_error),
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
private fun DimensionField(
    label: String,
    range: IntRange,
    enabled: Boolean,
    isValid: Boolean,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var hasLostFocus by rememberSaveable { mutableStateOf(false) }
    var wasFocused by remember { mutableStateOf(false) }
    val isError = !isValid && (value.isNotEmpty() || hasLostFocus)

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.onFocusChanged { focus ->
            if (wasFocused && !focus.isFocused) hasLostFocus = true
            wasFocused = focus.isFocused
        },
        label = { Text(label) },
        isError = isError,
        enabled = enabled,
        supportingText = {
            val message = if (isError) R.string.dimension_error else R.string.dimension_range
            Text(stringResource(message, range.first, range.last))
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
}
