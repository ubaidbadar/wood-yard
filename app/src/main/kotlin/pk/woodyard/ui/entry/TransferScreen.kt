package pk.woodyard.ui.entry

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import pk.woodyard.R
import pk.woodyard.app.AppContainer
import pk.woodyard.core.form.Validators
import pk.woodyard.core.text.UiText
import pk.woodyard.core.text.uiText
import pk.woodyard.core.viewmodel.appViewModel
import pk.woodyard.domain.calc.LedgerSummary
import pk.woodyard.domain.calc.StockSnapshot
import pk.woodyard.domain.model.Entry
import pk.woodyard.domain.model.EntryBody
import pk.woodyard.domain.model.Money
import pk.woodyard.domain.model.Weight
import pk.woodyard.domain.rules.Inputs
import pk.woodyard.domain.rules.StockGuard
import pk.woodyard.ui.common.YardMoneyField
import pk.woodyard.ui.common.YardSelectField
import pk.woodyard.ui.common.YardWeightFields
import pk.woodyard.ui.common.error
import pk.woodyard.ui.common.warehouseOptions
import pk.woodyard.ui.components.YardTextField
import pk.woodyard.ui.nav.AppNavigator

enum class TransferField { DATE, FROM, TO, WEIGHT }

data class TransferValues(
    val epochDay: Long,
    val fromId: String? = null,
    val toId: String? = null,
    val munn: String = "",
    val kg: String = "",
    val truckNumber: String = "",
    val driver: String = "",
    val truckRent: String = "",
    val note: String = "",
)

/** The message shown when a warehouse holds less than an entry wants to take out of it. */
internal fun insufficientStock(available: Weight): UiText =
    uiText(R.string.error_insufficient_stock, available.wholeMunn, available.remainderKg)

internal fun validateTransfer(values: TransferValues, today: Long, stock: StockSnapshot?): Map<TransferField, UiText> {
    val weightError = Validators.positiveWeight(values.munn, values.kg)
    val weight = Inputs.weight(values.munn, values.kg)
    val stockError = if (weightError == null && weight != null && values.fromId != null && stock != null) {
        if (StockGuard.shortage(stock, values.fromId, weight).isPositive) insufficientStock(stock.weightIn(values.fromId)) else null
    } else {
        null
    }
    return Validators.collect(
        TransferField.DATE to if (values.epochDay > today) uiText(R.string.error_date_future) else null,
        TransferField.FROM to if (values.fromId == null) uiText(R.string.error_choose_warehouse) else null,
        TransferField.TO to when {
            values.toId == null -> uiText(R.string.error_choose_warehouse)
            values.toId == values.fromId -> uiText(R.string.error_same_warehouse)
            else -> null
        },
        TransferField.WEIGHT to (weightError ?: stockError),
    )
}

internal fun TransferValues.toEntry(context: EntryContext): Entry = Entry(
    id = context.id,
    epochDay = epochDay,
    createdAt = context.createdAt,
    note = note.trim(),
    slipIds = context.slipIds,
    voidedAt = null,
    body = EntryBody.Transfer(
        fromWarehouseId = requireNotNull(fromId),
        toWarehouseId = requireNotNull(toId),
        weight = requireNotNull(Inputs.weight(munn, kg)),
        truckNumber = truckNumber.trim(),
        driver = driver.trim(),
        truckRent = Inputs.rupees(truckRent) ?: Money.ZERO,
    ),
)

class TransferViewModel(container: AppContainer) : EntryFormViewModel<TransferValues, TransferField>(
    container,
    TransferValues(epochDay = container.clock.todayEpochDay()),
) {
    override fun validateValues(values: TransferValues, summary: LedgerSummary?) =
        validateTransfer(values, today, summary?.stock)

    override fun buildEntry(values: TransferValues, context: EntryContext, summary: LedgerSummary): Entry =
        values.toEntry(context)
}

@Composable
fun TransferScreen(nav: AppNavigator) {
    val viewModel = appViewModel { app, _ -> TransferViewModel(app) }
    EntryFormScaffold(
        title = stringResource(R.string.entry_transfer),
        viewModel = viewModel,
        saveText = stringResource(R.string.transfer_save),
        onBack = nav::back,
        onSaved = { nav.finish() },
    ) { summary, state ->
        val values = state.values
        EntryCommonFields(
            epochDay = values.epochDay,
            today = viewModel.today,
            note = values.note,
            onDateChange = { day -> viewModel.form.update { it.copy(epochDay = day) } },
            onNoteChange = { text -> viewModel.form.update { it.copy(note = text) } },
            dateError = state.error(TransferField.DATE),
        )
        val options = warehouseOptions(summary)
        YardSelectField(
            label = stringResource(R.string.transfer_from),
            placeholder = stringResource(R.string.field_choose),
            options = options,
            selectedId = values.fromId,
            onSelect = { id -> viewModel.form.update { it.copy(fromId = id) } },
            errorMessage = state.error(TransferField.FROM),
            emptyText = stringResource(R.string.warehouse_none),
        )
        YardSelectField(
            label = stringResource(R.string.transfer_to),
            placeholder = stringResource(R.string.field_choose),
            options = options,
            selectedId = values.toId,
            onSelect = { id -> viewModel.form.update { it.copy(toId = id) } },
            errorMessage = state.error(TransferField.TO),
            emptyText = stringResource(R.string.warehouse_none),
            addNewText = stringResource(R.string.warehouse_add),
            onAddNew = nav::addWarehouse,
        )
        YardWeightFields(
            munn = values.munn,
            kg = values.kg,
            onMunnChange = { text -> viewModel.form.update { it.copy(munn = text) } },
            onKgChange = { text -> viewModel.form.update { it.copy(kg = text) } },
            errorMessage = state.error(TransferField.WEIGHT),
        )
        YardTextField(
            label = stringResource(R.string.field_truck_number),
            value = values.truckNumber,
            onValueChange = { text -> viewModel.form.update { it.copy(truckNumber = text) } },
            placeholder = stringResource(R.string.field_optional),
        )
        YardTextField(
            label = stringResource(R.string.field_driver),
            value = values.driver,
            onValueChange = { text -> viewModel.form.update { it.copy(driver = text) } },
            placeholder = stringResource(R.string.field_optional),
        )
        YardMoneyField(
            label = stringResource(R.string.transfer_truck_rent),
            value = values.truckRent,
            onValueChange = { text -> viewModel.form.update { it.copy(truckRent = text) } },
        )
    }
}
