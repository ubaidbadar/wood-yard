package pk.woodyard.domain.calc

import org.junit.Assert.assertEquals
import org.junit.Test
import pk.woodyard.domain.calc.TestLedgers.collection
import pk.woodyard.domain.calc.TestLedgers.delivery
import pk.woodyard.domain.calc.TestLedgers.entry
import pk.woodyard.domain.calc.TestLedgers.munn
import pk.woodyard.domain.calc.TestLedgers.purchase
import pk.woodyard.domain.calc.TestLedgers.rupees
import pk.woodyard.domain.calc.TestLedgers.warehouse
import pk.woodyard.domain.model.EntryBody
import pk.woodyard.domain.model.Weight
import pk.woodyard.domain.rules.StockGuard

class StockCalculatorTest {
    private val warehouses = listOf(warehouse("w1"), warehouse("w2"))

    @Test
    fun purchasesAddWeightAndCostWhileCollectionsAddWeightOnly() {
        val stock = StockCalculator.compute(
            warehouses,
            listOf(
                purchase("p1", 1, "w1", "arri", munn = 100, rate = 1_000),
                collection("c1", 2, "w1", "laborer", munn = 50, rate = 100),
            ),
        )
        assertEquals(munn(150), stock.weightIn("w1"))
        assertEquals(rupees(100_000), stock.positionIn("w1").cost)
    }

    @Test
    fun deliveryTakesOutWeightAtAverageCost() {
        val stock = StockCalculator.compute(
            warehouses,
            listOf(
                purchase("p1", 1, "w1", "arri", munn = 100, rate = 1_000),
                collection("c1", 2, "w1", "laborer", munn = 50, rate = 100),
                delivery("d1", 3, "receiver", listOf("w1" to 60L), rate = 1_500),
            ),
        )
        assertEquals(munn(90), stock.weightIn("w1"))
        // 60 of 150 munn left, so 40% of the 100,000 cost went out with it.
        assertEquals(rupees(40_000), stock.cogsByDelivery.getValue("d1").getValue("w1"))
        assertEquals(rupees(60_000), stock.positionIn("w1").cost)
    }

    @Test
    fun voidedEntriesDoNotCount() {
        val stock = StockCalculator.compute(
            warehouses,
            listOf(
                purchase("p1", 1, "w1", "arri", munn = 100, rate = 1_000),
                entry("p2", 2, EntryBody.Adjustment("w1", munn(-10), "recount"), voided = true),
            ),
        )
        assertEquals(munn(100), stock.weightIn("w1"))
    }

    @Test
    fun transferMovesCostWithTheStock() {
        val stock = StockCalculator.compute(
            warehouses,
            listOf(
                purchase("p1", 1, "w1", "arri", munn = 100, rate = 1_000),
                entry("t1", 2, EntryBody.Transfer("w1", "w2", munn(25), "T-1", "", rupees(0))),
            ),
        )
        assertEquals(munn(75), stock.weightIn("w1"))
        assertEquals(munn(25), stock.weightIn("w2"))
        assertEquals(rupees(25_000), stock.positionIn("w2").cost)
        assertEquals(rupees(75_000), stock.positionIn("w1").cost)
    }

    @Test
    fun openingStockCarriesItsOwnCost() {
        val stock = StockCalculator.compute(
            listOf(warehouse("w1", openingMunn = 10, openingRate = 800)),
            emptyList(),
        )
        assertEquals(rupees(8_000), stock.positionIn("w1").cost)
    }

    @Test
    fun adjustmentLossWritesOffCost() {
        val stock = StockCalculator.compute(
            warehouses,
            listOf(
                purchase("p1", 1, "w1", "arri", munn = 100, rate = 1_000),
                entry("a1", 2, EntryBody.Adjustment("w1", munn(-10), "moisture")),
            ),
        )
        assertEquals(munn(90), stock.weightIn("w1"))
        assertEquals(rupees(10_000), stock.lossByAdjustment.getValue("a1"))
    }

    @Test
    fun stockGuardReportsTheMissingWeight() {
        val stock = StockCalculator.compute(warehouses, listOf(purchase("p1", 1, "w1", "arri", munn = 10, rate = 1_000)))
        assertEquals(munn(5), StockGuard.shortage(stock, "w1", munn(15)))
        assertEquals(Weight.ZERO, StockGuard.shortage(stock, "w1", munn(10)))
    }
}
