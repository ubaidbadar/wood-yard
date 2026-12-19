package pk.woodyard.ui.entry

import androidx.compose.runtime.Composable
import androidx.lifecycle.SavedStateHandle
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
import pk.woodyard.domain.model.PaymentMethod
import pk.woodyard.domain.model.PersonKind
import pk.woodyard.domain.rules.Inputs
import pk.woodyard.ui.common.FieldHint
import pk.woodyard.ui.common.YardMoneyField
import pk.woodyard.ui.common.YardPaymentMethodRow
import pk.woodyard.ui.common.YardSelectField
import pk.woodyard.ui.common.error
import pk.woodyard.ui.common.personOptions
import pk.woodyard.ui.common.rememberFormats
import pk.woodyard.ui.nav.AppNavigator
import pk.woodyard.ui.nav.Routes

enum class AdvanceField { DATE, ARRI, AMOUNT }

data class AdvanceValues(
    val epochDay: Long,
    val arriId: String? = null,
    val amount: String = "",
    val method: PaymentMethod = PaymentMethod.CASH,
    val note: String = "",
)

internal fun validateAdvance(values: AdvanceValues, today: Long): Map<AdvanceField, UiText> = Validators.collect(
    AdvanceField.DATE to if (values.epochDay > today) uiText(R.string.error_date_future) else null,
    AdvanceField.ARRI to if (values.arriId == null) uiText(R.string.error_choose_person) else null,
    AdvanceField.AMOUNT to Validators.positiveNumber(values.amount),
)

internal fun AdvanceValues.toEntry(context: EntryContext): Entry = Entry(
    id = context.id,
    epochDay = epochDay,
    createdAt = context.createdAt,
    note = note.trim(),
    slipIds = context.slipIds,
    voidedAt = null,
    body = EntryBody.Advance(
        arriId = requireNotNull(arriId),
        amount = requireNotNull(Inputs.rupees(amount)),
        method = method,
    ),
)

class AdvanceViewModel(container: AppContainer, handle: SavedStateHandle) :
    EntryFormViewModel<AdvanceValues, AdvanceField>(
        container,
        AdvanceValues(
            epochDay = container.clock.todayEpochDay(),
            arriId = handle.get<String>(Routes.ARG_PERSON_ID),
        ),
    ) {
    override fun validateValues(values: AdvanceValues, summary: LedgerSummary?) = validateAdvance(values, today)

    override fun buildEntry(values: AdvanceValues, context: EntryContext, summary: LedgerSummary): Entry =
        values.toEntry(context)
}

@Composable
fun AdvanceScreen(nav: AppNavigator) {
    val viewModel = appViewModel { app, handle -> AdvanceViewModel(app, handle) }
    val formats = rememberFormats()
    EntryFormScaffold(
        title = stringResource(R.string.entry_advance),
        viewModel = viewModel,
        saveText = stringResource(R.string.advance_save),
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
            dateError = state.error(AdvanceField.DATE),
        )
        YardSelectField(
            label = stringResource(R.string.kind_arri),
            placeholder = stringResource(R.string.field_choose),
            options = personOptions(summary, PersonKind.ARRI),
            selectedId = values.arriId,
            onSelect = { id -> viewModel.form.update { it.copy(arriId = id) } },
            errorMessage = state.error(AdvanceField.ARRI),
            emptyText = stringResource(R.string.people_none_arri),
            addNewText = stringResource(R.string.person_add, stringResource(R.string.kind_arri)),
            onAddNew = { nav.addPerson(PersonKind.ARRI.name) },
        )
        YardMoneyField(
            label = stringResource(R.string.field_amount),
            value = values.amount,
            onValueChange = { text -> viewModel.form.update { it.copy(amount = text) } },
            errorMessage = state.error(AdvanceField.AMOUNT),
            large = true,
        )
        YardPaymentMethodRow(selected = values.method, onSelect = { method -> viewModel.form.update { it.copy(method = method) } })
        val arriId = values.arriId
        val amount = Inputs.rupees(values.amount)
        if (arriId != null && amount != null && amount.isPositive) {
            val before = summary.balances.arri(arriId).balance
            FieldHint(stringResource(R.string.advance_balance_after, formats.money(before), formats.money(before + amount)))
        }
    }
}
