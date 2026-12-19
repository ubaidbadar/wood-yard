package pk.woodyard.ui.people

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pk.woodyard.R
import pk.woodyard.app.AppContainer
import pk.woodyard.core.query.QueryState
import pk.woodyard.core.share.Sharing
import pk.woodyard.core.viewmodel.SessionViewModel
import pk.woodyard.core.viewmodel.appViewModel
import pk.woodyard.domain.calc.ActivityFeed
import pk.woodyard.domain.calc.ActivityScope
import pk.woodyard.domain.calc.LedgerSummary
import pk.woodyard.domain.calc.PhoneNumbers
import pk.woodyard.domain.model.Person
import pk.woodyard.domain.model.PersonKind
import pk.woodyard.ui.common.ActivityRow
import pk.woodyard.ui.common.Formats
import pk.woodyard.ui.common.QueryContent
import pk.woodyard.ui.common.YardScreen
import pk.woodyard.ui.common.balanceLabel
import pk.woodyard.ui.common.label
import pk.woodyard.ui.common.rememberFormats
import pk.woodyard.ui.components.YardEmptyState
import pk.woodyard.ui.components.YardIconButton
import pk.woodyard.ui.components.YardMetricCard
import pk.woodyard.ui.components.YardPrimaryButton
import pk.woodyard.ui.components.YardSecondaryButton
import pk.woodyard.ui.components.YardSectionLabel
import pk.woodyard.ui.components.YardStatusTag
import pk.woodyard.ui.components.YardTagTone
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.nav.AppNavigator
import pk.woodyard.ui.nav.Routes
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

private const val PROFILE_ACTIVITY_COUNT = 10

/** One profile screen for laborers, receivers and arris; only the figures and the main action differ. */
@Composable
fun PersonProfileScreen(nav: AppNavigator) {
    val viewModel = appViewModel { app, handle -> PersonProfileViewModel(app, handle) }
    val state by viewModel.summary.collectAsStateWithLifecycle()
    val formats = rememberFormats()
    val personId = viewModel.personId
    val person = (state as? QueryState.Success)?.data?.ledger?.person(personId)

    YardScreen(
        title = person?.name ?: stringResource(R.string.app_name),
        onBack = nav::back,
        actions = {
            if (person != null) {
                YardIconButton(
                    icon = YardIcon.EDIT,
                    contentDescription = stringResource(R.string.action_edit),
                    onClick = { nav.editPerson(person.id) },
                )
            }
        },
    ) {
        QueryContent(state = state, onRetry = viewModel::retry) { summary ->
            val found = summary.ledger.person(personId)
            if (found == null) {
                YardEmptyState(
                    title = stringResource(R.string.not_found_title),
                    description = stringResource(R.string.not_found_description),
                    icon = YardIcon.ALERT,
                )
            } else {
                ProfileBody(person = found, summary = summary, formats = formats, nav = nav)
            }
        }
    }
}

class PersonProfileViewModel(
    container: AppContainer,
    handle: SavedStateHandle,
) : SessionViewModel(container) {
    val personId: String = checkNotNull(handle.get<String>(Routes.ARG_ID))
}

@Composable
private fun ColumnScope.ProfileBody(
    person: Person,
    summary: LedgerSummary,
    formats: Formats,
    nav: AppNavigator,
) {
    val context = LocalContext.current
    val balance = balanceLabel(person, summary)
    Row(horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
        YardStatusTag(text = person.kind.label(), tone = YardTagTone.NEUTRAL)
        YardStatusTag(text = balance.text, tone = balance.tone)
        if (person.archived) YardStatusTag(text = stringResource(R.string.tag_archived), tone = YardTagTone.NEUTRAL)
    }
    val contact = listOf(person.city, person.phone, person.detail).filter { it.isNotBlank() }.joinToString(" · ")
    if (contact.isNotEmpty()) {
        Text(
            text = contact,
            style = YardTypeScale.body,
            color = YardColors.Muted,
        )
    }

    when (person.kind) {
        PersonKind.LABORER -> {
            val figures = summary.balances.laborer(person.id)
            MetricRow(
                stringResource(R.string.profile_earned) to formats.money(figures.earned),
                stringResource(R.string.profile_paid) to formats.money(figures.paid),
            )
            MetricRow(
                stringResource(R.string.profile_due) to formats.money(figures.due.coerceAtLeastZero()),
                stringResource(R.string.profile_collected) to formats.weight(figures.collected),
            )
            if (!person.archived) {
                YardPrimaryButton(
                    text = stringResource(R.string.entry_pay_laborer),
                    onClick = { nav.payLaborer(person.id) },
                    leadingIcon = YardIcon.WALLET,
                )
            }
        }

        PersonKind.RECEIVER -> {
            val figures = summary.balances.receiver(person.id)
            MetricRow(
                stringResource(R.string.profile_invoiced) to formats.money(figures.invoiced),
                stringResource(R.string.profile_paid) to formats.money(figures.paid),
            )
            MetricRow(
                stringResource(R.string.profile_due) to formats.money(figures.due.coerceAtLeastZero()),
                stringResource(R.string.profile_taken) to formats.weight(figures.taken),
            )
            if (!person.archived) {
                YardPrimaryButton(
                    text = stringResource(R.string.entry_receive_payment),
                    onClick = { nav.receive(personId = person.id) },
                    leadingIcon = YardIcon.DOWN,
                )
                YardSecondaryButton(
                    text = stringResource(R.string.entry_deliver),
                    onClick = nav::deliver,
                    leadingIcon = YardIcon.TRUCK,
                )
            }
            if (figures.due.isPositive) {
                val businessName = summary.ledger.profile?.businessName.orEmpty()
                val message = stringResource(R.string.reminder_message, businessName, formats.money(figures.due))
                val link = PhoneNumbers.whatsAppLink(person.phone, message)
                if (link != null) {
                    YardSecondaryButton(
                        text = stringResource(R.string.reminder_send),
                        onClick = { Sharing.openLink(context, link) },
                        leadingIcon = YardIcon.SEND,
                    )
                }
            }
        }

        PersonKind.ARRI -> {
            val figures = summary.balances.arri(person.id)
            MetricRow(
                stringResource(R.string.profile_advance_given) to formats.money(figures.given),
                stringResource(R.string.profile_purchased) to formats.money(figures.purchased),
            )
            MetricRow(stringResource(R.string.profile_balance) to formats.money(figures.balance))
            if (!person.archived) {
                YardPrimaryButton(
                    text = stringResource(R.string.entry_advance),
                    onClick = { nav.advance(person.id) },
                    leadingIcon = YardIcon.WALLET,
                )
                YardSecondaryButton(
                    text = stringResource(R.string.entry_buy),
                    onClick = nav::buy,
                    leadingIcon = YardIcon.TAG,
                )
            }
        }
    }
    YardSecondaryButton(
        text = stringResource(R.string.statement_title),
        onClick = { nav.statement(person.id) },
        leadingIcon = YardIcon.FILE,
    )

    YardSectionLabel(text = stringResource(R.string.activity_title))
    val items = remember(summary.ledger, person.id) {
        ActivityFeed.build(summary.ledger, ActivityScope.ForPerson(person.id))
    }
    if (items.isEmpty()) {
        YardEmptyState(
            title = stringResource(R.string.activity_empty_title),
            description = stringResource(R.string.activity_empty_description),
            icon = YardIcon.LOG,
        )
    } else {
        items.take(PROFILE_ACTIVITY_COUNT).forEach { item ->
            ActivityRow(item = item, onClick = { nav.entry(item.entryId) })
        }
        if (items.size > PROFILE_ACTIVITY_COUNT) {
            YardSecondaryButton(
                text = stringResource(R.string.action_see_all),
                onClick = { nav.activity(personId = person.id) },
            )
        }
    }
}

@Composable
private fun MetricRow(vararg metrics: Pair<String, String>) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
        metrics.forEach { (label, value) ->
            YardMetricCard(label = label, value = value, modifier = Modifier.weight(1f))
        }
    }
}
