package pk.woodyard.domain.calc

import pk.woodyard.domain.model.Entry
import pk.woodyard.domain.model.EntryBody
import pk.woodyard.domain.model.Money
import pk.woodyard.domain.model.Weight

/** Advance held by an arri: [given] minus the value of sawdust bought against it. Negative means overdrawn. */
data class ArriBalance(val given: Money, val purchased: Money) {
    val balance: Money get() = given - purchased
}

data class LaborerBalance(val earned: Money, val paid: Money, val collected: Weight) {
    val due: Money get() = earned - paid
}

data class InvoiceStatus(val total: Money, val paid: Money) {
    val due: Money get() = total - paid
}

/**
 * What a receiver owes. [invoices] maps a delivery entry id to its status after allocating receipts.
 * [credit] is money received beyond all invoices.
 */
data class ReceiverBalance(
    val invoiced: Money,
    val paid: Money,
    val taken: Weight,
    val invoices: Map<String, InvoiceStatus>,
    val credit: Money,
) {
    val due: Money get() = invoiced - paid
}

data class PartyBalances(
    val arris: Map<String, ArriBalance>,
    val laborers: Map<String, LaborerBalance>,
    val receivers: Map<String, ReceiverBalance>,
) {
    fun arri(id: String): ArriBalance = arris[id] ?: ArriBalance(Money.ZERO, Money.ZERO)
    fun laborer(id: String): LaborerBalance = laborers[id] ?: LaborerBalance(Money.ZERO, Money.ZERO, Weight.ZERO)
    fun receiver(id: String): ReceiverBalance =
        receivers[id] ?: ReceiverBalance(Money.ZERO, Money.ZERO, Weight.ZERO, emptyMap(), Money.ZERO)

    /** Advance money still sitting with arris (never counts overdrawn arris as negative). */
    val totalAdvanceOut: Money get() = Money(arris.values.sumOf { it.balance.coerceAtLeastZero().paisa })
    val totalReceivable: Money get() = Money(receivers.values.sumOf { it.due.coerceAtLeastZero().paisa })
}

object PartyCalculator {
    fun compute(entries: List<Entry>): PartyBalances {
        val ordered = entries.activeInOrder()

        val given = HashMap<String, Long>()
        val purchased = HashMap<String, Long>()
        val earned = HashMap<String, Long>()
        val paid = HashMap<String, Long>()
        val collected = HashMap<String, Long>()
        val deliveriesByReceiver = LinkedHashMap<String, MutableList<Pair<String, EntryBody.Delivery>>>()
        val receiptsByReceiver = LinkedHashMap<String, MutableList<EntryBody.Receipt>>()

        fun addTo(map: HashMap<String, Long>, key: String, value: Long) {
            map[key] = (map[key] ?: 0L) + value
        }

        ordered.forEach { entry ->
            when (val body = entry.body) {
                is EntryBody.Advance -> addTo(given, body.arriId, body.amount.paisa)
                is EntryBody.Purchase -> {
                    addTo(purchased, body.arriId, body.total.paisa)
                    body.carrier?.let {
                        addTo(earned, it.laborerId, it.cost.paisa)
                        addTo(collected, it.laborerId, body.weight.kg)
                    }
                }
                is EntryBody.Collection -> {
                    addTo(earned, body.charge.laborerId, body.charge.cost.paisa)
                    addTo(collected, body.charge.laborerId, body.weight.kg)
                }
                is EntryBody.Delivery -> {
                    body.loading?.let { addTo(earned, it.laborerId, it.cost.paisa) }
                    deliveriesByReceiver.getOrPut(body.receiverId) { ArrayList() }.add(entry.id to body)
                }
                is EntryBody.LaborPayment -> addTo(paid, body.laborerId, body.amount.paisa)
                is EntryBody.Receipt -> receiptsByReceiver.getOrPut(body.receiverId) { ArrayList() }.add(body)
                is EntryBody.Transfer,
                is EntryBody.Expense,
                is EntryBody.Adjustment -> Unit
            }
        }

        val arris = (given.keys + purchased.keys).associateWith {
            ArriBalance(Money(given[it] ?: 0L), Money(purchased[it] ?: 0L))
        }
        val laborers = (earned.keys + paid.keys + collected.keys).associateWith {
            LaborerBalance(Money(earned[it] ?: 0L), Money(paid[it] ?: 0L), Weight(collected[it] ?: 0L))
        }
        val receivers = (deliveriesByReceiver.keys + receiptsByReceiver.keys).associateWith { receiverId ->
            receiverBalance(
                deliveriesByReceiver[receiverId].orEmpty(),
                receiptsByReceiver[receiverId].orEmpty(),
            )
        }
        return PartyBalances(arris, laborers, receivers)
    }

    /**
     * Applies each receipt to the invoice it names first, then to the oldest unpaid invoices.
     * Anything left over is kept as [ReceiverBalance.credit].
     */
    private fun receiverBalance(
        deliveries: List<Pair<String, EntryBody.Delivery>>,
        receipts: List<EntryBody.Receipt>,
    ): ReceiverBalance {
        val ids = deliveries.map { it.first }
        val totals = HashMap<String, Long>()
        val dues = HashMap<String, Long>()
        var taken = 0L
        deliveries.forEach { (id, delivery) ->
            totals[id] = delivery.total.paisa
            dues[id] = delivery.total.paisa - delivery.paidNow.paisa
            taken += delivery.weight.kg
        }

        var credit = 0L
        var receivedTotal = 0L
        receipts.forEach { receipt ->
            var remaining = receipt.amount.paisa
            receivedTotal += remaining
            val target = receipt.deliveryId
            if (target != null) {
                val due = dues[target] ?: 0L
                if (due > 0L) {
                    val applied = minOf(remaining, due)
                    dues[target] = due - applied
                    remaining -= applied
                }
            }
            for (id in ids) {
                if (remaining <= 0L) break
                val due = dues[id] ?: 0L
                if (due > 0L) {
                    val applied = minOf(remaining, due)
                    dues[id] = due - applied
                    remaining -= applied
                }
            }
            credit += remaining
        }

        val invoiced = totals.values.sum()
        val paidNowTotal = deliveries.sumOf { it.second.paidNow.paisa }
        val invoices = ids.associateWith { id ->
            val total = totals[id] ?: 0L
            InvoiceStatus(Money(total), Money(total - (dues[id] ?: 0L)))
        }
        return ReceiverBalance(
            invoiced = Money(invoiced),
            paid = Money(paidNowTotal + receivedTotal),
            taken = Weight(taken),
            invoices = invoices,
            credit = Money(credit),
        )
    }
}
