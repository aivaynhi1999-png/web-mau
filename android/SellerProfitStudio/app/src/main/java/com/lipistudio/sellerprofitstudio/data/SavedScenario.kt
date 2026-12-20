package com.lipistudio.sellerprofitstudio.data

data class SavedScenario(
    val id: String,
    val name: String,
    val savedAtEpochMs: Long,
    val input: CalculatorInput,
)
