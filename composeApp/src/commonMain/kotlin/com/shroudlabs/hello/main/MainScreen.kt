package com.shroudlabs.hello.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shroudlabs.hello.home.HomeRoute
import com.shroudlabs.hello.stats.StatsRoute
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MainRoute(
    modifier: Modifier = Modifier,
    viewModel: MainViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    MainScreen(uiState = uiState, contract = viewModel, modifier = modifier)
}

@Composable
fun MainScreen(
    uiState: MainUiState,
    contract: MainContract,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.safeDrawingPadding()) {
            when (uiState) {
                MainUiState.Loading -> Unit
                is MainUiState.Loaded -> {
                    MainContent(
                        selectedTab = uiState.selectedTab,
                        onTabSelected = contract::onTabSelected,
                    )
                    Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                        when (uiState.selectedTab) {
                            STATS_TAB -> StatsRoute()
                            else -> HomeRoute()
                        }
                    }
                }
            }
        }
    }
}
