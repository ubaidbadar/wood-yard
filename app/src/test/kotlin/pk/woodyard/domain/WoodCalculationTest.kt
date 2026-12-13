package pk.woodyard.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WoodCalculationTest {
    @Test
    fun sampleSawnSizesMatchTheReferenceCalculation() {
        val sizes = listOf(
            SawnSizeInput("8", "6", "2", "10"),
            SawnSizeInput("10", "8", "1.5", "12"),
            SawnSizeInput("6", "4", "3", "8"),
        )

        assertEquals(6.6666666667, sawnVolumeCft(sizes[0]), 0.0000001)
        assertEquals(10.0, sawnVolumeCft(sizes[1]), 0.0000001)
        assertEquals(4.0, sawnVolumeCft(sizes[2]), 0.0000001)
        assertEquals(20.6666666667, totalSawnVolumeCft(sizes), 0.0000001)
        assertEquals(30, totalSawnPieces(sizes))
    }

    @Test
    fun invalidOrNonPositiveMeasurementsContributeZero() {
        assertEquals(0.0, sawnVolumeCft(SawnSizeInput("", "6", "2", "10")), 0.0)
        assertEquals(0.0, sawnVolumeCft(SawnSizeInput("-8", "6", "2", "10")), 0.0)
        assertEquals(0, totalSawnPieces(listOf(SawnSizeInput("8", "6", "2", "-10"))))
    }

    @Test
    fun totalUsesEverySizeAndIgnoresBlankExtraRows() {
        val sizes = initialTestSizes()
        assertEquals(20.6666666667, totalSawnVolumeCft(sizes), 0.0000001)
    }

    private fun initialTestSizes() = listOf(
        SawnSizeInput("8", "6", "2", "10"),
        SawnSizeInput("10", "8", "1.5", "12"),
        SawnSizeInput("6", "4", "3", "8"),
        SawnSizeInput("", "", "", ""),
    )

    @Test
    fun roundLogVolumeMatchesReferenceHoppusCalculation() {
        assertEquals(
            120.0,
            hoppusVolumeCft(RoundLogMeasurement(logCount = 12, lengthFeet = 10.0, girthInches = 48.0)),
            0.0000001,
        )
    }

    @Test
    fun woodInBreakdownKeepsSupplierBalanceSeparateFromTransportCost() {
        val totals = calculateWoodInTotals(
            volumeCft = 120.0,
            buyingRatePerCft = 800L,
            transportAndLoading = 4_000L,
            supplierAdvance = 20_000L,
            paidNow = 50_000L,
        )

        assertEquals(96_000L, totals.woodAmount)
        assertEquals(20_000L, totals.advanceAdjusted)
        assertEquals(26_000L, totals.supplierBalance)
        assertEquals(833L, totals.landedCostPerCft)
    }

    @Test
    fun stockValuationUsesEachCategoryBuyingRateAndUnitQuantity() {
        val value = stockValueAtBuyingRate(
            listOf(
                StockValuationLine(212.0, 2_900L),
                StockValuationLine(465.0, 800L),
                StockValuationLine(38.0, 5_200L),
                StockValuationLine(320.0, 700L),
                StockValuationLine(180.0, 600L),
                StockValuationLine(90.0, 300L),
            ),
        )

        assertEquals(1_543_400L, value)
    }
}
