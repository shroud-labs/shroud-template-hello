package com.shroudlabs.hello.stats

sealed interface StatsUiState {
    data object Loading : StatsUiState

    data class Loaded(val title: String) : StatsUiState
}
