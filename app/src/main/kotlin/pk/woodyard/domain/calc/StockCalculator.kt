package pk.woodyard.domain.calc

import pk.woodyard.domain.model.Entry
import pk.woodyard.domain.model.EntryBody
import pk.woodyard.domain.model.Money
import pk.woodyard.domain.model.Pricing
import pk.woodyard.domain.model.Warehouse
import pk.woodyard.domain.model.Weight

data class StockPosition(val weight: Weight, val cost: Money) {
    companion object {
        val EMPTY = StockPosition(Weight.ZERO, Money.ZERO)
    }
}

/**
 * Result of replaying the ledger.
 *
 * [cogsByDelivery] maps a delivery entry id to the cost of the sawdust it carried, keyed by source warehouse.
 * [lossByAdjustment] maps an adjustment entry id to the cost written off (zero for gains).
 */
data class StockSnapshot(
    val positions: Map<String, StockPosition>,
    val cogsByDelivery: Map<String, Map<String, Money>>,
    val lossByAdjustment: Map<String, Money>,
) {
    fun weightIn(warehouseId: String): Weight = positions[warehouseId]?.weight ?: Weight.ZERO
    fun positionIn(warehouseId: String): StockPosition = positions[warehouseId] ?: StockPosition.EMPTY
    val totalWeight: Weight get() = Weight(positions.values.sumOf { it.weight.kg })
}

/**
 * Replays the ledger in order and tracks, per warehouse, the weight on hand and its weighted-average cost.
 * Rule 1 of the product: every munn lives in exactly one warehouse.
 */
object StockCalculator {
    fun compute(warehouses: List<Warehouse>, entries: List<Entry>): StockSnapshot {
        val weights = HashMap<String, Long>()
        val costs = HashMap<String, Long>()
        val cogs = HashMap<String, HashMap<String, Money>>()
        val losses = HashMap<String, Money>()

        warehouses.forEach { warehouse ->
            weights[warehouse.id] = warehouse.openingWeight.kg
            costs[warehouse.id] = Pricing.amountFor(warehouse.openingWeight, warehouse.openingRatePerMunn).paisa
        }

        fun add(warehouseId: String, weight: Weight, cost: Money) {
            weights[warehouseId] = (weights[warehouseId] ?: 0L) + weight.kg
            costs[warehouseId] = (costs[warehouseId] ?: 0L) + cost.paisa
        }

        /** Removes [weight] at the average cost and returns the cost that left with it. */
        fun remove(warehouseId: String, weight: Weight): Money {
            val onHand = weights[warehouseId] ?: 0L
            val totalCost = costs[warehouseId] ?: 0L
            val removable = minOf(weight.kg, maxOf(onHand, 0L))
            val cost = if (onHand > 0L && removable > 0L) {
                Pricing.proportion(Money(totalCost), Weight(removable), Weight(onHand))
            } else {
                Money.ZERO
            }
            weights[warehouseId] = onHand - weight.kg
            costs[warehouseId] = totalCost - cost.paisa
            return cost
        }

        entries.activeInOrder().forEach { entry ->
            when (val body = entry.body) {
                is EntryBody.Purchase -> add(body.warehouseId, body.weight, body.total)
                is EntryBody.Collection -> add(body.warehouseId, body.weight, Money.ZERO)
                is EntryBody.Delivery -> {
                    val perWarehouse = cogs.getOrPut(entry.id) { HashMap() }
                    body.trucks.forEach { truck ->
                        truck.sources.forEach { source ->
                            val cost = remove(source.warehouseId, source.weight)
                            perWarehouse[source.warehouseId] =
                                (perWarehouse[source.warehouseId] ?: Money.ZERO) + cost
                        }
                    }
                }
                is EntryBody.Transfer -> {
                    val cost = remove(body.fromWarehouseId, body.weight)
                    add(body.toWarehouseId, body.weight, cost)
                }
                is EntryBody.Adjustment -> {
                    if (body.weightChange.isNegative) {
                        losses[entry.id] = remove(body.warehouseId, Weight(-body.weightChange.kg))
                    } else if (body.weightChange.isPositive) {
                        val onHand = weights[body.warehouseId] ?: 0L
                        val gainCost = if (onHand > 0L) {
                            Pricing.proportion(
                                Money(costs[body.warehouseId] ?: 0L),
                                body.weightChange,
                                Weight(onHand),
                            )
                        } else {
                            Money.ZERO
                        }
                        add(body.warehouseId, body.weightChange, gainCost)
                    }
                }
                is EntryBody.Advance,
                is EntryBody.LaborPayment,
                is EntryBody.Receipt,
                is EntryBody.Expense -> Unit
            }
        }

        val ids = weights.keys + costs.keys
        val positions = ids.associateWith { id ->
            StockPosition(Weight(weights[id] ?: 0L), Money(costs[id] ?: 0L))
        }
        return StockSnapshot(positions, cogs, losses)
    }
}
