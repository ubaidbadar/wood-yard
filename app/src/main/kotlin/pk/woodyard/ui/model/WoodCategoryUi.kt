package pk.woodyard.ui.model

import pk.woodyard.domain.StockValuationLine
import pk.woodyard.ui.components.YardWoodType

internal enum class WoodUnit(
    val label: String,
    val suffix: String,
) {
    Cft("CFT", "CFT"),
    Maund("Maund", "maund"),
    Piece("Piece", "pcs");

    companion object {
        fun fromLabel(label: String): WoodUnit =
            entries.firstOrNull { it.label.equals(label, ignoreCase = true) } ?: Cft
    }
}

internal data class WoodCategoryUi(
    val id: String,
    val name: String,
    val appearance: YardWoodType,
    val unit: WoodUnit,
    val stockQuantity: Double,
    val buyingRate: Long,
    val sellingRate: Long,
    val wholesaleRate: Long,
    val lowestAllowedRate: Long,
    val lowStockThreshold: Double,
) {
    val isLowStock: Boolean
        get() = lowStockThreshold > 0.0 && stockQuantity < lowStockThreshold

    fun valuationLine() = StockValuationLine(
        quantity = stockQuantity,
        buyingRate = buyingRate,
    )
}

internal data class CategoryFormValues(
    val name: String = "",
    val unit: String = WoodUnit.Cft.label,
    val lowStockThreshold: String = "50",
    val buyingRate: String = "",
    val sellingRate: String = "",
    val wholesaleRate: String = "",
    val lowestAllowedRate: String = "",
)

internal fun WoodCategoryUi.toFormValues() = CategoryFormValues(
    name = name,
    unit = unit.label,
    lowStockThreshold = lowStockThreshold.toString().removeSuffix(".0"),
    buyingRate = buyingRate.toString(),
    sellingRate = sellingRate.toString(),
    wholesaleRate = wholesaleRate.toString(),
    lowestAllowedRate = lowestAllowedRate.toString(),
)
