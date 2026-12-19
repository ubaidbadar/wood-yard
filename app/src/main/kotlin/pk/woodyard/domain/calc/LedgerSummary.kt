package pk.woodyard.domain.calc

import pk.woodyard.domain.model.Ledger
import pk.woodyard.domain.model.Money
import pk.woodyard.domain.model.Weight

/**
 * Everything derived from one [Ledger] snapshot, computed once and only when a screen asks for it.
 * Screens read from here instead of recalculating, so Home, Stock and Reports can never disagree.
 */
class LedgerSummary(val ledger: Ledger) {
    val stock: StockSnapshot by lazy(LazyThreadSafetyMode.NONE) {
        StockCalculator.compute(ledger.warehouses, ledger.entries)
    }
    val balances: PartyBalances by lazy(LazyThreadSafetyMode.NONE) {
        PartyCalculator.compute(ledger.entries)
    }

    /** Forces the lazy calculations so they run on the calling (background) thread, not during drawing. */
    fun warmUp() {
        stock
        balances
    }

    /** Stock of every warehouse that is not archived. Archived warehouses must be empty, so nothing is hidden. */
    val totalStock: Weight
        get() = Weight(ledger.activeWarehouses.sumOf { stock.weightIn(it.id).kg })

    val totalStockCost: Money
        get() = Money(ledger.activeWarehouses.sumOf { stock.positionIn(it.id).cost.paisa })

    val advanceOut: Money get() = balances.totalAdvanceOut
    val receivable: Money get() = balances.totalReceivable
    val laborersDue: Money
        get() = Money(balances.laborers.values.sumOf { it.due.coerceAtLeastZero().paisa })
}
