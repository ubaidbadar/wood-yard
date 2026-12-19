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
import pk.woodyard.domain.model.ExpenseCategory
import pk.woodyard.domain.model.PaymentMethod
import pk.woodyard.domain.rules.Inputs
import pk.woodyard.ui.common.PickerOption
import pk.woodyard.ui.common.YardExpenseCategoryRow
import pk.woodyard.ui.common.YardMoneyField
import pk.woodyard.ui.common.YardPaymentMethodRow
import pk.woodyard.ui.common.YardSelectField
import pk.woodyard.ui.common.error
import pk.woodyard.ui.common.warehouseOptions
import pk.woodyard.ui.components.YardTextField
import pk.woodyard.ui.nav.AppNavigator

enum class ExpenseField { DATE, AMOUNT }

data class ExpenseValues(
    val epochDay: Long,
    val category: ExpenseCategory = ExpenseCategory.TRUCK_RENT,
    val amount: String = "",
    val warehouseId: String? = null,
    val paidTo: String = "",
    val method: PaymentMethod = PaymentMethod.CASH,
    val note: String = "",
)

internal fun validateExpense(values: ExpenseValues, today: Long): Map<ExpenseField, UiText> = Validators.collect(
    ExpenseField.DATE to if (values.epochDay > today) uiText(R.string.error_date_future) else null,
    ExpenseField.AMOUNT to Validators.positiveNumber(values.amount),
)

internal fun ExpenseValues.toEntry(context: EntryContext): Entry = Entry(
    id = context.id,
    epochDay = epochDay,
    createdAt = context.createdAt,
    note = note.trim(),
    slipIds = context.slipIds,
    voidedAt = null,
    body = EntryBody.Expense(
        category = category,
        amount = requireNotNull(Inputs.rupees(amount)),
        warehouseId = warehouseId,
        paidTo = paidTo.trim(),
        method = method,
    ),
)

class ExpenseViewModel(container: AppContainer) : EntryFormViewModel<ExpenseValues, ExpenseField>(
    container,
    ExpenseValues(epochDay = container.clock.todayEpochDay()),
) {
    override fun validateValues(values: ExpenseValues, summary: LedgerSummary?) = validateExpense(values, today)

    override fun buildEntry(values: ExpenseValues, context: EntryContext, summary: LedgerSummary): Entry =
        values.toEntry(context)
}

@Composable
fun ExpenseScreen(nav: AppNavigator) {
    val viewModel = appViewModel { app, _ -> ExpenseViewModel(app) }
    EntryFormScaffold(
        title = stringResource(R.string.entry_expense),
        viewModel = viewModel,
        saveText = stringResource(R.string.expense_save),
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
            dateError = state.error(ExpenseField.DATE),
        )
        YardExpenseCategoryRow(selected = values.category, onSelect = { category -> viewModel.form.update { it.copy(category = category) } })
        YardMoneyField(
            label = stringResource(R.string.field_amount),
            value = values.amount,
            onValueChange = { text -> viewModel.form.update { it.copy(amount = text) } },
            errorMessage = state.error(ExpenseField.AMOUNT),
            large = true,
        )
        YardTextField(
            label = stringResource(R.string.expense_paid_to),
            value = values.paidTo,
            onValueChange = { text -> viewModel.form.update { it.copy(paidTo = text) } },
            placeholder = stringResource(R.string.field_optional),
        )
        YardSelectField(
            label = stringResource(R.string.expense_for_warehouse),
            placeholder = stringResource(R.string.expense_whole_business),
            options = listOf(PickerOption(WHOLE_BUSINESS_ID, stringResource(R.string.expense_whole_business))) +
                warehouseOptions(summary),
            selectedId = values.warehouseId ?: WHOLE_BUSINESS_ID,
            onSelect = { id ->
                viewModel.form.update { it.copy(warehouseId = id.takeUnless { chosen -> chosen == WHOLE_BUSINESS_ID }) }
            },
        )
        YardPaymentMethodRow(selected = values.method, onSelect = { method -> viewModel.form.update { it.copy(method = method) } })
    }
}

private const val WHOLE_BUSINESS_ID = "all"
