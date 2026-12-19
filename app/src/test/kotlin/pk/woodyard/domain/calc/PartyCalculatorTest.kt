package pk.woodyard.domain.calc

import org.junit.Assert.assertEquals
import org.junit.Test
import pk.woodyard.domain.calc.TestLedgers.delivery
import pk.woodyard.domain.calc.TestLedgers.entry
import pk.woodyard.domain.calc.TestLedgers.purchase
import pk.woodyard.domain.calc.TestLedgers.receipt
import pk.woodyard.domain.calc.TestLedgers.rupees
import pk.woodyard.domain.model.EntryBody
import pk.woodyard.domain.model.LaborCharge
import pk.woodyard.domain.model.PaymentMethod

class PartyCalculatorTest {
    @Test
    fun arriAdvanceGoesDownAsYouBuy() {
        val balances = PartyCalculator.compute(
            listOf(
                entry("a1", 1, EntryBody.Advance("arri", rupees(100_000), PaymentMethod.CASH)),
                purchase("p1", 2, "w1", "arri", munn = 40, rate = 1_000),
            ),
        )
        assertEquals(rupees(60_000), balances.arri("arri").balance)
        assertEquals(rupees(60_000), balances.totalAdvanceOut)
    }

    @Test
    fun overdrawnArriIsNegativeButNotCountedAsAdvanceOut() {
        val balances = PartyCalculator.compute(
            listOf(
                entry("a1", 1, EntryBody.Advance("arri", rupees(10_000), PaymentMethod.CASH)),
                purchase("p1", 2, "w1", "arri", munn = 40, rate = 1_000),
            ),
        )
        assertEquals(rupees(-30_000), balances.arri("arri").balance)
        assertEquals(rupees(0), balances.totalAdvanceOut)
    }

    @Test
    fun laborerEarnsFromCarryingAndIsPaidDownByPayments() {
        val carrier = LaborCharge("laborer", rupees(50), rupees(2_000))
        val balances = PartyCalculator.compute(
            listOf(
                purchase("p1", 1, "w1", "arri", munn = 40, rate = 1_000, carrier = carrier),
                entry("l1", 2, EntryBody.LaborPayment("laborer", rupees(500), PaymentMethod.CASH)),
            ),
        )
        assertEquals(rupees(1_500), balances.laborer("laborer").due)
    }

    @Test
    fun receiptWithoutAnInvoiceSettlesTheOldestFirst() {
        val balances = PartyCalculator.compute(
            listOf(
                delivery("d1", 1, "r", listOf("w1" to 10L), rate = 1_000, number = 1), // 10,000
                delivery("d2", 2, "r", listOf("w1" to 20L), rate = 1_000, number = 2), // 20,000
                receipt("x1", 3, "r", amount = 12_000),
            ),
        )
        val receiver = balances.receiver("r")
        assertEquals(rupees(0), receiver.invoices.getValue("d1").due)
        assertEquals(rupees(18_000), receiver.invoices.getValue("d2").due)
        assertEquals(rupees(18_000), receiver.due)
    }

    @Test
    fun receiptThatNamesAnInvoiceIsAppliedToItFirst() {
        val balances = PartyCalculator.compute(
            listOf(
                delivery("d1", 1, "r", listOf("w1" to 10L), rate = 1_000, number = 1),
                delivery("d2", 2, "r", listOf("w1" to 20L), rate = 1_000, number = 2),
                receipt("x1", 3, "r", amount = 15_000, deliveryId = "d2"),
            ),
        )
        val receiver = balances.receiver("r")
        assertEquals(rupees(10_000), receiver.invoices.getValue("d1").due)
        assertEquals(rupees(5_000), receiver.invoices.getValue("d2").due)
    }

    @Test
    fun moneyBeyondEveryInvoiceIsKeptAsCredit() {
        val balances = PartyCalculator.compute(
            listOf(
                delivery("d1", 1, "r", listOf("w1" to 10L), rate = 1_000, paidNow = 4_000),
                receipt("x1", 2, "r", amount = 9_000),
            ),
        )
        val receiver = balances.receiver("r")
        assertEquals(rupees(3_000), receiver.credit)
        assertEquals(rupees(0), receiver.invoices.getValue("d1").due)
    }

    @Test
    fun voidedEntriesAreIgnored() {
        val balances = PartyCalculator.compute(
            listOf(
                delivery("d1", 1, "r", listOf("w1" to 10L), rate = 1_000),
                entry("x1", 2, EntryBody.Receipt("r", rupees(10_000), PaymentMethod.CASH, null), voided = true),
            ),
        )
        assertEquals(rupees(10_000), balances.receiver("r").due)
    }
}
