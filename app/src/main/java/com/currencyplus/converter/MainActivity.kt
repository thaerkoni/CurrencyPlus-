package com.currencyplus.converter

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.currencyplus.converter.data.local.LocalStorage
import com.currencyplus.converter.data.model.AppLanguage
import com.currencyplus.converter.ui.CurrencyPlusRoot
import com.currencyplus.converter.ui.state.MainViewModel

class MainActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        // Apply saved or detected device locale before composing UI
        val settings = LocalStorage(this).loadSettings()
        applyLocale(settings.language)

        enableEdgeToEdge()

        setContent {
            CurrencyPlusRoot(
                viewModel = viewModel,
                onLanguageSelected = { language ->
                    applyLocale(language)
                }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onAppResumed()
    }

    override fun onPause() {
        viewModel.onAppPaused()
        super.onPause()
    }

    private fun applyLocale(language: AppLanguage) {
        val currentTags = AppCompatDelegate.getApplicationLocales().toLanguageTags()
        if (!currentTags.equals(language.tag, ignoreCase = true)) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(language.tag))
        }
    }
}
