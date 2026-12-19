package pk.woodyard.ui.dues

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pk.woodyard.R
import pk.woodyard.core.viewmodel.appViewModel
import pk.woodyard.domain.model.PersonKind
import pk.woodyard.ui.common.PersonRow
import pk.woodyard.ui.common.QueryContent
import pk.woodyard.ui.common.YardScreen
import pk.woodyard.ui.components.YardEmptyState
import pk.woodyard.ui.components.YardSectionLabel
import pk.woodyard.ui.home.LedgerViewModel
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.nav.AppNavigator

/** Everything that needs the owner's attention on money: who owes you, and who you still have to pay. */
@Composable
fun DuesScreen(nav: AppNavigator) {
    val viewModel = appViewModel { app, _ -> LedgerViewModel(app) }
    val state by viewModel.summary.collectAsStateWithLifecycle()

    YardScreen(title = stringResource(R.string.dues_title)) {
        QueryContent(state = state, onRetry = viewModel::retry) { summary ->
            val receivers = remember(summary) {
                summary.ledger.peopleOf(PersonKind.RECEIVER)
                    .filter { summary.balances.receiver(it.id).due.isPositive }
                    .sortedByDescending { summary.balances.receiver(it.id).due.paisa }
            }
            val laborers = remember(summary) {
                summary.ledger.peopleOf(PersonKind.LABORER)
                    .filter { summary.balances.laborer(it.id).due.isPositive }
                    .sortedByDescending { summary.balances.laborer(it.id).due.paisa }
            }
            val arris = remember(summary) {
                summary.ledger.peopleOf(PersonKind.ARRI)
                    .filter { summary.balances.arri(it.id).balance.isNegative }
            }
            if (receivers.isEmpty() && laborers.isEmpty() && arris.isEmpty()) {
                YardEmptyState(
                    title = stringResource(R.string.dues_empty_title),
                    description = stringResource(R.string.dues_empty_description),
                    icon = YardIcon.CHECK,
                )
            }
            if (receivers.isNotEmpty()) {
                YardSectionLabel(text = stringResource(R.string.dues_receivers))
                receivers.forEach { person -> PersonRow(person, summary, onClick = { nav.person(person.id) }) }
            }
            if (laborers.isNotEmpty()) {
                YardSectionLabel(text = stringResource(R.string.dues_laborers))
                laborers.forEach { person -> PersonRow(person, summary, onClick = { nav.person(person.id) }) }
            }
            if (arris.isNotEmpty()) {
                YardSectionLabel(text = stringResource(R.string.dues_arris))
                arris.forEach { person -> PersonRow(person, summary, onClick = { nav.person(person.id) }) }
            }
        }
    }
}
