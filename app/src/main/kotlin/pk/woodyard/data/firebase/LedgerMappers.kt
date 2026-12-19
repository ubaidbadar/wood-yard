package pk.woodyard.data.firebase

import pk.woodyard.domain.model.BusinessProfile
import pk.woodyard.domain.model.Entry
import pk.woodyard.domain.model.EntryBody
import pk.woodyard.domain.model.ExpenseCategory
import pk.woodyard.domain.model.LaborCharge
import pk.woodyard.domain.model.LoadSource
import pk.woodyard.domain.model.Money
import pk.woodyard.domain.model.PaymentMethod
import pk.woodyard.domain.model.Person
import pk.woodyard.domain.model.PersonKind
import pk.woodyard.domain.model.TruckLoad
import pk.woodyard.domain.model.Warehouse
import pk.woodyard.domain.model.Weight

/** Conversion between domain records and the plain maps stored in Firestore. Pure Kotlin, so it is unit tested. */
internal object LedgerMappers {
    fun profileToMap(profile: BusinessProfile): Map<String, Any?> = mapOf(
        "businessName" to profile.businessName,
        "city" to profile.city,
        "phone" to profile.phone,
    )

    fun profileFromMap(map: Map<String, Any?>?): BusinessProfile? {
        val doc = Doc(map ?: return null)
        val name = doc.string("businessName")
        if (name.isBlank()) return null
        return BusinessProfile(name, doc.string("city"), doc.string("phone"))
    }

    fun warehouseToMap(warehouse: Warehouse): Map<String, Any?> = mapOf(
        "name" to warehouse.name,
        "city" to warehouse.city,
        "address" to warehouse.address,
        "keeperName" to warehouse.keeperName,
        "keeperPhone" to warehouse.keeperPhone,
        "openingKg" to warehouse.openingWeight.kg,
        "openingRatePaisa" to warehouse.openingRatePerMunn.paisa,
        "archived" to warehouse.archived,
    )

    fun warehouseFromMap(id: String, map: Map<String, Any?>): Warehouse {
        val doc = Doc(map)
        return Warehouse(
            id = id,
            name = doc.string("name"),
            city = doc.string("city"),
            address = doc.string("address"),
            keeperName = doc.string("keeperName"),
            keeperPhone = doc.string("keeperPhone"),
            openingWeight = Weight(doc.long("openingKg")),
            openingRatePerMunn = Money(doc.long("openingRatePaisa")),
            archived = doc.bool("archived"),
        )
    }

    fun personToMap(person: Person): Map<String, Any?> = mapOf(
        "kind" to person.kind.name,
        "name" to person.name,
        "phone" to person.phone,
        "city" to person.city,
        "detail" to person.detail,
        "ratePaisa" to person.ratePerMunn?.paisa,
        "sendSlipsOnWhatsApp" to person.sendSlipsOnWhatsApp,
        "archived" to person.archived,
    )

    fun personFromMap(id: String, map: Map<String, Any?>): Person? {
        val doc = Doc(map)
        val kind = doc.enumOrNull<PersonKind>("kind") ?: return null
        return Person(
            id = id,
            kind = kind,
            name = doc.string("name"),
            phone = doc.string("phone"),
            city = doc.string("city"),
            detail = doc.string("detail"),
            ratePerMunn = doc.longOrNull("ratePaisa")?.let { Money(it) },
            sendSlipsOnWhatsApp = doc.bool("sendSlipsOnWhatsApp"),
            archived = doc.bool("archived"),
        )
    }

    fun entryToMap(entry: Entry): Map<String, Any?> {
        val common = mapOf(
            "type" to entry.body.type.name,
            "epochDay" to entry.epochDay,
            "createdAt" to entry.createdAt,
            "note" to entry.note,
            "slipIds" to entry.slipIds,
            "voidedAt" to entry.voidedAt,
        )
        return common + bodyToMap(entry.body)
    }

    private fun chargeToMap(charge: LaborCharge): Map<String, Any?> = mapOf(
        "laborerId" to charge.laborerId,
        "ratePaisa" to charge.ratePerMunn.paisa,
        "costPaisa" to charge.cost.paisa,
    )

    private fun chargeFrom(doc: Doc?): LaborCharge? = doc?.let {
        LaborCharge(it.string("laborerId"), Money(it.long("ratePaisa")), Money(it.long("costPaisa")))
    }

    private fun bodyToMap(body: EntryBody): Map<String, Any?> = when (body) {
        is EntryBody.Advance -> mapOf(
            "arriId" to body.arriId,
            "amountPaisa" to body.amount.paisa,
            "method" to body.method.name,
        )
        is EntryBody.Purchase -> mapOf(
            "warehouseId" to body.warehouseId,
            "arriId" to body.arriId,
            "weightKg" to body.weight.kg,
            "ratePaisa" to body.ratePerMunn.paisa,
            "totalPaisa" to body.total.paisa,
            "carrier" to body.carrier?.let { chargeToMap(it) },
        )
        is EntryBody.Collection -> mapOf(
            "warehouseId" to body.warehouseId,
            "sourceId" to body.sourceId,
            "weightKg" to body.weight.kg,
            "charge" to chargeToMap(body.charge),
        )
        is EntryBody.Delivery -> mapOf(
            "receiverId" to body.receiverId,
            "trucks" to body.trucks.map { truck ->
                mapOf(
                    "truckNumber" to truck.truckNumber,
                    "driver" to truck.driver,
                    "sources" to truck.sources.map { source ->
                        mapOf("warehouseId" to source.warehouseId, "weightKg" to source.weight.kg)
                    },
                )
            },
            "ratePaisa" to body.ratePerMunn.paisa,
            "totalPaisa" to body.total.paisa,
            "paidNowPaisa" to body.paidNow.paisa,
            "paidMethod" to body.paidMethod.name,
            "loading" to body.loading?.let { chargeToMap(it) },
            "invoiceNumber" to body.invoiceNumber.toLong(),
            "verifyCode" to body.verifyCode,
        )
        is EntryBody.Transfer -> mapOf(
            "fromWarehouseId" to body.fromWarehouseId,
            "toWarehouseId" to body.toWarehouseId,
            "weightKg" to body.weight.kg,
            "truckNumber" to body.truckNumber,
            "driver" to body.driver,
            "truckRentPaisa" to body.truckRent.paisa,
        )
        is EntryBody.LaborPayment -> mapOf(
            "laborerId" to body.laborerId,
            "amountPaisa" to body.amount.paisa,
            "method" to body.method.name,
        )
        is EntryBody.Receipt -> mapOf(
            "receiverId" to body.receiverId,
            "amountPaisa" to body.amount.paisa,
            "method" to body.method.name,
            "deliveryId" to body.deliveryId,
        )
        is EntryBody.Expense -> mapOf(
            "category" to body.category.name,
            "amountPaisa" to body.amount.paisa,
            "warehouseId" to body.warehouseId,
            "paidTo" to body.paidTo,
            "method" to body.method.name,
        )
        is EntryBody.Adjustment -> mapOf(
            "warehouseId" to body.warehouseId,
            "weightChangeKg" to body.weightChange.kg,
            "reason" to body.reason,
        )
    }

    /** Returns null for documents written by a newer app version that this version does not understand. */
    fun entryFromMap(id: String, map: Map<String, Any?>): Entry? {
        val doc = Doc(map)
        val body = bodyFrom(doc) ?: return null
        return Entry(
            id = id,
            epochDay = doc.long("epochDay"),
            createdAt = doc.long("createdAt"),
            note = doc.string("note"),
            slipIds = doc.strings("slipIds"),
            voidedAt = doc.longOrNull("voidedAt"),
            body = body,
        )
    }

    private fun bodyFrom(doc: Doc): EntryBody? {
        val method = doc.enumOrNull<PaymentMethod>("method") ?: PaymentMethod.CASH
        return when (doc.string("type")) {
            "ADVANCE" -> EntryBody.Advance(doc.string("arriId"), Money(doc.long("amountPaisa")), method)
            "PURCHASE" -> EntryBody.Purchase(
                warehouseId = doc.string("warehouseId"),
                arriId = doc.string("arriId"),
                weight = Weight(doc.long("weightKg")),
                ratePerMunn = Money(doc.long("ratePaisa")),
                total = Money(doc.long("totalPaisa")),
                carrier = chargeFrom(doc.doc("carrier")),
            )
            "COLLECTION" -> {
                val charge = chargeFrom(doc.doc("charge")) ?: return null
                EntryBody.Collection(
                    warehouseId = doc.string("warehouseId"),
                    sourceId = doc.string("sourceId"),
                    weight = Weight(doc.long("weightKg")),
                    charge = charge,
                )
            }
            "DELIVERY" -> EntryBody.Delivery(
                receiverId = doc.string("receiverId"),
                trucks = doc.docs("trucks").map { truck ->
                    TruckLoad(
                        truckNumber = truck.string("truckNumber"),
                        driver = truck.string("driver"),
                        sources = truck.docs("sources").map {
                            LoadSource(it.string("warehouseId"), Weight(it.long("weightKg")))
                        },
                    )
                },
                ratePerMunn = Money(doc.long("ratePaisa")),
                total = Money(doc.long("totalPaisa")),
                paidNow = Money(doc.long("paidNowPaisa")),
                paidMethod = doc.enumOrNull<PaymentMethod>("paidMethod") ?: PaymentMethod.CASH,
                loading = chargeFrom(doc.doc("loading")),
                invoiceNumber = doc.long("invoiceNumber").toInt(),
                verifyCode = doc.string("verifyCode"),
            )
            "TRANSFER" -> EntryBody.Transfer(
                fromWarehouseId = doc.string("fromWarehouseId"),
                toWarehouseId = doc.string("toWarehouseId"),
                weight = Weight(doc.long("weightKg")),
                truckNumber = doc.string("truckNumber"),
                driver = doc.string("driver"),
                truckRent = Money(doc.long("truckRentPaisa")),
            )
            "LABOR_PAYMENT" -> EntryBody.LaborPayment(doc.string("laborerId"), Money(doc.long("amountPaisa")), method)
            "RECEIPT" -> EntryBody.Receipt(
                receiverId = doc.string("receiverId"),
                amount = Money(doc.long("amountPaisa")),
                method = method,
                deliveryId = doc.stringOrNull("deliveryId"),
            )
            "EXPENSE" -> EntryBody.Expense(
                category = doc.enumOrNull<ExpenseCategory>("category") ?: ExpenseCategory.OTHER,
                amount = Money(doc.long("amountPaisa")),
                warehouseId = doc.stringOrNull("warehouseId"),
                paidTo = doc.string("paidTo"),
                method = method,
            )
            "ADJUSTMENT" -> EntryBody.Adjustment(
                warehouseId = doc.string("warehouseId"),
                weightChange = Weight(doc.long("weightChangeKg")),
                reason = doc.string("reason"),
            )
            else -> null
        }
    }
}
