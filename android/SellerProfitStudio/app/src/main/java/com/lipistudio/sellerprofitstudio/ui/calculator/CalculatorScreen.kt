package com.lipistudio.sellerprofitstudio.ui.calculator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lipistudio.sellerprofitstudio.data.AdInputMode
import com.lipistudio.sellerprofitstudio.data.Platform
import com.lipistudio.sellerprofitstudio.data.SamplePresets
import com.lipistudio.sellerprofitstudio.ui.components.ChoiceChip
import com.lipistudio.sellerprofitstudio.ui.components.DecimalField
import com.lipistudio.sellerprofitstudio.ui.components.FeeBreakdownBar
import com.lipistudio.sellerprofitstudio.ui.components.KpiCard
import com.lipistudio.sellerprofitstudio.ui.money
import com.lipistudio.sellerprofitstudio.ui.pct
import com.lipistudio.sellerprofitstudio.ui.roas
import com.lipistudio.sellerprofitstudio.ui.theme.Bad
import com.lipistudio.sellerprofitstudio.ui.theme.Good
import com.lipistudio.sellerprofitstudio.viewmodel.CalculatorUiState
import com.lipistudio.sellerprofitstudio.viewmodel.CalculatorViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalculatorScreen(
    state: CalculatorUiState,
    viewModel: CalculatorViewModel,
) {
    val input = state.input
    val result = state.result
    val currency = input.currencySymbol.ifBlank { "$" }
    val profitTone = when {
        result.netProfit > 0 -> Good
        result.netProfit < 0 -> Bad
        else -> MaterialTheme.colorScheme.onSurface
    }
    val revision = listOf(state.selectedPresetId, input.platform, input.adInputMode)

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Seller Profit Studio", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            "See what you keep from one sale after product cost, shipping, labor, marketplace fees, ads, and returns.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Platform", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Platform.entries.forEach { platform ->
                        ChoiceChip(
                            label = platform.displayName,
                            selected = input.platform == platform,
                            onClick = { viewModel.selectPlatform(platform) },
                        )
                    }
                }
                Text(input.platform.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Card(shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Sample presets", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SamplePresets.all.forEach { preset ->
                        ChoiceChip(
                            label = preset.label,
                            selected = state.selectedPresetId == preset.id,
                            onClick = { viewModel.applySample(preset) },
                        )
                    }
                }
            }
        }

        Card(shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Sale & costs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                DecimalField("Sale price", input.itemPrice, { v -> viewModel.updateInput { it.copy(itemPrice = v) } }, prefix = currency, revision = revision)
                DecimalField("COGS / product cost", input.productCost, { v -> viewModel.updateInput { it.copy(productCost = v) } }, prefix = currency, revision = revision)
                DecimalField("Shipping label / fulfillment", input.shippingCost, { v -> viewModel.updateInput { it.copy(shippingCost = v) } }, prefix = currency, revision = revision)
                DecimalField("Shipping charged to buyer", input.shippingCharged, { v -> viewModel.updateInput { it.copy(shippingCharged = v) } }, prefix = currency, revision = revision)
                DecimalField("Returns %", input.returnsPct, { v -> viewModel.updateInput { it.copy(returnsPct = v) } }, suffix = "%", revision = revision)

                Text("Ad spend / ROAS", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChoiceChip("Ad spend", input.adInputMode == AdInputMode.SPEND) {
                        viewModel.updateInput { it.copy(adInputMode = AdInputMode.SPEND) }
                    }
                    ChoiceChip("Target ROAS", input.adInputMode == AdInputMode.ROAS) {
                        viewModel.updateInput { it.copy(adInputMode = AdInputMode.ROAS) }
                    }
                }
                if (input.adInputMode == AdInputMode.SPEND) {
                    DecimalField("Ad spend per unit", input.adSpendPerUnit, { v -> viewModel.updateInput { it.copy(adSpendPerUnit = v) } }, prefix = currency, revision = revision)
                } else {
                    DecimalField("Target ROAS", input.adRoas, { v -> viewModel.updateInput { it.copy(adRoas = v) } }, suffix = "x", revision = revision)
                    Text(
                        "Ad spend becomes revenue ÷ ROAS (${money(result.adSpendPerUnit, currency)} per unit).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                TextButton(onClick = viewModel::toggleMoreCosts) {
                    Text(if (state.showMoreCosts) "Hide packaging, labor, and other costs" else "Packaging, labor, and other costs")
                }
                if (state.showMoreCosts) {
                    DecimalField("Inbound shipping & duties", input.inboundCost, { v -> viewModel.updateInput { it.copy(inboundCost = v) } }, prefix = currency, revision = revision)
                    DecimalField("Packaging", input.packagingCost, { v -> viewModel.updateInput { it.copy(packagingCost = v) } }, prefix = currency, revision = revision)
                    DecimalField("Minutes of your labor", input.laborMinutes, { v -> viewModel.updateInput { it.copy(laborMinutes = v) } }, decimals = 0, revision = revision)
                    DecimalField("Your hourly wage", input.hourlyWage, { v -> viewModel.updateInput { it.copy(hourlyWage = v) } }, prefix = currency, revision = revision)
                    DecimalField("Other cost", input.otherCost, { v -> viewModel.updateInput { it.copy(otherCost = v) } }, prefix = currency, revision = revision)
                    DecimalField("Units per order", input.unitsPerOrder.toDouble(), { v -> viewModel.updateInput { it.copy(unitsPerOrder = v.toInt().coerceAtLeast(1)) } }, decimals = 0, revision = revision)
                }
            }
        }

        Card(shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Platform fees", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                DecimalField("Marketplace / referral fee %", input.referralFeePct, { v -> viewModel.updateInput { it.copy(referralFeePct = v) } }, suffix = "%", revision = revision)
                DecimalField("Payment processing %", input.processingFeePct, { v -> viewModel.updateInput { it.copy(processingFeePct = v) } }, suffix = "%", revision = revision)
                DecimalField("Fixed fee per order", input.fixedFeePerOrder, { v -> viewModel.updateInput { it.copy(fixedFeePerOrder = v) } }, prefix = currency, revision = revision)
                DecimalField("Listing / per-unit fee", input.listingFeePerUnit, { v -> viewModel.updateInput { it.copy(listingFeePerUnit = v) } }, prefix = currency, revision = revision)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text("Percentage fees also apply to shipping charged", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = input.feesApplyToShipping, onCheckedChange = { checked ->
                        viewModel.updateInput { it.copy(feesApplyToShipping = checked) }
                    })
                }
                TextButton(onClick = viewModel::toggleMoreFees) {
                    Text(if (state.showMoreFees) "Hide extra fees and tax" else "Extra fees and sales tax")
                }
                if (state.showMoreFees) {
                    DecimalField("Other percentage fee %", input.extraFeePct, { v -> viewModel.updateInput { it.copy(extraFeePct = v) } }, suffix = "%", revision = revision)
                    DecimalField("Sales tax / VAT included %", input.taxPct, { v -> viewModel.updateInput { it.copy(taxPct = v) } }, suffix = "%", revision = revision)
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Processing also applies to sales tax / VAT", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = input.processingAppliesToTax, onCheckedChange = { checked ->
                            viewModel.updateInput { it.copy(processingAppliesToTax = checked) }
                        })
                    }
                }
            }
        }

        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Results per unit", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                KpiCard(
                    label = "Net profit",
                    value = money(result.netProfit, currency),
                    hint = "After costs, fees, ads, and returns",
                    emphasize = true,
                    tone = profitTone,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard("Profit margin", pct(result.margin), "Profit ÷ revenue", Modifier.weight(1f), tone = profitTone)
                    KpiCard("Break-even ROAS", roas(result.breakEvenRoas), "Revenue ÷ profit before ads", Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard("Total fees", money(result.feesPerUnit, currency), "Marketplace + payment", Modifier.weight(1f))
                    KpiCard("Landed cost", money(result.landedCostPerUnit, currency), "Product, labor, shipping", Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard("ROI", pct(result.roi), "Profit ÷ money tied up", Modifier.weight(1f), tone = profitTone)
                    KpiCard("Max CPA", money(result.maxCpa, currency), "Most ads before a loss", Modifier.weight(1f))
                }
                Text(
                    when {
                        result.revenuePerUnit <= 0 -> "Enter a sale price to see results."
                        result.netProfit < 0 -> "This sale loses money. Raise the price, cut costs, or lower fees and ads."
                        result.isThinMargin -> "Thin margin: under 15%. Small fee or cost changes could turn this into a loss."
                        else -> "This sale is profitable with the numbers entered."
                    },
                    color = profitTone,
                    fontWeight = FontWeight.SemiBold,
                )
                Text("Break-even item price: ${if (result.breakEvenPrice.isFinite() && result.breakEvenPrice >= 0) money(result.breakEvenPrice, currency) else "n/a"}")
                Spacer(Modifier.height(4.dp))
                FeeBreakdownBar(result, currency)
            }
        }

        Card(shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Save this scenario", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = state.saveName,
                    onValueChange = viewModel::setSaveName,
                    label = { Text("Scenario name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = viewModel::saveCurrent, modifier = Modifier.weight(1f)) { Text("Save") }
                    OutlinedButton(onClick = viewModel::resetSoyCandle, modifier = Modifier.weight(1f)) { Text("Reset candle") }
                }
                Text(
                    "Saved scenarios stay on this device. Planning tool only — not tax, accounting, or legal advice. Fee presets are estimates.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}
