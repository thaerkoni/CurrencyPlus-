package com.currencyplus.converter.ui.state

import com.currencyplus.converter.data.model.AppSettings
import com.currencyplus.converter.data.model.ChartStatistics
import com.currencyplus.converter.data.model.ConversionHistoryItem
import com.currencyplus.converter.data.model.Currency
import com.currencyplus.converter.data.model.ExchangeRateQuote
import com.currencyplus.converter.data.model.HistoricalSeries
import com.currencyplus.converter.data.model.ProviderError
import com.currencyplus.converter.domain.CurrencyCalculator

enum class AppScreen {
    HOME,
    PICK_SOURCE,
    PICK_DESTINATION,
    FAVORITES,
    HISTORY,
    ABOUT
}

enum class SettingsDialog {
    NONE,
    LANGUAGE,
    THEME,
    PRECISION,
    REFRESH_INTERVAL,
    TIME_FORMAT
}

data class MainUiState(
    val settings: AppSettings = AppSettings(),
    val currentScreen: AppScreen = AppScreen.HOME,
    val activeDialog: SettingsDialog = SettingsDialog.NONE,
    val allCurrencies: List<Currency> = emptyList(),
    val favorites: Set<String> = emptySet(),
    val history: List<ConversionHistoryItem> = emptyList(),
    val currentQuote: ExchangeRateQuote? = null,
    val historicalSeries: HistoricalSeries? = null,
    val chartStats: ChartStatistics? = null,
    val convertedFormatted: String = "—",
    val amountValidation: CurrencyCalculator.AmountValidation = CurrencyCalculator.AmountValidation.VALID,
    val isRefreshing: Boolean = false,
    val isLoadingChart: Boolean = false,
    val isOffline: Boolean = false,
    val providerError: ProviderError? = null,
    val lastSuccessfulRefreshMillis: Long = 0L,
    val snackbarEvent: SnackbarEvent? = null
)

sealed interface SnackbarEvent {
    val id: Long

    data class Copied(override val id: Long) : SnackbarEvent
    data class Saved(override val id: Long) : SnackbarEvent
    data class DuplicateHistory(override val id: Long) : SnackbarEvent
}
