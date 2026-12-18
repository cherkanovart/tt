package com.example.table

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.table.data.HttpTableRepository
import com.example.table.ui.TableScreen
import com.example.table.ui.TableSizeScreen
import com.example.table.ui.TableUiState
import com.example.table.ui.TabletRequiredScreen
import java.net.URL

private const val TABLET_MIN_WIDTH_DP = 600
private const val TABLE_BASE_URL = "http://10.0.2.2:8080/"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val lightBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.BLACK)
        enableEdgeToEdge(statusBarStyle = lightBarStyle, navigationBarStyle = lightBarStyle)

        if (resources.configuration.smallestScreenWidthDp < TABLET_MIN_WIDTH_DP) {
            setContent { TabletRequiredScreen() }
            return
        }

        val factory = viewModelFactory {
            initializer {
                val repository = HttpTableRepository(URL(TABLE_BASE_URL))
                TableSizeViewModel(repository)
            }
        }
        val viewModel = ViewModelProvider(this, factory)[TableSizeViewModel::class.java]

        setContent {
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
    }
}
