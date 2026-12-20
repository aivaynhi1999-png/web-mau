package com.lipistudio.sellerprofitstudio.ui.compare

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lipistudio.sellerprofitstudio.ui.money
import com.lipistudio.sellerprofitstudio.ui.pct
import com.lipistudio.sellerprofitstudio.ui.roas
import com.lipistudio.sellerprofitstudio.ui.theme.Good
import com.lipistudio.sellerprofitstudio.ui.theme.Soft
import com.lipistudio.sellerprofitstudio.ui.theme.Teal
import com.lipistudio.sellerprofitstudio.viewmodel.CalculatorUiState

@Composable
fun CompareScreen(state: CalculatorUiState) {
    val currency = state.input.currencySymbol.ifBlank { "$" }
    val best = state.comparison.maxByOrNull { it.second.netProfit }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Platform comparison", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            "The same product costs, shipping, ads, and returns are priced on Etsy, Amazon, Shopify, and TikTok Shop using each platform’s starting fee preset.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (best != null) {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Highest net profit", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "${best.first.displayName} · ${money(best.second.netProfit, currency)}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Good,
                    )
                    Text("Sale price ${money(state.input.itemPrice, currency)} · ${state.saveName}")
                }
            }
        }

        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            state.comparison.forEach { (platform, result) ->
                Card(
                    modifier = Modifier.width(220.dp),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(platform.displayName, fontWeight = FontWeight.Bold, color = Teal)
                        Metric("Net profit", money(result.netProfit, currency), bold = true)
                        Metric("Margin", pct(result.margin))
                        Metric("Fees", money(result.feesPerUnit, currency))
                        Metric("Break-even ROAS", roas(result.breakEvenRoas))
                        Metric("Referral", money(result.fees.referral, currency))
                        Metric("Processing", money(result.fees.processing, currency))
                        Metric("Listing", money(result.fees.listing, currency))
                    }
                }
            }
        }

        Card(shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Net profit by platform", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                val maxAbs = state.comparison.maxOf { kotlin.math.abs(it.second.netProfit) }.coerceAtLeast(0.01)
                state.comparison.forEach { (platform, result) ->
                    Text("${platform.shortName}  ${money(result.netProfit, currency)}", style = MaterialTheme.typography.bodyMedium)
                    Spacer(
                        Modifier
                            .fillMaxWidth((kotlin.math.abs(result.netProfit) / maxAbs).toFloat().coerceIn(0.04f, 1f))
                            .height(12.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (result.netProfit >= 0) Teal else MaterialTheme.colorScheme.error),
                    )
                    Spacer(Modifier.height(6.dp))
                }
            }
        }

        Card(shape = RoundedCornerShape(18.dp), colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = Soft)) {
            Column(Modifier.padding(16.dp)) {
                Text("Fee presets used", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text("Etsy: 6.5% + 3% + \$0.25 + \$0.20 listing", style = MaterialTheme.typography.bodySmall)
                Text("Amazon FBA: 15% referral; enter fulfillment in shipping", style = MaterialTheme.typography.bodySmall)
                Text("Shopify: 2.9% + \$0.30", style = MaterialTheme.typography.bodySmall)
                Text("TikTok Shop: 6% referral, processing included", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun Metric(label: String, value: String, bold: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        Text(value, fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium)
    }
}
