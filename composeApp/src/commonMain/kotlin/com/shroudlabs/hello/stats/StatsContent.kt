package com.shroudlabs.hello.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shroudlabs.hello.shroud.shroudId

// Shroud previews this file with its interpreter: keep it inside the subset in CLAUDE.md.

@Composable
fun StatsContent(
    title: String = "Stats",
    isLoading: Boolean = false,
    hasError: Boolean = false,
    currentPrice: String = "",
    priceChange: String = "",
    isPriceUp: Boolean = true,
    lowPrice: String = "",
    highPrice: String = "",
    chartPoints: List<Int> = listOf(),
    onRetryClick: () -> Unit = {},
) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp).shroudId("stats/root")) {
        Text(
            title,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.shroudId("stats/title"),
        )
        Spacer(modifier = Modifier.height(8.dp).shroudId("stats/title_spacing"))
        if (isLoading) {
            Text(
                "Loading bitcoin prices…",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.shroudId("stats/empty_message"),
            )
        } else if (hasError) {
            Text(
                "Couldn't load bitcoin prices. Check your internet connection and try again.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.shroudId("stats/error_message"),
            )
            Spacer(modifier = Modifier.height(16.dp).shroudId("stats/error_spacing"))
            OutlinedButton(onClick = onRetryClick, modifier = Modifier.shroudId("stats/retry_button")) {
                Text("Try again", modifier = Modifier.shroudId("stats/retry_label"))
            }
        } else {
            BitcoinPriceCard(
                currentPrice = currentPrice,
                priceChange = priceChange,
                isPriceUp = isPriceUp,
                lowPrice = lowPrice,
                highPrice = highPrice,
                chartPoints = chartPoints,
            )
            Spacer(modifier = Modifier.height(8.dp).shroudId("stats/source_spacing"))
            Text(
                "Prices from CoinGecko",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.shroudId("stats/source"),
            )
        }
    }
}

@Composable
fun BitcoinPriceCard(
    currentPrice: String,
    priceChange: String,
    isPriceUp: Boolean,
    lowPrice: String,
    highPrice: String,
    chartPoints: List<Int>,
) {
    Card(modifier = Modifier.fillMaxWidth().shroudId("stats/bitcoin_card")) {
        Column(modifier = Modifier.padding(16.dp).shroudId("stats/bitcoin_card_body")) {
            Text(
                "Bitcoin (USD)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.shroudId("stats/bitcoin_label"),
            )
            Text(
                currentPrice,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.shroudId("stats/bitcoin_price"),
            )
            Text(
                priceChange,
                color = if (isPriceUp) Color(0xFF2E7D32) else Color(0xFFC62828),
                modifier = Modifier.shroudId("stats/bitcoin_change"),
            )
            Spacer(modifier = Modifier.height(16.dp).shroudId("stats/chart_spacing"))
            var peak = 0
            for (point in chartPoints) {
                if (point > peak) peak = point
            }
            val neon = if (isPriceUp) Color(0xFF39FF14) else Color(0xFFFF3B6B)
            val dim = Color(0xFF8B949E)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0B1020), RoundedCornerShape(12.dp))
                    .padding(12.dp)
                    .shroudId("stats/chart_panel"),
            ) {
                Text(
                    "> btc --chart --mood=${if (isPriceUp) "hodl" else "panic"}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = neon,
                    modifier = Modifier.shroudId("stats/chart_command"),
                )
                Spacer(modifier = Modifier.height(12.dp).shroudId("stats/chart_command_spacing"))
                Row(
                    modifier = Modifier.fillMaxWidth().height(160.dp).shroudId("stats/chart"),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    for (i in 0 until chartPoints.size) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height((8 + chartPoints[i] * 152 / 100).dp)
                                .background(
                                    if (chartPoints[i] == peak) Color(0xFF00E5FF) else neon,
                                    RoundedCornerShape(2.dp),
                                )
                                .shroudId("stats/chart_bar_$i"),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp).shroudId("stats/chart_labels_spacing"))
                Row(
                    modifier = Modifier.fillMaxWidth().shroudId("stats/chart_labels"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        "T-${chartPoints.size - 1} days",
                        style = MaterialTheme.typography.bodySmall,
                        color = dim,
                        modifier = Modifier.shroudId("stats/chart_start_label"),
                    )
                    Text(
                        "NOW()",
                        style = MaterialTheme.typography.bodySmall,
                        color = dim,
                        modifier = Modifier.shroudId("stats/chart_end_label"),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp).shroudId("stats/chart_joke_spacing"))
                Text(
                    if (isPriceUp) "🚀 Number go up. Very scientific." else "📉 It's not a loss, it's a discount.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF00E5FF),
                    modifier = Modifier.shroudId("stats/chart_joke"),
                )
            }
            Spacer(modifier = Modifier.height(8.dp).shroudId("stats/range_spacing"))
            Text(
                "Low $lowPrice · High $highPrice",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.shroudId("stats/range"),
            )
        }
    }
}

@Composable
fun StatsPreview() {
    StatsContent(
        currentPrice = "$104,231",
        priceChange = "+6.4% in the last 30 days",
        isPriceUp = true,
        lowPrice = "$93,402",
        highPrice = "$106,118",
        chartPoints = listOf(
            12, 8, 0, 15, 22, 18, 30, 27, 35, 41, 38, 33, 45, 52, 48, 55,
            61, 58, 66, 72, 69, 75, 80, 77, 85, 92, 100, 94, 88, 86, 85,
        ),
    )
}
