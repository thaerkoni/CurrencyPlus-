package com.currencyplus.converter.data.model

data class ConversionHistoryItem(
    val id: String,
    val sourceCode: String,
    val destinationCode: String,
    val sourceAmount: String,
    val convertedAmount: String,
    val rate: String,
    val timestampMillis: Long
) {
    fun semanticKey(): String = "$sourceCode|$destinationCode|$sourceAmount|$rate"
}
