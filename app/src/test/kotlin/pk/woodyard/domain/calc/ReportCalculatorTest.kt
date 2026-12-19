package pk.woodyard.domain.calc

import org.junit.Assert.assertEquals
import org.junit.Test
import pk.woodyard.domain.calc.TestLedgers.delivery
import pk.woodyard.domain.calc.TestLedgers.entry
import pk.woodyard.domain.calc.TestLedgers.ledger
import pk.woodyard.domain.calc.TestLedgers.munn
import pk.woodyard.domain.calc.TestLedgers.purchase
import pk.woodyard.domain.calc.TestLedgers.rupees
import pk.woodyard.domain.calc.TestLedgers.warehouse
import pk.woodyard.domain.model.EntryBody
import pk.woodyard.domain.model.ExpenseCategory
import pk.woodyard.domain.model.PaymentMethod

class ReportCalculatorTest {
    private val everything = DayRange(0, 100)

    @Test
    fun profitUsesTheCostOfWhatWasSoldNotWhatWasBought() {
        // Bought 100 munn for 100,000 but sold only 60 munn. The 40 munn still in the warehouse are not a cost yet.
        val book = ledger(
            warehouses = listOf(warehouse("w1")),
            entries = listOf(
                purchase("p1", 1, "w1", "arri", munn = 100, rate = 1_000),
                delivery("d1", 2, "r", listOf("w1" to 60L), rate = 1_500),
                entry("e1", 3, EntryBody.Expense(ExpenseCategory.FUEL, rupees(5_000), null, "", PaymentMethod.CASH)),
            ),
        )
        val report = ReportCalculator.profit(book, everything)
        assertEquals(rupees(90_000), report.sales)
        assertEquals(rupees(60_000), report.costOfSawdust)
        assertEquals(rupees(100_000), report.boughtCost)
        assertEquals(rupees(25_000), report.profit) // 90,000 - 60,000 - 5,000
    }

    @Test
    fun onlyEntriesInsideTheRangeCount() {
        val book = ledger(
            warehouses = listOf(warehouse("w1")),
            entries = listOf(
                purchase("p1", 1, "w1", "arri", munn = 100, rate = 1_000),
                delivery("d1", 2, "r", listOf("w1" to 10L), rate = 1_500),
                delivery("d2", 50, "r", listOf("w1" to 10L), rate = 1_500, number = 2),
            ),
        )
        val report = ReportCalculator.profit(book, DayRange(40, 60))
        assertEquals(rupees(15_000), report.sales)
        assertEquals(munn(10), report.soldWeight)
    }

    @Test
    fun warehouseFilterOnlyCountsWhatLeftThatWarehouse() {
        val book = ledger(
            warehouses = listOf(warehouse("w1"), warehouse("w2")),
            entries = listOf(
                purchase("p1", 1, "w1", "arri", munn = 100, rate = 1_000),
                purchase("p2", 1, "w2", "arri", munn = 100, rate = 2_000),
                delivery("d1", 2, "r", listOf("w1" to 10L, "w2" to 10L), rate = 3_000),
            ),
        )
        val report = ReportCalculator.profit(book, everything, warehouseId = "w2")
        assertEquals(rupees(30_000), report.sales) // half of the 60,000 invoice
        assertEquals(rupees(20_000), report.costOfSawdust)
        assertEquals(rupees(10_000), report.profit)
    }

    @Test
    fun reportRangesFollowTheirDefinitions() {
        assertEquals(DayRange(100, 100), ReportRanges.rangeFor(ReportPeriod.TODAY, 100))
        assertEquals(DayRange(94, 100), ReportRanges.rangeFor(ReportPeriod.WEEK, 100))
    }
}
