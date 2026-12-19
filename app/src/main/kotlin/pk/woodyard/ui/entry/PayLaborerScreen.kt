package pk.woodyard.ui.entry

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.SavedStateHandle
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
import pk.woodyard.ui.components.YardWarningNotice
import pk.woodyard.ui.nav.AppNavigator
import pk.woodyard.ui.nav.Routes

enum class PayLaborerField { DATE, LABORER, AMOUNT }

data class PayLaborerValues(
    val epochDay: Long,
    val laborerId: String? = null,
    val amount: String = "",
    val method: PaymentMethod = PaymentMethod.CASH,
    val note: String = "",
)

internal fun validatePayLaborer(values: PayLaborerValues, today: Long): Map<PayLaborerField, UiText> =
    Validators.collect(
        PayLaborerField.DATE to if (values.epochDay > today) uiText(R.string.error_date_future) else null,
        PayLaborerField.LABORER to if (values.laborerId == null) uiText(R.string.error_choose_person) else null,
        PayLaborerField.AMOUNT to Validators.positiveNumber(values.amount),
    )

internal fun PayLaborerValues.toEntry(context: EntryContext): Entry = Entry(
    id = context.id,
    epochDay = epochDay,
    createdAt = context.createdAt,
    note = note.trim(),
    slipIds = context.slipIds,
    voidedAt = null,
    body = EntryBody.LaborPayment(
        laborerId = requireNotNull(laborerId),
        amount = requireNotNull(Inputs.rupees(amount)),
        method = method,
    ),
)

class PayLaborerViewModel(container: AppContainer, handle: SavedStateHandle) :
    EntryFormViewModel<PayLaborerValues, PayLaborerField>(
        container,
        PayLaborerValues(
            epochDay = container.clock.todayEpochDay(),
            laborerId = handle.get<String>(Routes.ARG_PERSON_ID),
        ),
    ) {
    override fun validateValues(values: PayLaborerValues, summary: LedgerSummary?) = validatePayLaborer(values, today)

    override fun buildEntry(values: PayLaborerValues, context: EntryContext, summary: LedgerSummary): Entry =
        values.toEntry(context)
}

@Composable
fun PayLaborerScreen(nav: AppNavigator) {
    val viewModel = appViewModel { app, handle -> PayLaborerViewModel(app, handle) }
    val formats = rememberFormats()
    EntryFormScaffold(
        title = stringResource(R.string.entry_pay_laborer),
        viewModel = viewModel,
        saveText = stringResource(R.string.pay_save),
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
            dateError = state.error(PayLaborerField.DATE),
        )
        YardSelectField(
            label = stringResource(R.string.kind_laborer),
            placeholder = stringResource(R.string.field_choose),
            options = personOptions(summary, PersonKind.LABORER),
            selectedId = values.laborerId,
            onSelect = { id -> viewModel.form.update { it.copy(laborerId = id) } },
            errorMessage = state.error(PayLaborerField.LABORER),
            emptyText = stringResource(R.string.people_none_laborer),
            addNewText = stringResource(R.string.person_add, stringResource(R.string.kind_laborer)),
            onAddNew = { nav.addPerson(PersonKind.LABORER.name) },
        )
        val laborerId = values.laborerId
        val due = laborerId?.let { summary.balances.laborer(it).due }
        if (due != null) {
            FieldHint(stringResource(R.string.pay_due, formats.money(due.coerceAtLeastZero())))
        }
        YardMoneyField(
            label = stringResource(R.string.field_amount),
            value = values.amount,
            onValueChange = { text -> viewModel.form.update { it.copy(amount = text) } },
            errorMessage = state.error(PayLaborerField.AMOUNT),
            large = true,
        )
        val amount = Inputs.rupees(values.amount)
        if (due != null && amount != null && amount > due.coerceAtLeastZero() && amount.isPositive) {
            YardWarningNotice(text = stringResource(R.string.pay_more_than_due, formats.money(due.coerceAtLeastZero())))
        }
        YardPaymentMethodRow(selected = values.method, onSelect = { method -> viewModel.form.update { it.copy(method = method) } })
    }
}
