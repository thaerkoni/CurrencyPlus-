package com.currencyplus.converter.data.model

data class Currency(
    val code: String,
    val nameEn: String,
    val nameAr: String,
    val symbol: String,
    val flagEmoji: String,
    val hasNationalFlag: Boolean = true,
    val priorityOrder: Int = Int.MAX_VALUE
) {
    fun localizedName(isArabic: Boolean): String = if (isArabic) nameAr else nameEn
}
