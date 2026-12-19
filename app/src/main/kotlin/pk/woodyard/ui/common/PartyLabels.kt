package pk.woodyard.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import pk.woodyard.R
import pk.woodyard.domain.calc.LedgerSummary
import pk.woodyard.domain.model.PaymentMethod
import pk.woodyard.domain.model.Person
import pk.woodyard.domain.model.PersonKind
import pk.woodyard.ui.components.YardTagTone

/** A short balance text and its colour, as shown in lists and on profiles. */
data class BalanceLabel(val text: String, val tone: YardTagTone)

/**
 * What the owner most needs to see about a person at a glance:
 * how much is still owed to a laborer, how much a receiver owes, how much advance an arri still holds.
 */
@Composable
fun balanceLabel(person: Person, summary: LedgerSummary): BalanceLabel {
    val formats = rememberFormats()
    return when (person.kind) {
        PersonKind.LABORER -> {
            val due = summary.balances.laborer(person.id).due
            if (due.isPositive) {
                BalanceLabel(stringResource(R.string.balance_you_owe, formats.money(due)), YardTagTone.AMBER)
            } else {
                BalanceLabel(stringResource(R.string.balance_settled), YardTagTone.POSITIVE)
            }
        }

        PersonKind.RECEIVER -> {
            val balance = summary.balances.receiver(person.id)
            when {
                balance.due.isPositive ->
                    BalanceLabel(stringResource(R.string.balance_owes_you, formats.money(balance.due)), YardTagTone.DESTRUCTIVE)
                balance.credit.isPositive ->
                    BalanceLabel(stringResource(R.string.balance_credit, formats.money(balance.credit)), YardTagTone.NEUTRAL)
                else -> BalanceLabel(stringResource(R.string.balance_settled), YardTagTone.POSITIVE)
            }
        }

        PersonKind.ARRI -> {
            val balance = summary.balances.arri(person.id).balance
            when {
                balance.isPositive ->
                    BalanceLabel(stringResource(R.string.balance_advance_left, formats.money(balance)), YardTagTone.POSITIVE)
                balance.isNegative ->
                    BalanceLabel(stringResource(R.string.balance_you_owe, formats.money(-balance)), YardTagTone.AMBER)
                else -> BalanceLabel(stringResource(R.string.balance_no_advance), YardTagTone.NEUTRAL)
            }
        }
    }
}

@Composable
fun PersonKind.label(): String = stringResource(
    when (this) {
        PersonKind.LABORER -> R.string.kind_laborer
        PersonKind.RECEIVER -> R.string.kind_receiver
        PersonKind.ARRI -> R.string.kind_arri
    },
)

@Composable
fun PersonKind.pluralLabel(): String = stringResource(
    when (this) {
        PersonKind.LABORER -> R.string.kind_laborers
        PersonKind.RECEIVER -> R.string.kind_receivers
        PersonKind.ARRI -> R.string.kind_arris
    },
)

@Composable
fun PaymentMethod.label(): String = stringResource(
    when (this) {
        PaymentMethod.CASH -> R.string.method_cash
        PaymentMethod.BANK -> R.string.method_bank
        PaymentMethod.EASYPAISA -> R.string.method_easypaisa
        PaymentMethod.JAZZCASH -> R.string.method_jazzcash
    },
)
