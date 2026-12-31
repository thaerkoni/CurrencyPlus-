package com.currencyplus.converter.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.currencyplus.converter.R
import com.currencyplus.converter.data.model.AppLanguage
import com.currencyplus.converter.data.model.AppSettings
import com.currencyplus.converter.data.model.AppThemeMode
import com.currencyplus.converter.data.model.RefreshInterval
import com.currencyplus.converter.data.model.TimeFormatMode
import com.currencyplus.converter.ui.state.SettingsDialog
import com.currencyplus.converter.ui.theme.CurrencyPlusThemeDefaults

@Composable
fun SettingsDialogsHost(
    activeDialog: SettingsDialog,
    settings: AppSettings,
    onDismiss: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectTheme: (AppThemeMode) -> Unit,
    onSelectPrecision: (Int) -> Unit,
    onSelectRefreshInterval: (RefreshInterval) -> Unit,
    onSelectTimeFormat: (TimeFormatMode) -> Unit
) {
    when (activeDialog) {
        SettingsDialog.NONE -> Unit
        SettingsDialog.LANGUAGE -> {
            OptionSelectionDialog(
                title = stringResource(R.string.nav_language),
                options = listOf(
                    AppLanguage.ENGLISH to stringResource(R.string.lang_english),
                    AppLanguage.ARABIC to stringResource(R.string.lang_arabic)
                ),
                selected = settings.language,
                onSelect = onSelectLanguage,
                onDismiss = onDismiss
            )
        }
        SettingsDialog.THEME -> {
            OptionSelectionDialog(
                title = stringResource(R.string.nav_theme),
                options = listOf(
                    AppThemeMode.DARK to stringResource(R.string.theme_dark),
                    AppThemeMode.LIGHT to stringResource(R.string.theme_light),
                    AppThemeMode.SYSTEM to stringResource(R.string.theme_system)
                ),
                selected = settings.themeMode,
                onSelect = onSelectTheme,
                onDismiss = onDismiss
            )
        }
        SettingsDialog.PRECISION -> {
            OptionSelectionDialog(
                title = stringResource(R.string.nav_precision),
                subtitle = stringResource(R.string.precision_subtitle),
                options = (2..6).map { digits ->
                    digits to stringResource(R.string.precision_option, digits)
                },
                selected = settings.decimalPrecision,
                onSelect = onSelectPrecision,
                onDismiss = onDismiss
            )
        }
        SettingsDialog.REFRESH_INTERVAL -> {
            OptionSelectionDialog(
                title = stringResource(R.string.nav_refresh_interval),
                subtitle = stringResource(R.string.refresh_note),
                options = listOf(
                    RefreshInterval.EVERY_5_MIN to stringResource(R.string.refresh_5m),
                    RefreshInterval.EVERY_10_MIN to stringResource(R.string.refresh_10m),
                    RefreshInterval.MANUAL to stringResource(R.string.refresh_manual)
                ),
                selected = settings.refreshInterval,
                onSelect = onSelectRefreshInterval,
                onDismiss = onDismiss
            )
        }
        SettingsDialog.TIME_FORMAT -> {
            OptionSelectionDialog(
                title = stringResource(R.string.nav_time_format),
                options = listOf(
                    TimeFormatMode.H12 to stringResource(R.string.time_12h),
                    TimeFormatMode.H24 to stringResource(R.string.time_24h)
                ),
                selected = settings.timeFormat,
                onSelect = onSelectTimeFormat,
                onDismiss = onDismiss
            )
        }
    }
}

@Composable
private fun <T> OptionSelectionDialog(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
    subtitle: String? = null
) {
    val colors = CurrencyPlusThemeDefaults.colors

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.cardBackground,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        title = {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.mutedText,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                options.forEach { (value, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelect(value) }
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = value == selected,
                            onClick = { onSelect(value) },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = colors.accentGold,
                                unselectedColor = colors.mutedText
                            )
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(start = 6.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.close),
                    color = colors.accentGold
                )
            }
        }
    )
}
