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
import pk.woodyard.domain.model.Entry
import pk.woodyard.domain.model.EntryBody
import pk.woodyard.domain.model.LaborCharge
import pk.woodyard.domain.model.PersonKind
import pk.woodyard.domain.model.Pricing
import pk.woodyard.domain.rules.Inputs
import pk.woodyard.ui.common.AutoSelectOnlyWarehouse
import pk.woodyard.ui.common.FieldHint
import pk.woodyard.ui.common.YardMoneyField
import pk.woodyard.ui.common.YardSelectField
import pk.woodyard.ui.common.YardWeightFields
import pk.woodyard.ui.common.error
import pk.woodyard.ui.common.personOptions
import pk.woodyard.ui.common.rememberFormats
import pk.woodyard.ui.common.warehouseOptions
import pk.woodyard.ui.nav.AppNavigator

enum class CollectField { DATE, WAREHOUSE, SOURCE, LABORER, WEIGHT, RATE }

data class CollectValues(
    val epochDay: Long,
    val warehouseId: String? = null,
    val sourceId: String? = null,
    val laborerId: String? = null,
    val munn: String = "",
    val kg: String = "",
    val rate: String = "",
    val note: String = "",
)

internal fun validateCollect(values: CollectValues, today: Long): Map<CollectField, UiText> = Validators.collect(
    CollectField.DATE to if (values.epochDay > today) uiText(R.string.error_date_future) else null,
    CollectField.WAREHOUSE to if (values.warehouseId == null) uiText(R.string.error_choose_warehouse) else null,
    CollectField.SOURCE to if (values.sourceId == null) uiText(R.string.error_choose_person) else null,
    CollectField.LABORER to if (values.laborerId == null) uiText(R.string.error_choose_person) else null,
    CollectField.WEIGHT to Validators.positiveWeight(values.munn, values.kg),
    CollectField.RATE to Validators.positiveNumber(values.rate),
)

internal fun CollectValues.toEntry(context: EntryContext): Entry {
    val weight = requireNotNull(Inputs.weight(munn, kg))
    val ratePerMunn = requireNotNull(Inputs.rupees(rate))
    return Entry(
        id = context.id,
        epochDay = epochDay,
        createdAt = context.createdAt,
        note = note.trim(),
        slipIds = context.slipIds,
        voidedAt = null,
        body = EntryBody.Collection(
            warehouseId = requireNotNull(warehouseId),
            sourceId = requireNotNull(sourceId),
            weight = weight,
            charge = LaborCharge(requireNotNull(laborerId), ratePerMunn, Pricing.amountFor(weight, ratePerMunn)),
        ),
    )
}

class CollectViewModel(container: AppContainer) : EntryFormViewModel<CollectValues, CollectField>(
    container,
    CollectValues(epochDay = container.clock.todayEpochDay()),
) {
    override fun validateValues(values: CollectValues, summary: LedgerSummary?) = validateCollect(values, today)

    override fun buildEntry(values: CollectValues, context: EntryContext, summary: LedgerSummary): Entry =
        values.toEntry(context)
}

@Composable
fun CollectScreen(nav: AppNavigator) {
    val viewModel = appViewModel { app, _ -> CollectViewModel(app) }
    val formats = rememberFormats()
    EntryFormScaffold(
        title = stringResource(R.string.entry_collect),
        viewModel = viewModel,
        saveText = stringResource(R.string.collect_save),
        onBack = nav::back,
        onSaved = { nav.finish() },
    ) { summary, state ->
        val values = state.values
        AutoSelectOnlyWarehouse(summary, values.warehouseId) { id -> viewModel.form.update { it.copy(warehouseId = id) } }
        FieldHint(stringResource(R.string.collect_hint))
        EntryCommonFields(
            epochDay = values.epochDay,
            today = viewModel.today,
            note = values.note,
            onDateChange = { day -> viewModel.form.update { it.copy(epochDay = day) } },
            onNoteChange = { text -> viewModel.form.update { it.copy(note = text) } },
            dateError = state.error(CollectField.DATE),
        )
        YardSelectField(
            label = stringResource(R.string.field_warehouse),
            placeholder = stringResource(R.string.field_choose),
            options = warehouseOptions(summary),
            selectedId = values.warehouseId,
            onSelect = { id -> viewModel.form.update { it.copy(warehouseId = id) } },
            errorMessage = state.error(CollectField.WAREHOUSE),
            emptyText = stringResource(R.string.warehouse_none),
            addNewText = stringResource(R.string.warehouse_add),
            onAddNew = nav::addWarehouse,
        )
        YardSelectField(
            label = stringResource(R.string.collect_from),
            placeholder = stringResource(R.string.field_choose),
            options = personOptions(summary, PersonKind.ARRI),
            selectedId = values.sourceId,
            onSelect = { id -> viewModel.form.update { it.copy(sourceId = id) } },
            errorMessage = state.error(CollectField.SOURCE),
            emptyText = stringResource(R.string.people_none_arri),
            addNewText = stringResource(R.string.person_add, stringResource(R.string.kind_arri)),
            onAddNew = { nav.addPerson(PersonKind.ARRI.name) },
        )
        YardSelectField(
            label = stringResource(R.string.kind_laborer),
            placeholder = stringResource(R.string.field_choose),
            options = personOptions(summary, PersonKind.LABORER),
            selectedId = values.laborerId,
            onSelect = { id ->
                viewModel.form.update { current ->
                    // Suggest the laborer's usual rate the first time they are chosen.
                    val usual = summary.ledger.person(id)?.ratePerMunn
                    if (current.rate.isBlank() && usual != null) {
                        current.copy(laborerId = id, rate = usual.rupees.toString())
                    } else {
                        current.copy(laborerId = id)
                    }
                }
            },
            errorMessage = state.error(CollectField.LABORER),
            emptyText = stringResource(R.string.people_none_laborer),
            addNewText = stringResource(R.string.person_add, stringResource(R.string.kind_laborer)),
            onAddNew = { nav.addPerson(PersonKind.LABORER.name) },
        )
        YardWeightFields(
            munn = values.munn,
            kg = values.kg,
            onMunnChange = { text -> viewModel.form.update { it.copy(munn = text) } },
            onKgChange = { text -> viewModel.form.update { it.copy(kg = text) } },
            errorMessage = state.error(CollectField.WEIGHT),
        )
        YardMoneyField(
            label = stringResource(R.string.field_laborer_rate),
            value = values.rate,
            onValueChange = { text -> viewModel.form.update { it.copy(rate = text) } },
            errorMessage = state.error(CollectField.RATE),
        )
        val weight = Inputs.weight(values.munn, values.kg)
        val rate = Inputs.rupees(values.rate)
        if (weight != null && rate != null && weight.isPositive && rate.isPositive) {
            FieldHint(stringResource(R.string.collect_laborer_earns, formats.money(Pricing.amountFor(weight, rate))))
        }
    }
}
