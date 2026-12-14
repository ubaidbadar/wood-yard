package pk.woodyard.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import java.math.BigDecimal
import java.util.Date
import pk.woodyard.domain.formatting.YardFormatters
import pk.woodyard.ui.components.YardAmountText
import pk.woodyard.ui.components.YardCard
import pk.woodyard.ui.components.YardDivider
import pk.woodyard.ui.components.YardHeroCard
import pk.woodyard.ui.components.YardIconTone
import pk.woodyard.ui.components.YardListRow
import pk.woodyard.ui.components.YardQuickAction
import pk.woodyard.ui.components.YardScrollablePage
import pk.woodyard.ui.components.YardTab
import pk.woodyard.ui.components.YardBottomNavigation
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.model.HomeDashboardUiState
import pk.woodyard.ui.model.HomeTransactionUiModel
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardShapes
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

enum class HomeActionId {
    NEW_SALE,
    WOOD_IN,
    RECEIVE_MONEY,
    CALCULATE_WOOD,
    STOCK,
    CATEGORIES,
    LABOUR,
    CLOSE_DAY,
}

@Composable
fun HomeScreen(
    state: HomeDashboardUiState,
    onAction: (HomeActionId) -> Unit,
    onTabSelected: (YardTab) -> Unit,
    onCreate: () -> Unit,
    onNotifications: () -> Unit,
) {
    YardScrollablePage(
        bottomContent = {
            YardBottomNavigation(
                selected = YardTab.HOME,
                onSelected = onTabSelected,
                onCreate = onCreate,
            )
        },
    ) {
        pk.woodyard.ui.components.YardHomeHeader(
            dateText = YardFormatters.date(Date()),
            title = "Today",
            onNotifications = onNotifications,
        )

        YardHeroCard(
            title = "Cash in hand",
            value = state.cashInHand?.let(YardFormatters::money) ?: "—",
            supportingContent = {
                Row(horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                    HeroMetric(
                        label = "Sales",
                        value = state.sales?.let(YardFormatters::money) ?: "—",
                        modifier = Modifier.weight(1f),
                    )
                    HeroMetric(
                        label = "Collected",
                        value = state.collected?.let(YardFormatters::money) ?: "—",
                        modifier = Modifier.weight(1f),
                    )
                    HeroMetric(
                        label = "Wood in",
                        value = state.woodInCft?.let(YardFormatters::cubicFeet) ?: "—",
                        modifier = Modifier.weight(1f),
                    )
                }
            },
        )

        YardCard {
            val actions = listOf(
                HomeActionId.NEW_SALE to Triple("New sale", YardIcon.FILE, YardIconTone.POSITIVE),
                HomeActionId.WOOD_IN to Triple("Wood in", YardIcon.TRUCK, YardIconTone.AMBER),
                HomeActionId.RECEIVE_MONEY to Triple("Receive", YardIcon.DOWN, YardIconTone.POSITIVE),
                HomeActionId.CALCULATE_WOOD to Triple("Calculate", YardIcon.SCALE, YardIconTone.NEUTRAL),
                HomeActionId.STOCK to Triple("Stock", YardIcon.LAYERS, YardIconTone.POSITIVE),
                HomeActionId.CATEGORIES to Triple("Rates", YardIcon.TAG, YardIconTone.AMBER),
                HomeActionId.LABOUR to Triple("Labour", YardIcon.USERS, YardIconTone.DESTRUCTIVE),
                HomeActionId.CLOSE_DAY to Triple("Close day", YardIcon.LOCK, YardIconTone.NEUTRAL),
            )
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val columns = if (maxWidth < 360.dp) 2 else 4
                Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.md)) {
                    actions.chunked(columns).forEach { rowActions ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
                        ) {
                            rowActions.forEach { (id, action) ->
                                YardQuickAction(
                                    title = action.first,
                                    icon = action.second,
                                    tone = action.third,
                                    onClick = { onAction(id) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            repeat(columns - rowActions.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
            BalanceCard(
                title = "You will receive",
                amount = state.receivable?.let(YardFormatters::money) ?: "—",
                tone = YardIconTone.POSITIVE,
                modifier = Modifier.weight(1f),
            )
            BalanceCard(
                title = "You have to pay",
                amount = state.payable?.let(YardFormatters::money) ?: "—",
                tone = YardIconTone.AMBER,
                modifier = Modifier.weight(1f),
            )
        }

        YardCard {
            androidx.compose.material3.Text(
                text = "Recent",
                style = YardTypeScale.headingBold,
                color = YardColors.Ink,
            )
            if (state.recentTransactions.isEmpty()) {
                androidx.compose.material3.Text(
                    text = "Your recent sales, purchases and payments will appear here.",
                    style = YardTypeScale.small,
                    color = YardColors.Muted,
                )
            } else {
                state.recentTransactions.forEachIndexed { index, transaction ->
                    if (index > 0) YardDivider()
                    YardListRow(
                        title = transaction.title,
                        subtitle = transaction.subtitle,
                        icon = transaction.icon,
                        iconTone = transaction.tone,
                        trailingContent = {
                            YardAmountText(
                                YardFormatters.money(transaction.amount),
                            )
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(YardShapes.control)
            .background(YardColors.PrimaryPressed)
            .padding(horizontal = YardSpacing.sm, vertical = YardSpacing.xs),
        verticalArrangement = Arrangement.spacedBy(YardSpacing.xxs),
    ) {
        androidx.compose.material3.Text(
            text = label,
            style = YardTypeScale.small,
            color = YardColors.HeroSupporting,
        )
        androidx.compose.material3.Text(
            text = value,
            style = YardTypeScale.bodySemibold,
            color = YardColors.Surface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun BalanceCard(
    title: String,
    amount: String,
    tone: YardIconTone,
    modifier: Modifier = Modifier,
) {
    val background = if (tone == YardIconTone.POSITIVE) {
        YardColors.PositiveContainer
    } else {
        YardColors.AmberContainer
    }
    val foreground = if (tone == YardIconTone.POSITIVE) {
        YardColors.Primary
    } else {
        YardColors.AmberContent
    }
    androidx.compose.material3.Surface(
        modifier = modifier,
        shape = YardShapes.card,
        color = background,
    ) {
        Column(
            modifier = Modifier.padding(YardSpacing.md),
            verticalArrangement = Arrangement.spacedBy(YardSpacing.xxs),
        ) {
            androidx.compose.material3.Text(
                text = title,
                style = YardTypeScale.smallMedium,
                color = foreground,
            )
            androidx.compose.material3.Text(
                text = amount,
                style = YardTypeScale.headingBold,
                color = foreground,
            )
        }
    }
}

@Preview(name = "Small phone 320dp", showBackground = true, widthDp = 320, heightDp = 720)
@Preview(name = "Large text 360dp", showBackground = true, widthDp = 360, heightDp = 800, fontScale = 1.3f)
@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun HomeScreenPreview() {
    HomeScreen(
        state = HomeDashboardUiState(
            cashInHand = BigDecimal("74300"),
            sales = BigDecimal("148500"),
            collected = BigDecimal("98000"),
            woodInCft = BigDecimal("120"),
            receivable = BigDecimal("285500"),
            payable = BigDecimal("142000"),
            recentTransactions = listOf(
                HomeTransactionUiModel(
                    "Aslam Furniture",
                    "Sale · Sheesham, Kikar",
                    BigDecimal("110500"),
                    YardIcon.FILE,
                ),
                HomeTransactionUiModel(
                    "Rashid Timber",
                    "Wood in · 120 CFT Kikar",
                    BigDecimal("96000"),
                    YardIcon.TRUCK,
                    YardIconTone.AMBER,
                ),
                HomeTransactionUiModel(
                    "Sajid",
                    "Labour payment",
                    BigDecimal("4000"),
                    YardIcon.UP,
                    YardIconTone.DESTRUCTIVE,
                ),
            ),
        ),
        onAction = {},
        onTabSelected = {},
        onCreate = {},
        onNotifications = {},
    )
}
