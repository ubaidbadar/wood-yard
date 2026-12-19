package pk.woodyard.ui.people

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pk.woodyard.R
import pk.woodyard.core.viewmodel.appViewModel
import pk.woodyard.domain.model.PersonKind
import pk.woodyard.ui.common.PersonRow
import pk.woodyard.ui.common.QueryContent
import pk.woodyard.ui.common.YardScreen
import pk.woodyard.ui.common.label
import pk.woodyard.ui.common.pluralLabel
import pk.woodyard.ui.components.YardEmptyState
import pk.woodyard.ui.components.YardIconButton
import pk.woodyard.ui.components.YardSecondaryButton
import pk.woodyard.ui.components.YardSegmentedControl
import pk.woodyard.ui.home.LedgerViewModel
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.nav.AppNavigator

private val TAB_ORDER = listOf(PersonKind.LABORER, PersonKind.RECEIVER, PersonKind.ARRI)

@Composable
fun PeopleScreen(nav: AppNavigator) {
    val viewModel = appViewModel { app, _ -> LedgerViewModel(app) }
    val state by viewModel.summary.collectAsStateWithLifecycle()
    var selectedIndex by rememberSaveable { mutableIntStateOf(0) }
    val kind = TAB_ORDER[selectedIndex]
    val labels = TAB_ORDER.map { it.pluralLabel() }

    YardScreen(
        title = stringResource(R.string.people_title),
        actions = {
            YardIconButton(
                icon = YardIcon.PLUS,
                contentDescription = stringResource(R.string.person_add, kind.label()),
                onClick = { nav.addPerson(kind.name) },
            )
        },
    ) {
        YardSegmentedControl(
            options = labels,
            selectedOption = labels[selectedIndex],
            onOptionSelected = { chosen -> selectedIndex = labels.indexOf(chosen).coerceAtLeast(0) },
        )
        QueryContent(state = state, onRetry = viewModel::retry) { summary ->
            val people = summary.ledger.peopleOf(kind).sortedBy { it.name.lowercase() }
            if (people.isEmpty()) {
                YardEmptyState(
                    title = stringResource(R.string.people_empty_title, kind.pluralLabel()),
                    description = stringResource(R.string.people_empty_description),
                    icon = YardIcon.USERS,
                )
                YardSecondaryButton(
                    text = stringResource(R.string.person_add, kind.label()),
                    onClick = { nav.addPerson(kind.name) },
                )
            } else {
                people.forEach { person ->
                    PersonRow(person = person, summary = summary, onClick = { nav.person(person.id) })
                }
            }
        }
    }
}
