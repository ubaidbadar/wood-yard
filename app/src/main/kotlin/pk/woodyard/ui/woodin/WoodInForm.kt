package pk.woodyard.ui.woodin

import java.math.BigDecimal
import pk.woodyard.domain.RoundLogMeasurement
import pk.woodyard.domain.WeightRateBasis
import pk.woodyard.domain.WeightPurchaseTotals
import pk.woodyard.domain.calculateWeightPurchaseTotals
import pk.woodyard.domain.decimalMunnToKilograms
import pk.woodyard.domain.hoppusVolumeCft
import pk.woodyard.domain.mixedMunnAndKgToKilograms
import pk.woodyard.domain.calculateWoodInTotals

internal enum class WoodInPurchaseMode(val label: String) {
    Weight("By weight"),
    Logs("By logs"),
}

internal enum class WoodInQuantityMode(val label: String) {
    Mixed("Munn + kg"),
    Munn("Munn"),
    Kilograms("Kg"),
}

internal data class WoodInFormValues(
    val purchaseMode: String = WoodInPurchaseMode.Weight.name,
    val woodType: String = "Kikar",
    val quantityMode: String = WoodInQuantityMode.Mixed.name,
    val munn: String = "40",
    val extraKg: String = "30",
    val kilograms: String = "",
    val rateBasis: String = WeightRateBasis.PerMunn.name,
    val logCount: String = "12",
    val lengthFeet: String = "10",
    val girthInches: String = "48",
    val buyingRate: String = "8000",
    val transportAndLoading: String = "4000",
    val vehicleNumber: String = "FSD-4821",
    val paidNow: String = "50000",
    val supplierAdvance: String = "20000",
)

internal enum class WoodInField {
    Munn,
    ExtraKg,
    Kilograms,
    LogCount,
    LengthFeet,
    GirthInches,
    BuyingRate,
    TransportAndLoading,
    SupplierAdvance,
    PaidNow,
}

private fun WoodInFormValues.purchaseMode(): WoodInPurchaseMode =
    runCatching { WoodInPurchaseMode.valueOf(purchaseMode) }.getOrDefault(WoodInPurchaseMode.Weight)

private fun WoodInFormValues.quantityMode(): WoodInQuantityMode =
    runCatching { WoodInQuantityMode.valueOf(quantityMode) }.getOrDefault(WoodInQuantityMode.Mixed)

private fun WoodInFormValues.rateBasis(): WeightRateBasis =
    runCatching { WeightRateBasis.valueOf(rateBasis) }.getOrDefault(WeightRateBasis.PerMunn)

internal fun woodInQuantityKg(values: WoodInFormValues): BigDecimal? = when (values.quantityMode()) {
    WoodInQuantityMode.Mixed -> mixedMunnAndKgToKilograms(values.munn, values.extraKg)
    WoodInQuantityMode.Munn -> decimalMunnToKilograms(values.munn)
    WoodInQuantityMode.Kilograms -> values.kilograms.toBigDecimalOrNull()
        ?.takeIf { it.signum() >= 0 }
}

internal fun woodInWeightTotals(values: WoodInFormValues): WeightPurchaseTotals? {
    val quantityKg = woodInQuantityKg(values) ?: return null
    val rate = values.buyingRate.toLongOrNull() ?: return null
    return calculateWeightPurchaseTotals(
        quantityKg = quantityKg,
        buyingRate = rate,
        rateBasis = values.rateBasis(),
        transportAndLoading = values.transportAndLoading.toLongOrNull() ?: 0L,
        supplierAdvance = values.supplierAdvance.toLongOrNull() ?: 0L,
        paidNow = values.paidNow.toLongOrNull() ?: 0L,
    )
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
    val rate = values.buyingRate.toLongOrNull() ?: 0L
    val transport = values.transportAndLoading.toLongOrNull() ?: -1L
    val advance = values.supplierAdvance.toLongOrNull() ?: -1L
    val paid = values.paidNow.toLongOrNull() ?: -1L

    if (values.purchaseMode() == WoodInPurchaseMode.Weight) {
        val quantityKg = woodInQuantityKg(values)
        if (quantityKg == null || quantityKg.signum() <= 0 || quantityKg > BigDecimal("1000000")) {
            when (values.quantityMode()) {
                WoodInQuantityMode.Mixed -> {
                    val munn = values.munn.toBigDecimalOrNull()
                    val extraKg = values.extraKg.toBigDecimalOrNull()
                    if (munn == null || munn.signum() < 0) {
                        errors[WoodInField.Munn] = "Enter a valid Munn quantity."
                    }
                    if (extraKg == null || extraKg.signum() < 0) {
                        errors[WoodInField.ExtraKg] = "Enter valid additional kilograms."
                    }
                    if (munn != null && extraKg != null && munn.signum() == 0 && extraKg.signum() == 0) {
                        errors[WoodInField.Munn] = "Enter a quantity greater than zero."
                    }
                    if (quantityKg != null && quantityKg > BigDecimal("1000000")) {
                        errors[WoodInField.Munn] = "Quantity exceeds the supported limit."
                    }
                }
                WoodInQuantityMode.Munn -> errors[WoodInField.Munn] = "Enter a valid Munn quantity."
                WoodInQuantityMode.Kilograms -> errors[WoodInField.Kilograms] = "Enter a valid kilogram quantity."
            }
        }
    } else {
        if ((values.logCount.toIntOrNull() ?: 0) <= 0) errors[WoodInField.LogCount] = "Enter at least one log."
        if ((values.lengthFeet.toDoubleOrNull() ?: 0.0) <= 0.0) errors[WoodInField.LengthFeet] = "Enter a valid length."
        if ((values.girthInches.toDoubleOrNull() ?: 0.0) <= 0.0) errors[WoodInField.GirthInches] = "Enter a valid girth."
    }

    if (rate <= 0L) errors[WoodInField.BuyingRate] = "Enter a buying rate."
    if (transport < 0L) errors[WoodInField.TransportAndLoading] = "Enter a valid transport cost."
    if (advance < 0L) errors[WoodInField.SupplierAdvance] = "Enter a valid supplier advance."
    if (paid < 0L) errors[WoodInField.PaidNow] = "Enter a valid payment."

    if (values.purchaseMode() == WoodInPurchaseMode.Weight) {
        val totals = woodInWeightTotals(values)
        if (totals != null && paid > totals.payableAfterAdvance) {
            errors[WoodInField.PaidNow] = "Payment exceeds the amount due after advance."
        }
    } else {
        val totals = calculateWoodInTotals(
            volumeCft = woodInVolume(values),
            buyingRatePerCft = rate,
            transportAndLoading = transport.coerceAtLeast(0L),
            supplierAdvance = advance.coerceAtLeast(0L),
            paidNow = 0L,
        )
        if (paid > totals.supplierBalance) {
            errors[WoodInField.PaidNow] = "Payment exceeds the remaining supplier balance."
        }
    }

    return errors
}

internal fun woodInFormSaver() = pk.woodyard.ui.forms.yardFormSaver<WoodInFormValues, WoodInField>(
    saveValues = {
        listOf(
            it.purchaseMode,
            it.woodType,
            it.quantityMode,
            it.munn,
            it.extraKg,
            it.kilograms,
            it.rateBasis,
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
            purchaseMode = values.getOrElse(0) { WoodInPurchaseMode.Weight.name },
            woodType = values.getOrElse(1) { "Kikar" },
            quantityMode = values.getOrElse(2) { WoodInQuantityMode.Mixed.name },
            munn = values.getOrElse(3) { "40" },
            extraKg = values.getOrElse(4) { "30" },
            kilograms = values.getOrElse(5) { "" },
            rateBasis = values.getOrElse(6) { WeightRateBasis.PerMunn.name },
            logCount = values.getOrElse(7) { "12" },
            lengthFeet = values.getOrElse(8) { "10" },
            girthInches = values.getOrElse(9) { "48" },
            buyingRate = values.getOrElse(10) { "8000" },
            transportAndLoading = values.getOrElse(11) { "4000" },
            vehicleNumber = values.getOrElse(12) { "FSD-4821" },
            paidNow = values.getOrElse(13) { "50000" },
            supplierAdvance = values.getOrElse(14) { "20000" },
        )
    },
    validator = ::validateWoodIn,
)
