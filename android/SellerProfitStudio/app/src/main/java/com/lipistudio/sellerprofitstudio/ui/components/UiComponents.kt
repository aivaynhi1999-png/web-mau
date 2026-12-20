package com.lipistudio.sellerprofitstudio.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lipistudio.sellerprofitstudio.data.CalculatorResult
import com.lipistudio.sellerprofitstudio.ui.money
import com.lipistudio.sellerprofitstudio.ui.theme.Bad
import com.lipistudio.sellerprofitstudio.ui.theme.Gold
import com.lipistudio.sellerprofitstudio.ui.theme.Good
import com.lipistudio.sellerprofitstudio.ui.theme.Soft
import com.lipistudio.sellerprofitstudio.ui.theme.Teal

@Composable
fun DecimalField(
    label: String,
    value: Double,
    onValue: (Double) -> Unit,
    modifier: Modifier = Modifier,
    prefix: String? = null,
    suffix: String? = null,
    decimals: Int = 2,
    revision: Any? = null,
) {
    var text by remember(revision, label) {
        mutableStateOf(if (decimals == 0) value.toInt().toString() else trimNumber(value, decimals))
    }
    LaunchedEffect(value, revision) {
        val parsed = text.toDoubleOrNull()
        if (parsed == null || kotlin.math.abs(parsed - value) > 0.0000001) {
            text = if (decimals == 0) value.toInt().toString() else trimNumber(value, decimals)
        }
    }
    OutlinedTextField(
        value = text,
        onValueChange = { raw ->
            if (raw.isEmpty() || raw.matches(Regex("""\d*\.?\d*"""))) {
                text = raw
                onValue(raw.toDoubleOrNull() ?: 0.0)
            }
        },
        label = { Text(label) },
        prefix = prefix?.let { { Text(it) } },
        suffix = suffix?.let { { Text(it) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
    )
}

private fun trimNumber(value: Double, decimals: Int): String {
    val formatted = String.format(java.util.Locale.US, "%.${decimals}f", value)
    return formatted.trimEnd('0').trimEnd('.').ifBlank { "0" }
}

@Composable
fun KpiCard(
    label: String,
    value: String,
    hint: String,
    modifier: Modifier = Modifier,
    emphasize: Boolean = false,
    tone: Color? = null,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = if (emphasize) Soft else MaterialTheme.colorScheme.surface,
        ),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                value,
                fontSize = if (emphasize) 30.sp else 22.sp,
                fontWeight = FontWeight.Bold,
                color = tone ?: MaterialTheme.colorScheme.onSurface,
            )
            Text(hint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun FeeBreakdownBar(
    result: CalculatorResult,
    currency: String,
    modifier: Modifier = Modifier,
) {
    val slices = listOf(
        Slice("Landed cost", result.landedCostPerUnit, Teal),
        Slice("Referral", result.fees.referral, Color(0xFF3D8B9A)),
        Slice("Processing", result.fees.processing, Color(0xFF6AA8B4)),
        Slice("Listing", result.fees.listing, Color(0xFF97C4CC)),
        Slice("Other fees", result.fees.extra, Color(0xFFB7D6DB)),
        Slice("Ads", result.adSpendPerUnit, Gold),
        Slice("Returns", result.returnsReservePerUnit, Color(0xFFC47B2B)),
        Slice("Profit", result.netProfit.coerceAtLeast(0.0), Good),
    ).filter { it.amount > 0.0001 }

    val total = slices.sumOf { it.amount }.coerceAtLeast(0.01)

    Column(modifier) {
        Text("Where each sale goes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .height(22.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Soft),
        ) {
            slices.forEach { slice ->
                Box(
                    Modifier
                        .weight((slice.amount / total).toFloat().coerceAtLeast(0.01f))
                        .fillMaxHeight()
                        .background(slice.color),
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        slices.forEach { slice ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .width(10.dp)
                            .height(10.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(slice.color),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(slice.label, style = MaterialTheme.typography.bodyMedium)
                }
                Text(money(slice.amount, currency), fontWeight = FontWeight.Medium)
            }
        }
        if (result.netProfit < 0) {
            Text(
                "This sale loses ${money(result.netProfit, currency)} after costs, fees, ads, and returns.",
                color = Bad,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}

private data class Slice(val label: String, val amount: Double, val color: Color)

@Composable
fun ChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
    )
}
