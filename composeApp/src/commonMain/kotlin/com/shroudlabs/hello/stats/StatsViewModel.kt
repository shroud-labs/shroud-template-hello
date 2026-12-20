package com.shroudlabs.hello.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shroudlabs.hello.data.BitcoinPriceRepository
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class StatsViewModel(
    private val bitcoinPriceRepository: BitcoinPriceRepository,
) : ViewModel(), StatsContract {

    // Bumped by "Try again" to fetch the prices once more.
    private val reloads = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<StatsUiState> = reloads
        .flatMapLatest {
            flow<StatsUiState> {
                emit(StatsUiState.Loading)
                emit(toUiState(bitcoinPriceRepository.dailyPrices()))
            }.catch { error ->
                if (error is CancellationException) throw error
                emit(StatsUiState.Error)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatsUiState.Loading)

    override fun onRetryClick() {
        reloads.update { it + 1 }
    }
}

private fun toUiState(prices: List<Double>): StatsUiState {
    if (prices.size < 2) return StatsUiState.Error
    val first = prices.first()
    val last = prices.last()
    val low = prices.min()
    val high = prices.max()
    val range = high - low
    val points = prices.map { price ->
        if (range == 0.0) 50 else ((price - low) / range * 100).roundToInt()
    }
    val changeTenths = ((last - first) / first * 1000).roundToInt()
    val sign = if (changeTenths >= 0) "+" else "-"
    val absTenths = abs(changeTenths)
    val days = prices.size - 1
    return StatsUiState.Loaded(
        currentPrice = formatUsd(last),
        priceChange = "$sign${absTenths / 10}.${absTenths % 10}% in the last $days days",
        isPriceUp = changeTenths >= 0,
        lowPrice = formatUsd(low),
        highPrice = formatUsd(high),
        chartPoints = points,
    )
}

private fun formatUsd(value: Double): String {
    val grouped = value.roundToInt().toString().reversed().chunked(3).joinToString(",").reversed()
    return "$$grouped"
}
