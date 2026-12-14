package pk.woodyard.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import java.util.Date
import pk.woodyard.R
import pk.woodyard.domain.formatting.YardFormatters
import pk.woodyard.ui.components.YardActionTile
import pk.woodyard.ui.components.YardEmptyState
import pk.woodyard.ui.components.YardIconButton
import pk.woodyard.ui.components.YardMetricCard
import pk.woodyard.ui.components.YardSurfaceCard
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardDimensions
import pk.woodyard.ui.theme.YardShapes
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

enum class HomeAction(val label: String) {
    BUY_WOOD("Buy wood"),
    NEW_SALE("New sale"),
    PAY_LABOR("Pay labor"),
    EXPENSE("Expense"),
}

@Composable
fun HomeScreen(
    onActionClick: (HomeAction) -> Unit,
    onNotificationsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = YardDimensions.pageHorizontalInset)
            .padding(top = YardSpacing.lg, bottom = YardSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(YardSpacing.sm),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = YardSpacing.xxs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(YardSpacing.sm),
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_launcher),
                    contentDescription = "Wood Yard logo",
                    modifier = Modifier
                        .size(YardDimensions.header)
                        .clip(YardShapes.control),
                )
                Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                    Text(
                        text = YardFormatters.date(Date()),
                        style = YardTypeScale.small,
                        color = YardColors.Muted,
                    )
                    Text(
                        text = "Today",
                        style = YardTypeScale.headingBold,
                        color = YardColors.Ink,
                    )
                }
            }
            YardIconButton(
                icon = YardIcon.BELL,
                contentDescription = "Notifications",
                onClick = onNotificationsClick,
            )
        }

        ProfitSummaryCard()

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
        ) {
            YardActionTile(
                title = HomeAction.BUY_WOOD.label,
                icon = YardIcon.TRUCK,
                iconBackground = YardColors.PositiveContainer,
                iconTint = YardColors.PositiveContent,
                onClick = { onActionClick(HomeAction.BUY_WOOD) },
                modifier = Modifier.weight(1f),
            )
            YardActionTile(
                title = HomeAction.NEW_SALE.label,
                icon = YardIcon.TAG,
                iconBackground = YardColors.AmberContainer,
                iconTint = YardColors.AmberContent,
                onClick = { onActionClick(HomeAction.NEW_SALE) },
                modifier = Modifier.weight(1f),
            )
            YardActionTile(
                title = HomeAction.PAY_LABOR.label,
                icon = YardIcon.USERS,
                iconBackground = YardColors.PositiveContainer,
                iconTint = YardColors.PositiveContent,
                onClick = { onActionClick(HomeAction.PAY_LABOR) },
                modifier = Modifier.weight(1f),
            )
            YardActionTile(
                title = HomeAction.EXPENSE.label,
                icon = YardIcon.WALLET,
                iconBackground = YardColors.NeutralContainer,
                iconTint = YardColors.NeutralContent,
                onClick = { onActionClick(HomeAction.EXPENSE) },
                modifier = Modifier.weight(1f),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
        ) {
            YardMetricCard(
                label = "To receive",
                value = "—",
                modifier = Modifier.weight(1f),
            )
            YardMetricCard(
                label = "Labor due",
                value = "—",
                modifier = Modifier.weight(1f),
            )
        }

        CustomerBalancesNotice()

        YardSurfaceCard(contentGap = YardSpacing.sm) {
            Text(
                text = "RECENT",
                style = YardTypeScale.label,
                color = YardColors.Muted,
            )
            YardEmptyState(
                title = "Transactions not connected yet",
                description = "Sales, purchases and payments will appear when business records are connected.",
                icon = YardIcon.FILE,
            )
        }
    }
}

@Composable
private fun ProfitSummaryCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = YardShapes.hero,
        color = YardColors.Primary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    val ringColor = YardColors.Surface.copy(alpha = 0.08f)
                    val center = Offset(size.width * 0.94f, size.height * 0.18f)
                    listOf(42.dp, 68.dp, 94.dp).forEach { radius ->
                        drawCircle(
                            color = ringColor,
                            radius = radius.toPx(),
                            center = center,
                            style = Stroke(width = 1.5.dp.toPx()),
                        )
                    }
                }
                .padding(YardSpacing.md),
            verticalArrangement = Arrangement.spacedBy(YardSpacing.sm),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.xxs)) {
                Text(
                    text = "Profit today",
                    style = YardTypeScale.small,
                    color = YardColors.PositiveContainer,
                )
                Text(
                    text = "—",
                    style = YardTypeScale.display,
                    color = YardColors.Surface,
                )
            }

            HorizontalDivider(color = YardColors.Surface.copy(alpha = 0.18f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(YardSpacing.lg),
            ) {
                HeroMetric(label = "Sales", value = "—", modifier = Modifier.weight(1f))
                HeroMetric(label = "Expenses", value = "—", modifier = Modifier.weight(1f))
            }

            Text(
                text = "Daily totals will appear when business records are connected.",
                style = YardTypeScale.small,
                color = YardColors.Surface.copy(alpha = 0.82f),
            )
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
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(YardSpacing.xxs),
    ) {
        Text(text = label, style = YardTypeScale.labelRegular, color = YardColors.PositiveContainer)
        Text(text = value, style = YardTypeScale.bodySemibold, color = YardColors.Surface)
    }
}

@Composable
private fun CustomerBalancesNotice() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = YardShapes.control,
        color = YardColors.NeutralContainer,
    ) {
        Row(
            modifier = Modifier.padding(YardSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(YardSpacing.sm),
        ) {
            pk.woodyard.ui.components.YardIconBadge(
                icon = YardIcon.ALERT,
                containerColor = YardColors.Surface,
                contentColor = YardColors.Muted,
            )
            Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.xxs)) {
                Text(
                    text = "Customer balances",
                    style = YardTypeScale.bodyMedium,
                    color = YardColors.Ink,
                )
                Text(
                    text = "Receivables and overdue reminders will appear when customer records are connected.",
                    style = YardTypeScale.small,
                    color = YardColors.Muted,
                )
            }
        }
    }
}
