package com.lipistudio.sellerprofitstudio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lipistudio.sellerprofitstudio.ui.calculator.CalculatorScreen
import com.lipistudio.sellerprofitstudio.ui.compare.CompareScreen
import com.lipistudio.sellerprofitstudio.ui.saved.SavedScreen
import com.lipistudio.sellerprofitstudio.ui.theme.SellerProfitTheme
import com.lipistudio.sellerprofitstudio.viewmodel.AppTab
import com.lipistudio.sellerprofitstudio.viewmodel.CalculatorViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SellerProfitTheme {
                val viewModel: CalculatorViewModel = viewModel()
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                val snackbar = remember { SnackbarHostState() }

                LaunchedEffect(state.snackbar) {
                    val message = state.snackbar ?: return@LaunchedEffect
                    snackbar.showSnackbar(message)
                    viewModel.consumeSnackbar()
                }

                Scaffold(
                    snackbarHost = { SnackbarHost(snackbar) },
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                selected = state.tab == AppTab.CALCULATE,
                                onClick = { viewModel.selectTab(AppTab.CALCULATE) },
                                icon = { Icon(Icons.Outlined.Calculate, contentDescription = null) },
                                label = { Text("Calculate") },
                            )
                            NavigationBarItem(
                                selected = state.tab == AppTab.COMPARE,
                                onClick = { viewModel.selectTab(AppTab.COMPARE) },
                                icon = { Icon(Icons.AutoMirrored.Outlined.CompareArrows, contentDescription = null) },
                                label = { Text("Compare") },
                            )
                            NavigationBarItem(
                                selected = state.tab == AppTab.SAVED,
                                onClick = { viewModel.selectTab(AppTab.SAVED) },
                                icon = { Icon(Icons.Outlined.Inventory2, contentDescription = null) },
                                label = { Text("Saved") },
                            )
                        }
                    },
                ) { padding ->
                    androidx.compose.foundation.layout.Box(Modifier.padding(padding)) {
                        when (state.tab) {
                            AppTab.CALCULATE -> CalculatorScreen(state, viewModel)
                            AppTab.COMPARE -> CompareScreen(state)
                            AppTab.SAVED -> SavedScreen(state, viewModel)
                        }
                    }
                }
            }
        }
    }
}
