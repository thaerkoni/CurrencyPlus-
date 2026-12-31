package com.currencyplus.converter.domain

import com.currencyplus.converter.data.model.ChartStatistics
import com.currencyplus.converter.data.model.HistoricalPoint
import com.currencyplus.converter.data.model.TimeFormatMode
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CurrencyCalculator {

    val MAX_AMOUNT: BigDecimal = BigDecimal("999999999999999")

    enum class AmountValidation {
        VALID,
        EMPTY_OR_ZERO,
        INVALID,
        TOO_LARGE
    }

    fun sanitizeNumericInput(raw: String): String {
        val normalized = raw
            .replace(',', '.')
            .replace('٫', '.')
            .replace('٠', '0').replace('١', '1').replace('٢', '2').replace('٣', '3').replace('٤', '4')
            .replace('٥', '5').replace('٦', '6').replace('٧', '7').replace('٨', '8').replace('٩', '9')
        val builder = StringBuilder()
        var hasDecimal = false
        for (ch in normalized) {
            when {
                ch.isDigit() -> builder.append(ch)
                ch == '.' && !hasDecimal -> {
                    if (builder.isEmpty()) builder.append('0')
                    builder.append('.')
                    hasDecimal = true
                }
            }
        }
        return builder.toString().take(22)
    }

    fun parseAmount(raw: String): Pair<BigDecimal?, AmountValidation> {
        val trimmed = raw.trim()
        if (trimmed.isEmpty() || trimmed == ".") return null to AmountValidation.EMPTY_OR_ZERO
        val parsed = runCatching { BigDecimal(trimmed) }.getOrNull()
            ?: return null to AmountValidation.INVALID
        if (parsed < BigDecimal.ZERO) return null to AmountValidation.INVALID
        if (parsed > MAX_AMOUNT) return parsed to AmountValidation.TOO_LARGE
        if (parsed.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO to AmountValidation.EMPTY_OR_ZERO
        return parsed to AmountValidation.VALID
    }

    fun convert(amount: BigDecimal, rate: BigDecimal): BigDecimal {
        if (amount.compareTo(BigDecimal.ZERO) <= 0 || rate.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO
        }
        return amount.multiply(rate, MathContext.DECIMAL128)
    }

    fun inverseRate(rate: BigDecimal): BigDecimal? {
        if (rate.compareTo(BigDecimal.ZERO) <= 0) return null
        return BigDecimal.ONE.divide(rate, MathContext.DECIMAL128)
    }

    fun formatDecimal(value: BigDecimal, precision: Int): String {
        val safePrecision = precision.coerceIn(2, 6)
        val rounded = value.setScale(safePrecision, RoundingMode.HALF_UP)
        val symbols = DecimalFormatSymbols(Locale.US).apply {
            groupingSeparator = ','
            decimalSeparator = '.'
        }
        val pattern = buildString {
            append("#,##0.")
            repeat(safePrecision) { append('0') }
        }
        return DecimalFormat(pattern, symbols).format(rounded)
    }

    fun formatPercent(value: BigDecimal): String {
        val rounded = value.setScale(2, RoundingMode.HALF_UP)
        val sign = if (rounded > BigDecimal.ZERO) "+" else ""
        return "$sign${rounded.toPlainString()}%"
    }

    fun calculateChartStatistics(points: List<HistoricalPoint>): ChartStatistics? {
        val valid = points.filter { it.rate > BigDecimal.ZERO }
        if (valid.isEmpty()) return null

        var high = valid.first().rate
        var low = valid.first().rate
        var sum = BigDecimal.ZERO

        for (pt in valid) {
            if (pt.rate > high) high = pt.rate
            if (pt.rate < low) low = pt.rate
            sum = sum.add(pt.rate)
        }

        val average = sum.divide(BigDecimal.valueOf(valid.size.toLong()), MathContext.DECIMAL128)
        val first = valid.first().rate
        val last = valid.last().rate
        val changePercent = if (first.compareTo(BigDecimal.ZERO) > 0) {
            last.subtract(first)
                .multiply(BigDecimal(100))
                .divide(first, 4, RoundingMode.HALF_UP)
        } else {
            BigDecimal.ZERO
        }

        return ChartStatistics(
            high = high,
            low = low,
            average = average,
            changePercent = changePercent
        )
    }

    fun formatTimestamp(
        timestampMillis: Long,
        timeFormat: TimeFormatMode,
        locale: Locale
    ): String {
        if (timestampMillis <= 0L) return "—"
        val pattern = when (timeFormat) {
            TimeFormatMode.H12 -> "dd MMM yyyy, hh:mm a"
            TimeFormatMode.H24 -> "dd MMM yyyy, HH:mm"
        }
        return SimpleDateFormat(pattern, locale).format(Date(timestampMillis))
    }

    fun formatShortDate(timestampMillis: Long, locale: Locale): String {
        return SimpleDateFormat("dd MMM", locale).format(Date(timestampMillis))
    }
}
