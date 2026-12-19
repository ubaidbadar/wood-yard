package pk.woodyard.ui.common

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import pk.woodyard.R
import pk.woodyard.domain.calc.ActivityItem
import pk.woodyard.domain.model.EntryType
import pk.woodyard.domain.model.ExpenseCategory
import pk.woodyard.ui.components.YardIconBadge
import pk.woodyard.ui.components.YardStatusTag
import pk.woodyard.ui.components.YardTagTone
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardDimensions
import pk.woodyard.ui.theme.YardShapes
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

fun EntryType.icon(): YardIcon = when (this) {
    EntryType.ADVANCE -> YardIcon.WALLET
    EntryType.PURCHASE -> YardIcon.TAG
    EntryType.COLLECTION -> YardIcon.SAW
    EntryType.DELIVERY -> YardIcon.TRUCK
    EntryType.TRANSFER -> YardIcon.LAYERS
    EntryType.LABOR_PAYMENT -> YardIcon.USERS
    EntryType.RECEIPT -> YardIcon.DOWN
    EntryType.EXPENSE -> YardIcon.LOG
    EntryType.ADJUSTMENT -> YardIcon.SCALE
}

@StringRes
fun EntryType.labelRes(): Int = when (this) {
    EntryType.ADVANCE -> R.string.entry_advance
    EntryType.PURCHASE -> R.string.entry_buy
    EntryType.COLLECTION -> R.string.entry_collect
    EntryType.DELIVERY -> R.string.entry_deliver
    EntryType.TRANSFER -> R.string.entry_transfer
    EntryType.LABOR_PAYMENT -> R.string.entry_pay_laborer
    EntryType.RECEIPT -> R.string.entry_receive_payment
    EntryType.EXPENSE -> R.string.entry_expense
    EntryType.ADJUSTMENT -> R.string.entry_adjust
}

@Composable
fun EntryType.label(): String = stringResource(labelRes())

@Composable
fun ExpenseCategory.label(): String = stringResource(
    when (this) {
        ExpenseCategory.TRUCK_RENT -> R.string.expense_truck_rent
        ExpenseCategory.FUEL -> R.string.expense_fuel
        ExpenseCategory.LOADING -> R.string.expense_loading
        ExpenseCategory.WAREHOUSE_RENT -> R.string.expense_warehouse_rent
        ExpenseCategory.OTHER -> R.string.expense_other
    },
)

/** The one-line headline of an entry, for example "Delivery to Hassan Traders". */
@Composable
fun ActivityItem.headline(): String {
    val party = partyName.orEmpty()
    return when (type) {
        EntryType.ADVANCE -> stringResource(R.string.activity_advance, party)
        EntryType.PURCHASE -> stringResource(R.string.activity_buy, party)
        EntryType.COLLECTION -> stringResource(R.string.activity_collect, party)
        EntryType.DELIVERY -> stringResource(R.string.activity_deliver, party)
        EntryType.TRANSFER -> stringResource(R.string.activity_transfer, warehouseName.orEmpty(), counterpartName.orEmpty())
        EntryType.LABOR_PAYMENT -> stringResource(R.string.activity_pay_laborer, party)
        EntryType.RECEIPT -> stringResource(R.string.activity_receipt, party)
        EntryType.EXPENSE -> expenseCategory?.label() ?: stringResource(R.string.entry_expense)
        EntryType.ADJUSTMENT -> stringResource(R.string.activity_adjust, warehouseName.orEmpty())
    }
}

@Composable
fun ActivityRow(
    item: ActivityItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val formats = rememberFormats()
    val subtitle = listOfNotNull(
        formats.day(item.epochDay),
        item.warehouseName.takeIf { item.type != EntryType.TRANSFER && item.type != EntryType.ADJUSTMENT },
        item.detail,
    ).joinToString(" · ")

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(YardShapes.control)
                .clickable(onClick = onClick)
                .padding(vertical = YardSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
        ) {
            YardIconBadge(
                icon = item.type.icon(),
                containerColor = if (item.isVoided) YardColors.NeutralContainer else YardColors.PositiveContainer,
                contentColor = if (item.isVoided) YardColors.Muted else YardColors.PositiveContent,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(YardSpacing.xxs)) {
                Text(
                    text = item.headline(),
                    style = YardTypeScale.bodyMedium,
                    color = if (item.isVoided) YardColors.Muted else YardColors.Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = YardTypeScale.small,
                    color = YardColors.Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!item.hasSlip || item.isVoided) {
                    Row(horizontalArrangement = Arrangement.spacedBy(YardSpacing.xxs)) {
                        if (item.isVoided) {
                            YardStatusTag(text = stringResource(R.string.tag_voided), tone = YardTagTone.DESTRUCTIVE)
                        } else if (item.type != EntryType.ADJUSTMENT) {
                            YardStatusTag(text = stringResource(R.string.tag_no_slip), tone = YardTagTone.AMBER)
                        }
                    }
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                val amount = item.amount
                if (amount != null) {
                    Text(
                        text = formats.money(amount, showPlus = item.amountSign > 0).let {
                            if (item.amountSign < 0 && !amount.isNegative) "−$it" else it
                        },
                        style = YardTypeScale.bodySemibold,
                        color = if (item.isVoided) YardColors.Muted else YardColors.Ink,
                        textAlign = TextAlign.End,
                    )
                }
                val weight = item.weight
                if (weight != null) {
                    val sign = when {
                        item.weightSign > 0 -> "+"
                        item.weightSign < 0 -> "−"
                        else -> ""
                    }
                    Text(
                        text = sign + formats.weight(weight),
                        style = YardTypeScale.small,
                        color = YardColors.Muted,
                        textAlign = TextAlign.End,
                    )
                }
            }
        }
        HorizontalDivider(color = YardColors.CardBorder, thickness = YardDimensions.hairlineBorder)
    }
}
