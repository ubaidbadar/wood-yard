package pk.woodyard.ui.verify

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.foundation.text.KeyboardOptions
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import pk.woodyard.R
import pk.woodyard.core.action.ActionExecutor
import pk.woodyard.core.action.ActionState
import pk.woodyard.core.viewmodel.appViewModel
import pk.woodyard.data.InvoiceVerifier
import pk.woodyard.data.PublishedInvoice
import pk.woodyard.domain.calc.Invoicing
import pk.woodyard.domain.model.Money
import pk.woodyard.domain.model.Weight
import pk.woodyard.ui.common.Formats
import pk.woodyard.ui.common.YardSaveBar
import pk.woodyard.ui.common.YardScreen
import pk.woodyard.ui.common.rememberFormats
import pk.woodyard.ui.components.YardStatusTag
import pk.woodyard.ui.components.YardSurfaceCard
import pk.woodyard.ui.components.YardTagTone
import pk.woodyard.ui.components.YardTextField
import pk.woodyard.ui.components.YardWarningNotice
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

/** What the verify screen shows below the code field. */
sealed interface VerifyResult {
    data object None : VerifyResult
    data object BadCode : VerifyResult
    data object NotFound : VerifyResult
    data class Found(val invoice: PublishedInvoice) : VerifyResult
}

data class VerifyUiState(val code: String = "", val result: VerifyResult = VerifyResult.None)

class VerifyInvoiceViewModel(private val verifier: InvoiceVerifier) : ViewModel() {
    private val executor = ActionExecutor(viewModelScope)
    private val mutableState = MutableStateFlow(VerifyUiState())
    val state: StateFlow<VerifyUiState> = mutableState.asStateFlow()
    val action: StateFlow<ActionState> = executor.state

    fun onCodeChange(code: String) {
        mutableState.update { VerifyUiState(code = code, result = VerifyResult.None) }
    }

    fun verify() {
        val normalized = Invoicing.normalizeCode(mutableState.value.code)
        if (normalized == null) {
            mutableState.update { it.copy(result = VerifyResult.BadCode) }
            return
        }
        executor.execute {
            val invoice = verifier.verify(normalized)
            mutableState.update { it.copy(result = if (invoice == null) VerifyResult.NotFound else VerifyResult.Found(invoice)) }
        }
    }
}

/** Open to anyone, signed in or not: a receiver can check that an invoice they were given is genuine. */
@Composable
fun VerifyInvoiceScreen(onBack: () -> Unit) {
    val viewModel = appViewModel { app, _ -> VerifyInvoiceViewModel(checkNotNull(app.invoiceVerifier)) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val action by viewModel.action.collectAsStateWithLifecycle()
    val formats = rememberFormats()

    YardScreen(
        title = stringResource(R.string.verify_title),
        onBack = onBack,
        bottomBar = {
            YardSaveBar(
                text = stringResource(R.string.verify_action),
                action = action,
                onClick = viewModel::verify,
                enabled = state.code.isNotBlank(),
                leadingIcon = YardIcon.SHIELD,
            )
        },
    ) {
        Text(text = stringResource(R.string.verify_hint), style = YardTypeScale.body, color = YardColors.Muted)
        YardTextField(
            label = stringResource(R.string.verify_code_label),
            value = state.code,
            onValueChange = viewModel::onCodeChange,
            placeholder = stringResource(R.string.verify_code_placeholder),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
        )
        when (val result = state.result) {
            VerifyResult.None -> Unit
            VerifyResult.BadCode -> YardWarningNotice(text = stringResource(R.string.verify_bad_code))
            VerifyResult.NotFound -> YardWarningNotice(text = stringResource(R.string.verify_not_found))
            is VerifyResult.Found -> FoundInvoice(result.invoice, formats)
        }
    }
}

@Composable
private fun FoundInvoice(invoice: PublishedInvoice, formats: Formats) {
    YardSurfaceCard {
        YardStatusTag(
            text = stringResource(if (invoice.isVoided) R.string.verify_voided else R.string.verify_genuine),
            tone = if (invoice.isVoided) YardTagTone.DESTRUCTIVE else YardTagTone.POSITIVE,
        )
        Text(text = invoice.businessName, style = YardTypeScale.heading, color = YardColors.Ink)
        if (invoice.businessCity.isNotBlank()) {
            Text(text = invoice.businessCity, style = YardTypeScale.small, color = YardColors.Muted)
        }
        VerifyLine(stringResource(R.string.verify_invoice_number), Invoicing.displayNumber(invoice.invoiceNumber))
        VerifyLine(stringResource(R.string.field_date), formats.day(invoice.issuedEpochDay))
        VerifyLine(stringResource(R.string.verify_receiver), invoice.receiverName)
        VerifyLine(stringResource(R.string.verify_weight), formats.weight(Weight(invoice.weightKg)))
        if (invoice.trucks.isNotBlank()) VerifyLine(stringResource(R.string.field_trucks), invoice.trucks)
        VerifyLine(stringResource(R.string.invoice_total), formats.money(Money(invoice.totalPaisa)))
        VerifyLine(stringResource(R.string.verify_paid_at_issue), formats.money(Money(invoice.paidPaisa)))
        Text(text = stringResource(R.string.verify_paid_note), style = YardTypeScale.small, color = YardColors.Muted)
    }
}

@Composable
private fun VerifyLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
        Text(text = label, style = YardTypeScale.body, color = YardColors.Muted, modifier = Modifier.weight(1f))
        Text(text = value, style = YardTypeScale.bodyMedium, color = YardColors.Ink, textAlign = TextAlign.End)
    }
}
