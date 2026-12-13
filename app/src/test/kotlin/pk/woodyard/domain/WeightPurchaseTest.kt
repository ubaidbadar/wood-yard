package pk.woodyard.domain

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Test

class WeightPurchaseTest {
    @Test
    fun mixedMunnAndKilogramsAreNormalizedToKilograms() {
        assertEquals(
            BigDecimal("1630"),
            mixedMunnAndKgToKilograms("40", "30"),
        )
    }

    @Test
    fun decimalMunnIsNormalizedToKilograms() {
        assertEquals(
            BigDecimal("1610.00"),
            decimalMunnToKilograms("40.25"),
        )
    }

    @Test
    fun equivalentRatesProduceTheSamePurchaseAmount() {
        val perMunn = calculateWeightPurchaseTotals(
            quantityKg = BigDecimal("1630"),
            buyingRate = 8_000,
            rateBasis = WeightRateBasis.PerMunn,
            transportAndLoading = 0,
            supplierAdvance = 0,
            paidNow = 0,
        )
        val perKg = calculateWeightPurchaseTotals(
            quantityKg = BigDecimal("1630"),
            buyingRate = 200,
            rateBasis = WeightRateBasis.PerKg,
            transportAndLoading = 0,
            supplierAdvance = 0,
            paidNow = 0,
        )

        assertEquals(326_000L, perMunn.woodAmount)
        assertEquals(perMunn.woodAmount, perKg.woodAmount)
    }

    @Test
    fun landedRateUsesUnroundedMunnEquivalent() {
        val totals = calculateWeightPurchaseTotals(
            quantityKg = BigDecimal("1"),
            buyingRate = 100,
            rateBasis = WeightRateBasis.PerKg,
            transportAndLoading = 0,
            supplierAdvance = 0,
            paidNow = 0,
        )

        assertEquals(4_000L, totals.landedRatePerMunn)
    }

    @Test
    fun excessSupplierAdvanceRemainsAsPartyCredit() {
        val totals = calculateWeightPurchaseTotals(
            quantityKg = BigDecimal("40"),
            buyingRate = 8_000,
            rateBasis = WeightRateBasis.PerMunn,
            transportAndLoading = 500,
            supplierAdvance = 12_000,
            paidNow = 0,
        )

        assertEquals(8_000L, totals.advanceApplied)
        assertEquals(4_000L, totals.advanceRemaining)
        assertEquals(0L, totals.supplierBalance)
        assertEquals(8_500L, totals.landedCost)
    }
}
