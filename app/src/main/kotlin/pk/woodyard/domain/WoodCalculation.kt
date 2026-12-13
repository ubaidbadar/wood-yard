package pk.woodyard.domain

import java.util.Locale
import kotlin.math.roundToLong

internal data class SawnSizeInput(
    val lengthFeet: String,
    val widthInches: String,
    val thicknessInches: String,
    val pieces: String,
)

internal fun sawnVolumeCft(input: SawnSizeInput): Double {
    val length = input.lengthFeet.toDoubleOrNull() ?: return 0.0
    val width = input.widthInches.toDoubleOrNull() ?: return 0.0
    val thickness = input.thicknessInches.toDoubleOrNull() ?: return 0.0
    val pieces = input.pieces.toDoubleOrNull() ?: return 0.0

    if (!length.isFinite() || !width.isFinite() || !thickness.isFinite() || !pieces.isFinite()) return 0.0
    if (length <= 0.0 || width <= 0.0 || thickness <= 0.0 || pieces <= 0.0) return 0.0
    return length * width * thickness * pieces / 144.0
}

internal fun totalSawnVolumeCft(sizes: List<SawnSizeInput>): Double =
    sizes.sumOf(::sawnVolumeCft)

internal fun totalSawnPieces(sizes: List<SawnSizeInput>): Int =
    sizes.sumOf { it.pieces.toIntOrNull()?.coerceAtLeast(0) ?: 0 }

internal fun formatCft(value: Double): String = String.format(Locale.US, "%.2f", value)


internal data class RoundLogMeasurement(
    val logCount: Int,
    val lengthFeet: Double,
    val girthInches: Double,
)

internal fun hoppusVolumeCft(measurement: RoundLogMeasurement): Double {
    val count = measurement.logCount.toDouble()
    val length = measurement.lengthFeet
    val girth = measurement.girthInches
    if (!count.isFinite() || !length.isFinite() || !girth.isFinite()) return 0.0
    if (count <= 0.0 || length <= 0.0 || girth <= 0.0) return 0.0

    val quarterGirth = girth / 4.0
    return quarterGirth * quarterGirth * length * count / 144.0
}

internal data class WoodInTotals(
    val woodAmount: Long,
    val advanceAdjusted: Long,
    val supplierBalance: Long,
    val landedCostPerCft: Long,
)

internal fun calculateWoodInTotals(
    volumeCft: Double,
    buyingRatePerCft: Long,
    transportAndLoading: Long,
    supplierAdvance: Long,
    paidNow: Long,
): WoodInTotals {
    val safeVolume = volumeCft.takeIf { it.isFinite() && it > 0.0 } ?: 0.0
    val woodAmount = (safeVolume * buyingRatePerCft.coerceAtLeast(0L)).roundToLong()
    val advanceAdjusted = supplierAdvance.coerceAtLeast(0L).coerceAtMost(woodAmount)
    val supplierBalance = (woodAmount - advanceAdjusted - paidNow.coerceAtLeast(0L)).coerceAtLeast(0L)
    val totalLandedCost = woodAmount + transportAndLoading.coerceAtLeast(0L)
    val landedCostPerCft = if (safeVolume > 0.0) (totalLandedCost / safeVolume).roundToLong() else 0L

    return WoodInTotals(
        woodAmount = woodAmount,
        advanceAdjusted = advanceAdjusted,
        supplierBalance = supplierBalance,
        landedCostPerCft = landedCostPerCft,
    )
}

internal data class StockValuationLine(
    val quantity: Double,
    val buyingRate: Long,
)

internal fun stockValueAtBuyingRate(lines: List<StockValuationLine>): Long =
    lines.sumOf { line ->
        val quantity = line.quantity.takeIf { it.isFinite() && it > 0.0 } ?: 0.0
        (quantity * line.buyingRate.coerceAtLeast(0L)).roundToLong()
    }
