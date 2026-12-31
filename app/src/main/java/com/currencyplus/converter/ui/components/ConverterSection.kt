package com.currencyplus.converter.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.currencyplus.converter.R
import com.currencyplus.converter.data.model.AppLanguage
import com.currencyplus.converter.data.model.Currency
import com.currencyplus.converter.data.model.ProviderError
import com.currencyplus.converter.domain.CurrencyCalculator
import com.currencyplus.converter.ui.state.MainUiState
import com.currencyplus.converter.ui.theme.CurrencyPlusThemeDefaults
import com.currencyplus.converter.ui.theme.RoyalMidnightNavy
import java.util.Locale

@Composable
fun ConverterSection(
    state: MainUiState,
    sourceCurrency: Currency,
    destCurrency: Currency,
    onAmountChange: (String) -> Unit,
    onSourceClick: () -> Unit,
    onDestClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onSwapClick: () -> Unit,
    onCopyClick: () -> Unit,
    onShareClick: () -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CurrencyPlusThemeDefaults.colors
    val isArabic = state.settings.language == AppLanguage.ARABIC
    val appLocale = if (isArabic) Locale("ar") else Locale.ENGLISH

    Column(modifier = modifier.fillMaxWidth()) {
        // Side-by-side currency cards always physically aligned (Source left, Dest right)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CurrencyCard(
                        currency = sourceCurrency,
                        isArabic = isArabic,
                        label = stringResource(R.string.from_label),
                        amountText = state.settings.lastAmount,
                        editable = true,
                        onAmountChange = onAmountChange,
                        onCardCurrencyClick = onSourceClick,
                        modifier = Modifier.weight(1f)
                    )

                    CurrencyCard(
                        currency = destCurrency,
                        isArabic = isArabic,
                        label = stringResource(R.string.to_label),
                        amountText = state.convertedFormatted,
                        editable = false,
                        onAmountChange = {},
                        onCardCurrencyClick = onDestClick,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Center action buttons: prominent Champagne-Gold Refresh + smaller Swap
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RefreshCircleButton(
                        isRefreshing = state.isRefreshing,
                        onClick = onRefreshClick
                    )
                    Surface(
                        onClick = onSwapClick,
                        shape = CircleShape,
                        color = colors.cardBackground,
                        border = BorderStroke(1.dp, colors.accentGold.copy(alpha = 0.65f)),
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = stringResource(R.string.swap_currencies),
                                tint = colors.accentGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Quick action row (Copy / Share / Save) — no separate Convert button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompactActionChip(
                icon = Icons.Rounded.BookmarkAdd,
                label = stringResource(R.string.save_conversion),
                enabled = state.currentQuote != null &&
                    state.amountValidation == CurrencyCalculator.AmountValidation.VALID,
                onClick = onSaveClick
            )
            Spacer(modifier = Modifier.width(6.dp))
            CompactActionChip(
                icon = Icons.Rounded.ContentCopy,
                label = stringResource(R.string.copy_result),
                enabled = state.currentQuote != null &&
                    state.amountValidation == CurrencyCalculator.AmountValidation.VALID,
                onClick = onCopyClick
            )
            Spacer(modifier = Modifier.width(6.dp))
            CompactActionChip(
                icon = Icons.Rounded.Share,
                label = stringResource(R.string.share_result),
                enabled = state.currentQuote != null &&
                    state.amountValidation == CurrencyCalculator.AmountValidation.VALID,
                onClick = onShareClick
            )
        }

        // Validation / Same currency notice
        when {
            state.amountValidation == CurrencyCalculator.AmountValidation.INVALID -> {
                InlineNotice(stringResource(R.string.invalid_amount_error), colors.negative)
            }
            state.amountValidation == CurrencyCalculator.AmountValidation.TOO_LARGE -> {
                InlineNotice(stringResource(R.string.amount_too_large_error), colors.negative)
            }
            state.settings.sourceCurrency.equals(state.settings.destinationCurrency, ignoreCase = true) -> {
                InlineNotice(stringResource(R.string.same_currency_notice), colors.accentGold)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Exchange Rate Summary & Timestamps Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = colors.cardBackground,
            border = BorderStroke(1.dp, colors.cardBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Status Badges
                if (state.isOffline || state.currentQuote?.isDelayed == true || state.providerError != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (state.isOffline) {
                            StatusBadge(
                                icon = Icons.Rounded.CloudOff,
                                text = stringResource(R.string.badge_offline),
                                tint = colors.warning
                            )
                        }
                        if (state.currentQuote?.isDelayed == true) {
                            StatusBadge(
                                icon = Icons.Rounded.Schedule,
                                text = stringResource(R.string.badge_delayed),
                                tint = colors.accentGold
                            )
                        }
                        if (state.providerError == ProviderError.AUTHORIZATION_REQUIRED) {
                            StatusBadge(
                                icon = Icons.Rounded.Info,
                                text = stringResource(R.string.badge_provider_limit),
                                tint = colors.warning
                            )
                        }
                    }
                }

                val quote = state.currentQuote
                val precision = state.settings.decimalPrecision
                val rateText = if (quote != null) {
                    "1 ${sourceCurrency.code} = ${CurrencyCalculator.formatDecimal(quote.rate, precision)} ${destCurrency.code}"
                } else {
                    stringResource(R.string.not_available_yet)
                }
                val inverseText = if (quote != null) {
                    val inv = CurrencyCalculator.inverseRate(quote.rate)
                    if (inv != null) {
                        "1 ${destCurrency.code} = ${CurrencyCalculator.formatDecimal(inv, precision)} ${sourceCurrency.code}"
                    } else stringResource(R.string.not_available_yet)
                } else {
                    stringResource(R.string.not_available_yet)
                }

                RateInfoRow(
                    label = stringResource(R.string.current_rate_label),
                    value = rateText,
                    highlight = true
                )
                RateInfoRow(
                    label = stringResource(R.string.inverse_rate_label),
                    value = inverseText,
                    highlight = false
                )
                RateInfoRow(
                    label = stringResource(R.string.last_refresh_label),
                    value = CurrencyCalculator.formatTimestamp(
                        state.lastSuccessfulRefreshMillis,
                        state.settings.timeFormat,
                        appLocale
                    ),
                    highlight = false
                )
                RateInfoRow(
                    label = stringResource(R.string.market_timestamp_label),
                    value = CurrencyCalculator.formatTimestamp(
                        quote?.marketTimestampMillis ?: 0L,
                        state.settings.timeFormat,
                        appLocale
                    ),
                    highlight = false
                )

                val errorRes = providerErrorMessageRes(state.providerError)
                if (errorRes != null) {
                    Text(
                        text = stringResource(errorRes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.warning,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CurrencyCard(
    currency: Currency,
    isArabic: Boolean,
    label: String,
    amountText: String,
    editable: Boolean,
    onAmountChange: (String) -> Unit,
    onCardCurrencyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CurrencyPlusThemeDefaults.colors
    val dynamicFontSize = adaptiveAmountFontSize(amountText)

    Surface(
        modifier = modifier
            .shadow(elevation = if (colors.isDark) 6.dp else 3.dp, shape = RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        color = colors.cardBackground,
        border = BorderStroke(
            width = 1.dp,
            color = if (editable) colors.accentGold.copy(alpha = 0.5f) else colors.cardBorder
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.mutedText,
                maxLines = 1
            )

            // Currency Selector Dropdown Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onCardCurrencyClick)
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (currency.hasNationalFlag) {
                        Text(
                            text = currency.flagEmoji,
                            fontSize = 20.sp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = null,
                            tint = colors.accentGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = currency.code,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = colors.accentGold,
                    modifier = Modifier.size(20.dp)
                )
            }

            Text(
                text = currency.localizedName(isArabic),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.mutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.55f))
                    .border(
                        width = 0.8.dp,
                        color = if (editable) colors.accentGold.copy(alpha = 0.35f) else colors.cardBorder,
                        shape = RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                if (editable) {
                    BasicTextField(
                        value = amountText,
                        onValueChange = onAmountChange,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        cursorBrush = SolidColor(colors.accentGold),
                        textStyle = TextStyle(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = dynamicFontSize,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.End
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        text = amountText,
                        color = colors.accentGold,
                        fontSize = dynamicFontSize,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun RefreshCircleButton(
    isRefreshing: Boolean,
    onClick: () -> Unit
) {
    val colors = CurrencyPlusThemeDefaults.colors
    val infinite = rememberInfiniteTransition(label = "refresh_spin")
    val angle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "refresh_angle"
    )

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = colors.accentGold,
        shadowElevation = 6.dp,
        modifier = Modifier.size(44.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = stringResource(R.string.refresh_rate),
                tint = RoyalMidnightNavy,
                modifier = Modifier
                    .size(22.dp)
                    .rotate(if (isRefreshing) angle else 0f)
            )
        }
    }
}

@Composable
private fun CompactActionChip(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val colors = CurrencyPlusThemeDefaults.colors
    TextButton(
        onClick = onClick,
        enabled = enabled,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
        modifier = Modifier.height(32.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) colors.accentGold else colors.mutedText.copy(alpha = 0.5f),
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (enabled) MaterialTheme.colorScheme.onBackground else colors.mutedText.copy(alpha = 0.5f)
        )
    }
}

@Composable
private fun StatusBadge(
    icon: ImageVector,
    text: String,
    tint: Color
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(tint.copy(alpha = 0.14f))
            .border(0.6.dp, tint.copy(alpha = 0.4f), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = tint,
            maxLines = 1
        )
    }
}

@Composable
private fun RateInfoRow(
    label: String,
    value: String,
    highlight: Boolean
) {
    val colors = CurrencyPlusThemeDefaults.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.mutedText
        )
        Text(
            text = value,
            style = if (highlight) {
                MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold)
            } else {
                MaterialTheme.typography.bodyMedium
            },
            color = if (highlight) colors.accentGold else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun InlineNotice(message: String, color: Color) {
    Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = color,
        modifier = Modifier.padding(top = 4.dp, start = 4.dp, end = 4.dp)
    )
}

private fun adaptiveAmountFontSize(text: String): TextUnit = when {
    text.length <= 7 -> 20.sp
    text.length <= 10 -> 17.sp
    text.length <= 13 -> 14.sp
    text.length <= 16 -> 12.sp
    else -> 11.sp
}

private fun providerErrorMessageRes(error: ProviderError?): Int? = when (error) {
    ProviderError.AUTHORIZATION_REQUIRED -> R.string.error_yahoo_authorization
    ProviderError.NO_INTERNET -> R.string.error_no_internet
    ProviderError.TIMEOUT -> R.string.error_timeout
    ProviderError.RATE_LIMITED -> R.string.error_rate_limit
    ProviderError.UNSUPPORTED_PAIR -> R.string.error_unsupported_currency
    ProviderError.PROVIDER_UNAVAILABLE -> R.string.error_provider_unavailable
    ProviderError.NO_DATA, null -> null
}
