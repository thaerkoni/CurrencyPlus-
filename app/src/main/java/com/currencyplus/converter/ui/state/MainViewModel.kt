package com.currencyplus.converter.ui.state

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.currencyplus.converter.data.local.LocalStorage
import com.currencyplus.converter.data.model.AppLanguage
import com.currencyplus.converter.data.model.AppSettings
import com.currencyplus.converter.data.model.AppThemeMode
import com.currencyplus.converter.data.model.ChartPeriod
import com.currencyplus.converter.data.model.ConversionHistoryItem
import com.currencyplus.converter.data.model.CurrencyCatalog
import com.currencyplus.converter.data.model.ExchangeRateQuote
import com.currencyplus.converter.data.model.ProviderError
import com.currencyplus.converter.data.model.ProviderResult
import com.currencyplus.converter.data.model.RefreshInterval
import com.currencyplus.converter.data.model.TimeFormatMode
import com.currencyplus.converter.data.remote.ExchangeRateProvider
import com.currencyplus.converter.data.remote.YahooFinanceProvider
import com.currencyplus.converter.domain.CurrencyCalculator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.util.UUID

class MainViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val storage = LocalStorage(application)
    private val provider: ExchangeRateProvider = YahooFinanceProvider()

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var refreshJob: Job? = null
    private var chartJob: Job? = null
    private var autoRefreshJob: Job? = null
    private var eventSeq = 0L

    init {
        val settings = storage.loadSettings()
        val favorites = storage.loadFavorites()
        val history = storage.loadHistory()
        val cachedQuote = loadEffectiveQuote(settings.sourceCurrency, settings.destinationCurrency)
        val cachedSeries = storage.loadHistoricalSeries(
            settings.sourceCurrency,
            settings.destinationCurrency,
            settings.lastChartPeriod
        )
        val offline = !isNetworkAvailable()

        _uiState.value = MainUiState(
            settings = settings,
            allCurrencies = CurrencyCatalog.all(),
            favorites = favorites,
            history = history,
            currentQuote = cachedQuote,
            historicalSeries = cachedSeries,
            chartStats = cachedSeries?.let { CurrencyCalculator.calculateChartStatistics(it.points) },
            isOffline = offline,
            providerError = if (!provider.isAuthorizedConfigured) ProviderError.AUTHORIZATION_REQUIRED else null,
            lastSuccessfulRefreshMillis = storage.getLastSuccessfulRefreshMillis()
        )
        recalculateConversion()
        scheduleAutoRefresh()
        refreshRates(force = false)
    }

    fun navigateTo(screen: AppScreen) {
        _uiState.update { it.copy(currentScreen = screen) }
    }

    fun openDialog(dialog: SettingsDialog) {
        _uiState.update { it.copy(activeDialog = dialog) }
    }

    fun dismissDialog() {
        _uiState.update { it.copy(activeDialog = SettingsDialog.NONE) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarEvent = null) }
    }

    fun onAmountChanged(rawInput: String) {
        val sanitized = CurrencyCalculator.sanitizeNumericInput(rawInput)
        updateSettings { it.copy(lastAmount = sanitized) }
        recalculateConversion()
    }

    fun selectSourceCurrency(code: String) {
        val upper = code.uppercase()
        updateSettings { it.copy(sourceCurrency = upper) }
        applyCurrencyPairChange(upper, _uiState.value.settings.destinationCurrency)
        navigateTo(AppScreen.HOME)
    }

    fun selectDestinationCurrency(code: String) {
        val upper = code.uppercase()
        updateSettings { it.copy(destinationCurrency = upper) }
        applyCurrencyPairChange(_uiState.value.settings.sourceCurrency, upper)
        navigateTo(AppScreen.HOME)
    }

    fun swapCurrencies() {
        val current = _uiState.value.settings
        val newSource = current.destinationCurrency
        val newDest = current.sourceCurrency
        updateSettings {
            it.copy(sourceCurrency = newSource, destinationCurrency = newDest)
        }
        applyCurrencyPairChange(newSource, newDest)
    }

    fun selectChartPeriod(period: ChartPeriod) {
        if (_uiState.value.settings.lastChartPeriod == period) return
        updateSettings { it.copy(lastChartPeriod = period) }
        val s = _uiState.value.settings
        val cached = storage.loadHistoricalSeries(s.sourceCurrency, s.destinationCurrency, period)
        _uiState.update {
            it.copy(
                historicalSeries = cached,
                chartStats = cached?.let { series -> CurrencyCalculator.calculateChartStatistics(series.points) }
            )
        }
        loadHistoricalChart(s.sourceCurrency, s.destinationCurrency, period)
    }

    fun toggleFavorite(code: String) {
        val upper = code.uppercase()
        val updated = _uiState.value.favorites.toMutableSet()
        if (!updated.add(upper)) {
            updated.remove(upper)
        }
        storage.saveFavorites(updated)
        _uiState.update { it.copy(favorites = updated) }
    }

    fun setLanguage(language: AppLanguage) {
        updateSettings { it.copy(language = language) }
        dismissDialog()
    }

    fun setThemeMode(mode: AppThemeMode) {
        updateSettings { it.copy(themeMode = mode) }
        dismissDialog()
    }

    fun setDecimalPrecision(precision: Int) {
        updateSettings { it.copy(decimalPrecision = precision.coerceIn(2, 6)) }
        recalculateConversion()
        dismissDialog()
    }

    fun setRefreshInterval(interval: RefreshInterval) {
        updateSettings { it.copy(refreshInterval = interval) }
        scheduleAutoRefresh()
        dismissDialog()
    }

    fun setTimeFormat(format: TimeFormatMode) {
        updateSettings { it.copy(timeFormat = format) }
        dismissDialog()
    }

    fun onAppResumed() {
        val offline = !isNetworkAvailable()
        _uiState.update { it.copy(isOffline = offline) }
        val intervalMillis = _uiState.value.settings.refreshInterval.millis ?: return
        val last = _uiState.value.lastSuccessfulRefreshMillis
        val isOutdated = (System.currentTimeMillis() - last) >= intervalMillis
        if (!offline && isOutdated) {
            refreshRates(force = false)
        }
        scheduleAutoRefresh()
    }

    fun onAppPaused() {
        autoRefreshJob?.cancel()
        autoRefreshJob = null
    }

    fun refreshRates(force: Boolean = true) {
        if (refreshJob?.isActive == true) return // Prevent duplicate simultaneous requests

        val s = _uiState.value.settings
        val source = s.sourceCurrency
        val dest = s.destinationCurrency

        if (source.equals(dest, ignoreCase = true)) {
            val now = System.currentTimeMillis()
            val parity = ExchangeRateQuote(source, dest, BigDecimal.ONE, now, now, isDelayed = false)
            _uiState.update {
                it.copy(
                    currentQuote = parity,
                    isRefreshing = false,
                    providerError = null
                )
            }
            recalculateConversion()
            return
        }

        val offline = !isNetworkAvailable()
        _uiState.update { it.copy(isOffline = offline) }
        if (offline) {
            _uiState.update { it.copy(providerError = ProviderError.NO_INTERNET) }
            return
        }

        if (!force && !provider.isAuthorizedConfigured) {
            _uiState.update { it.copy(providerError = ProviderError.AUTHORIZATION_REQUIRED) }
            return
        }

        refreshJob = viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            when (val result = provider.fetchLatestRate(source, dest)) {
                is ProviderResult.Success -> {
                    val quote = result.data
                    storage.saveQuote(quote)
                    _uiState.update {
                        it.copy(
                            currentQuote = quote,
                            isRefreshing = false,
                            isOffline = false,
                            providerError = null,
                            lastSuccessfulRefreshMillis = quote.fetchedAtMillis
                        )
                    }
                    recalculateConversion()
                }
                is ProviderResult.Error -> {
                    // Always preserve previous valid cached rate on error
                    _uiState.update {
                        it.copy(
                            isRefreshing = false,
                            providerError = result.error
                        )
                    }
                }
            }
        }

        loadHistoricalChart(source, dest, s.lastChartPeriod)
    }

    fun saveCurrentConversion(emitCopiedSnackbar: Boolean = false): Boolean {
        val state = _uiState.value
        val quote = state.currentQuote ?: return false
        val (amount, validation) = CurrencyCalculator.parseAmount(state.settings.lastAmount)
        if (amount == null || validation != CurrencyCalculator.AmountValidation.VALID) return false

        val converted = CurrencyCalculator.convert(amount, quote.rate)
        val formattedSource = CurrencyCalculator.formatDecimal(amount, state.settings.decimalPrecision)
        val formattedDest = CurrencyCalculator.formatDecimal(converted, state.settings.decimalPrecision)
        val formattedRate = CurrencyCalculator.formatDecimal(quote.rate, state.settings.decimalPrecision)

        val candidate = ConversionHistoryItem(
            id = UUID.randomUUID().toString(),
            sourceCode = state.settings.sourceCurrency,
            destinationCode = state.settings.destinationCurrency,
            sourceAmount = formattedSource,
            convertedAmount = formattedDest,
            rate = formattedRate,
            timestampMillis = System.currentTimeMillis()
        )

        val isDuplicate = state.history.firstOrNull()?.semanticKey() == candidate.semanticKey() ||
            state.history.any { it.semanticKey() == candidate.semanticKey() }

        if (!isDuplicate) {
            val updated = listOf(candidate) + state.history
            storage.saveHistory(updated)
            _uiState.update {
                it.copy(
                    history = updated,
                    snackbarEvent = if (emitCopiedSnackbar) {
                        SnackbarEvent.Copied(++eventSeq)
                    } else {
                        SnackbarEvent.Saved(++eventSeq)
                    }
                )
            }
            return true
        } else {
            _uiState.update {
                it.copy(
                    snackbarEvent = if (emitCopiedSnackbar) {
                        SnackbarEvent.Copied(++eventSeq)
                    } else {
                        SnackbarEvent.DuplicateHistory(++eventSeq)
                    }
                )
            }
            return false
        }
    }

    fun restoreFromHistory(item: ConversionHistoryItem) {
        val cleanAmount = CurrencyCalculator.sanitizeNumericInput(item.sourceAmount)
        updateSettings {
            it.copy(
                sourceCurrency = item.sourceCode,
                destinationCurrency = item.destinationCode,
                lastAmount = cleanAmount
            )
        }
        applyCurrencyPairChange(item.sourceCode, item.destinationCode)
        navigateTo(AppScreen.HOME)
    }

    fun deleteHistoryItem(id: String) {
        val updated = _uiState.value.history.filterNot { it.id == id }
        storage.saveHistory(updated)
        _uiState.update { it.copy(history = updated) }
    }

    fun clearAllHistory() {
        storage.saveHistory(emptyList())
        _uiState.update { it.copy(history = emptyList()) }
    }

    fun buildConversionShareText(): String? {
        val state = _uiState.value
        val quote = state.currentQuote ?: return null
        val (amount, validation) = CurrencyCalculator.parseAmount(state.settings.lastAmount)
        if (amount == null || validation != CurrencyCalculator.AmountValidation.VALID) return null
        val precision = state.settings.decimalPrecision
        val sourceFormatted = CurrencyCalculator.formatDecimal(amount, precision)
        val convertedFormatted = state.convertedFormatted
        val rateFormatted = CurrencyCalculator.formatDecimal(quote.rate, precision)
        return "$sourceFormatted ${state.settings.sourceCurrency} = $convertedFormatted ${state.settings.destinationCurrency} " +
            "(1 ${state.settings.sourceCurrency} = $rateFormatted ${state.settings.destinationCurrency})"
    }

    private fun applyCurrencyPairChange(source: String, dest: String) {
        val cachedQuote = loadEffectiveQuote(source, dest)
        val period = _uiState.value.settings.lastChartPeriod
        val cachedSeries = storage.loadHistoricalSeries(source, dest, period)
        _uiState.update {
            it.copy(
                currentQuote = cachedQuote,
                historicalSeries = cachedSeries,
                chartStats = cachedSeries?.let { s -> CurrencyCalculator.calculateChartStatistics(s.points) }
            )
        }
        recalculateConversion()
        refreshRates(force = false)
    }

    private fun loadEffectiveQuote(source: String, dest: String): ExchangeRateQuote? {
        if (source.equals(dest, ignoreCase = true)) {
            val now = System.currentTimeMillis()
            return ExchangeRateQuote(source, dest, BigDecimal.ONE, now, now, isDelayed = false)
        }
        return storage.loadQuote(source, dest)
    }

    private fun loadHistoricalChart(source: String, dest: String, period: ChartPeriod) {
        chartJob?.cancel()
        if (!provider.isAuthorizedConfigured || source.equals(dest, ignoreCase = true) || !isNetworkAvailable()) {
            return
        }
        chartJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoadingChart = true) }
            when (val result = provider.fetchHistoricalRates(source, dest, period)) {
                is ProviderResult.Success -> {
                    val series = result.data
                    storage.saveHistoricalSeries(series)
                    _uiState.update {
                        it.copy(
                            historicalSeries = series,
                            chartStats = CurrencyCalculator.calculateChartStatistics(series.points),
                            isLoadingChart = false
                        )
                    }
                }
                is ProviderResult.Error -> {
                    _uiState.update { it.copy(isLoadingChart = false) }
                }
            }
        }
    }

    private fun recalculateConversion() {
        val state = _uiState.value
        val (amount, validation) = CurrencyCalculator.parseAmount(state.settings.lastAmount)
        val quote = state.currentQuote
        val formatted = when {
            validation == CurrencyCalculator.AmountValidation.INVALID ||
                validation == CurrencyCalculator.AmountValidation.TOO_LARGE -> "—"
            amount == null || amount.compareTo(BigDecimal.ZERO) == 0 ->
                CurrencyCalculator.formatDecimal(BigDecimal.ZERO, state.settings.decimalPrecision)
            quote == null -> "—"
            else -> {
                val result = CurrencyCalculator.convert(amount, quote.rate)
                CurrencyCalculator.formatDecimal(result, state.settings.decimalPrecision)
            }
        }
        _uiState.update {
            it.copy(
                amountValidation = validation,
                convertedFormatted = formatted
            )
        }
    }

    private fun scheduleAutoRefresh() {
        autoRefreshJob?.cancel()
        val intervalMillis = _uiState.value.settings.refreshInterval.millis ?: return
        autoRefreshJob = viewModelScope.launch {
            while (true) {
                delay(intervalMillis)
                if (isNetworkAvailable() && provider.isAuthorizedConfigured) {
                    refreshRates(force = false)
                }
            }
        }
    }

    private fun updateSettings(transform: (AppSettings) -> AppSettings) {
        val updated = transform(_uiState.value.settings)
        storage.saveSettings(updated)
        _uiState.update { it.copy(settings = updated) }
    }

    private fun isNetworkAvailable(): Boolean {
        val cm = getApplication<Application>()
            .getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
