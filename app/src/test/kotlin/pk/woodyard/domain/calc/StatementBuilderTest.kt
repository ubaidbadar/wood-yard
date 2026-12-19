package pk.woodyard.domain.calc

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import pk.woodyard.domain.calc.TestLedgers.delivery
import pk.woodyard.domain.calc.TestLedgers.entry
import pk.woodyard.domain.calc.TestLedgers.ledger
import pk.woodyard.domain.calc.TestLedgers.person
import pk.woodyard.domain.calc.TestLedgers.purchase
import pk.woodyard.domain.calc.TestLedgers.receipt
import pk.woodyard.domain.calc.TestLedgers.rupees
import pk.woodyard.domain.calc.TestLedgers.warehouse
import pk.woodyard.domain.model.EntryBody
import pk.woodyard.domain.model.PaymentMethod
import pk.woodyard.domain.model.PersonKind

class StatementBuilderTest {
    private val people = listOf(
        person("arri", PersonKind.ARRI),
        person("r", PersonKind.RECEIVER),
    )

    @Test
    fun arriStatementShowsTheAdvanceLeft() {
        val book = ledger(
            warehouses = listOf(warehouse("w1")),
            people = people,
            entries = listOf(
                entry("a1", 1, EntryBody.Advance("arri", rupees(100_000), PaymentMethod.CASH)),
                purchase("p1", 2, "w1", "arri", munn = 40, rate = 1_000),
            ),
        )
        val statement = checkNotNull(StatementBuilder.build(book, "arri"))
        assertEquals(listOf(rupees(100_000), rupees(60_000)), statement.rows.map { it.balance })
        assertEquals(rupees(60_000), statement.closing)
    }

    @Test
    fun receiverStatementShowsWhatIsStillOwed() {
        val book = ledger(
            warehouses = listOf(warehouse("w1")),
            people = people,
            entries = listOf(
                delivery("d1", 1, "r", listOf("w1" to 90L), rate = 1_000, paidNow = 20_000),
                receipt("x1", 2, "r", amount = 10_000),
            ),
        )
        val statement = checkNotNull(StatementBuilder.build(book, "r"))
        assertEquals(listOf(rupees(70_000), rupees(60_000)), statement.rows.map { it.balance })
        assertEquals(rupees(90_000), statement.totalCharge)
        assertEquals(rupees(30_000), statement.totalPayment)
    }

    @Test
    fun unknownPersonHasNoStatement() {
        assertNull(StatementBuilder.build(ledger(warehouses = emptyList()), "nobody"))
    }
}
