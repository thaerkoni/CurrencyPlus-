package com.currencyplus.converter.ui

import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.currencyplus.converter.BuildConfig
import com.currencyplus.converter.R
import com.currencyplus.converter.data.model.AppLanguage
import com.currencyplus.converter.ui.components.NavigationDrawerContent
import com.currencyplus.converter.ui.components.SettingsDialogsHost
import com.currencyplus.converter.ui.screens.AboutScreen
import com.currencyplus.converter.ui.screens.CurrencyPickerScreen
import com.currencyplus.converter.ui.screens.FavoritesScreen
import com.currencyplus.converter.ui.screens.HistoryScreen
import com.currencyplus.converter.ui.screens.HomeScreen
import com.currencyplus.converter.ui.state.AppScreen
import com.currencyplus.converter.ui.state.MainViewModel
import com.currencyplus.converter.ui.state.SnackbarEvent
import com.currencyplus.converter.ui.theme.CurrencyPlusTheme
import kotlinx.coroutines.launch

@Composable
fun CurrencyPlusRoot(
    viewModel: MainViewModel,
    onLanguageSelected: (AppLanguage) -> Unit
) {
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }

    val contentDirection = if (state.settings.language == AppLanguage.ARABIC) {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }

    val copiedMsg = stringResource(R.string.copied_to_clipboard)
    val savedMsg = stringResource(R.string.saved_to_history)
    val duplicateMsg = stringResource(R.string.already_in_history)
    val shareChooserTitle = stringResource(R.string.share_chooser_title)
    val aboutDesc = stringResource(R.string.about_description)
    val shareAppNoLink = stringResource(R.string.share_app_text, aboutDesc)
    val shareAppWithLink = stringResource(R.string.share_app_with_link, aboutDesc, BuildConfig.GOOGLE_PLAY_URL)

    LaunchedEffect(state.snackbarEvent) {
        val event = state.snackbarEvent ?: return@LaunchedEffect
        val message = when (event) {
            is SnackbarEvent.Copied -> copiedMsg
            is SnackbarEvent.Saved -> savedMsg
            is SnackbarEvent.DuplicateHistory -> duplicateMsg
        }
        snackbarHostState.showSnackbar(message)
        viewModel.clearSnackbar()
    }

    BackHandler(enabled = drawerState.isOpen || state.currentScreen != AppScreen.HOME) {
        when {
            drawerState.isOpen -> scope.launch { drawerState.close() }
            state.currentScreen != AppScreen.HOME -> viewModel.navigateTo(AppScreen.HOME)
        }
    }

    CurrencyPlusTheme(themeMode = state.settings.themeMode) {
        // Outer Ltr keeps the drawer physically opening from the left side in both Arabic and English
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            ModalNavigationDrawer(
                drawerState = drawerState,
                gesturesEnabled = state.currentScreen == AppScreen.HOME,
                drawerContent = {
                    CompositionLocalProvider(LocalLayoutDirection provides contentDirection) {
                        NavigationDrawerContent(
                            currentScreen = state.currentScreen,
                            onNavigate = { screen -> viewModel.navigateTo(screen) },
                            onOpenDialog = { dialog -> viewModel.openDialog(dialog) },
                            onShareApp = {
                                val text = if (BuildConfig.GOOGLE_PLAY_URL.isNotBlank()) {
                                    shareAppWithLink
                                } else {
                                    shareAppNoLink
                                }
                                sharePlainText(context, text, shareChooserTitle)
                            },
                            onCloseDrawer = { scope.launch { drawerState.close() } }
                        )
                    }
                }
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides contentDirection) {
                    Scaffold(
                        containerColor = MaterialTheme.colorScheme.background,
                        snackbarHost = { SnackbarHost(snackbarHostState) }
                    ) { _ ->
                        Box(modifier = Modifier.fillMaxSize()) {
                            Crossfade(
                                targetState = state.currentScreen,
                                label = "screen_transition"
                            ) { screen ->
                                when (screen) {
                                    AppScreen.HOME -> HomeScreen(
                                        state = state,
                                        onMenuClick = { scope.launch { drawerState.open() } },
                                        onAmountChange = viewModel::onAmountChanged,
                                        onSourceClick = { viewModel.navigateTo(AppScreen.PICK_SOURCE) },
                                        onDestClick = { viewModel.navigateTo(AppScreen.PICK_DESTINATION) },
                                        onRefreshClick = { viewModel.refreshRates(force = true) },
                                        onSwapClick = viewModel::swapCurrencies,
                                        onCopyClick = {
                                            val text = viewModel.buildConversionShareText() ?: return@HomeScreen
                                            clipboard.setText(AnnotatedString(text))
                                            viewModel.saveCurrentConversion(emitCopiedSnackbar = true)
                                        },
                                        onShareClick = {
                                            val text = viewModel.buildConversionShareText() ?: return@HomeScreen
                                            viewModel.saveCurrentConversion(emitCopiedSnackbar = false)
                                            sharePlainText(context, text, shareChooserTitle)
                                        },
                                        onSaveClick = {
                                            viewModel.saveCurrentConversion(emitCopiedSnackbar = false)
                                        },
                                        onChartPeriodSelected = viewModel::selectChartPeriod
                                    )
                                    AppScreen.PICK_SOURCE -> CurrencyPickerScreen(
                                        title = stringResource(R.string.select_source_currency),
                                        currencies = state.allCurrencies,
                                        favorites = state.favorites,
                                        selectedCode = state.settings.sourceCurrency,
                                        language = state.settings.language,
                                        onSelect = viewModel::selectSourceCurrency,
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        onBack = { viewModel.navigateTo(AppScreen.HOME) }
                                    )
                                    AppScreen.PICK_DESTINATION -> CurrencyPickerScreen(
                                        title = stringResource(R.string.select_destination_currency),
                                        currencies = state.allCurrencies,
                                        favorites = state.favorites,
                                        selectedCode = state.settings.destinationCurrency,
                                        language = state.settings.language,
                                        onSelect = viewModel::selectDestinationCurrency,
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        onBack = { viewModel.navigateTo(AppScreen.HOME) }
                                    )
                                    AppScreen.FAVORITES -> FavoritesScreen(
                                        favorites = state.favorites,
                                        language = state.settings.language,
                                        onUseAsSource = { code -> viewModel.selectSourceCurrency(code) },
                                        onUseAsDestination = { code -> viewModel.selectDestinationCurrency(code) },
                                        onRemoveFavorite = { code -> viewModel.toggleFavorite(code) },
                                        onBack = { viewModel.navigateTo(AppScreen.HOME) }
                                    )
                                    AppScreen.HISTORY -> HistoryScreen(
                                        items = state.history,
                                        language = state.settings.language,
                                        timeFormat = state.settings.timeFormat,
                                        onRestoreItem = viewModel::restoreFromHistory,
                                        onDeleteItem = viewModel::deleteHistoryItem,
                                        onClearAll = viewModel::clearAllHistory,
                                        onBack = { viewModel.navigateTo(AppScreen.HOME) }
                                    )
                                    AppScreen.ABOUT -> AboutScreen(
                                        onBack = { viewModel.navigateTo(AppScreen.HOME) }
                                    )
                                }
                            }
                        }

                        SettingsDialogsHost(
                            activeDialog = state.activeDialog,
                            settings = state.settings,
                            onDismiss = viewModel::dismissDialog,
                            onSelectLanguage = { language ->
                                viewModel.setLanguage(language)
                                onLanguageSelected(language)
                            },
                            onSelectTheme = viewModel::setThemeMode,
                            onSelectPrecision = viewModel::setDecimalPrecision,
                            onSelectRefreshInterval = viewModel::setRefreshInterval,
                            onSelectTimeFormat = viewModel::setTimeFormat
                        )
                    }
                }
            }
        }
    }
}

private fun sharePlainText(context: Context, text: String, chooserTitle: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(sendIntent, chooserTitle))
}
