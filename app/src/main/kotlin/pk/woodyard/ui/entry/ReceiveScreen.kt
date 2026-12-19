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
import pk.woodyard.domain.calc.Invoicing
import pk.woodyard.domain.calc.LedgerSummary
import pk.woodyard.domain.model.Entry
import pk.woodyard.domain.model.EntryBody
import pk.woodyard.domain.model.PaymentMethod
import pk.woodyard.domain.model.PersonKind
import pk.woodyard.domain.rules.Inputs
import pk.woodyard.ui.common.FieldHint
import pk.woodyard.ui.common.PickerOption
import pk.woodyard.ui.common.YardMoneyField
import pk.woodyard.ui.common.YardPaymentMethodRow
import pk.woodyard.ui.common.YardSelectField
import pk.woodyard.ui.common.error
import pk.woodyard.ui.common.personOptions
import pk.woodyard.ui.common.rememberFormats
import pk.woodyard.ui.nav.AppNavigator
import pk.woodyard.ui.nav.Routes

enum class ReceiveField { DATE, RECEIVER, AMOUNT }

data class ReceiveValues(
    val epochDay: Long,
    val receiverId: String? = null,
    val deliveryId: String? = null,
    val amount: String = "",
    val method: PaymentMethod = PaymentMethod.CASH,
    val note: String = "",
)

internal fun validateReceive(values: ReceiveValues, today: Long): Map<ReceiveField, UiText> = Validators.collect(
    ReceiveField.DATE to if (values.epochDay > today) uiText(R.string.error_date_future) else null,
    ReceiveField.RECEIVER to if (values.receiverId == null) uiText(R.string.error_choose_person) else null,
    ReceiveField.AMOUNT to Validators.positiveNumber(values.amount),
)

internal fun ReceiveValues.toEntry(context: EntryContext): Entry = Entry(
    id = context.id,
    epochDay = epochDay,
    createdAt = context.createdAt,
    note = note.trim(),
    slipIds = context.slipIds,
    voidedAt = null,
    body = EntryBody.Receipt(
        receiverId = requireNotNull(receiverId),
        amount = requireNotNull(Inputs.rupees(amount)),
        method = method,
        deliveryId = deliveryId,
    ),
)

class ReceiveViewModel(container: AppContainer, handle: SavedStateHandle) :
    EntryFormViewModel<ReceiveValues, ReceiveField>(
        container,
        ReceiveValues(
            epochDay = container.clock.todayEpochDay(),
            receiverId = handle.get<String>(Routes.ARG_PERSON_ID),
            deliveryId = handle.get<String>(Routes.ARG_DELIVERY_ID),
        ),
    ) {
    override fun validateValues(values: ReceiveValues, summary: LedgerSummary?) = validateReceive(values, today)

    override fun buildEntry(values: ReceiveValues, context: EntryContext, summary: LedgerSummary): Entry =
        values.toEntry(context)
}

@Composable
fun ReceiveScreen(nav: AppNavigator) {
    val viewModel = appViewModel { app, handle -> ReceiveViewModel(app, handle) }
    val formats = rememberFormats()
    EntryFormScaffold(
        title = stringResource(R.string.entry_receive_payment),
        viewModel = viewModel,
        saveText = stringResource(R.string.receive_save),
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
            dateError = state.error(ReceiveField.DATE),
        )
        YardSelectField(
            label = stringResource(R.string.kind_receiver),
            placeholder = stringResource(R.string.field_choose),
            options = personOptions(summary, PersonKind.RECEIVER),
            selectedId = values.receiverId,
            onSelect = { id -> viewModel.form.update { it.copy(receiverId = id, deliveryId = null) } },
            errorMessage = state.error(ReceiveField.RECEIVER),
            emptyText = stringResource(R.string.people_none_receiver),
            addNewText = stringResource(R.string.person_add, stringResource(R.string.kind_receiver)),
            onAddNew = { nav.addPerson(PersonKind.RECEIVER.name) },
        )
        val receiverId = values.receiverId
        if (receiverId != null) {
            val balance = summary.balances.receiver(receiverId)
            FieldHint(stringResource(R.string.receive_owes, formats.money(balance.due.coerceAtLeastZero())))
            val openInvoices = balance.invoices.filter { it.value.due.isPositive }
            if (openInvoices.isNotEmpty()) {
                val byId = summary.ledger.entries.associateBy { it.id }
                val options = listOf(PickerOption(OLDEST_FIRST_ID, stringResource(R.string.receive_oldest_first))) +
                    openInvoices.mapNotNull { (entryId, status) ->
                        val delivery = byId[entryId]?.body as? EntryBody.Delivery ?: return@mapNotNull null
                        PickerOption(
                            id = entryId,
                            title = Invoicing.displayNumber(delivery.invoiceNumber),
                            subtitle = stringResource(R.string.receive_invoice_due, formats.money(status.due)),
                        )
                    }
                YardSelectField(
                    label = stringResource(R.string.receive_against),
                    placeholder = stringResource(R.string.receive_oldest_first),
                    options = options,
                    selectedId = values.deliveryId ?: OLDEST_FIRST_ID,
                    onSelect = { id ->
                        viewModel.form.update { it.copy(deliveryId = id.takeUnless { chosen -> chosen == OLDEST_FIRST_ID }) }
                    },
                )
            }
        }
        YardMoneyField(
            label = stringResource(R.string.field_amount),
            value = values.amount,
            onValueChange = { text -> viewModel.form.update { it.copy(amount = text) } },
            errorMessage = state.error(ReceiveField.AMOUNT),
            large = true,
        )
        YardPaymentMethodRow(selected = values.method, onSelect = { method -> viewModel.form.update { it.copy(method = method) } })
    }
}

private const val OLDEST_FIRST_ID = "oldest"
