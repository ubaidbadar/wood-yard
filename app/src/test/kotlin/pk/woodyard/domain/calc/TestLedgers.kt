package pk.woodyard.domain.calc

import pk.woodyard.domain.model.Entry
import pk.woodyard.domain.model.EntryBody
import pk.woodyard.domain.model.LaborCharge
import pk.woodyard.domain.model.Ledger
import pk.woodyard.domain.model.LoadSource
import pk.woodyard.domain.model.Money
import pk.woodyard.domain.model.PaymentMethod
import pk.woodyard.domain.model.Person
import pk.woodyard.domain.model.PersonKind
import pk.woodyard.domain.model.TruckLoad
import pk.woodyard.domain.model.Warehouse
import pk.woodyard.domain.model.Weight

/** Small builders so each test reads as the story it checks. 1 munn = 40 kg; money is given in whole rupees. */
internal object TestLedgers {
    fun munn(count: Long): Weight = Weight.of(count, 0)

    fun rupees(amount: Long): Money = Money.ofRupees(amount)

    fun warehouse(id: String, openingMunn: Long = 0, openingRate: Long = 0) = Warehouse(
        id = id,
        name = id,
        city = "",
        address = "",
        keeperName = "",
        keeperPhone = "",
        openingWeight = munn(openingMunn),
        openingRatePerMunn = rupees(openingRate),
        archived = false,
    )

    fun person(id: String, kind: PersonKind) = Person(
        id = id,
        kind = kind,
        name = id,
        phone = "",
        city = "",
        detail = "",
        ratePerMunn = null,
        sendSlipsOnWhatsApp = false,
        archived = false,
    )

    private var sequence = 0L

    fun entry(id: String, day: Long, body: EntryBody, voided: Boolean = false): Entry {
        sequence += 1
        return Entry(
            id = id,
            epochDay = day,
            createdAt = sequence,
            note = "",
            slipIds = emptyList(),
            voidedAt = if (voided) 1L else null,
            body = body,
        )
    }

    fun purchase(id: String, day: Long, warehouse: String, arri: String, munn: Long, rate: Long, carrier: LaborCharge? = null) =
        entry(
            id,
            day,
            EntryBody.Purchase(warehouse, arri, munn(munn), rupees(rate), rupees(munn * rate), carrier),
        )

    fun collection(id: String, day: Long, warehouse: String, laborer: String, munn: Long, rate: Long) = entry(
        id,
        day,
        EntryBody.Collection(
            warehouse,
            "roadside",
            munn(munn),
            LaborCharge(laborer, rupees(rate), rupees(munn * rate)),
        ),
    )

    fun delivery(
        id: String,
        day: Long,
        receiver: String,
        sources: List<Pair<String, Long>>,
        rate: Long,
        paidNow: Long = 0,
        number: Int = 1,
    ): Entry {
        val totalMunn = sources.sumOf { it.second }
        return entry(
            id,
            day,
            EntryBody.Delivery(
                receiverId = receiver,
                trucks = listOf(
                    TruckLoad("LEA-1", "Driver", sources.map { (warehouse, munn) -> LoadSource(warehouse, munn(munn)) }),
                ),
                ratePerMunn = rupees(rate),
                total = rupees(totalMunn * rate),
                paidNow = rupees(paidNow),
                paidMethod = PaymentMethod.CASH,
                loading = null,
                invoiceNumber = number,
                verifyCode = Invoicing.newVerifyCode(number) { 0 },
            ),
        )
    }

    fun receipt(id: String, day: Long, receiver: String, amount: Long, deliveryId: String? = null) = entry(
        id,
        day,
        EntryBody.Receipt(receiver, rupees(amount), PaymentMethod.CASH, deliveryId),
    )

    fun ledger(
        warehouses: List<Warehouse>,
        people: List<Person> = emptyList(),
        entries: List<Entry> = emptyList(),
    ) = Ledger(
        profile = null,
        warehouses = warehouses,
        people = people,
        entries = entries,
        hasPendingWrites = false,
    )
}
