package pk.woodyard.domain

import java.math.BigDecimal
import java.math.RoundingMode

internal enum class WeightRateBasis(val label: String) {
    PerMunn("Per Munn"),
    PerKg("Per kg"),
}

internal data class WeightPurchaseTotals(
    val quantityKg: BigDecimal,
    val quantityMunn: BigDecimal,
    val woodAmount: Long,
    val advanceApplied: Long,
    val advanceRemaining: Long,
    val payableAfterAdvance: Long,
    val supplierBalance: Long,
    val landedCost: Long,
    val landedRatePerMunn: Long,
)

private val kilogramsPerMunn = BigDecimal("40")
private val zero = BigDecimal.ZERO

internal fun mixedMunnAndKgToKilograms(munn: String, extraKg: String): BigDecimal? {
    val munnValue = munn.toBigDecimalOrNull() ?: return null
    val kgValue = extraKg.toBigDecimalOrNull() ?: return null
    if (munnValue.signum() < 0 || kgValue.signum() < 0) return null
    return munnValue.multiply(kilogramsPerMunn).add(kgValue)
}

internal fun decimalMunnToKilograms(munn: String): BigDecimal? {
    val munnValue = munn.toBigDecimalOrNull() ?: return null
    if (munnValue.signum() < 0) return null
    return munnValue.multiply(kilogramsPerMunn)
}

internal fun kilogramsToMunn(kilograms: BigDecimal): BigDecimal =
    kilograms.divide(kilogramsPerMunn, 2, RoundingMode.HALF_UP)

internal fun calculateWeightPurchaseTotals(
    quantityKg: BigDecimal,
    buyingRate: Long,
    rateBasis: WeightRateBasis,
    transportAndLoading: Long,
    supplierAdvance: Long,
    paidNow: Long,
): WeightPurchaseTotals {
    val safeKg = quantityKg.max(zero)
    val safeRate = buyingRate.coerceAtLeast(0L)
    val rateQuantity = when (rateBasis) {
        WeightRateBasis.PerMunn -> safeKg.divide(kilogramsPerMunn, 8, RoundingMode.HALF_UP)
        WeightRateBasis.PerKg -> safeKg
    }
    val woodAmount = rateQuantity
        .multiply(BigDecimal.valueOf(safeRate))
        .setScale(0, RoundingMode.HALF_UP)
        .longValueExact()

    val safeAdvance = supplierAdvance.coerceAtLeast(0L)
    val advanceApplied = safeAdvance.coerceAtMost(woodAmount)
    val advanceRemaining = (safeAdvance - advanceApplied).coerceAtLeast(0L)
    val payableAfterAdvance = woodAmount - advanceApplied
    val supplierBalance = (payableAfterAdvance - paidNow.coerceAtLeast(0L)).coerceAtLeast(0L)
    val landedCost = woodAmount + transportAndLoading.coerceAtLeast(0L)
    val exactMunn = safeKg.divide(kilogramsPerMunn, 10, RoundingMode.HALF_UP)
    val munn = exactMunn.setScale(2, RoundingMode.HALF_UP)
    val landedRatePerMunn = if (exactMunn.signum() > 0) {
        BigDecimal.valueOf(landedCost)
            .divide(exactMunn, 0, RoundingMode.HALF_UP)
            .longValueExact()
    } else {
        0L
    }

    return WeightPurchaseTotals(
        quantityKg = safeKg,
        quantityMunn = munn,
        woodAmount = woodAmount,
        advanceApplied = advanceApplied,
        advanceRemaining = advanceRemaining,
        payableAfterAdvance = payableAfterAdvance,
        supplierBalance = supplierBalance,
        landedCost = landedCost,
        landedRatePerMunn = landedRatePerMunn,
    )
}
