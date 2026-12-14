package pk.woodyard.domain.formatting

import java.math.BigDecimal
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Test

class YardFormattersTest {
    @Test
    fun formatsMoneyWithGroupingAndDesignSystemSigns() {
        assertEquals("Rs 75,000", YardFormatters.money(BigDecimal("75000")))
        assertEquals("Rs −75,000", YardFormatters.money(BigDecimal("-75000")))
        assertEquals("Rs +75,000", YardFormatters.money(BigDecimal("75000"), includePositiveSign = true))
        assertEquals("Rs 1,234.5", YardFormatters.money(BigDecimal("1234.50")))
        assertEquals("Rs 0", YardFormatters.money(BigDecimal("-0.001")))
    }

    @Test
    fun formatsCubicFeetAndPlainQuantitiesWithoutCurrencySymbols() {
        assertEquals("20.67 CFT", YardFormatters.cubicFeet(BigDecimal("20.666")))
        assertEquals("1,200 CFT", YardFormatters.cubicFeet(BigDecimal("1200")))
        assertEquals("40.75", YardFormatters.quantity(BigDecimal("40.750")))
        assertEquals("1,630", YardFormatters.quantity(BigDecimal("1630")))
    }

    @Test
    fun formatsWoodWeightInAllReferenceRepresentations() {
        assertEquals("40 munn 30 kg", YardFormatters.weightParts(1630))
        assertEquals("40.75 munn", YardFormatters.weightInMunn(1630))
        assertEquals("1,630 kg", YardFormatters.kilograms(1630))
        assertEquals("40 munn", YardFormatters.weightParts(1600))
        assertEquals("40 munn", YardFormatters.weightInMunn(1600))
        assertEquals("0.025 munn", YardFormatters.weightInMunn(1))
        assertEquals("1 kg", YardFormatters.weightParts(1))
    }

    @Test
    fun formatsDateAndTimeInEnglishReferenceStyle() {
        val utc = TimeZone.getTimeZone("UTC")
        val date = Calendar.getInstance(utc, Locale.ENGLISH).apply {
            clear()
            set(2026, Calendar.DECEMBER, 13, 16, 12, 0)
        }.time

        assertEquals("13 Dec 2026", YardFormatters.date(date, utc))
        assertEquals("4:12 pm", YardFormatters.time(date, utc))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNegativeWeightParts() {
        YardFormatters.weightParts(-1)
    }
}
