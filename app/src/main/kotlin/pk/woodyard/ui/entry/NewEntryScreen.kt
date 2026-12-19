package pk.woodyard.ui.entry

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import pk.woodyard.R
import pk.woodyard.ui.common.YardScreen
import pk.woodyard.ui.components.YardEntryOptionCard
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.nav.AppNavigator
import pk.woodyard.ui.nav.Routes
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardSpacing

private class EntryOption(
    val title: Int,
    val description: Int,
    val icon: YardIcon,
    val container: Color,
    val tint: Color,
    val route: String,
)

private val OPTIONS = listOf(
    EntryOption(R.string.entry_buy, R.string.entry_buy_hint, YardIcon.TAG, YardColors.PositiveContainer, YardColors.PositiveContent, Routes.BUY),
    EntryOption(R.string.entry_collect, R.string.entry_collect_hint, YardIcon.SAW, YardColors.AmberContainer, YardColors.AmberContent, Routes.COLLECT),
    EntryOption(R.string.entry_deliver, R.string.entry_deliver_hint, YardIcon.TRUCK, YardColors.PositiveContainer, YardColors.PositiveContent, Routes.DELIVER),
    EntryOption(R.string.entry_transfer, R.string.entry_transfer_hint, YardIcon.LAYERS, YardColors.NeutralContainer, YardColors.NeutralContent, Routes.TRANSFER),
    EntryOption(R.string.entry_advance, R.string.entry_advance_hint, YardIcon.WALLET, YardColors.AmberContainer, YardColors.AmberContent, Routes.advance()),
    EntryOption(R.string.entry_pay_laborer, R.string.entry_pay_laborer_hint, YardIcon.USERS, YardColors.NeutralContainer, YardColors.NeutralContent, Routes.payLaborer()),
    EntryOption(R.string.entry_receive_payment, R.string.entry_receive_payment_hint, YardIcon.DOWN, YardColors.PositiveContainer, YardColors.PositiveContent, Routes.receive()),
    EntryOption(R.string.entry_expense, R.string.entry_expense_hint, YardIcon.LOG, YardColors.NeutralContainer, YardColors.NeutralContent, Routes.EXPENSE),
)

/** The menu behind the + button: every kind of entry the owner can record. */
@Composable
fun NewEntryScreen(nav: AppNavigator) {
    YardScreen(title = stringResource(R.string.new_entry_title), onBack = nav::back) {
        OPTIONS.chunked(2).forEach { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                pair.forEach { option ->
                    YardEntryOptionCard(
                        title = stringResource(option.title),
                        description = stringResource(option.description),
                        icon = option.icon,
                        containerColor = option.container,
                        iconTint = option.tint,
                        onClick = { nav.startEntry(option.route) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
