package com.shroudlabs.hello.data

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.double
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** Bitcoin prices from the public CoinGecko API (see api/coingecko.yaml). No key needed. */
class BitcoinPriceRepository(
    private val httpClient: HttpClient,
) {
    /** One US dollar price per day for the last [days] days, oldest first. */
    suspend fun dailyPrices(days: Int = DEFAULT_DAYS): List<Double> {
        val body = httpClient.get("https://api.coingecko.com/api/v3/coins/bitcoin/market_chart") {
            parameter("vs_currency", "usd")
            parameter("days", days.toString())
            parameter("interval", "daily")
        }.bodyAsText()
        return Json.parseToJsonElement(body).jsonObject.getValue("prices").jsonArray
            .map { pair -> pair.jsonArray[1].jsonPrimitive.double }
    }

    companion object {
        const val DEFAULT_DAYS = 30
    }
}
