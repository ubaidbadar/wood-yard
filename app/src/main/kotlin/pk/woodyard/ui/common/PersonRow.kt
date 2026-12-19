package pk.woodyard.ui.common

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
import androidx.compose.ui.text.style.TextOverflow
import pk.woodyard.domain.calc.LedgerSummary
import pk.woodyard.domain.model.Person
import pk.woodyard.ui.components.YardIconBadge
import pk.woodyard.ui.components.YardStatusTag
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardDimensions
import pk.woodyard.ui.theme.YardShapes
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

@Composable
fun PersonRow(
    person: Person,
    summary: LedgerSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val balance = balanceLabel(person, summary)
    val subtitle = listOf(person.city, person.phone).filter { it.isNotBlank() }.joinToString(" · ")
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
                icon = YardIcon.USER,
                containerColor = YardColors.PositiveContainer,
                contentColor = YardColors.PositiveContent,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = person.name,
                    style = YardTypeScale.bodyMedium,
                    color = YardColors.Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (subtitle.isNotEmpty()) {
                    Text(
                        text = subtitle,
                        style = YardTypeScale.small,
                        color = YardColors.Muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            YardStatusTag(text = balance.text, tone = balance.tone)
        }
        HorizontalDivider(color = YardColors.CardBorder, thickness = YardDimensions.hairlineBorder)
    }
}
