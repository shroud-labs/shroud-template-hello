package com.shroudlabs.hello.stats

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun StatsRoute(
    modifier: Modifier = Modifier,
    viewModel: StatsViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    StatsScreen(uiState = uiState, contract = viewModel, modifier = modifier)
}

@Composable
fun StatsScreen(
    uiState: StatsUiState,
    contract: StatsContract,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier.fillMaxSize()) {
        Box(modifier = Modifier.safeDrawingPadding()) {
            when (uiState) {
                StatsUiState.Loading -> StatsContent(isLoading = true)
                StatsUiState.Error -> StatsContent(hasError = true, onRetryClick = contract::onRetryClick)
                is StatsUiState.Loaded -> StatsContent(
                    currentPrice = uiState.currentPrice,
                    priceChange = uiState.priceChange,
                    isPriceUp = uiState.isPriceUp,
                    lowPrice = uiState.lowPrice,
                    highPrice = uiState.highPrice,
                    chartPoints = uiState.chartPoints,
                    onRetryClick = contract::onRetryClick,
                )
            }
        }
    }
}
