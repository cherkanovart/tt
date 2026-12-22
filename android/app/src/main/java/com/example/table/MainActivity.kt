package com.example.table

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.table.data.HttpTableRepository
import com.example.table.ui.TableRoute
import com.example.table.ui.TableViewModel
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
                TableViewModel(repository)
            }
        }
        val viewModel = ViewModelProvider(this, factory)[TableViewModel::class.java]

        setContent { TableRoute(viewModel) }
    }
}
