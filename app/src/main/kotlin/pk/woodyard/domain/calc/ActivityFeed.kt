package pk.woodyard.domain.calc

import pk.woodyard.domain.model.Entry
import pk.woodyard.domain.model.EntryBody
import pk.woodyard.domain.model.EntryType
import pk.woodyard.domain.model.ExpenseCategory
import pk.woodyard.domain.model.Ledger
import pk.woodyard.domain.model.Money
import pk.woodyard.domain.model.Weight

/** Which slice of the ledger a feed shows, and therefore which way signs point. */
sealed interface ActivityScope {
    /** Everything, with signs from the owner's stock point of view. */
    data object All : ActivityScope

    /** One warehouse: weight is positive when stock arrives and negative when it leaves. */
    data class InWarehouse(val warehouseId: String) : ActivityScope

    /**
     * One person. Money signs follow that person's running balance:
     * arri advance, laborer amount due, receiver amount owed.
     */
    data class ForPerson(val personId: String) : ActivityScope
}

/** A display-ready row for any entry. Text is composed by the UI from these parts. */
data class ActivityItem(
    val entryId: String,
    val epochDay: Long,
    val createdAt: Long,
    val type: EntryType,
    /** Main person of the entry (laborer, receiver or arri). */
    val partyName: String?,
    /** Where the sawdust came from or went to (arri name, warehouse pair). */
    val counterpartName: String?,
    val warehouseName: String?,
    /** Truck numbers or other short detail. */
    val detail: String?,
    val expenseCategory: ExpenseCategory?,
    val weight: Weight?,
    /** +1 stock arrives, -1 stock leaves, 0 not a stock effect for this scope. */
    val weightSign: Int,
    val amount: Money?,
    /** +1 / -1 / 0 as described on [ActivityScope]. */
    val amountSign: Int,
    val hasSlip: Boolean,
    val isVoided: Boolean,
)

object ActivityFeed {
    fun build(
        ledger: Ledger,
        scope: ActivityScope = ActivityScope.All,
        includeVoided: Boolean = false,
    ): List<ActivityItem> = ledger.entries
        .asSequence()
        .filter { includeVoided || !it.isVoided }
        .mapNotNull { toItem(ledger, it, scope) }
        .sortedWith(compareByDescending<ActivityItem> { it.epochDay }.thenByDescending { it.createdAt })
        .toList()

    fun itemFor(ledger: Ledger, entry: Entry): ActivityItem? = toItem(ledger, entry, ActivityScope.All)

    private fun toItem(ledger: Ledger, entry: Entry, scope: ActivityScope): ActivityItem? {
        fun person(id: String?): String? = id?.let { ledger.person(it)?.name }
        fun warehouse(id: String?): String? = id?.let { ledger.warehouse(it)?.name }

        fun item(
            party: String? = null,
            counterpart: String? = null,
            warehouse: String? = null,
            detail: String? = null,
            category: ExpenseCategory? = null,
            weight: Weight? = null,
            weightSign: Int = 0,
            amount: Money? = null,
            amountSign: Int = 0,
        ) = ActivityItem(
            entryId = entry.id,
            epochDay = entry.epochDay,
            createdAt = entry.createdAt,
            type = entry.body.type,
            partyName = party,
            counterpartName = counterpart,
            warehouseName = warehouse,
            detail = detail,
            expenseCategory = category,
            weight = weight,
            weightSign = weightSign,
            amount = amount,
            amountSign = amountSign,
            hasSlip = entry.slipIds.isNotEmpty(),
            isVoided = entry.isVoided,
        )

        val onlyWarehouse = (scope as? ActivityScope.InWarehouse)?.warehouseId
        val onlyPerson = (scope as? ActivityScope.ForPerson)?.personId

        return when (val body = entry.body) {
            is EntryBody.Advance -> {
                if (onlyWarehouse != null) return null
                if (onlyPerson != null && onlyPerson != body.arriId) return null
                item(party = person(body.arriId), amount = body.amount, amountSign = if (onlyPerson != null) 1 else 0)
            }
            is EntryBody.Purchase -> {
                if (onlyWarehouse != null && onlyWarehouse != body.warehouseId) return null
                val carrier = body.carrier
                val isArri = onlyPerson != null && onlyPerson == body.arriId
                val isCarrier = onlyPerson != null && carrier != null && carrier.laborerId == onlyPerson
                if (onlyPerson != null && !isArri && !isCarrier) return null
                item(
                    party = person(body.arriId),
                    warehouse = warehouse(body.warehouseId),
                    weight = body.weight,
                    weightSign = if (onlyPerson == null || onlyWarehouse != null) 1 else 0,
                    amount = if (isCarrier && carrier != null) carrier.cost else body.total,
                    amountSign = when {
                        isArri -> -1
                        isCarrier -> 1
                        else -> 0
                    },
                )
            }
            is EntryBody.Collection -> {
                if (onlyWarehouse != null && onlyWarehouse != body.warehouseId) return null
                if (onlyPerson != null && onlyPerson != body.charge.laborerId && onlyPerson != body.sourceId) return null
                item(
                    party = person(body.charge.laborerId),
                    counterpart = person(body.sourceId),
                    warehouse = warehouse(body.warehouseId),
                    weight = body.weight,
                    weightSign = if (onlyPerson == null || onlyWarehouse != null) 1 else 0,
                    amount = if (onlyPerson == body.charge.laborerId) body.charge.cost else null,
                    amountSign = if (onlyPerson == body.charge.laborerId) 1 else 0,
                )
            }
            is EntryBody.Delivery -> {
                val fromWarehouse = onlyWarehouse?.let { id ->
                    body.trucks.sumOf { truck -> truck.sources.filter { it.warehouseId == id }.sumOf { it.weight.kg } }
                }
                if (onlyWarehouse != null && (fromWarehouse ?: 0L) == 0L) return null
                val loadingForPerson = onlyPerson != null && onlyPerson == body.loading?.laborerId
                if (onlyPerson != null && onlyPerson != body.receiverId && !loadingForPerson) return null
                val shownWeight = if (fromWarehouse != null) Weight(fromWarehouse) else body.weight
                item(
                    party = person(body.receiverId),
                    warehouse = body.trucks.flatMap { it.sources }.map { it.warehouseId }.distinct()
                        .mapNotNull { warehouse(it) }.joinToString(", ").ifEmpty { null },
                    detail = body.trucks.map { it.truckNumber }.filter { it.isNotBlank() }.joinToString(", ").ifEmpty { null },
                    weight = shownWeight,
                    weightSign = if (onlyPerson == null || onlyWarehouse != null) -1 else 0,
                    amount = if (loadingForPerson) body.loading?.cost else body.total,
                    amountSign = if (onlyPerson != null) 1 else 0,
                )
            }
            is EntryBody.Transfer -> {
                if (onlyPerson != null) return null
                if (onlyWarehouse != null && onlyWarehouse != body.fromWarehouseId && onlyWarehouse != body.toWarehouseId) return null
                item(
                    party = null,
                    counterpart = warehouse(body.toWarehouseId),
                    warehouse = warehouse(body.fromWarehouseId),
                    detail = body.truckNumber.ifBlank { null },
                    weight = body.weight,
                    weightSign = when (onlyWarehouse) {
                        null -> 0
                        body.toWarehouseId -> 1
                        else -> -1
                    },
                    amount = body.truckRent.takeIf { it.isPositive },
                )
            }
            is EntryBody.LaborPayment -> {
                if (onlyWarehouse != null) return null
                if (onlyPerson != null && onlyPerson != body.laborerId) return null
                item(party = person(body.laborerId), amount = body.amount, amountSign = if (onlyPerson != null) -1 else 0)
            }
            is EntryBody.Receipt -> {
                if (onlyWarehouse != null) return null
                if (onlyPerson != null && onlyPerson != body.receiverId) return null
                item(party = person(body.receiverId), amount = body.amount, amountSign = if (onlyPerson != null) -1 else 0)
            }
            is EntryBody.Expense -> {
                if (onlyPerson != null) return null
                if (onlyWarehouse != null && onlyWarehouse != body.warehouseId) return null
                item(
                    party = body.paidTo.ifBlank { null },
                    warehouse = warehouse(body.warehouseId),
                    category = body.category,
                    amount = body.amount,
                )
            }
            is EntryBody.Adjustment -> {
                if (onlyPerson != null) return null
                if (onlyWarehouse != null && onlyWarehouse != body.warehouseId) return null
                item(
                    warehouse = warehouse(body.warehouseId),
                    detail = body.reason.ifBlank { null },
                    weight = Weight(kotlin.math.abs(body.weightChange.kg)),
                    weightSign = if (body.weightChange.isNegative) -1 else 1,
                )
            }
        }
    }
}
