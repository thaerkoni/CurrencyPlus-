package com.currencyplus.converter.data.local

import android.content.Context
import android.content.SharedPreferences
import com.currencyplus.converter.data.model.AppLanguage
import com.currencyplus.converter.data.model.AppSettings
import com.currencyplus.converter.data.model.AppThemeMode
import com.currencyplus.converter.data.model.ChartPeriod
import com.currencyplus.converter.data.model.ConversionHistoryItem
import com.currencyplus.converter.data.model.CurrencyCatalog
import com.currencyplus.converter.data.model.ExchangeRateQuote
import com.currencyplus.converter.data.model.HistoricalPoint
import com.currencyplus.converter.data.model.HistoricalSeries
import com.currencyplus.converter.data.model.RefreshInterval
import com.currencyplus.converter.data.model.TimeFormatMode
import org.json.JSONArray
import org.json.JSONObject
import java.math.BigDecimal
import java.util.Locale

class LocalStorage(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSettings(): AppSettings {
        val deviceIsArabic = Locale.getDefault().language.startsWith("ar", ignoreCase = true)
        val defaultLanguage = if (deviceIsArabic) AppLanguage.ARABIC else AppLanguage.ENGLISH
        val savedLanguage = prefs.getString(KEY_LANGUAGE, null)
        val language = if (savedLanguage != null) AppLanguage.fromTag(savedLanguage) else defaultLanguage

        val themeMode = runCatching {
            AppThemeMode.valueOf(prefs.getString(KEY_THEME, AppThemeMode.DARK.name) ?: AppThemeMode.DARK.name)
        }.getOrDefault(AppThemeMode.DARK)

        val precision = prefs.getInt(KEY_PRECISION, 5).coerceIn(2, 6)

        val refreshInterval = runCatching {
            RefreshInterval.valueOf(
                prefs.getString(KEY_REFRESH_INTERVAL, RefreshInterval.EVERY_5_MIN.name)
                    ?: RefreshInterval.EVERY_5_MIN.name
            )
        }.getOrDefault(RefreshInterval.EVERY_5_MIN)

        val timeFormat = runCatching {
            TimeFormatMode.valueOf(
                prefs.getString(KEY_TIME_FORMAT, TimeFormatMode.H24.name) ?: TimeFormatMode.H24.name
            )
        }.getOrDefault(TimeFormatMode.H24)

        val chartPeriod = runCatching {
            ChartPeriod.valueOf(
                prefs.getString(KEY_CHART_PERIOD, ChartPeriod.MONTH.name) ?: ChartPeriod.MONTH.name
            )
        }.getOrDefault(ChartPeriod.MONTH)

        return AppSettings(
            language = language,
            themeMode = themeMode,
            decimalPrecision = precision,
            refreshInterval = refreshInterval,
            timeFormat = timeFormat,
            sourceCurrency = prefs.getString(KEY_SOURCE_CURRENCY, "USD") ?: "USD",
            destinationCurrency = prefs.getString(KEY_DESTINATION_CURRENCY, "ILS") ?: "ILS",
            lastAmount = prefs.getString(KEY_LAST_AMOUNT, "1") ?: "1",
            lastChartPeriod = chartPeriod
        )
    }

    fun hasSavedLanguage(): Boolean = prefs.contains(KEY_LANGUAGE)

    fun saveSettings(settings: AppSettings) {
        prefs.edit()
            .putString(KEY_LANGUAGE, settings.language.tag)
            .putString(KEY_THEME, settings.themeMode.name)
            .putInt(KEY_PRECISION, settings.decimalPrecision.coerceIn(2, 6))
            .putString(KEY_REFRESH_INTERVAL, settings.refreshInterval.name)
            .putString(KEY_TIME_FORMAT, settings.timeFormat.name)
            .putString(KEY_SOURCE_CURRENCY, settings.sourceCurrency.uppercase())
            .putString(KEY_DESTINATION_CURRENCY, settings.destinationCurrency.uppercase())
            .putString(KEY_LAST_AMOUNT, settings.lastAmount)
            .putString(KEY_CHART_PERIOD, settings.lastChartPeriod.name)
            .apply()
    }

    fun loadFavorites(): Set<String> {
        val raw = prefs.getString(KEY_FAVORITES, null) ?: return CurrencyCatalog.defaultFavorites
        return runCatching {
            val array = JSONArray(raw)
            val result = linkedSetOf<String>()
            for (i in 0 until array.length()) {
                val code = array.optString(i).uppercase()
                if (code.length == 3) result.add(code)
            }
            result
        }.getOrDefault(CurrencyCatalog.defaultFavorites)
    }

    fun saveFavorites(favorites: Set<String>) {
        val array = JSONArray()
        favorites.forEach { array.put(it.uppercase()) }
        prefs.edit().putString(KEY_FAVORITES, array.toString()).apply()
    }

    fun loadHistory(): List<ConversionHistoryItem> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    add(
                        ConversionHistoryItem(
                            id = obj.getString("id"),
                            sourceCode = obj.getString("sourceCode"),
                            destinationCode = obj.getString("destinationCode"),
                            sourceAmount = obj.getString("sourceAmount"),
                            convertedAmount = obj.getString("convertedAmount"),
                            rate = obj.getString("rate"),
                            timestampMillis = obj.getLong("timestampMillis")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveHistory(items: List<ConversionHistoryItem>) {
        val array = JSONArray()
        items.take(MAX_HISTORY_ITEMS).forEach { item ->
            array.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("sourceCode", item.sourceCode)
                    put("destinationCode", item.destinationCode)
                    put("sourceAmount", item.sourceAmount)
                    put("convertedAmount", item.convertedAmount)
                    put("rate", item.rate)
                    put("timestampMillis", item.timestampMillis)
                }
            )
        }
        prefs.edit().putString(KEY_HISTORY, array.toString()).apply()
    }

    fun saveQuote(quote: ExchangeRateQuote) {
        if (quote.rate <= BigDecimal.ZERO) return
        val all = loadAllQuotesMutable()
        all.put(
            quote.pairKey,
            JSONObject().apply {
                put("base", quote.baseCurrency.uppercase())
                put("quote", quote.quoteCurrency.uppercase())
                put("rate", quote.rate.toPlainString())
                put("marketTs", quote.marketTimestampMillis)
                put("fetchedTs", quote.fetchedAtMillis)
                put("delayed", quote.isDelayed)
                put("source", quote.sourceName)
            }
        )
        prefs.edit()
            .putString(KEY_CACHED_QUOTES, all.toString())
            .putLong(KEY_LAST_SUCCESSFUL_REFRESH, quote.fetchedAtMillis)
            .apply()
    }

    fun loadQuote(base: String, quote: String): ExchangeRateQuote? {
        val key = "${base.uppercase()}_${quote.uppercase()}"
        val all = loadAllQuotesMutable()
        val obj = all.optJSONObject(key) ?: return null
        return runCatching {
            val rate = BigDecimal(obj.getString("rate"))
            if (rate <= BigDecimal.ZERO) return null
            ExchangeRateQuote(
                baseCurrency = obj.getString("base"),
                quoteCurrency = obj.getString("quote"),
                rate = rate,
                marketTimestampMillis = obj.getLong("marketTs"),
                fetchedAtMillis = obj.getLong("fetchedTs"),
                isDelayed = obj.optBoolean("delayed", true),
                sourceName = obj.optString("source", "Yahoo Finance")
            )
        }.getOrNull()
    }

    fun getLastSuccessfulRefreshMillis(): Long =
        prefs.getLong(KEY_LAST_SUCCESSFUL_REFRESH, 0L)

    fun saveHistoricalSeries(series: HistoricalSeries) {
        if (series.points.isEmpty()) return
        val all = loadAllSeriesMutable()
        val pointsArr = JSONArray()
        series.points.forEach { pt ->
            if (pt.rate > BigDecimal.ZERO) {
                pointsArr.put(
                    JSONObject().apply {
                        put("t", pt.timestampMillis)
                        put("r", pt.rate.toPlainString())
                    }
                )
            }
        }
        if (pointsArr.length() == 0) return
        all.put(
            series.cacheKey,
            JSONObject().apply {
                put("base", series.baseCurrency.uppercase())
                put("quote", series.quoteCurrency.uppercase())
                put("period", series.period.name)
                put("marketTs", series.marketTimestampMillis)
                put("fetchedTs", series.fetchedAtMillis)
                put("delayed", series.isDelayed)
                put("points", pointsArr)
            }
        )
        prefs.edit().putString(KEY_CACHED_SERIES, all.toString()).apply()
    }

    fun loadHistoricalSeries(base: String, quote: String, period: ChartPeriod): HistoricalSeries? {
        val key = "${base.uppercase()}_${quote.uppercase()}_${period.name}"
        val all = loadAllSeriesMutable()
        val obj = all.optJSONObject(key) ?: return null
        return runCatching {
            val pointsArr = obj.getJSONArray("points")
            val points = buildList {
                for (i in 0 until pointsArr.length()) {
                    val p = pointsArr.optJSONObject(i) ?: continue
                    val r = BigDecimal(p.getString("r"))
                    if (r > BigDecimal.ZERO) {
                        add(HistoricalPoint(timestampMillis = p.getLong("t"), rate = r))
                    }
                }
            }
            if (points.isEmpty()) return null
            HistoricalSeries(
                baseCurrency = obj.getString("base"),
                quoteCurrency = obj.getString("quote"),
                period = ChartPeriod.valueOf(obj.getString("period")),
                points = points,
                marketTimestampMillis = obj.getLong("marketTs"),
                fetchedAtMillis = obj.getLong("fetchedTs"),
                isDelayed = obj.optBoolean("delayed", true)
            )
        }.getOrNull()
    }

    private fun loadAllQuotesMutable(): JSONObject {
        val raw = prefs.getString(KEY_CACHED_QUOTES, null) ?: return JSONObject()
        return runCatching { JSONObject(raw) }.getOrDefault(JSONObject())
    }

    private fun loadAllSeriesMutable(): JSONObject {
        val raw = prefs.getString(KEY_CACHED_SERIES, null) ?: return JSONObject()
        return runCatching { JSONObject(raw) }.getOrDefault(JSONObject())
    }

    companion object {
        private const val PREFS_NAME = "currency_plus_prefs"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_THEME = "theme_mode"
        private const val KEY_PRECISION = "decimal_precision"
        private const val KEY_REFRESH_INTERVAL = "refresh_interval"
        private const val KEY_TIME_FORMAT = "time_format"
        private const val KEY_SOURCE_CURRENCY = "source_currency"
        private const val KEY_DESTINATION_CURRENCY = "destination_currency"
        private const val KEY_LAST_AMOUNT = "last_amount"
        private const val KEY_CHART_PERIOD = "chart_period"
        private const val KEY_FAVORITES = "favorites_json"
        private const val KEY_HISTORY = "history_json"
        private const val KEY_CACHED_QUOTES = "cached_quotes_json"
        private const val KEY_CACHED_SERIES = "cached_series_json"
        private const val KEY_LAST_SUCCESSFUL_REFRESH = "last_successful_refresh"
        private const val MAX_HISTORY_ITEMS = 200
    }
}
