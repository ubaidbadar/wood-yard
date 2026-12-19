package pk.woodyard.ui.activity

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pk.woodyard.R
import pk.woodyard.app.AppContainer
import pk.woodyard.core.action.ActionState
import pk.woodyard.core.text.asString
import pk.woodyard.core.text.uiText
import pk.woodyard.core.viewmodel.SessionViewModel
import pk.woodyard.core.viewmodel.appViewModel
import pk.woodyard.domain.calc.Invoicing
import pk.woodyard.domain.model.Entry
import pk.woodyard.domain.model.EntryBody
import pk.woodyard.domain.model.Ledger
import pk.woodyard.ui.common.Formats
import pk.woodyard.ui.common.QueryContent
import pk.woodyard.ui.common.YardConfirmDialog
import pk.woodyard.ui.common.YardScreen
import pk.woodyard.ui.common.label
import pk.woodyard.ui.common.rememberFormats
import pk.woodyard.ui.components.YardEmptyState
import pk.woodyard.ui.components.YardPrimaryButton
import pk.woodyard.ui.components.YardSecondaryButton
import pk.woodyard.ui.components.YardSectionLabel
import pk.woodyard.ui.components.YardStatusTag
import pk.woodyard.ui.components.YardTagTone
import pk.woodyard.ui.components.YardWarningNotice
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.nav.AppNavigator
import pk.woodyard.ui.nav.Routes
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

class EntryDetailViewModel(container: AppContainer, handle: SavedStateHandle) : SessionViewModel(container) {
    val entryId: String = checkNotNull(handle.get<String>(Routes.ARG_ID))
    private val executor = newExecutor()
    val action = executor.state

    /** Voiding keeps the entry in the history but removes it from every total. It cannot be undone. */
    fun void(entry: Entry, onDone: () -> Unit) {
        executor.execute(onSuccess = {
            feedback.show(uiText(R.string.entry_voided_feedback))
            onDone()
        }) { repository.voidEntry(entry) }
    }
}

@Composable
fun EntryDetailScreen(nav: AppNavigator) {
    val viewModel = appViewModel { app, handle -> EntryDetailViewModel(app, handle) }
    val state by viewModel.summary.collectAsStateWithLifecycle()
    val action by viewModel.action.collectAsStateWithLifecycle()
    val formats = rememberFormats()
    var confirmVoid by rememberSaveable { mutableStateOf(false) }

    YardScreen(title = stringResource(R.string.entry_detail_title), onBack = nav::back) {
        QueryContent(state = state, onRetry = viewModel::retry) { summary ->
            val ledger = summary.ledger
            val entry = ledger.entries.firstOrNull { it.id == viewModel.entryId }
            if (entry == null) {
                YardEmptyState(
                    title = stringResource(R.string.not_found_title),
                    description = stringResource(R.string.not_found_description),
                    icon = YardIcon.ALERT,
                )
                return@QueryContent
            }
            Row(horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                YardStatusTag(text = entry.body.type.label(), tone = YardTagTone.POSITIVE)
                if (entry.isVoided) {
                    YardStatusTag(text = stringResource(R.string.tag_voided), tone = YardTagTone.DESTRUCTIVE)
                }
            }
            Text(
                text = formats.dayAndTime(entry.epochDay, entry.createdAt),
                style = YardTypeScale.small,
                color = YardColors.Muted,
            )
            if (entry.isVoided) {
                YardWarningNotice(text = stringResource(R.string.entry_voided_notice))
            }
            DetailLines(entry = entry, ledger = ledger, formats = formats)
            if (entry.note.isNotBlank()) {
                DetailLine(stringResource(R.string.field_note), entry.note)
            }
            if (entry.slipIds.isNotEmpty()) {
                YardSectionLabel(text = stringResource(R.string.slip_section_title))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                    items(entry.slipIds, key = { it }) { slipId ->
                        YardSecondaryButton(
                            text = stringResource(R.string.slip_view),
                            onClick = { nav.slip(slipId) },
                            leadingIcon = YardIcon.FILE,
                        )
                    }
                }
            } else if (!entry.isVoided && entry.body !is EntryBody.Adjustment) {
                YardWarningNotice(text = stringResource(R.string.slip_missing_warning))
            }
            val delivery = entry.body as? EntryBody.Delivery
            if (delivery != null) {
                YardPrimaryButton(
                    text = stringResource(R.string.invoice_open),
                    onClick = { nav.invoice(entry.id) },
                    leadingIcon = YardIcon.FILE,
                )
            }
            if (!entry.isVoided) {
                YardSecondaryButton(
                    text = stringResource(R.string.entry_void),
                    onClick = { confirmVoid = true },
                    leadingIcon = YardIcon.TRASH,
                    enabled = action != ActionState.Running,
                )
            }
            val failure = action as? ActionState.Failed
            if (failure != null) {
                YardWarningNotice(text = failure.error.asString())
            }
            if (confirmVoid) {
                YardConfirmDialog(
                    title = stringResource(R.string.entry_void),
                    message = stringResource(R.string.entry_void_message),
                    confirmText = stringResource(R.string.entry_void),
                    onConfirm = {
                        confirmVoid = false
                        viewModel.void(entry, onDone = nav::back)
                    },
                    onDismiss = { confirmVoid = false },
                    destructive = true,
                )
            }
        }
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(YardSpacing.sm),
    ) {
        Text(text = label, style = YardTypeScale.body, color = YardColors.Muted, modifier = Modifier.weight(1f))
        Text(
            text = value,
            style = YardTypeScale.bodyMedium,
            color = YardColors.Ink,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.4f),
        )
    }
    HorizontalDivider(color = YardColors.CardBorder)
}

/** The facts of an entry as label and value rows, chosen by the kind of entry. */
@Composable
private fun DetailLines(entry: Entry, ledger: Ledger, formats: Formats) {
    fun person(id: String?) = id?.let { ledger.person(it)?.name }.orEmpty()
    fun warehouse(id: String?) = id?.let { ledger.warehouse(it)?.name }.orEmpty()

    when (val body = entry.body) {
        is EntryBody.Advance -> {
            DetailLine(stringResource(R.string.kind_arri), person(body.arriId))
            DetailLine(stringResource(R.string.field_amount), formats.money(body.amount))
            DetailLine(stringResource(R.string.field_payment_method), body.method.label())
        }

        is EntryBody.Purchase -> {
            DetailLine(stringResource(R.string.kind_arri), person(body.arriId))
            DetailLine(stringResource(R.string.field_warehouse), warehouse(body.warehouseId))
            DetailLine(stringResource(R.string.field_weight), formats.weight(body.weight))
            DetailLine(stringResource(R.string.field_rate_per_munn), formats.money(body.ratePerMunn))
            DetailLine(stringResource(R.string.detail_total), formats.money(body.total))
            body.carrier?.let { carrier ->
                DetailLine(stringResource(R.string.buy_carrier), person(carrier.laborerId))
                DetailLine(stringResource(R.string.detail_carrier_cost), formats.money(carrier.cost))
            }
        }

        is EntryBody.Collection -> {
            DetailLine(stringResource(R.string.collect_from), person(body.sourceId))
            DetailLine(stringResource(R.string.field_warehouse), warehouse(body.warehouseId))
            DetailLine(stringResource(R.string.kind_laborer), person(body.charge.laborerId))
            DetailLine(stringResource(R.string.field_weight), formats.weight(body.weight))
            DetailLine(stringResource(R.string.field_laborer_rate), formats.money(body.charge.ratePerMunn))
            DetailLine(stringResource(R.string.detail_laborer_earns), formats.money(body.charge.cost))
        }

        is EntryBody.Delivery -> {
            DetailLine(stringResource(R.string.invoice_number), Invoicing.displayNumber(body.invoiceNumber))
            DetailLine(stringResource(R.string.kind_receiver), person(body.receiverId))
            body.trucks.forEachIndexed { index, truck ->
                DetailLine(
                    stringResource(R.string.deliver_truck_n, index + 1),
                    listOf(truck.truckNumber, truck.driver).filter { it.isNotBlank() }.joinToString(" · "),
                )
                truck.sources.forEach { source ->
                    DetailLine(warehouse(source.warehouseId), formats.weight(source.weight))
                }
            }
            DetailLine(stringResource(R.string.field_weight), formats.weight(body.weight))
            DetailLine(stringResource(R.string.deliver_sale_rate), formats.money(body.ratePerMunn))
            DetailLine(stringResource(R.string.detail_total), formats.money(body.total))
            DetailLine(stringResource(R.string.deliver_paid_now), formats.money(body.paidNow))
            body.loading?.let { loading ->
                DetailLine(stringResource(R.string.deliver_loader), person(loading.laborerId))
                DetailLine(stringResource(R.string.detail_loading_cost), formats.money(loading.cost))
            }
        }

        is EntryBody.Transfer -> {
            DetailLine(stringResource(R.string.transfer_from), warehouse(body.fromWarehouseId))
            DetailLine(stringResource(R.string.transfer_to), warehouse(body.toWarehouseId))
            DetailLine(stringResource(R.string.field_weight), formats.weight(body.weight))
            if (body.truckNumber.isNotBlank()) DetailLine(stringResource(R.string.field_truck_number), body.truckNumber)
            if (body.driver.isNotBlank()) DetailLine(stringResource(R.string.field_driver), body.driver)
            if (body.truckRent.isPositive) DetailLine(stringResource(R.string.transfer_truck_rent), formats.money(body.truckRent))
        }

        is EntryBody.LaborPayment -> {
            DetailLine(stringResource(R.string.kind_laborer), person(body.laborerId))
            DetailLine(stringResource(R.string.field_amount), formats.money(body.amount))
            DetailLine(stringResource(R.string.field_payment_method), body.method.label())
        }

        is EntryBody.Receipt -> {
            DetailLine(stringResource(R.string.kind_receiver), person(body.receiverId))
            DetailLine(stringResource(R.string.field_amount), formats.money(body.amount))
            DetailLine(stringResource(R.string.field_payment_method), body.method.label())
            val invoice = ledger.entries.firstOrNull { it.id == body.deliveryId }?.body as? EntryBody.Delivery
            if (invoice != null) {
                DetailLine(stringResource(R.string.receive_against), Invoicing.displayNumber(invoice.invoiceNumber))
            }
        }

        is EntryBody.Expense -> {
            DetailLine(stringResource(R.string.field_expense_category), body.category.label())
            DetailLine(stringResource(R.string.field_amount), formats.money(body.amount))
            if (body.paidTo.isNotBlank()) DetailLine(stringResource(R.string.expense_paid_to), body.paidTo)
            if (body.warehouseId != null) DetailLine(stringResource(R.string.field_warehouse), warehouse(body.warehouseId))
            DetailLine(stringResource(R.string.field_payment_method), body.method.label())
        }

        is EntryBody.Adjustment -> {
            DetailLine(stringResource(R.string.field_warehouse), warehouse(body.warehouseId))
            DetailLine(stringResource(R.string.field_weight), formats.weight(body.weightChange))
            DetailLine(stringResource(R.string.adjust_reason), body.reason)
        }
    }
}
