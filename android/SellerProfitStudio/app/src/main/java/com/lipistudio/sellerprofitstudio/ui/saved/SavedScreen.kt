package com.lipistudio.sellerprofitstudio.ui.saved

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lipistudio.sellerprofitstudio.data.ProfitCalculator
import com.lipistudio.sellerprofitstudio.ui.money
import com.lipistudio.sellerprofitstudio.ui.pct
import com.lipistudio.sellerprofitstudio.viewmodel.CalculatorUiState
import com.lipistudio.sellerprofitstudio.viewmodel.CalculatorViewModel
import java.text.DateFormat
import java.util.Date

@Composable
fun SavedScreen(
    state: CalculatorUiState,
    viewModel: CalculatorViewModel,
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Saved scenarios", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            "Scenarios are stored on this device with DataStore. Nothing is uploaded.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (state.saved.isEmpty()) {
            Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp)) {
                    Text("No saved scenarios yet", fontWeight = FontWeight.SemiBold)
                    Text("Calculate a product, name it, and tap Save. The \$24 soy candle is a good first snapshot.")
                }
            }
        } else {
            state.saved.forEach { scenario ->
                val result = ProfitCalculator.calculate(scenario.input)
                val currency = scenario.input.currencySymbol.ifBlank { "$" }
                Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(scenario.name, fontWeight = FontWeight.Bold)
                                Text(
                                    "${scenario.input.platform.displayName} · ${DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(scenario.savedAtEpochMs))}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(onClick = { viewModel.deleteScenario(scenario.id) }) {
                                Icon(Icons.Outlined.Delete, contentDescription = "Delete ${scenario.name}")
                            }
                        }
                        Text("Net profit ${money(result.netProfit, currency)} · margin ${pct(result.margin)}")
                        OutlinedButton(onClick = { viewModel.loadScenario(scenario) }) {
                            Text("Load into calculator")
                        }
                    }
                }
            }
        }
    }
}
