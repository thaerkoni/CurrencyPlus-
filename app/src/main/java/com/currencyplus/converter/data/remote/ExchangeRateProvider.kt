package com.currencyplus.converter.data.remote

import com.currencyplus.converter.data.model.ChartPeriod
import com.currencyplus.converter.data.model.ExchangeRateQuote
import com.currencyplus.converter.data.model.HistoricalSeries
import com.currencyplus.converter.data.model.ProviderResult

/**
 * Modular data provider boundary so the UI and domain layers remain completely decoupled
 * from the underlying exchange rate source.
 */
interface ExchangeRateProvider {
    val providerName: String
    val isAuthorizedConfigured: Boolean

    suspend fun fetchLatestRate(
        baseCurrency: String,
        quoteCurrency: String
    ): ProviderResult<ExchangeRateQuote>

    suspend fun fetchHistoricalRates(
        baseCurrency: String,
        quoteCurrency: String,
        period: ChartPeriod
    ): ProviderResult<HistoricalSeries>

    suspend fun fetchSupportedCurrencies(): ProviderResult<List<String>>
}
