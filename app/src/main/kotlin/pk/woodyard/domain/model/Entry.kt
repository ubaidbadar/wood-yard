package pk.woodyard.domain.model

/** One immutable ledger record. Corrections are made by voiding an entry and recording a new one. */
data class Entry(
    val id: String,
    /** Business date as days since 1970-01-01 in the user's local calendar. */
    val epochDay: Long,
    /** Wall-clock creation time in epoch millis; breaks ties between entries on the same day. */
    val createdAt: Long,
    val note: String,
    val slipIds: List<String>,
    val voidedAt: Long?,
    val body: EntryBody,
) {
    val isVoided: Boolean get() = voidedAt != null
}

/** A laborer's charge for carrying or loading sawdust, valued at [cost]. */
data class LaborCharge(
    val laborerId: String,
    val ratePerMunn: Money,
    val cost: Money,
)

/** Weight taken out of one warehouse for a truck. */
data class LoadSource(
    val warehouseId: String,
    val weight: Weight,
)

/** One truck of a delivery; a truck may be loaded from several warehouses. */
data class TruckLoad(
    val truckNumber: String,
    val driver: String,
    val sources: List<LoadSource>,
) {
    val weight: Weight get() = Weight(sources.sumOf { it.weight.kg })
}

enum class EntryType {
    ADVANCE,
    PURCHASE,
    COLLECTION,
    DELIVERY,
    TRANSFER,
    LABOR_PAYMENT,
    RECEIPT,
    EXPENSE,
    ADJUSTMENT,
}

sealed interface EntryBody {
    val type: EntryType

    /** Advance given to an arri. Raises the arri's advance balance. */
    data class Advance(
        val arriId: String,
        val amount: Money,
        val method: PaymentMethod,
    ) : EntryBody {
        override val type: EntryType get() = EntryType.ADVANCE
    }

    /** Sawdust bought from an arri or furniture shop. Stock in, cost recorded, advance reduced. */
    data class Purchase(
        val warehouseId: String,
        val arriId: String,
        val weight: Weight,
        val ratePerMunn: Money,
        val total: Money,
        val carrier: LaborCharge?,
    ) : EntryBody {
        override val type: EntryType get() = EntryType.PURCHASE
    }

    /** Sawdust collected by a freelance laborer. Stock in with no material cost; the laborer earns [charge]. */
    data class Collection(
        val warehouseId: String,
        val sourceId: String,
        val weight: Weight,
        val charge: LaborCharge,
    ) : EntryBody {
        override val type: EntryType get() = EntryType.COLLECTION
    }

    /** Sawdust sold to a receiver on one or more trucks. */
    data class Delivery(
        val receiverId: String,
        val trucks: List<TruckLoad>,
        val ratePerMunn: Money,
        val total: Money,
        val paidNow: Money,
        val paidMethod: PaymentMethod,
        val loading: LaborCharge?,
        val invoiceNumber: Int,
        val verifyCode: String,
    ) : EntryBody {
        override val type: EntryType get() = EntryType.DELIVERY
        val weight: Weight get() = Weight(trucks.sumOf { it.weight.kg })
    }

    /** Stock moved between two warehouses. Cost moves with the stock. */
    data class Transfer(
        val fromWarehouseId: String,
        val toWarehouseId: String,
        val weight: Weight,
        val truckNumber: String,
        val driver: String,
        val truckRent: Money,
    ) : EntryBody {
        override val type: EntryType get() = EntryType.TRANSFER
    }

    data class LaborPayment(
        val laborerId: String,
        val amount: Money,
        val method: PaymentMethod,
    ) : EntryBody {
        override val type: EntryType get() = EntryType.LABOR_PAYMENT
    }

    /** Money received from a receiver; [deliveryId] is the invoice it is applied to, or null for oldest first. */
    data class Receipt(
        val receiverId: String,
        val amount: Money,
        val method: PaymentMethod,
        val deliveryId: String?,
    ) : EntryBody {
        override val type: EntryType get() = EntryType.RECEIPT
    }

    data class Expense(
        val category: ExpenseCategory,
        val amount: Money,
        val warehouseId: String?,
        val paidTo: String,
        val method: PaymentMethod,
    ) : EntryBody {
        override val type: EntryType get() = EntryType.EXPENSE
    }

    /** A counted correction (shrinkage, moisture loss, recount). [weightChange] is signed. */
    data class Adjustment(
        val warehouseId: String,
        val weightChange: Weight,
        val reason: String,
    ) : EntryBody {
        override val type: EntryType get() = EntryType.ADJUSTMENT
    }
}

/** Everything the app knows about the signed-in business. */
data class Ledger(
    val profile: BusinessProfile?,
    val warehouses: List<Warehouse>,
    val people: List<Person>,
    val entries: List<Entry>,
    val hasPendingWrites: Boolean,
) {
    val activeEntries: List<Entry> get() = entries.filter { !it.isVoided }
    fun warehouse(id: String): Warehouse? = warehouses.firstOrNull { it.id == id }
    fun person(id: String): Person? = people.firstOrNull { it.id == id }
    fun peopleOf(kind: PersonKind): List<Person> = people.filter { it.kind == kind && !it.archived }
    val activeWarehouses: List<Warehouse> get() = warehouses.filter { !it.archived }

    companion object {
        val EMPTY = Ledger(null, emptyList(), emptyList(), emptyList(), false)
    }
}
