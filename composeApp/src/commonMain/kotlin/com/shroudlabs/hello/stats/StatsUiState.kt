package com.shroudlabs.hello.stats

sealed interface StatsUiState {
    data object Loading : StatsUiState

    data object Error : StatsUiState

    data class Loaded(
        val currentPrice: String,
        val priceChange: String,
        val isPriceUp: Boolean,
        val lowPrice: String,
        val highPrice: String,
        /** One bar per day, oldest first, each from 0 (lowest price) to 100 (highest price). */
        val chartPoints: List<Int>,
    ) : StatsUiState
}
