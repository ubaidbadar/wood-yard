package pk.woodyard.ui.more

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import pk.woodyard.R
import pk.woodyard.ui.components.YardSettingsRow
import pk.woodyard.ui.components.YardSurfaceCard
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardDimensions
import pk.woodyard.ui.theme.YardShapes
import pk.woodyard.ui.theme.YardShadows
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

enum class MoreSection(
    val title: String,
    val subtitle: String,
    val icon: YardIcon,
    val availabilityMessage: String,
) {
    BUSINESS_PROFILE(
        title = "Business profile",
        subtitle = "Name, phone, logo",
        icon = YardIcon.USER,
        availabilityMessage = "Business profile editing is not connected yet. No changes will be saved.",
    ),
    INVOICES(
        title = "Invoices & receipts",
        subtitle = "Style, paper size, message",
        icon = YardIcon.FILE,
        availabilityMessage = "Invoice preferences and receipt delivery will be added with the invoice workflow.",
    ),
    WOOD_CATEGORIES(
        title = "Wood categories & rates",
        subtitle = "Beam, planks, firewood",
        icon = YardIcon.TAG,
        availabilityMessage = "Category and rate management will be added with the stock and sales workflows.",
    ),
    STAFF_ACCESS(
        title = "Staff & access",
        subtitle = "Who can see profit",
        icon = YardIcon.LOCK,
        availabilityMessage = "Staff access and permissions are not connected yet.",
    ),
    BACKUP_EXPORT(
        title = "Backup & export",
        subtitle = "Export business records",
        icon = YardIcon.CLOUD,
        availabilityMessage = "Backup and export will be available after business records are stored.",
    ),
    REPORTS(
        title = "Reports",
        subtitle = "Profit, stock, ledgers",
        icon = YardIcon.CHART,
        availabilityMessage = "Reports will appear when business transactions are connected.",
    ),
}

@Composable
fun MoreScreen(
    onSectionClick: (MoreSection) -> Unit,
    onUrduClick: () -> Unit,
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
        Text(
            text = "More",
            style = YardTypeScale.title,
            color = YardColors.Ink,
        )

        BusinessProfileCard()

        YardSurfaceCard(contentGap = YardSpacing.xs) {
            MoreSection.values().forEachIndexed { index, section ->
                YardSettingsRow(
                    title = section.title,
                    subtitle = section.subtitle,
                    icon = section.icon,
                    onClick = { onSectionClick(section) },
                )
                if (index < MoreSection.values().lastIndex) {
                    HorizontalDivider(color = YardColors.CardBorder)
                }
            }
        }

        LanguageSelector(onUrduClick = onUrduClick)
    }
}

@Composable
private fun BusinessProfileCard() {
    YardSurfaceCard(contentGap = YardSpacing.sm) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(YardSpacing.sm),
        ) {
            Image(
                painter = painterResource(R.drawable.ic_launcher),
                contentDescription = "Wood Yard logo",
                modifier = Modifier
                    .size(YardDimensions.listIconCircle)
                    .clip(YardShapes.control),
            )
            Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.xxs)) {
                Text(
                    text = "Wood Yard",
                    style = YardTypeScale.bodySemibold,
                    color = YardColors.Ink,
                )
                Text(
                    text = "Business profile not set up",
                    style = YardTypeScale.small,
                    color = YardColors.Muted,
                )
            }
        }
    }
}

@Composable
private fun LanguageSelector(onUrduClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(YardShapes.control)
            .background(YardColors.SegmentedTrack)
            .padding(YardSpacing.xxs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier
                .weight(1f)
                .clip(YardShapes.segment),
            shape = YardShapes.segment,
            color = YardColors.Surface,
            shadowElevation = YardShadows.segmentedKnobElevation,
        ) {
            Box(
                modifier = Modifier.padding(vertical = YardSpacing.sm),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = "English", style = YardTypeScale.smallMedium, color = YardColors.Ink)
            }
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(YardShapes.segment)
                .clickable(onClick = onUrduClick)
                .padding(vertical = YardSpacing.sm),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "اردو",
                style = YardTypeScale.smallMedium,
                color = YardColors.Ink,
                textAlign = TextAlign.Center,
            )
        }
    }
}
