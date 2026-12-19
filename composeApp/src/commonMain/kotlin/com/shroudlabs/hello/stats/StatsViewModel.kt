package com.shroudlabs.hello.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class StatsViewModel : ViewModel(), StatsContract {

    val uiState: StateFlow<StatsUiState> = flowOf("Stats")
        .map<String, StatsUiState> { StatsUiState.Loaded(title = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatsUiState.Loading)
}
