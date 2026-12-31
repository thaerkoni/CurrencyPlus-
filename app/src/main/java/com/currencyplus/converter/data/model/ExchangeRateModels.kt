package com.currencyplus.converter.data.model

import java.math.BigDecimal

enum class ChartPeriod(val apiRange: String, val apiInterval: String, val days: Int) {
    WEEK("7d", "1d", 7),
    MONTH("1mo", "1d", 30),
    THREE_MONTHS("3mo", "1d", 90),
    YEAR("1y", "1wk", 365)
}

data class ExchangeRateQuote(
    val baseCurrency: String,
    val quoteCurrency: String,
    val rate: BigDecimal,
    val marketTimestampMillis: Long,
    val fetchedAtMillis: Long,
    val isDelayed: Boolean = true,
    val sourceName: String = "Yahoo Finance"
) {
    val pairKey: String get() = "${baseCurrency.uppercase()}_${quoteCurrency.uppercase()}"
}

data class HistoricalPoint(
    val timestampMillis: Long,
    val rate: BigDecimal
)

data class HistoricalSeries(
    val baseCurrency: String,
    val quoteCurrency: String,
    val period: ChartPeriod,
    val points: List<HistoricalPoint>,
    val marketTimestampMillis: Long,
    val fetchedAtMillis: Long,
    val isDelayed: Boolean = true
) {
    val cacheKey: String get() = "${baseCurrency.uppercase()}_${quoteCurrency.uppercase()}_${period.name}"
}

data class ChartStatistics(
    val high: BigDecimal,
    val low: BigDecimal,
    val average: BigDecimal,
    val changePercent: BigDecimal
)

sealed interface ProviderResult<out T> {
    data class Success<T>(val data: T) : ProviderResult<T>
    data class Error(val error: ProviderError) : ProviderResult<Nothing>
}

enum class ProviderError {
    AUTHORIZATION_REQUIRED,
    NO_INTERNET,
    TIMEOUT,
    RATE_LIMITED,
    UNSUPPORTED_PAIR,
    NO_DATA,
    PROVIDER_UNAVAILABLE
}
