package com.lipistudio.sellerprofitstudio.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.scenarioDataStore by preferencesDataStore(name = "seller_profit_scenarios")

class ScenarioStore(private val context: Context) {

    val scenarios: Flow<List<SavedScenario>> = context.scenarioDataStore.data.map { prefs ->
        decode(prefs[KEY] ?: "[]")
    }

    suspend fun save(scenario: SavedScenario) {
        context.scenarioDataStore.edit { prefs ->
            val current = decode(prefs[KEY] ?: "[]").toMutableList()
            current.removeAll { it.id == scenario.id }
            current.add(0, scenario)
            prefs[KEY] = encode(current)
        }
    }

    suspend fun delete(id: String) {
        context.scenarioDataStore.edit { prefs ->
            val current = decode(prefs[KEY] ?: "[]").filterNot { it.id == id }
            prefs[KEY] = encode(current)
        }
    }

    companion object {
        private val KEY = stringPreferencesKey("scenarios_json")

        fun encode(items: List<SavedScenario>): String {
            val array = JSONArray()
            items.forEach { array.put(it.toJson()) }
            return array.toString()
        }

        fun decode(raw: String): List<SavedScenario> {
            return try {
                val array = JSONArray(raw)
                buildList {
                    for (i in 0 until array.length()) {
                        add(array.getJSONObject(i).toScenario())
                    }
                }
            } catch (_: Exception) {
                emptyList()
            }
        }
    }
}

private fun SavedScenario.toJson(): JSONObject = JSONObject().apply {
    put("id", id)
    put("name", name)
    put("savedAtEpochMs", savedAtEpochMs)
    put("input", input.toJson())
}

private fun CalculatorInput.toJson(): JSONObject = JSONObject().apply {
    put("platform", platform.id)
    put("itemPrice", itemPrice)
    put("shippingCharged", shippingCharged)
    put("unitsPerOrder", unitsPerOrder)
    put("productCost", productCost)
    put("inboundCost", inboundCost)
    put("packagingCost", packagingCost)
    put("laborMinutes", laborMinutes)
    put("hourlyWage", hourlyWage)
    put("shippingCost", shippingCost)
    put("otherCost", otherCost)
    put("adSpendPerUnit", adSpendPerUnit)
    put("adRoas", adRoas)
    put("adInputMode", adInputMode.name)
    put("returnsPct", returnsPct)
    put("referralFeePct", referralFeePct)
    put("processingFeePct", processingFeePct)
    put("fixedFeePerOrder", fixedFeePerOrder)
    put("listingFeePerUnit", listingFeePerUnit)
    put("extraFeePct", extraFeePct)
    put("taxPct", taxPct)
    put("feesApplyToShipping", feesApplyToShipping)
    put("processingAppliesToTax", processingAppliesToTax)
    put("currencySymbol", currencySymbol)
}

private fun JSONObject.toScenario(): SavedScenario = SavedScenario(
    id = getString("id"),
    name = getString("name"),
    savedAtEpochMs = optLong("savedAtEpochMs"),
    input = getJSONObject("input").toInput(),
)

private fun JSONObject.toInput(): CalculatorInput = CalculatorInput(
    platform = Platform.fromId(optString("platform", "etsy")),
    itemPrice = optDouble("itemPrice", 24.0),
    shippingCharged = optDouble("shippingCharged", 0.0),
    unitsPerOrder = optInt("unitsPerOrder", 1),
    productCost = optDouble("productCost", 4.80),
    inboundCost = optDouble("inboundCost", 0.0),
    packagingCost = optDouble("packagingCost", 0.85),
    laborMinutes = optDouble("laborMinutes", 25.0),
    hourlyWage = optDouble("hourlyWage", 18.0),
    shippingCost = optDouble("shippingCost", 5.40),
    otherCost = optDouble("otherCost", 0.30),
    adSpendPerUnit = optDouble("adSpendPerUnit", 0.0),
    adRoas = optDouble("adRoas", 0.0),
    adInputMode = runCatching { AdInputMode.valueOf(optString("adInputMode", "SPEND")) }
        .getOrDefault(AdInputMode.SPEND),
    returnsPct = optDouble("returnsPct", 0.0),
    referralFeePct = optDouble("referralFeePct", 6.5),
    processingFeePct = optDouble("processingFeePct", 3.0),
    fixedFeePerOrder = optDouble("fixedFeePerOrder", 0.25),
    listingFeePerUnit = optDouble("listingFeePerUnit", 0.20),
    extraFeePct = optDouble("extraFeePct", 0.0),
    taxPct = optDouble("taxPct", 0.0),
    feesApplyToShipping = optBoolean("feesApplyToShipping", true),
    processingAppliesToTax = optBoolean("processingAppliesToTax", true),
    currencySymbol = optString("currencySymbol", "$"),
)
