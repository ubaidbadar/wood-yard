package pk.woodyard.ui.categories

import pk.woodyard.ui.model.CategoryFormValues
import pk.woodyard.ui.forms.yardFormSaver

internal enum class CategoryField {
    Name,
    LowStockThreshold,
    BuyingRate,
    SellingRate,
    WholesaleRate,
    LowestAllowedRate,
}

internal fun validateCategory(values: CategoryFormValues): Map<CategoryField, String> {
    val errors = mutableMapOf<CategoryField, String>()
    if (values.name.isBlank()) errors[CategoryField.Name] = "Enter a category name."
    if ((values.lowStockThreshold.toDoubleOrNull() ?: -1.0) < 0.0) {
        errors[CategoryField.LowStockThreshold] = "Enter a valid stock threshold."
    }
    if ((values.buyingRate.toLongOrNull() ?: -1L) < 0L) errors[CategoryField.BuyingRate] = "Enter a valid buying rate."
    if ((values.sellingRate.toLongOrNull() ?: -1L) < 0L) errors[CategoryField.SellingRate] = "Enter a valid selling rate."
    if ((values.wholesaleRate.toLongOrNull() ?: -1L) < 0L) errors[CategoryField.WholesaleRate] = "Enter a valid wholesale rate."
    val lowestAllowed = values.lowestAllowedRate.toLongOrNull()
    if (lowestAllowed == null || lowestAllowed < 0L) {
        errors[CategoryField.LowestAllowedRate] = "Enter a valid minimum rate."
    } else if (lowestAllowed > (values.sellingRate.toLongOrNull() ?: 0L)) {
        errors[CategoryField.LowestAllowedRate] = "Lowest allowed cannot exceed the selling rate."
    }
    return errors
}

internal fun categoryFormSaver() = yardFormSaver<CategoryFormValues, CategoryField>(
    saveValues = {
        listOf(
            it.name,
            it.unit,
            it.lowStockThreshold,
            it.buyingRate,
            it.sellingRate,
            it.wholesaleRate,
            it.lowestAllowedRate,
        )
    },
    restoreValues = { values ->
        CategoryFormValues(
            name = values.getOrElse(0) { "" },
            unit = values.getOrElse(1) { "CFT" },
            lowStockThreshold = values.getOrElse(2) { "50" },
            buyingRate = values.getOrElse(3) { "" },
            sellingRate = values.getOrElse(4) { "" },
            wholesaleRate = values.getOrElse(5) { "" },
            lowestAllowedRate = values.getOrElse(6) { "" },
        )
    },
    validator = ::validateCategory,
)
