package pk.woodyard.domain.calc

import pk.woodyard.domain.model.EntryBody
import pk.woodyard.domain.model.EntryType
import pk.woodyard.domain.model.Ledger
import pk.woodyard.domain.model.Money
import pk.woodyard.domain.model.PersonKind

/**
 * One line of a person's statement.
 * [charge] is what increased the person's account (earned, invoiced, or used from an advance) and [payment] is
 * what settled it (paid out, received, or advance given). [balance] is the running figure after this line:
 * for laborers and receivers the amount still owed, for arris the advance still left.
 */
data class StatementRow(
    val entryId: String,
    val epochDay: Long,
    val createdAt: Long,
    val type: EntryType,
    val charge: Money,
    val payment: Money,
    val balance: Money,
)

data class Statement(val kind: PersonKind, val rows: List<StatementRow>) {
    val closing: Money get() = rows.lastOrNull()?.balance ?: Money.ZERO
    val totalCharge: Money get() = Money(rows.sumOf { it.charge.paisa })
    val totalPayment: Money get() = Money(rows.sumOf { it.payment.paisa })
}

object StatementBuilder {
    fun build(ledger: Ledger, personId: String): Statement? {
        val person = ledger.person(personId) ?: return null
        val rows = ArrayList<StatementRow>()
        var running = 0L

        fun add(entryId: String, day: Long, created: Long, type: EntryType, charge: Money, payment: Money) {
            if (charge.isZero && payment.isZero) return
            running += when (person.kind) {
                PersonKind.ARRI -> payment.paisa - charge.paisa
                PersonKind.LABORER, PersonKind.RECEIVER -> charge.paisa - payment.paisa
            }
            rows.add(StatementRow(entryId, day, created, type, charge, payment, Money(running)))
        }

        ledger.entries.activeInOrder().forEach { entry ->
            val id = entry.id
            val day = entry.epochDay
            val created = entry.createdAt
            when (val body = entry.body) {
                is EntryBody.Advance ->
                    if (person.kind == PersonKind.ARRI && body.arriId == personId) {
                        add(id, day, created, EntryType.ADVANCE, Money.ZERO, body.amount)
                    }
                is EntryBody.Purchase -> {
                    if (person.kind == PersonKind.ARRI && body.arriId == personId) {
                        add(id, day, created, EntryType.PURCHASE, body.total, Money.ZERO)
                    }
                    val carrier = body.carrier
                    if (person.kind == PersonKind.LABORER && carrier != null && carrier.laborerId == personId) {
                        add(id, day, created, EntryType.PURCHASE, carrier.cost, Money.ZERO)
                    }
                }
                is EntryBody.Collection ->
                    if (person.kind == PersonKind.LABORER && body.charge.laborerId == personId) {
                        add(id, day, created, EntryType.COLLECTION, body.charge.cost, Money.ZERO)
                    }
                is EntryBody.Delivery -> {
                    if (person.kind == PersonKind.RECEIVER && body.receiverId == personId) {
                        add(id, day, created, EntryType.DELIVERY, body.total, body.paidNow)
                    }
                    val loading = body.loading
                    if (person.kind == PersonKind.LABORER && loading != null && loading.laborerId == personId) {
                        add(id, day, created, EntryType.DELIVERY, loading.cost, Money.ZERO)
                    }
                }
                is EntryBody.LaborPayment ->
                    if (person.kind == PersonKind.LABORER && body.laborerId == personId) {
                        add(id, day, created, EntryType.LABOR_PAYMENT, Money.ZERO, body.amount)
                    }
                is EntryBody.Receipt ->
                    if (person.kind == PersonKind.RECEIVER && body.receiverId == personId) {
                        add(id, day, created, EntryType.RECEIPT, Money.ZERO, body.amount)
                    }
                is EntryBody.Transfer, is EntryBody.Expense, is EntryBody.Adjustment -> Unit
            }
        }
        return Statement(person.kind, rows)
    }
}
