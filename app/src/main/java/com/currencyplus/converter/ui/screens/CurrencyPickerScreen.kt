package com.currencyplus.converter.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.currencyplus.converter.R
import com.currencyplus.converter.data.model.AppLanguage
import com.currencyplus.converter.data.model.Currency
import com.currencyplus.converter.ui.theme.CurrencyPlusThemeDefaults

@Composable
fun CurrencyPickerScreen(
    title: String,
    currencies: List<Currency>,
    favorites: Set<String>,
    selectedCode: String,
    language: AppLanguage,
    onSelect: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onBack: () -> Unit
) {
    val colors = CurrencyPlusThemeDefaults.colors
    val isArabic = language == AppLanguage.ARABIC
    var query by remember { mutableStateOf("") }

    val filtered = remember(currencies, query) {
        val q = query.trim()
        if (q.isEmpty()) currencies
        else currencies.filter { currency ->
            currency.code.contains(q, ignoreCase = true) ||
                currency.nameEn.contains(q, ignoreCase = true) ||
                currency.nameAr.contains(q, ignoreCase = true) ||
                currency.symbol.contains(q, ignoreCase = true)
        }
    }

    val favoriteList = remember(filtered, favorites) {
        filtered.filter { it.code in favorites }
    }
    val otherList = remember(filtered, favorites) {
        filtered.filter { it.code !in favorites }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.navigate_back),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            placeholder = {
                Text(
                    text = stringResource(R.string.search_currency_hint),
                    color = colors.mutedText
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = colors.accentGold
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            tint = colors.mutedText
                        )
                    }
                }
            },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colors.accentGold,
                unfocusedBorderColor = colors.cardBorder,
                focusedContainerColor = colors.cardBackground,
                unfocusedContainerColor = colors.cardBackground,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                cursorColor = colors.accentGold
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )

        if (filtered.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.no_currencies_found),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.mutedText
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (favoriteList.isNotEmpty()) {
                    item {
                        SectionHeader(stringResource(R.string.section_favorites))
                    }
                    items(favoriteList, key = { "fav_${it.code}" }) { currency ->
                        CurrencyRowItem(
                            currency = currency,
                            isArabic = isArabic,
                            isSelected = currency.code.equals(selectedCode, ignoreCase = true),
                            isFavorite = true,
                            onSelect = { onSelect(currency.code) },
                            onToggleFavorite = { onToggleFavorite(currency.code) }
                        )
                    }
                }

                if (otherList.isNotEmpty()) {
                    item {
                        SectionHeader(stringResource(R.string.section_all_currencies))
                    }
                    items(otherList, key = { "all_${it.code}" }) { currency ->
                        CurrencyRowItem(
                            currency = currency,
                            isArabic = isArabic,
                            isSelected = currency.code.equals(selectedCode, ignoreCase = true),
                            isFavorite = false,
                            onSelect = { onSelect(currency.code) },
                            onToggleFavorite = { onToggleFavorite(currency.code) }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    val colors = CurrencyPlusThemeDefaults.colors
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        color = colors.accentGold,
        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp, start = 4.dp)
    )
}

@Composable
private fun CurrencyRowItem(
    currency: Currency,
    isArabic: Boolean,
    isSelected: Boolean,
    isFavorite: Boolean,
    onSelect: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val colors = CurrencyPlusThemeDefaults.colors
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.cardBackground,
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) colors.accentGold else colors.cardBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (currency.hasNationalFlag) {
                Text(text = currency.flagEmoji, fontSize = 24.sp)
            } else {
                Icon(
                    imageVector = Icons.Rounded.Public,
                    contentDescription = null,
                    tint = colors.accentGold,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = currency.code,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = currency.symbol,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.accentGold
                    )
                }
                Text(
                    text = currency.localizedName(isArabic),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.mutedText
                )
            }

            if (isSelected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = colors.accentGold,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = stringResource(R.string.toggle_favorite),
                    tint = if (isFavorite) colors.accentGold else colors.mutedText
                )
            }
        }
    }
}
