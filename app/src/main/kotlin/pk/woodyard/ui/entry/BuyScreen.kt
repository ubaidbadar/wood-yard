package pk.woodyard.ui.entry

import androidx.compose.material3.Text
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
import pk.woodyard.ui.common.PickerOption
import pk.woodyard.ui.common.YardMoneyField
import pk.woodyard.ui.common.YardSelectField
import pk.woodyard.ui.common.YardWeightFields
import pk.woodyard.ui.common.error
import pk.woodyard.ui.common.personOptions
import pk.woodyard.ui.common.rememberFormats
import pk.woodyard.ui.common.warehouseOptions
import pk.woodyard.ui.components.YardSurfaceCard
import pk.woodyard.ui.components.YardWarningNotice
import pk.woodyard.ui.nav.AppNavigator
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardTypeScale

enum class BuyField { DATE, WAREHOUSE, ARRI, WEIGHT, RATE, CARRIER_RATE }

data class BuyValues(
    val epochDay: Long,
    val warehouseId: String? = null,
    val arriId: String? = null,
    val munn: String = "",
    val kg: String = "",
    val rate: String = "",
    val carrierId: String? = null,
    val carrierRate: String = "",
    val note: String = "",
)

internal fun validateBuy(values: BuyValues, today: Long): Map<BuyField, UiText> = Validators.collect(
    BuyField.DATE to if (values.epochDay > today) uiText(R.string.error_date_future) else null,
    BuyField.WAREHOUSE to if (values.warehouseId == null) uiText(R.string.error_choose_warehouse) else null,
    BuyField.ARRI to if (values.arriId == null) uiText(R.string.error_choose_person) else null,
    BuyField.WEIGHT to Validators.positiveWeight(values.munn, values.kg),
    BuyField.RATE to Validators.positiveNumber(values.rate),
    BuyField.CARRIER_RATE to if (values.carrierId != null) Validators.positiveNumber(values.carrierRate) else null,
)

/** Turns validated form text into the ledger entry. */
internal fun BuyValues.toEntry(context: EntryContext): Entry {
    val weight = requireNotNull(Inputs.weight(munn, kg))
    val ratePerMunn = requireNotNull(Inputs.rupees(rate))
    val carrier = carrierId?.let { id ->
        val carrierRatePerMunn = requireNotNull(Inputs.rupees(carrierRate))
        LaborCharge(id, carrierRatePerMunn, Pricing.amountFor(weight, carrierRatePerMunn))
    }
    return Entry(
        id = context.id,
        epochDay = epochDay,
        createdAt = context.createdAt,
        note = note.trim(),
        slipIds = context.slipIds,
        voidedAt = null,
        body = EntryBody.Purchase(
            warehouseId = requireNotNull(warehouseId),
            arriId = requireNotNull(arriId),
            weight = weight,
            ratePerMunn = ratePerMunn,
            total = Pricing.amountFor(weight, ratePerMunn),
            carrier = carrier,
        ),
    )
}

class BuyViewModel(container: AppContainer) : EntryFormViewModel<BuyValues, BuyField>(
    container,
    BuyValues(epochDay = container.clock.todayEpochDay()),
) {
    override fun validateValues(values: BuyValues, summary: LedgerSummary?) =
        validateBuy(values, clock.todayEpochDay())

    override fun buildEntry(values: BuyValues, context: EntryContext, summary: LedgerSummary): Entry =
        values.toEntry(context)
}

@Composable
fun BuyScreen(nav: AppNavigator) {
    val viewModel = appViewModel { app, _ -> BuyViewModel(app) }
    val formats = rememberFormats()
    EntryFormScaffold(
        title = stringResource(R.string.entry_buy),
        viewModel = viewModel,
        saveText = stringResource(R.string.buy_save),
        onBack = nav::back,
        onSaved = { nav.finish() },
    ) { summary, state ->
        val values = state.values
        AutoSelectOnlyWarehouse(summary, values.warehouseId) { id -> viewModel.form.update { it.copy(warehouseId = id) } }

        EntryCommonFields(
            epochDay = values.epochDay,
            today = viewModel.today,
            note = values.note,
            onDateChange = { day -> viewModel.form.update { it.copy(epochDay = day) } },
            onNoteChange = { text -> viewModel.form.update { it.copy(note = text) } },
            dateError = state.error(BuyField.DATE),
        )
        YardSelectField(
            label = stringResource(R.string.field_warehouse),
            placeholder = stringResource(R.string.field_choose),
            options = warehouseOptions(summary),
            selectedId = values.warehouseId,
            onSelect = { id -> viewModel.form.update { it.copy(warehouseId = id) } },
            errorMessage = state.error(BuyField.WAREHOUSE),
            emptyText = stringResource(R.string.warehouse_none),
            addNewText = stringResource(R.string.warehouse_add),
            onAddNew = nav::addWarehouse,
        )
        YardSelectField(
            label = stringResource(R.string.kind_arri),
            placeholder = stringResource(R.string.field_choose),
            options = personOptions(summary, PersonKind.ARRI),
            selectedId = values.arriId,
            onSelect = { id -> viewModel.form.update { it.copy(arriId = id) } },
            errorMessage = state.error(BuyField.ARRI),
            emptyText = stringResource(R.string.people_none_arri),
            addNewText = stringResource(R.string.person_add, stringResource(R.string.kind_arri)),
            onAddNew = { nav.addPerson(PersonKind.ARRI.name) },
        )
        YardWeightFields(
            munn = values.munn,
            kg = values.kg,
            onMunnChange = { text -> viewModel.form.update { it.copy(munn = text) } },
            onKgChange = { text -> viewModel.form.update { it.copy(kg = text) } },
            errorMessage = state.error(BuyField.WEIGHT),
        )
        YardMoneyField(
            label = stringResource(R.string.field_rate_per_munn),
            value = values.rate,
            onValueChange = { text -> viewModel.form.update { it.copy(rate = text) } },
            errorMessage = state.error(BuyField.RATE),
        )
        YardSelectField(
            label = stringResource(R.string.buy_carrier),
            placeholder = stringResource(R.string.buy_no_carrier),
            options = listOf(PickerOption(NO_CARRIER_ID, stringResource(R.string.buy_no_carrier))) +
                personOptions(summary, PersonKind.LABORER),
            selectedId = values.carrierId ?: NO_CARRIER_ID,
            onSelect = { id ->
                viewModel.form.update { it.copy(carrierId = id.takeUnless { chosen -> chosen == NO_CARRIER_ID }) }
            },
            addNewText = stringResource(R.string.person_add, stringResource(R.string.kind_laborer)),
            onAddNew = { nav.addPerson(PersonKind.LABORER.name) },
        )
        if (values.carrierId != null) {
            YardMoneyField(
                label = stringResource(R.string.field_carrier_rate),
                value = values.carrierRate,
                onValueChange = { text -> viewModel.form.update { it.copy(carrierRate = text) } },
                errorMessage = state.error(BuyField.CARRIER_RATE),
            )
        }

        val weight = Inputs.weight(values.munn, values.kg)
        val rate = Inputs.rupees(values.rate)
        if (weight != null && rate != null && weight.isPositive && rate.isPositive) {
            val total = Pricing.amountFor(weight, rate)
            YardSurfaceCard {
                Text(
                    text = stringResource(R.string.buy_total, formats.money(total)),
                    style = YardTypeScale.bodySemibold,
                    color = YardColors.Ink,
                )
                val arriId = values.arriId
                if (arriId != null) {
                    val advance = summary.balances.arri(arriId).balance
                    val after = advance - total
                    Text(
                        text = stringResource(R.string.buy_advance_after, formats.money(advance), formats.money(after)),
                        style = YardTypeScale.small,
                        color = YardColors.Muted,
                    )
                    if (after.isNegative) {
                        YardWarningNotice(text = stringResource(R.string.buy_advance_short, formats.money(-after)))
                    }
                }
            }
        }
    }
}

private const val NO_CARRIER_ID = "none"
