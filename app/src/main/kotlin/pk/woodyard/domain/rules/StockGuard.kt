package pk.woodyard.domain.rules

import pk.woodyard.domain.calc.StockSnapshot
import pk.woodyard.domain.model.Weight

/** Stops an entry from taking out more sawdust than a warehouse holds. */
object StockGuard {
    /** Weight still missing in [warehouseId] to cover [needed]; zero when the warehouse holds enough. */
    fun shortage(stock: StockSnapshot, warehouseId: String, needed: Weight): Weight {
        val missing = needed.kg - stock.weightIn(warehouseId).kg
        return if (missing > 0L) Weight(missing) else Weight.ZERO
    }
}
