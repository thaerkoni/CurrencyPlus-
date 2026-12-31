package com.currencyplus.converter

import com.currencyplus.converter.data.model.HistoricalPoint
import com.currencyplus.converter.domain.CurrencyCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal

class CurrencyCalculatorTest {

    @Test
    fun sanitizeNumericInput_normalizesArabicAndCommas() {
        assertEquals("1234.56", CurrencyCalculator.sanitizeNumericInput("١٢٣٤٫٥٦"))
        assertEquals("12.34", CurrencyCalculator.sanitizeNumericInput("12,34.5"))
        assertEquals("0.5", CurrencyCalculator.sanitizeNumericInput(".5"))
    }

    @Test
    fun convert_usesBigDecimalAccurately() {
        val amount = BigDecimal("100")
        val rate = BigDecimal("3.65432")
        val result = CurrencyCalculator.convert(amount, rate)
        assertEquals("365.43200", CurrencyCalculator.formatDecimal(result, 5))
    }

    @Test
    fun inverseRate_calculatesProperlyAndRejectsZero() {
        val inv = CurrencyCalculator.inverseRate(BigDecimal("4"))
        assertNotNull(inv)
        assertEquals("0.25000", CurrencyCalculator.formatDecimal(inv!!, 5))
        assertNull(CurrencyCalculator.inverseRate(BigDecimal.ZERO))
    }

    @Test
    fun parseAmount_handlesValidationEdgeCases() {
        assertEquals(
            CurrencyCalculator.AmountValidation.EMPTY_OR_ZERO,
            CurrencyCalculator.parseAmount("").second
        )
        assertEquals(
            CurrencyCalculator.AmountValidation.EMPTY_OR_ZERO,
            CurrencyCalculator.parseAmount("0").second
        )
        assertEquals(
            CurrencyCalculator.AmountValidation.TOO_LARGE,
            CurrencyCalculator.parseAmount("99999999999999999").second
        )
        assertEquals(
            CurrencyCalculator.AmountValidation.VALID,
            CurrencyCalculator.parseAmount("250.75").second
        )
    }

    @Test
    fun calculateChartStatistics_computesHighLowAverageChange() {
        val points = listOf(
            HistoricalPoint(1L, BigDecimal("3.50")),
            HistoricalPoint(2L, BigDecimal("4.00")),
            HistoricalPoint(3L, BigDecimal("3.75"))
        )
        val stats = CurrencyCalculator.calculateChartStatistics(points)
        assertNotNull(stats)
        assertEquals("4.00", CurrencyCalculator.formatDecimal(stats!!.high, 2))
        assertEquals("3.50", CurrencyCalculator.formatDecimal(stats.low, 2))
        assertEquals("3.75", CurrencyCalculator.formatDecimal(stats.average, 2))
        assertEquals("+7.14%", CurrencyCalculator.formatPercent(stats.changePercent))
    }
}
