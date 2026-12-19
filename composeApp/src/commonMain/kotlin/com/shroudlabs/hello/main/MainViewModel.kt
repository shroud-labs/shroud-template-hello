package com.shroudlabs.hello.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class MainViewModel : ViewModel(), MainContract {

    private val selectedTab = MutableStateFlow(HOME_TAB)

    val uiState: StateFlow<MainUiState> = selectedTab
        .map<Int, MainUiState> { MainUiState.Loaded(selectedTab = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MainUiState.Loading)

    override fun onTabSelected(tab: Int) {
        selectedTab.value = tab
    }
}
