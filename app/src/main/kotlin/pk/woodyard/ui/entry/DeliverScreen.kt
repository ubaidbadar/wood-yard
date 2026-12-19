package pk.woodyard.ui.entry

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import pk.woodyard.R
import pk.woodyard.app.AppContainer
import pk.woodyard.core.form.Validators
import pk.woodyard.core.text.UiText
import pk.woodyard.core.text.uiText
import pk.woodyard.core.viewmodel.appViewModel
import pk.woodyard.data.PublishedInvoice
import pk.woodyard.domain.calc.Invoicing
import pk.woodyard.domain.calc.LedgerSummary
import pk.woodyard.domain.model.Entry
import pk.woodyard.domain.model.EntryBody
import pk.woodyard.domain.model.LaborCharge
import pk.woodyard.domain.model.LoadSource
import pk.woodyard.domain.model.Money
import pk.woodyard.domain.model.PaymentMethod
import pk.woodyard.domain.model.PersonKind
import pk.woodyard.domain.model.Pricing
import pk.woodyard.domain.model.TruckLoad
import pk.woodyard.domain.model.Weight
import pk.woodyard.domain.rules.Inputs
import pk.woodyard.domain.rules.StockGuard
import pk.woodyard.ui.common.PickerOption
import pk.woodyard.ui.common.YardMoneyField
import pk.woodyard.ui.common.YardPaymentMethodRow
import pk.woodyard.ui.common.YardSelectField
import pk.woodyard.ui.common.YardWeightFields
import pk.woodyard.ui.common.error
import pk.woodyard.ui.common.personOptions
import pk.woodyard.ui.common.rememberFormats
import pk.woodyard.ui.common.warehouseOptions
import pk.woodyard.ui.components.YardSecondaryButton
import pk.woodyard.ui.components.YardSectionLabel
import pk.woodyard.ui.components.YardSurfaceCard
import pk.woodyard.ui.components.YardTextField
import pk.woodyard.ui.components.YardWarningNotice
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.nav.AppNavigator
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

enum class DeliverField { DATE, RECEIVER, RATE, TRUCKS, LOADING_RATE, PAID }

/** One warehouse's share of a truck, as typed. [key] keeps the row identity stable while others are added or removed. */
data class SourceDraft(
    val key: Int,
    val warehouseId: String? = null,
    val munn: String = "",
    val kg: String = "",
)

data class TruckDraft(
    val key: Int,
    val number: String = "",
    val driver: String = "",
    val sources: List<SourceDraft>,
)

/**
 * A delivery is one or more trucks, and each truck can be loaded from one or more warehouses.
 * [nextKey] hands out the identity of newly added rows.
 */
data class DeliverValues(
    val epochDay: Long,
    val receiverId: String? = null,
    val rate: String = "",
    val trucks: List<TruckDraft> = listOf(TruckDraft(key = 0, sources = listOf(SourceDraft(key = 1)))),
    val loaderId: String? = null,
    val loadingRate: String = "",
    val paidNow: String = "",
    val method: PaymentMethod = PaymentMethod.CASH,
    val note: String = "",
    val nextKey: Int = 2,
) {
    fun addTruck(): DeliverValues = copy(
        trucks = trucks + TruckDraft(key = nextKey, sources = listOf(SourceDraft(key = nextKey + 1))),
        nextKey = nextKey + 2,
    )

    fun removeTruck(truckKey: Int): DeliverValues =
        if (trucks.size <= 1) this else copy(trucks = trucks.filterNot { it.key == truckKey })

    fun updateTruck(truckKey: Int, change: (TruckDraft) -> TruckDraft): DeliverValues =
        copy(trucks = trucks.map { if (it.key == truckKey) change(it) else it })

    fun addSource(truckKey: Int): DeliverValues = copy(
        trucks = trucks.map { truck ->
            if (truck.key == truckKey) truck.copy(sources = truck.sources + SourceDraft(key = nextKey)) else truck
        },
        nextKey = nextKey + 1,
    )

    fun removeSource(truckKey: Int, sourceKey: Int): DeliverValues = copy(
        trucks = trucks.map { truck ->
            if (truck.key == truckKey && truck.sources.size > 1) {
                truck.copy(sources = truck.sources.filterNot { it.key == sourceKey })
            } else {
                truck
            }
        },
    )

    fun updateSource(truckKey: Int, sourceKey: Int, change: (SourceDraft) -> SourceDraft): DeliverValues = copy(
        trucks = trucks.map { truck ->
            if (truck.key == truckKey) {
                truck.copy(sources = truck.sources.map { if (it.key == sourceKey) change(it) else it })
            } else {
                truck
            }
        },
    )

    /** Total weight typed so far; rows that are not valid numbers count as zero. */
    val totalWeight: Weight
        get() = Weight(
            trucks.sumOf { truck ->
                truck.sources.sumOf { source -> Inputs.weight(source.munn, source.kg)?.kg ?: 0L }
            },
        )
}

private fun truckProblem(values: DeliverValues): UiText? {
    values.trucks.forEach { truck ->
        if (truck.number.isBlank()) return uiText(R.string.error_truck_number_required)
        truck.sources.forEach { source ->
            if (source.warehouseId == null) return uiText(R.string.error_choose_warehouse)
            val weightError = Validators.positiveWeight(source.munn, source.kg)
            if (weightError != null) return weightError
        }
    }
    return null
}

/** Each warehouse is checked against everything this delivery takes out of it across all trucks. */
private fun stockProblem(values: DeliverValues, summary: LedgerSummary): UiText? {
    val needed = HashMap<String, Long>()
    values.trucks.forEach { truck ->
        truck.sources.forEach { source ->
            val id = source.warehouseId ?: return@forEach
            val weight = Inputs.weight(source.munn, source.kg) ?: return@forEach
            needed[id] = (needed[id] ?: 0L) + weight.kg
        }
    }
    needed.forEach { (warehouseId, kg) ->
        if (StockGuard.shortage(summary.stock, warehouseId, Weight(kg)).isPositive) {
            val available = summary.stock.weightIn(warehouseId)
            val name = summary.ledger.warehouse(warehouseId)?.name.orEmpty()
            return uiText(R.string.error_insufficient_stock_in, name, available.wholeMunn, available.remainderKg)
        }
    }
    return null
}

internal fun validateDeliver(values: DeliverValues, today: Long, summary: LedgerSummary?): Map<DeliverField, UiText> {
    val rate = Inputs.rupees(values.rate)
    val total = if (rate != null) Pricing.amountFor(values.totalWeight, rate) else null
    val paid = Inputs.rupees(values.paidNow)
    val trucksError = truckProblem(values) ?: summary?.let { stockProblem(values, it) }
    return Validators.collect(
        DeliverField.DATE to if (values.epochDay > today) uiText(R.string.error_date_future) else null,
        DeliverField.RECEIVER to if (values.receiverId == null) uiText(R.string.error_choose_person) else null,
        DeliverField.RATE to Validators.positiveNumber(values.rate),
        DeliverField.TRUCKS to trucksError,
        DeliverField.LOADING_RATE to if (values.loaderId != null) Validators.positiveNumber(values.loadingRate) else null,
        DeliverField.PAID to (
            Validators.optionalNumber(values.paidNow)
                ?: if (paid != null && total != null && paid > total) uiText(R.string.error_paid_exceeds_total) else null
            ),
    )
}

internal fun DeliverValues.toEntry(context: EntryContext, invoiceNumber: Int, verifyCode: String): Entry {
    val loads = trucks.map { truck ->
        TruckLoad(
            truckNumber = truck.number.trim(),
            driver = truck.driver.trim(),
            sources = truck.sources.map { source ->
                LoadSource(requireNotNull(source.warehouseId), requireNotNull(Inputs.weight(source.munn, source.kg)))
            },
        )
    }
    val weight = Weight(loads.sumOf { it.weight.kg })
    val ratePerMunn = requireNotNull(Inputs.rupees(rate))
    val loading = loaderId?.let { id ->
        val loadingRatePerMunn = requireNotNull(Inputs.rupees(loadingRate))
        LaborCharge(id, loadingRatePerMunn, Pricing.amountFor(weight, loadingRatePerMunn))
    }
    return Entry(
        id = context.id,
        epochDay = epochDay,
        createdAt = context.createdAt,
        note = note.trim(),
        slipIds = context.slipIds,
        voidedAt = null,
        body = EntryBody.Delivery(
            receiverId = requireNotNull(receiverId),
            trucks = loads,
            ratePerMunn = ratePerMunn,
            total = Pricing.amountFor(weight, ratePerMunn),
            paidNow = Inputs.rupees(paidNow) ?: Money.ZERO,
            paidMethod = method,
            loading = loading,
            invoiceNumber = invoiceNumber,
            verifyCode = verifyCode,
        ),
    )
}

class DeliverViewModel(container: AppContainer) : EntryFormViewModel<DeliverValues, DeliverField>(
    container,
    DeliverValues(epochDay = container.clock.todayEpochDay()),
) {
    override fun validateValues(values: DeliverValues, summary: LedgerSummary?) =
        validateDeliver(values, today, summary)

    override fun buildEntry(values: DeliverValues, context: EntryContext, summary: LedgerSummary): Entry {
        val number = Invoicing.nextNumber(summary.ledger.entries)
        val code = Invoicing.newVerifyCode(number) { bound -> random.nextInt(bound) }
        return values.toEntry(context, number, code)
    }

    override fun publishedInvoice(entry: Entry, values: DeliverValues, summary: LedgerSummary): PublishedInvoice {
        val delivery = entry.body as EntryBody.Delivery
        val profile = summary.ledger.profile
        return PublishedInvoice(
            code = delivery.verifyCode,
            invoiceNumber = delivery.invoiceNumber,
            businessName = profile?.businessName.orEmpty(),
            businessCity = profile?.city.orEmpty(),
            receiverName = summary.ledger.person(delivery.receiverId)?.name.orEmpty(),
            weightKg = delivery.weight.kg,
            trucks = delivery.trucks.map { it.truckNumber }.filter { it.isNotBlank() }.joinToString(", "),
            totalPaisa = delivery.total.paisa,
            paidPaisa = delivery.paidNow.paisa,
            issuedEpochDay = entry.epochDay,
            isVoided = false,
        )
    }
}

@Composable
fun DeliverScreen(nav: AppNavigator) {
    val viewModel = appViewModel { app, _ -> DeliverViewModel(app) }
    val formats = rememberFormats()
    EntryFormScaffold(
        title = stringResource(R.string.entry_deliver),
        viewModel = viewModel,
        saveText = stringResource(R.string.deliver_save),
        onBack = nav::back,
        onSaved = { entry -> nav.replaceWithInvoice(entry.id) },
    ) { summary, state ->
        val values = state.values
        EntryCommonFields(
            epochDay = values.epochDay,
            today = viewModel.today,
            note = values.note,
            onDateChange = { day -> viewModel.form.update { it.copy(epochDay = day) } },
            onNoteChange = { text -> viewModel.form.update { it.copy(note = text) } },
            dateError = state.error(DeliverField.DATE),
        )
        YardSelectField(
            label = stringResource(R.string.kind_receiver),
            placeholder = stringResource(R.string.field_choose),
            options = personOptions(summary, PersonKind.RECEIVER),
            selectedId = values.receiverId,
            onSelect = { id -> viewModel.form.update { it.copy(receiverId = id) } },
            errorMessage = state.error(DeliverField.RECEIVER),
            emptyText = stringResource(R.string.people_none_receiver),
            addNewText = stringResource(R.string.person_add, stringResource(R.string.kind_receiver)),
            onAddNew = { nav.addPerson(PersonKind.RECEIVER.name) },
        )
        YardMoneyField(
            label = stringResource(R.string.deliver_sale_rate),
            value = values.rate,
            onValueChange = { text -> viewModel.form.update { it.copy(rate = text) } },
            errorMessage = state.error(DeliverField.RATE),
        )

        YardSectionLabel(text = stringResource(R.string.deliver_trucks))
        val warehouses = warehouseOptions(summary)
        values.trucks.forEachIndexed { index, truck ->
            YardSurfaceCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
                ) {
                    Text(
                        text = stringResource(R.string.deliver_truck_n, index + 1),
                        style = YardTypeScale.bodySemibold,
                        color = YardColors.Ink,
                        modifier = Modifier.weight(1f),
                    )
                    if (values.trucks.size > 1) {
                        YardSecondaryButton(
                            text = stringResource(R.string.action_remove),
                            onClick = { viewModel.form.update { it.removeTruck(truck.key) } },
                            modifier = Modifier.weight(1f),
                            leadingIcon = YardIcon.TRASH,
                        )
                    }
                }
                YardTextField(
                    label = stringResource(R.string.field_truck_number),
                    value = truck.number,
                    onValueChange = { text ->
                        viewModel.form.update { it.updateTruck(truck.key) { current -> current.copy(number = text) } }
                    },
                )
                YardTextField(
                    label = stringResource(R.string.field_driver),
                    value = truck.driver,
                    onValueChange = { text ->
                        viewModel.form.update { it.updateTruck(truck.key) { current -> current.copy(driver = text) } }
                    },
                    placeholder = stringResource(R.string.field_optional),
                )
                truck.sources.forEach { source ->
                    YardSelectField(
                        label = stringResource(R.string.deliver_loaded_from),
                        placeholder = stringResource(R.string.field_choose),
                        options = warehouses,
                        selectedId = source.warehouseId,
                        onSelect = { id ->
                            viewModel.form.update {
                                it.updateSource(truck.key, source.key) { current -> current.copy(warehouseId = id) }
                            }
                        },
                        emptyText = stringResource(R.string.warehouse_none),
                    )
                    YardWeightFields(
                        munn = source.munn,
                        kg = source.kg,
                        onMunnChange = { text ->
                            viewModel.form.update {
                                it.updateSource(truck.key, source.key) { current -> current.copy(munn = text) }
                            }
                        },
                        onKgChange = { text ->
                            viewModel.form.update {
                                it.updateSource(truck.key, source.key) { current -> current.copy(kg = text) }
                            }
                        },
                    )
                    if (truck.sources.size > 1) {
                        YardSecondaryButton(
                            text = stringResource(R.string.deliver_remove_source),
                            onClick = { viewModel.form.update { it.removeSource(truck.key, source.key) } },
                            leadingIcon = YardIcon.CLOSE,
                        )
                    }
                }
                if (summary.ledger.activeWarehouses.size > 1) {
                    YardSecondaryButton(
                        text = stringResource(R.string.deliver_add_source),
                        onClick = { viewModel.form.update { it.addSource(truck.key) } },
                        leadingIcon = YardIcon.PLUS,
                    )
                }
            }
        }
        val trucksError = state.error(DeliverField.TRUCKS)
        if (trucksError != null) {
            Text(text = trucksError, style = YardTypeScale.notice, color = YardColors.DestructiveContent)
        }
        YardSecondaryButton(
            text = stringResource(R.string.deliver_add_truck),
            onClick = { viewModel.form.update { it.addTruck() } },
            leadingIcon = YardIcon.TRUCK,
        )

        YardSelectField(
            label = stringResource(R.string.deliver_loader),
            placeholder = stringResource(R.string.deliver_no_loader),
            options = listOf(PickerOption(NO_LOADER_ID, stringResource(R.string.deliver_no_loader))) +
                personOptions(summary, PersonKind.LABORER),
            selectedId = values.loaderId ?: NO_LOADER_ID,
            onSelect = { id ->
                viewModel.form.update { it.copy(loaderId = id.takeUnless { chosen -> chosen == NO_LOADER_ID }) }
            },
            addNewText = stringResource(R.string.person_add, stringResource(R.string.kind_laborer)),
            onAddNew = { nav.addPerson(PersonKind.LABORER.name) },
        )
        if (values.loaderId != null) {
            YardMoneyField(
                label = stringResource(R.string.field_loading_rate),
                value = values.loadingRate,
                onValueChange = { text -> viewModel.form.update { it.copy(loadingRate = text) } },
                errorMessage = state.error(DeliverField.LOADING_RATE),
            )
        }

        YardMoneyField(
            label = stringResource(R.string.deliver_paid_now),
            value = values.paidNow,
            onValueChange = { text -> viewModel.form.update { it.copy(paidNow = text) } },
            errorMessage = state.error(DeliverField.PAID),
        )
        YardPaymentMethodRow(selected = values.method, onSelect = { method -> viewModel.form.update { it.copy(method = method) } })

        val weight = values.totalWeight
        val rate = Inputs.rupees(values.rate)
        if (weight.isPositive && rate != null && rate.isPositive) {
            val total = Pricing.amountFor(weight, rate)
            val paid = Inputs.rupees(values.paidNow) ?: Money.ZERO
            YardSurfaceCard {
                Text(
                    text = stringResource(R.string.deliver_summary_weight, formats.weight(weight)),
                    style = YardTypeScale.body,
                    color = YardColors.Ink,
                )
                Text(
                    text = stringResource(R.string.deliver_summary_total, formats.money(total)),
                    style = YardTypeScale.bodySemibold,
                    color = YardColors.Ink,
                )
                Text(
                    text = stringResource(R.string.deliver_summary_due, formats.money((total - paid).coerceAtLeastZero())),
                    style = YardTypeScale.small,
                    color = YardColors.Muted,
                )
            }
        }
        if (summary.ledger.peopleOf(PersonKind.RECEIVER).isEmpty()) {
            YardWarningNotice(text = stringResource(R.string.people_none_receiver))
        }
    }
}

private const val NO_LOADER_ID = "none"
