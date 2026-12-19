package pk.woodyard.ui.statement

import android.content.Context
import android.view.View
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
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
import pk.woodyard.domain.calc.Statement
import pk.woodyard.domain.calc.StatementBuilder
import pk.woodyard.domain.model.Ledger
import pk.woodyard.domain.model.PersonKind
import pk.woodyard.ui.common.Formats
import pk.woodyard.ui.common.QueryContent
import pk.woodyard.ui.common.YardScreen
import pk.woodyard.ui.common.label
import pk.woodyard.ui.common.labelRes
import pk.woodyard.ui.common.rememberFormats
import pk.woodyard.ui.components.YardEmptyState
import pk.woodyard.ui.components.YardMetricCard
import pk.woodyard.ui.components.YardPrimaryButton
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.nav.AppNavigator
import pk.woodyard.ui.nav.Routes
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

class StatementViewModel(container: AppContainer, handle: SavedStateHandle) : SessionViewModel(container) {
    val personId: String = checkNotNull(handle.get<String>(Routes.ARG_ID))

    fun showShareFailure() {
        feedback.show(uiText(R.string.error_share))
    }
}

private val COLUMN_WEIGHTS = listOf(1.1f, 1.5f, 1.1f, 1.1f, 1.2f)

/** Header texts for the money columns, which mean different things for each kind of person. */
@Composable
private fun chargeHeader(kind: PersonKind): String = stringResource(
    when (kind) {
        PersonKind.LABORER -> R.string.statement_earned
        PersonKind.RECEIVER -> R.string.statement_invoiced
        PersonKind.ARRI -> R.string.statement_purchases
    },
)

@Composable
private fun paymentHeader(kind: PersonKind): String = stringResource(
    when (kind) {
        PersonKind.LABORER -> R.string.statement_paid
        PersonKind.RECEIVER -> R.string.statement_received
        PersonKind.ARRI -> R.string.statement_advance
    },
)

@Composable
fun StatementScreen(nav: AppNavigator) {
    val viewModel = appViewModel { app, handle -> StatementViewModel(app, handle) }
    val state by viewModel.summary.collectAsStateWithLifecycle()
    val formats = rememberFormats()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    YardScreen(title = stringResource(R.string.statement_title), onBack = nav::back) {
        QueryContent(state = state, onRetry = viewModel::retry) { summary ->
            val ledger = summary.ledger
            val person = ledger.person(viewModel.personId)
            val statement = StatementBuilder.build(ledger, viewModel.personId)
            if (person == null || statement == null) {
                YardEmptyState(
                    title = stringResource(R.string.not_found_title),
                    description = stringResource(R.string.not_found_description),
                    icon = YardIcon.ALERT,
                )
                return@QueryContent
            }
            Text(text = person.name, style = YardTypeScale.heading, color = YardColors.Ink)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                YardMetricCard(
                    label = chargeHeader(statement.kind),
                    value = formats.money(statement.totalCharge),
                    modifier = Modifier.weight(1f),
                )
                YardMetricCard(
                    label = paymentHeader(statement.kind),
                    value = formats.money(statement.totalPayment),
                    modifier = Modifier.weight(1f),
                )
            }
            YardMetricCard(
                label = stringResource(
                    if (statement.kind == PersonKind.ARRI) R.string.statement_closing_advance else R.string.statement_closing_due,
                ),
                value = formats.money(statement.closing),
            )
            if (statement.rows.isEmpty()) {
                YardEmptyState(
                    title = stringResource(R.string.statement_empty_title),
                    description = stringResource(R.string.statement_empty_description),
                    icon = YardIcon.FILE,
                )
                return@QueryContent
            }
            StatementTable(statement = statement, formats = formats, onRow = nav::entry)
            val rightToLeft = LocalConfiguration.current.layoutDirection == View.LAYOUT_DIRECTION_RTL
            val shareTitle = stringResource(R.string.statement_share)
            YardPrimaryButton(
                text = stringResource(R.string.statement_share),
                onClick = {
                    scope.launch {
                        val shared = try {
                            val file = withContext(Dispatchers.IO) {
                                val target = Sharing.newSharedFile(context, "statement-${person.name.filter { it.isLetterOrDigit() }.take(24)}.pdf")
                                target.outputStream().use { out ->
                                    SimplePdf(rightToLeft = rightToLeft)
                                        .write(statementBlocks(context, ledger, person.name, statement, formats), out)
                                }
                                target
                            }
                            Sharing.shareFile(context, file, "application/pdf", shareTitle)
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (failure: Exception) {
                            false
                        }
                        if (!shared) viewModel.showShareFailure()
                    }
                },
                leadingIcon = YardIcon.SHARE,
            )
        }
    }
}

@Composable
private fun StatementTable(statement: Statement, formats: Formats, onRow: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        TableRow(
            cells = listOf(
                stringResource(R.string.field_date),
                stringResource(R.string.statement_entry),
                chargeHeader(statement.kind),
                paymentHeader(statement.kind),
                stringResource(R.string.statement_balance),
            ),
            header = true,
            onClick = null,
        )
        statement.rows.forEach { row ->
            TableRow(
                cells = listOf(
                    formats.day(row.epochDay),
                    row.type.label(),
                    if (row.charge.isZero) "" else formats.number(row.charge.rupees),
                    if (row.payment.isZero) "" else formats.number(row.payment.rupees),
                    formats.number(row.balance.rupees),
                ),
                header = false,
                onClick = { onRow(row.entryId) },
            )
        }
    }
}

@Composable
private fun TableRow(cells: List<String>, header: Boolean, onClick: (() -> Unit)?) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .let { base -> if (onClick != null) base.clickable(onClick = onClick) else base }
                .padding(vertical = YardSpacing.xs),
            horizontalArrangement = Arrangement.spacedBy(YardSpacing.xxs),
        ) {
            cells.forEachIndexed { index, text ->
                Text(
                    text = text,
                    modifier = Modifier.weight(COLUMN_WEIGHTS[index]),
                    style = if (header) YardTypeScale.label else YardTypeScale.small,
                    color = if (header) YardColors.Muted else YardColors.Ink,
                    textAlign = if (index >= 2) TextAlign.End else TextAlign.Start,
                    maxLines = 2,
                )
            }
        }
        HorizontalDivider(color = YardColors.CardBorder)
    }
}

private fun statementBlocks(
    context: Context,
    ledger: Ledger,
    name: String,
    statement: Statement,
    formats: Formats,
): List<PdfBlock> {
    val profile = ledger.profile
    val chargeLabel = context.getString(
        when (statement.kind) {
            PersonKind.LABORER -> R.string.statement_earned
            PersonKind.RECEIVER -> R.string.statement_invoiced
            PersonKind.ARRI -> R.string.statement_purchases
        },
    )
    val paymentLabel = context.getString(
        when (statement.kind) {
            PersonKind.LABORER -> R.string.statement_paid
            PersonKind.RECEIVER -> R.string.statement_received
            PersonKind.ARRI -> R.string.statement_advance
        },
    )
    val weights = COLUMN_WEIGHTS
    return buildList {
        add(PdfBlock.Title(profile?.businessName.orEmpty().ifBlank { context.getString(R.string.app_name) }))
        add(PdfBlock.Heading(context.getString(R.string.statement_title) + " — " + name))
        add(PdfBlock.Rule)
        add(
            PdfBlock.Columns(
                listOf(context.getString(R.string.field_date), context.getString(R.string.statement_entry), chargeLabel, paymentLabel, context.getString(R.string.statement_balance)),
                weights,
                bold = true,
            ),
        )
        statement.rows.forEach { row ->
            add(
                PdfBlock.Columns(
                    listOf(
                        formats.day(row.epochDay),
                        context.getString(row.type.labelRes()),
                        if (row.charge.isZero) "" else formats.number(row.charge.rupees),
                        if (row.payment.isZero) "" else formats.number(row.payment.rupees),
                        formats.number(row.balance.rupees),
                    ),
                    weights,
                ),
            )
        }
        add(PdfBlock.Rule)
        add(
            PdfBlock.Pair(
                context.getString(if (statement.kind == PersonKind.ARRI) R.string.statement_closing_advance else R.string.statement_closing_due),
                formats.money(statement.closing),
                bold = true,
            ),
        )
    }
}
