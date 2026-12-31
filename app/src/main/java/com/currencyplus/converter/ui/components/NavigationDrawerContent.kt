package com.currencyplus.converter.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.currencyplus.converter.BuildConfig
import com.currencyplus.converter.R
import com.currencyplus.converter.ui.state.AppScreen
import com.currencyplus.converter.ui.state.SettingsDialog
import com.currencyplus.converter.ui.theme.CurrencyPlusThemeDefaults

@Composable
fun NavigationDrawerContent(
    currentScreen: AppScreen,
    onNavigate: (AppScreen) -> Unit,
    onOpenDialog: (SettingsDialog) -> Unit,
    onShareApp: () -> Unit,
    onCloseDrawer: () -> Unit
) {
    val colors = CurrencyPlusThemeDefaults.colors

    ModalDrawerSheet(
        modifier = Modifier
            .width(300.dp)
            .fillMaxHeight(),
        drawerContainerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 16.dp)
        ) {
            // Drawer Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.cardBackground, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_currency_plus_logo),
                    contentDescription = stringResource(R.string.app_name),
                    modifier = Modifier.size(48.dp)
                )
                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.version_label, BuildConfig.VERSION_NAME),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.accentGold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            DrawerRow(
                icon = Icons.Rounded.Home,
                label = stringResource(R.string.nav_home),
                selected = currentScreen == AppScreen.HOME,
                onClick = { onNavigate(AppScreen.HOME); onCloseDrawer() }
            )
            DrawerRow(
                icon = Icons.Rounded.Favorite,
                label = stringResource(R.string.nav_favorites),
                selected = currentScreen == AppScreen.FAVORITES,
                onClick = { onNavigate(AppScreen.FAVORITES); onCloseDrawer() }
            )
            DrawerRow(
                icon = Icons.Rounded.History,
                label = stringResource(R.string.nav_history),
                selected = currentScreen == AppScreen.HISTORY,
                onClick = { onNavigate(AppScreen.HISTORY); onCloseDrawer() }
            )

            HorizontalDivider(
                color = colors.cardBorder,
                modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp)
            )

            DrawerRow(
                icon = Icons.Rounded.Language,
                label = stringResource(R.string.nav_language),
                selected = false,
                onClick = { onCloseDrawer(); onOpenDialog(SettingsDialog.LANGUAGE) }
            )
            DrawerRow(
                icon = Icons.Rounded.DarkMode,
                label = stringResource(R.string.nav_theme),
                selected = false,
                onClick = { onCloseDrawer(); onOpenDialog(SettingsDialog.THEME) }
            )
            DrawerRow(
                icon = Icons.Rounded.Numbers,
                label = stringResource(R.string.nav_precision),
                selected = false,
                onClick = { onCloseDrawer(); onOpenDialog(SettingsDialog.PRECISION) }
            )
            DrawerRow(
                icon = Icons.Rounded.Update,
                label = stringResource(R.string.nav_refresh_interval),
                selected = false,
                onClick = { onCloseDrawer(); onOpenDialog(SettingsDialog.REFRESH_INTERVAL) }
            )
            DrawerRow(
                icon = Icons.Rounded.Schedule,
                label = stringResource(R.string.nav_time_format),
                selected = false,
                onClick = { onCloseDrawer(); onOpenDialog(SettingsDialog.TIME_FORMAT) }
            )

            HorizontalDivider(
                color = colors.cardBorder,
                modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp)
            )

            DrawerRow(
                icon = Icons.Rounded.Share,
                label = stringResource(R.string.nav_share_app),
                selected = false,
                onClick = { onCloseDrawer(); onShareApp() }
            )
            DrawerRow(
                icon = Icons.Rounded.Info,
                label = stringResource(R.string.nav_about),
                selected = currentScreen == AppScreen.ABOUT,
                onClick = { onNavigate(AppScreen.ABOUT); onCloseDrawer() }
            )
        }
    }
}

@Composable
private fun DrawerRow(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = CurrencyPlusThemeDefaults.colors
    NavigationDrawerItem(
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(22.dp)
            )
        },
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge
            )
        },
        selected = selected,
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = colors.accentGoldSoft,
            selectedIconColor = colors.accentGold,
            selectedTextColor = MaterialTheme.colorScheme.onBackground,
            unselectedContainerColor = Color.Transparent,
            unselectedIconColor = colors.mutedText,
            unselectedTextColor = MaterialTheme.colorScheme.onBackground
        ),
        modifier = Modifier.padding(vertical = 2.dp)
    )
}
