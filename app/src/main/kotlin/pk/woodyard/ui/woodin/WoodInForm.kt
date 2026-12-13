package pk.woodyard.ui.woodin

import pk.woodyard.domain.RoundLogMeasurement
import pk.woodyard.domain.hoppusVolumeCft
import pk.woodyard.domain.calculateWoodInTotals

internal data class WoodInFormValues(
    val logCount: String = "12",
    val lengthFeet: String = "10",
    val girthInches: String = "48",
    val buyingRate: String = "800",
    val transportAndLoading: String = "4000",
    val vehicleNumber: String = "FSD-4821",
    val paidNow: String = "50000",
    val supplierAdvance: String = "20000",
)

internal enum class WoodInField {
    LogCount,
    LengthFeet,
    GirthInches,
    BuyingRate,
    TransportAndLoading,
    PaidNow,
}

internal fun woodInVolume(values: WoodInFormValues): Double = hoppusVolumeCft(
    RoundLogMeasurement(
        logCount = values.logCount.toIntOrNull() ?: 0,
        lengthFeet = values.lengthFeet.toDoubleOrNull() ?: 0.0,
        girthInches = values.girthInches.toDoubleOrNull() ?: 0.0,
    ),
)

internal fun validateWoodIn(values: WoodInFormValues): Map<WoodInField, String> {
    val errors = mutableMapOf<WoodInField, String>()
    if ((values.logCount.toIntOrNull() ?: 0) <= 0) errors[WoodInField.LogCount] = "Enter at least one log."
    if ((values.lengthFeet.toDoubleOrNull() ?: 0.0) <= 0.0) errors[WoodInField.LengthFeet] = "Enter a valid length."
    if ((values.girthInches.toDoubleOrNull() ?: 0.0) <= 0.0) errors[WoodInField.GirthInches] = "Enter a valid girth."
    if ((values.buyingRate.toLongOrNull() ?: 0L) <= 0L) errors[WoodInField.BuyingRate] = "Enter a buying rate."
    if ((values.transportAndLoading.toLongOrNull() ?: -1L) < 0L) {
        errors[WoodInField.TransportAndLoading] = "Enter a valid transport cost."
    }
    val volume = woodInVolume(values)
    val rate = values.buyingRate.toLongOrNull() ?: 0L
    val advance = values.supplierAdvance.toLongOrNull() ?: 0L
    val paid = values.paidNow.toLongOrNull() ?: 0L
    val totals = calculateWoodInTotals(
        volumeCft = volume,
        buyingRatePerCft = rate,
        transportAndLoading = values.transportAndLoading.toLongOrNull() ?: 0L,
        supplierAdvance = advance,
        paidNow = 0L,
    )
    if (paid < 0L || paid > totals.woodAmount - totals.advanceAdjusted) {
        errors[WoodInField.PaidNow] = "Payment cannot exceed the remaining supplier balance."
    }
    return errors
}

internal fun woodInFormSaver() = pk.woodyard.ui.forms.yardFormSaver<WoodInFormValues, WoodInField>(
    saveValues = {
        listOf(
            it.logCount,
            it.lengthFeet,
            it.girthInches,
            it.buyingRate,
            it.transportAndLoading,
            it.vehicleNumber,
            it.paidNow,
            it.supplierAdvance,
        )
    },
    restoreValues = { values ->
        WoodInFormValues(
            logCount = values.getOrElse(0) { "12" },
            lengthFeet = values.getOrElse(1) { "10" },
            girthInches = values.getOrElse(2) { "48" },
            buyingRate = values.getOrElse(3) { "800" },
            transportAndLoading = values.getOrElse(4) { "4000" },
            vehicleNumber = values.getOrElse(5) { "FSD-4821" },
            paidNow = values.getOrElse(6) { "50000" },
            supplierAdvance = values.getOrElse(7) { "20000" },
        )
    },
    validator = ::validateWoodIn,
)
