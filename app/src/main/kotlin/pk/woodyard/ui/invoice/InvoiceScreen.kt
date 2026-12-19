package pk.woodyard.ui.invoice

import android.content.Context
import android.view.View
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import pk.woodyard.R
import pk.woodyard.app.AppContainer
import pk.woodyard.core.pdf.PdfBlock
import pk.woodyard.core.pdf.SimplePdf
import pk.woodyard.core.share.Sharing
import pk.woodyard.core.text.uiText
import pk.woodyard.core.viewmodel.SessionViewModel
import pk.woodyard.core.viewmodel.appViewModel
import pk.woodyard.domain.calc.Invoicing
import pk.woodyard.domain.calc.PhoneNumbers
import pk.woodyard.domain.model.Entry
import pk.woodyard.domain.model.EntryBody
import pk.woodyard.domain.model.Ledger
import pk.woodyard.ui.common.Formats
import pk.woodyard.ui.common.QueryContent
import pk.woodyard.ui.common.YardScreen
import pk.woodyard.ui.common.rememberFormats
import pk.woodyard.ui.components.YardEmptyState
import pk.woodyard.ui.components.YardPrimaryButton
import pk.woodyard.ui.components.YardSecondaryButton
import pk.woodyard.ui.components.YardSurfaceCard
import pk.woodyard.ui.components.YardWarningNotice
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.nav.AppNavigator
import pk.woodyard.ui.nav.Routes
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardTypeScale

class InvoiceViewModel(container: AppContainer, handle: SavedStateHandle) : SessionViewModel(container) {
    val entryId: String = checkNotNull(handle.get<String>(Routes.ARG_ID))

    fun showShareFailure() {
        feedback.show(uiText(R.string.error_share))
    }
}

/** The seller's invoice, with the verify code a receiver can check, and sharing as a PDF or a WhatsApp message. */
@Composable
fun InvoiceScreen(nav: AppNavigator) {
    val viewModel = appViewModel { app, handle -> InvoiceViewModel(app, handle) }
    val state by viewModel.summary.collectAsStateWithLifecycle()
    val formats = rememberFormats()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    YardScreen(title = stringResource(R.string.invoice_title), onBack = nav::back) {
        QueryContent(state = state, onRetry = viewModel::retry) { summary ->
            val ledger = summary.ledger
            val entry = ledger.entries.firstOrNull { it.id == viewModel.entryId }
            val delivery = entry?.body as? EntryBody.Delivery
            if (entry == null || delivery == null) {
                YardEmptyState(
                    title = stringResource(R.string.not_found_title),
                    description = stringResource(R.string.not_found_description),
                    icon = YardIcon.ALERT,
                )
                return@QueryContent
            }
            if (entry.isVoided) YardWarningNotice(text = stringResource(R.string.invoice_voided))

            YardSurfaceCard {
                Text(
                    text = Invoicing.displayNumber(delivery.invoiceNumber),
                    style = YardTypeScale.heading,
                    color = YardColors.Ink,
                )
                Text(
                    text = formats.money(delivery.total),
                    style = YardTypeScale.title,
                    color = YardColors.Ink,
                )
                Text(
                    text = stringResource(R.string.invoice_verify_code, delivery.verifyCode),
                    style = YardTypeScale.bodySemibold,
                    color = YardColors.Primary,
                    textAlign = TextAlign.Start,
                )
            }
            val receiver = ledger.person(delivery.receiverId)
            val message = shareMessage(context, ledger, delivery, formats)
            val rightToLeft = LocalConfiguration.current.layoutDirection == View.LAYOUT_DIRECTION_RTL
            val sharePdfTitle = stringResource(R.string.invoice_share_pdf)
            val shareTextTitle = stringResource(R.string.invoice_share_text)

            YardPrimaryButton(
                text = stringResource(R.string.invoice_share_pdf),
                onClick = {
                    scope.launch {
                        val shared = try {
                            val blocks = invoiceBlocks(context, entry, delivery, ledger, formats)
                            val file = withContext(Dispatchers.IO) {
                                val target = Sharing.newSharedFile(context, "invoice-${Invoicing.displayNumber(delivery.invoiceNumber)}.pdf")
                                target.outputStream().use { out ->
                                    SimplePdf(rightToLeft = rightToLeft)
                                        .write(blocks, out)
                                }
                                target
                            }
                            Sharing.shareFile(context, file, "application/pdf", sharePdfTitle, message)
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (failure: Exception) {
                            false
                        }
                        if (!shared) viewModel.showShareFailure()
                    }
                },
                leadingIcon = YardIcon.PRINTER,
            )
            val link = receiver?.let { PhoneNumbers.whatsAppLink(it.phone, message) }
            if (link != null) {
                YardSecondaryButton(
                    text = stringResource(R.string.invoice_send_whatsapp),
                    onClick = { if (!Sharing.openLink(context, link)) viewModel.showShareFailure() },
                    leadingIcon = YardIcon.SEND,
                )
            }
            YardSecondaryButton(
                text = stringResource(R.string.invoice_share_text),
                onClick = {
                    if (!Sharing.shareText(context, message, shareTextTitle)) {
                        viewModel.showShareFailure()
                    }
                },
                leadingIcon = YardIcon.SHARE,
            )
            YardSecondaryButton(
                text = stringResource(R.string.entry_receive_payment),
                onClick = { nav.receive(personId = delivery.receiverId, deliveryId = entry.id) },
                leadingIcon = YardIcon.DOWN,
            )
        }
    }
}

/** The short message that goes with an invoice, including the public verify code. */
private fun shareMessage(context: Context, ledger: Ledger, delivery: EntryBody.Delivery, formats: Formats): String {
    val business = ledger.profile?.businessName.orEmpty()
    val due = (delivery.total - delivery.paidNow).coerceAtLeastZero()
    return context.getString(
        R.string.invoice_message,
        business,
        Invoicing.displayNumber(delivery.invoiceNumber),
        formats.weight(delivery.weight),
        formats.money(delivery.total),
        formats.money(due),
        delivery.verifyCode,
    )
}

private fun invoiceBlocks(
    context: Context,
    entry: Entry,
    delivery: EntryBody.Delivery,
    ledger: Ledger,
    formats: Formats,
): List<PdfBlock> {
    fun text(id: Int) = context.getString(id)
    val profile = ledger.profile
    val receiver = ledger.person(delivery.receiverId)
    val due = (delivery.total - delivery.paidNow).coerceAtLeastZero()
    return buildList {
        add(PdfBlock.Title(profile?.businessName.orEmpty().ifBlank { text(R.string.app_name) }))
        val contact = listOfNotNull(profile?.city?.takeIf { it.isNotBlank() }, profile?.phone?.takeIf { it.isNotBlank() })
        if (contact.isNotEmpty()) add(PdfBlock.Text(contact.joinToString(" · ")))
        add(PdfBlock.Rule)
        add(PdfBlock.Heading(text(R.string.invoice_title) + " " + Invoicing.displayNumber(delivery.invoiceNumber)))
        add(PdfBlock.Pair(text(R.string.field_date), formats.day(entry.epochDay)))
        add(PdfBlock.Pair(text(R.string.kind_receiver), receiver?.name.orEmpty()))
        add(PdfBlock.Gap)
        delivery.trucks.forEachIndexed { index, truck ->
            val label = context.getString(R.string.deliver_truck_n, index + 1)
            add(PdfBlock.Pair(label, listOf(truck.truckNumber, truck.driver).filter { it.isNotBlank() }.joinToString(" · ")))
            truck.sources.forEach { source ->
                add(PdfBlock.Pair("   " + (ledger.warehouse(source.warehouseId)?.name.orEmpty()), formats.weight(source.weight)))
            }
        }
        add(PdfBlock.Gap)
        add(PdfBlock.Pair(text(R.string.field_weight), formats.weight(delivery.weight)))
        add(PdfBlock.Pair(text(R.string.deliver_sale_rate), formats.rate(delivery.ratePerMunn)))
        add(PdfBlock.Rule)
        add(PdfBlock.Pair(text(R.string.detail_total), formats.money(delivery.total), bold = true))
        add(PdfBlock.Pair(text(R.string.deliver_paid_now), formats.money(delivery.paidNow)))
        add(PdfBlock.Pair(text(R.string.invoice_balance_due), formats.money(due), bold = true))
        add(PdfBlock.Gap)
        add(PdfBlock.Text(context.getString(R.string.invoice_verify_code, delivery.verifyCode)))
        add(PdfBlock.Text(text(R.string.invoice_verify_hint)))
    }
}
