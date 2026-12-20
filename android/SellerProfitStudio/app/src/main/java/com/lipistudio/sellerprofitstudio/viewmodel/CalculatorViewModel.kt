package com.lipistudio.sellerprofitstudio.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lipistudio.sellerprofitstudio.SellerProfitApp
import com.lipistudio.sellerprofitstudio.data.AdInputMode
import com.lipistudio.sellerprofitstudio.data.CalculatorInput
import com.lipistudio.sellerprofitstudio.data.CalculatorResult
import com.lipistudio.sellerprofitstudio.data.Platform
import com.lipistudio.sellerprofitstudio.data.ProfitCalculator
import com.lipistudio.sellerprofitstudio.data.SamplePreset
import com.lipistudio.sellerprofitstudio.data.SamplePresets
import com.lipistudio.sellerprofitstudio.data.SavedScenario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class AppTab { CALCULATE, COMPARE, SAVED }

data class CalculatorUiState(
    val tab: AppTab = AppTab.CALCULATE,
    val input: CalculatorInput = CalculatorInput.soyCandle(),
    val result: CalculatorResult = ProfitCalculator.calculate(CalculatorInput.soyCandle()),
    val comparison: List<Pair<Platform, CalculatorResult>> =
        ProfitCalculator.comparePlatforms(CalculatorInput.soyCandle()),
    val selectedPresetId: String? = "soy",
    val saved: List<SavedScenario> = emptyList(),
    val saveName: String = "$24 Soy Candle",
    val snackbar: String? = null,
    val showMoreCosts: Boolean = false,
    val showMoreFees: Boolean = false,
)

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val store = (application as SellerProfitApp).scenarioStore
    private val editor = MutableStateFlow(CalculatorUiState())

    val uiState: StateFlow<CalculatorUiState> = combine(editor, store.scenarios) { state, saved ->
        state.copy(saved = saved)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CalculatorUiState())

    fun selectTab(tab: AppTab) {
        editor.update { it.copy(tab = tab) }
    }

    fun selectPlatform(platform: Platform) {
        updateInput(editor.value.input.withPlatform(platform), presetId = null)
    }

    fun applySample(preset: SamplePreset) {
        updateInput(preset.input, presetId = preset.id, saveName = preset.label)
    }

    fun updateInput(transform: (CalculatorInput) -> CalculatorInput) {
        updateInput(transform(editor.value.input), presetId = null)
    }

    fun setSaveName(name: String) {
        editor.update { it.copy(saveName = name) }
    }

    fun toggleMoreCosts() {
        editor.update { it.copy(showMoreCosts = !it.showMoreCosts) }
    }

    fun toggleMoreFees() {
        editor.update { it.copy(showMoreFees = !it.showMoreFees) }
    }

    fun consumeSnackbar() {
        editor.update { it.copy(snackbar = null) }
    }

    fun saveCurrent() {
        val state = editor.value
        val name = state.saveName.trim().ifBlank { "Untitled scenario" }
        val scenario = SavedScenario(
            id = UUID.randomUUID().toString(),
            name = name,
            savedAtEpochMs = System.currentTimeMillis(),
            input = state.input,
        )
        viewModelScope.launch {
            store.save(scenario)
            editor.update { it.copy(snackbar = "Saved “$name” on this device") }
        }
    }

    fun loadScenario(scenario: SavedScenario) {
        updateInput(scenario.input, presetId = null, saveName = scenario.name)
        editor.update { it.copy(tab = AppTab.CALCULATE, snackbar = "Loaded “${scenario.name}”") }
    }

    fun deleteScenario(id: String) {
        viewModelScope.launch {
            store.delete(id)
            editor.update { it.copy(snackbar = "Scenario deleted") }
        }
    }

    fun resetSoyCandle() {
        applySample(SamplePresets.all.first())
    }

    private fun updateInput(
        input: CalculatorInput,
        presetId: String?,
        saveName: String? = null,
    ) {
        val result = ProfitCalculator.calculate(input)
        editor.update {
            it.copy(
                input = input,
                result = result,
                comparison = ProfitCalculator.comparePlatforms(input),
                selectedPresetId = presetId,
                saveName = saveName ?: it.saveName,
            )
        }
    }
}

fun CalculatorInput.withAdMode(mode: AdInputMode): CalculatorInput = copy(adInputMode = mode)
