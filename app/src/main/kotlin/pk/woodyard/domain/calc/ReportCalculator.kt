package pk.woodyard.domain.calc

import pk.woodyard.domain.model.Entry
import pk.woodyard.domain.model.EntryBody
import pk.woodyard.domain.model.Ledger
import pk.woodyard.domain.model.Money
import pk.woodyard.domain.model.Pricing
import pk.woodyard.domain.model.Weight

/** Inclusive range of business days. */
data class DayRange(val fromEpochDay: Long, val toEpochDay: Long) {
    operator fun contains(epochDay: Long): Boolean = epochDay in fromEpochDay..toEpochDay
}

/**
 * Profit for a period.
 *
 * profit = sales - [costOfSawdust] (cost of what was sold, not what was bought) - [laborers] - [expenses] - [stockLoss].
 * [boughtWeight] and [boughtCost] are shown for information and are not subtracted again.
 */
data class ProfitReport(
    val sales: Money,
    val soldWeight: Weight,
    val costOfSawdust: Money,
    val laborers: Money,
    val expenses: Money,
    val stockLoss: Money,
    val boughtWeight: Weight,
    val boughtCost: Money,
) {
    val profit: Money get() = sales - costOfSawdust - laborers - expenses - stockLoss
}

object ReportCalculator {
    /** [warehouseId] restricts the report to one warehouse; costs are attributed as documented in docs/product-spec.md. */
    fun profit(ledger: Ledger, range: DayRange, warehouseId: String? = null): ProfitReport {
        val stock = StockCalculator.compute(ledger.warehouses, ledger.entries)

        var sales = 0L
        var soldKg = 0L
        var cogs = 0L
        var laborers = 0L
        var expenses = 0L
        var loss = 0L
        var boughtKg = 0L
        var boughtCost = 0L

        ledger.entries.activeInOrder().filter { it.epochDay in range }.forEach { entry ->
            when (val body = entry.body) {
                is EntryBody.Delivery -> {
                    val shareKg = shareFromWarehouse(body, warehouseId)
                    if (shareKg > 0L) {
                        val whole = body.weight
                        sales += Pricing.proportion(body.total, Weight(shareKg), whole).paisa
                        soldKg += shareKg
                        laborers += body.loading?.let { Pricing.proportion(it.cost, Weight(shareKg), whole).paisa } ?: 0L
                        val perWarehouse = stock.cogsByDelivery[entry.id].orEmpty()
                        cogs += if (warehouseId == null) {
                            perWarehouse.values.sumOf { it.paisa }
                        } else {
                            perWarehouse[warehouseId]?.paisa ?: 0L
                        }
                    }
                }
                is EntryBody.Purchase -> if (warehouseId == null || warehouseId == body.warehouseId) {
                    boughtKg += body.weight.kg
                    boughtCost += body.total.paisa
                    laborers += body.carrier?.cost?.paisa ?: 0L
                }
                is EntryBody.Collection -> if (warehouseId == null || warehouseId == body.warehouseId) {
                    laborers += body.charge.cost.paisa
                }
                is EntryBody.Transfer -> if (warehouseId == null || warehouseId == body.fromWarehouseId) {
                    expenses += body.truckRent.paisa
                }
                is EntryBody.Expense -> if (warehouseId == null || warehouseId == body.warehouseId) {
                    expenses += body.amount.paisa
                }
                is EntryBody.Adjustment -> if (warehouseId == null || warehouseId == body.warehouseId) {
                    loss += stock.lossByAdjustment[entry.id]?.paisa ?: 0L
                }
                is EntryBody.Advance,
                is EntryBody.LaborPayment,
                is EntryBody.Receipt -> Unit
            }
        }

        return ProfitReport(
            sales = Money(sales),
            soldWeight = Weight(soldKg),
            costOfSawdust = Money(cogs),
            laborers = Money(laborers),
            expenses = Money(expenses),
            stockLoss = Money(loss),
            boughtWeight = Weight(boughtKg),
            boughtCost = Money(boughtCost),
        )
    }

    private fun shareFromWarehouse(delivery: EntryBody.Delivery, warehouseId: String?): Long {
        if (warehouseId == null) return delivery.weight.kg
        return delivery.trucks.sumOf { truck ->
            truck.sources.filter { it.warehouseId == warehouseId }.sumOf { it.weight.kg }
        }
    }
}

/** Entries recorded without a slip or photo, so the owner can follow rule 2 of the product. */
object SlipAudit {
    fun entriesWithoutSlip(entries: List<Entry>, range: DayRange? = null): List<Entry> =
        entries.activeInOrder().filter { entry ->
            entry.slipIds.isEmpty() &&
                (range == null || entry.epochDay in range) &&
                entry.body !is EntryBody.Adjustment
        }
}
