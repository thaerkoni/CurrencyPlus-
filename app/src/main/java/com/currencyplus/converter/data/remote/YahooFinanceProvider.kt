package com.currencyplus.converter.data.remote

import com.currencyplus.converter.BuildConfig
import com.currencyplus.converter.data.model.ChartPeriod
import com.currencyplus.converter.data.model.ExchangeRateQuote
import com.currencyplus.converter.data.model.HistoricalPoint
import com.currencyplus.converter.data.model.HistoricalSeries
import com.currencyplus.converter.data.model.ProviderError
import com.currencyplus.converter.data.model.ProviderResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.math.BigDecimal
import java.math.MathContext
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL

/**
 * Yahoo Finance provider implementation.
 *
 * IMPORTANT COMPLIANCE NOTE:
 * Yahoo does not currently offer a public, free, officially supported Yahoo Finance market-data
 * API for third-party app redistribution. Yahoo's Terms of Service restrict automated scraping
 * and unauthorized access to internal endpoints.
 *
 * Therefore, this provider does NOT call undocumented/unauthorized Yahoo endpoints, does NOT
 * bypass cookie/crumb auth, and does NOT silently switch to another provider.
 *
 * When an authorized, licensed Yahoo Finance-compatible endpoint is supplied via
 * `BuildConfig.AUTHORIZED_YAHOO_ENDPOINT`, this provider fetches live and historical quotes
 * over HTTPS with BigDecimal parsing, cross-rate calculation via USD when needed, and full
 * error handling.
 */
class YahooFinanceProvider(
    private val authorizedBaseUrl: String = BuildConfig.AUTHORIZED_YAHOO_ENDPOINT.trim()
) : ExchangeRateProvider {

    override val providerName: String = "Yahoo Finance"

    override val isAuthorizedConfigured: Boolean
        get() = authorizedBaseUrl.startsWith("https://", ignoreCase = true)

    override suspend fun fetchLatestRate(
        baseCurrency: String,
        quoteCurrency: String
    ): ProviderResult<ExchangeRateQuote> = withContext(Dispatchers.IO) {
        val base = baseCurrency.uppercase()
        val quote = quoteCurrency.uppercase()

        if (base == quote) {
            val now = System.currentTimeMillis()
            return@withContext ProviderResult.Success(
                ExchangeRateQuote(
                    baseCurrency = base,
                    quoteCurrency = quote,
                    rate = BigDecimal.ONE,
                    marketTimestampMillis = now,
                    fetchedAtMillis = now,
                    isDelayed = false,
                    sourceName = providerName
                )
            )
        }

        if (!isAuthorizedConfigured) {
            return@withContext ProviderResult.Error(ProviderError.AUTHORIZATION_REQUIRED)
        }

        // Direct pair attempt
        val directSymbol = if (base == "USD") "${quote}=X" else "${base}${quote}=X"
        val directResult = fetchChartQuote(directSymbol, base, quote)
        if (directResult is ProviderResult.Success) {
            return@withContext directResult
        }

        // Mathematically consistent cross-rate via USD when direct pair is unavailable
        if (base != "USD" && quote != "USD") {
            val baseResult = fetchChartQuote("${base}=X", "USD", base)
            val quoteResult = fetchChartQuote("${quote}=X", "USD", quote)
            if (baseResult is ProviderResult.Success && quoteResult is ProviderResult.Success) {
                val basePerUsd = baseResult.data.rate
                val quotePerUsd = quoteResult.data.rate
                if (basePerUsd > BigDecimal.ZERO) {
                    val crossRate = quotePerUsd.divide(basePerUsd, MathContext.DECIMAL64)
                    val consistentMarketTs = minOf(
                        baseResult.data.marketTimestampMillis,
                        quoteResult.data.marketTimestampMillis
                    )
                    return@withContext ProviderResult.Success(
                        ExchangeRateQuote(
                            baseCurrency = base,
                            quoteCurrency = quote,
                            rate = crossRate,
                            marketTimestampMillis = consistentMarketTs,
                            fetchedAtMillis = System.currentTimeMillis(),
                            isDelayed = baseResult.data.isDelayed || quoteResult.data.isDelayed,
                            sourceName = providerName
                        )
                    )
                }
            }
        }

        directResult
    }

    override suspend fun fetchHistoricalRates(
        baseCurrency: String,
        quoteCurrency: String,
        period: ChartPeriod
    ): ProviderResult<HistoricalSeries> = withContext(Dispatchers.IO) {
        val base = baseCurrency.uppercase()
        val quote = quoteCurrency.uppercase()

        if (!isAuthorizedConfigured) {
            return@withContext ProviderResult.Error(ProviderError.AUTHORIZATION_REQUIRED)
        }

        if (base == quote) {
            return@withContext ProviderResult.Error(ProviderError.NO_DATA)
        }

        val symbol = if (base == "USD") "${quote}=X" else "${base}${quote}=X"
        val cleanBase = authorizedBaseUrl.trimEnd('/')
        val endpoint = "$cleanBase/$symbol?range=${period.apiRange}&interval=${period.apiInterval}"

        when (val response = executeGet(endpoint)) {
            is ProviderResult.Error -> response
            is ProviderResult.Success -> parseHistoricalResponse(response.data, base, quote, period)
        }
    }

    override suspend fun fetchSupportedCurrencies(): ProviderResult<List<String>> {
        if (!isAuthorizedConfigured) {
            return ProviderResult.Error(ProviderError.AUTHORIZATION_REQUIRED)
        }
        return ProviderResult.Success(emptyList())
    }

    private fun fetchChartQuote(
        symbol: String,
        baseCurrency: String,
        quoteCurrency: String
    ): ProviderResult<ExchangeRateQuote> {
        val cleanBase = authorizedBaseUrl.trimEnd('/')
        val endpoint = "$cleanBase/$symbol?range=1d&interval=5m"
        return when (val response = executeGet(endpoint)) {
            is ProviderResult.Error -> response
            is ProviderResult.Success -> parseLatestQuoteResponse(response.data, baseCurrency, quoteCurrency)
        }
    }

    private fun executeGet(urlString: String): ProviderResult<String> {
        var connection: HttpURLConnection? = null
        return try {
            val url = URL(urlString)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                setRequestProperty("Accept", "application/json")
            }
            val code = connection.responseCode
            when (code) {
                HttpURLConnection.HTTP_OK -> {
                    val body = connection.inputStream.bufferedReader().use { it.readText() }
                    ProviderResult.Success(body)
                }
                429 -> ProviderResult.Error(ProviderError.RATE_LIMITED)
                HttpURLConnection.HTTP_UNAUTHORIZED,
                HttpURLConnection.HTTP_FORBIDDEN -> ProviderResult.Error(ProviderError.AUTHORIZATION_REQUIRED)
                HttpURLConnection.HTTP_NOT_FOUND -> ProviderResult.Error(ProviderError.UNSUPPORTED_PAIR)
                else -> ProviderResult.Error(ProviderError.PROVIDER_UNAVAILABLE)
            }
        } catch (_: SocketTimeoutException) {
            ProviderResult.Error(ProviderError.TIMEOUT)
        } catch (_: IOException) {
            ProviderResult.Error(ProviderError.NO_INTERNET)
        } catch (_: Exception) {
            ProviderResult.Error(ProviderError.PROVIDER_UNAVAILABLE)
        } finally {
            connection?.disconnect()
        }
    }

    private fun parseLatestQuoteResponse(
        jsonBody: String,
        baseCurrency: String,
        quoteCurrency: String
    ): ProviderResult<ExchangeRateQuote> = runCatching {
        val root = JSONObject(jsonBody)
        val result = root.getJSONObject("chart").getJSONArray("result").getJSONObject(0)
        val meta = result.getJSONObject("meta")
        val price = meta.optDouble("regularMarketPrice", Double.NaN)
        if (price.isNaN() || price <= 0.0) {
            return ProviderResult.Error(ProviderError.NO_DATA)
        }
        val marketTimeSec = meta.optLong("regularMarketTime", System.currentTimeMillis() / 1000L)
        val delayMin = meta.optInt("exchangeDataDelayedBy", 0)
        ProviderResult.Success(
            ExchangeRateQuote(
                baseCurrency = baseCurrency,
                quoteCurrency = quoteCurrency,
                rate = BigDecimal.valueOf(price),
                marketTimestampMillis = marketTimeSec * 1000L,
                fetchedAtMillis = System.currentTimeMillis(),
                isDelayed = delayMin > 0,
                sourceName = providerName
            )
        )
    }.getOrElse {
        ProviderResult.Error(ProviderError.PROVIDER_UNAVAILABLE)
    }

    private fun parseHistoricalResponse(
        jsonBody: String,
        baseCurrency: String,
        quoteCurrency: String,
        period: ChartPeriod
    ): ProviderResult<HistoricalSeries> = runCatching {
        val root = JSONObject(jsonBody)
        val result = root.getJSONObject("chart").getJSONArray("result").getJSONObject(0)
        val meta = result.getJSONObject("meta")
        val timestamps = result.optJSONArray("timestamp") ?: return ProviderResult.Error(ProviderError.NO_DATA)
        val quotes = result.getJSONObject("indicators").getJSONArray("quote").getJSONObject(0)
        val closes = quotes.optJSONArray("close") ?: return ProviderResult.Error(ProviderError.NO_DATA)

        val points = buildList {
            val count = minOf(timestamps.length(), closes.length())
            for (i in 0 until count) {
                if (closes.isNull(i)) continue // Gracefully skip weekends / market closures
                val value = closes.optDouble(i, Double.NaN)
                if (!value.isNaN() && value > 0.0) {
                    add(
                        HistoricalPoint(
                            timestampMillis = timestamps.getLong(i) * 1000L,
                            rate = BigDecimal.valueOf(value)
                        )
                    )
                }
            }
        }

        if (points.isEmpty()) {
            return ProviderResult.Error(ProviderError.NO_DATA)
        }

        val marketTs = meta.optLong("regularMarketTime", points.last().timestampMillis / 1000L) * 1000L
        val delayMin = meta.optInt("exchangeDataDelayedBy", 0)
        ProviderResult.Success(
            HistoricalSeries(
                baseCurrency = baseCurrency,
                quoteCurrency = quoteCurrency,
                period = period,
                points = points,
                marketTimestampMillis = marketTs,
                fetchedAtMillis = System.currentTimeMillis(),
                isDelayed = delayMin > 0
            )
        )
    }.getOrElse {
        ProviderResult.Error(ProviderError.PROVIDER_UNAVAILABLE)
    }

    companion object {
        private const val TIMEOUT_MS = 10_000
    }
}
