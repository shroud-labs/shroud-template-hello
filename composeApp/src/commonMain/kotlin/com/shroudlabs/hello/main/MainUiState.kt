package com.shroudlabs.hello.main

// Tab positions in the top bar, left to right. MainContent uses the same numbers.
const val STATS_TAB = 0
const val HOME_TAB = 1

sealed interface MainUiState {
    data object Loading : MainUiState

    data class Loaded(val selectedTab: Int) : MainUiState
}
