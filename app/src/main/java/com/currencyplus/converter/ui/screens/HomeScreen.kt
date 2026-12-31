package com.currencyplus.converter.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.currencyplus.converter.data.model.ChartPeriod
import com.currencyplus.converter.data.model.CurrencyCatalog
import com.currencyplus.converter.ui.components.AppHeader
import com.currencyplus.converter.ui.components.ConverterSection
import com.currencyplus.converter.ui.components.HistoricalChartCard
import com.currencyplus.converter.ui.state.MainUiState

@Composable
fun HomeScreen(
    state: MainUiState,
    onMenuClick: () -> Unit,
    onAmountChange: (String) -> Unit,
    onSourceClick: () -> Unit,
    onDestClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onSwapClick: () -> Unit,
    onCopyClick: () -> Unit,
    onShareClick: () -> Unit,
    onSaveClick: () -> Unit,
    onChartPeriodSelected: (ChartPeriod) -> Unit
) {
    val sourceCurrency = CurrencyCatalog.findByCode(state.settings.sourceCurrency)
    val destCurrency = CurrencyCatalog.findByCode(state.settings.destinationCurrency)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        AppHeader(onMenuClick = onMenuClick)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ConverterSection(
                state = state,
                sourceCurrency = sourceCurrency,
                destCurrency = destCurrency,
                onAmountChange = onAmountChange,
                onSourceClick = onSourceClick,
                onDestClick = onDestClick,
                onRefreshClick = onRefreshClick,
                onSwapClick = onSwapClick,
                onCopyClick = onCopyClick,
                onShareClick = onShareClick,
                onSaveClick = onSaveClick
            )

            HistoricalChartCard(
                series = state.historicalSeries,
                stats = state.chartStats,
                selectedPeriod = state.settings.lastChartPeriod,
                precision = state.settings.decimalPrecision,
                language = state.settings.language,
                isLoading = state.isLoadingChart,
                onPeriodSelected = onChartPeriodSelected
            )
        }
    }
}
