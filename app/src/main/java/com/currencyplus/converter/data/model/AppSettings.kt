package com.currencyplus.converter.data.model

enum class AppLanguage(val tag: String) {
    ENGLISH("en"),
    ARABIC("ar");

    companion object {
        fun fromTag(tag: String?): AppLanguage =
            entries.firstOrNull { it.tag.equals(tag, ignoreCase = true) } ?: ENGLISH
    }
}

enum class AppThemeMode {
    DARK,
    LIGHT,
    SYSTEM
}

enum class RefreshInterval(val millis: Long?) {
    EVERY_5_MIN(5L * 60L * 1000L),
    EVERY_10_MIN(10L * 60L * 1000L),
    MANUAL(null)
}

enum class TimeFormatMode {
    H12,
    H24
}

data class AppSettings(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val decimalPrecision: Int = 5,
    val refreshInterval: RefreshInterval = RefreshInterval.EVERY_5_MIN,
    val timeFormat: TimeFormatMode = TimeFormatMode.H24,
    val sourceCurrency: String = "USD",
    val destinationCurrency: String = "ILS",
    val lastAmount: String = "1",
    val lastChartPeriod: ChartPeriod = ChartPeriod.MONTH
)
