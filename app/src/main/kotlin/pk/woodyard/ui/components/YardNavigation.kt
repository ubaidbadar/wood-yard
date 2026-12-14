package pk.woodyard.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import pk.woodyard.R
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.icons.YardIconSize
import pk.woodyard.ui.icons.WoodYardIcon
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardDimensions
import pk.woodyard.ui.theme.YardRadii
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

enum class YardTab(
    val label: String,
    val icon: YardIcon,
) {
    HOME("Home", YardIcon.HOME),
    STOCK("Stock", YardIcon.LAYERS),
    LEDGER("Ledger", YardIcon.BOOK),
    MORE("More", YardIcon.GRID),
}

/** 390dp reference layout: four 64dp destinations and a raised 56dp centre action. */
@Composable
fun YardBottomNavigation(
    selected: YardTab,
    onSelected: (YardTab) -> Unit,
    onCreate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(YardDimensions.bottomTabBar)
            .background(YardColors.Surface)
            .drawBehind {
                drawLine(
                    color = YardColors.CardBorder,
                    start = androidx.compose.ui.geometry.Offset(0f, 0f),
                    end = androidx.compose.ui.geometry.Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx(),
                )
            }
            .padding(bottom = YardDimensions.bottomNavigationInset),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        YardNavigationItem(YardTab.HOME, selected == YardTab.HOME, onSelected)
        YardNavigationItem(YardTab.STOCK, selected == YardTab.STOCK, onSelected)
        YardFloatingActionButton(
            onClick = onCreate,
            modifier = Modifier.offset(y = (-28).dp),
        )
        YardNavigationItem(YardTab.LEDGER, selected == YardTab.LEDGER, onSelected)
        YardNavigationItem(YardTab.MORE, selected == YardTab.MORE, onSelected)
    }
}

@Composable
private fun RowScope.YardNavigationItem(
    tab: YardTab,
    selected: Boolean,
    onSelected: (YardTab) -> Unit,
) {
    Column(
        modifier = Modifier
            .width(YardDimensions.navigationItemWidth)
            .height(YardDimensions.navigationItemHeight)
            .clickable { onSelected(tab) },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        WoodYardIcon(
            icon = tab.icon,
            contentDescription = null,
            size = YardIconSize.STANDARD,
            tint = if (selected) YardColors.Primary else YardColors.Muted,
        )
        Text(
            text = tab.label,
            style = YardTypeScale.label.copy(
                fontWeight = if (selected) androidx.compose.ui.text.font.FontWeight.Bold
                else androidx.compose.ui.text.font.FontWeight.Medium,
            ),
            color = if (selected) YardColors.Primary else YardColors.Muted,
        )
    }
}

/** Back/title header: 44dp icon button, 8dp gap and 28sp bold page title. */
@Composable
fun YardBackHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(YardDimensions.header),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
    ) {
        YardIconButton(icon = YardIcon.BACK, onClick = onBack)
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = YardTypeScale.title,
            color = YardColors.Ink,
        )
    }
}

/** Page title with optional trailing action, matching the 44dp reference header row. */
@Composable
fun YardPageHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailingContent: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(YardDimensions.header),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = YardTypeScale.title,
            color = YardColors.Ink,
        )
        trailingContent()
    }
}

/** Home header with the supplied brand mark, date/title stack and notification action. */
@Composable
fun YardHomeHeader(
    dateText: String,
    title: String,
    onNotifications: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(YardDimensions.header),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(YardSpacing.sm),
    ) {
        Image(
            painter = painterResource(R.drawable.ic_launcher),
            contentDescription = "Wood Yard",
            modifier = Modifier
                .width(YardDimensions.homeLogo)
                .height(YardDimensions.homeLogo)
                .clip(RoundedCornerShape(10.dp)),
            contentScale = ContentScale.Crop,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = dateText,
                style = YardTypeScale.small.copy(lineHeight = 17.sp),
                color = YardColors.Muted,
            )
            Text(
                text = title,
                style = YardTypeScale.headingBold.copy(lineHeight = 24.sp),
                color = YardColors.Ink,
            )
        }
        YardIconButton(
            icon = YardIcon.BELL,
            onClick = onNotifications,
            contentDescription = "Notifications",
        )
    }
}

/** Shared 52dp top / 16dp horizontal / 24dp bottom screen content inset. */
@Composable
fun YardScreenContent(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(YardColors.Background)
            .padding(
                start = YardSpacing.md,
                end = YardSpacing.md,
                top = YardDimensions.pageTopSpace,
            ),
        verticalArrangement = Arrangement.spacedBy(YardSpacing.sm),
        content = content,
    )
}

/** Sticky white action area used by purchase, cutting and payment forms. */
@Composable
fun YardBottomActionBar(
    modifier: Modifier = Modifier,
    helperContent: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(YardColors.Surface)
            .drawBehind {
                drawLine(
                    color = YardColors.CardBorder,
                    start = androidx.compose.ui.geometry.Offset(0f, 0f),
                    end = androidx.compose.ui.geometry.Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx(),
                )
            }
            .padding(
                start = YardSpacing.md,
                end = YardSpacing.md,
                top = YardDimensions.bottomActionTopPadding,
                bottom = YardDimensions.bottomActionBottomPadding,
            ),
        verticalArrangement = Arrangement.spacedBy(YardSpacing.xs),
        content = {
            if (helperContent != null) helperContent()
            content()
        },
    )
}

/** Muted supporting line above a sticky action, optionally with a 20dp icon. */
@Composable
fun YardActionHelper(
    text: String,
    modifier: Modifier = Modifier,
    icon: YardIcon? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
    ) {
        if (icon != null) {
            WoodYardIcon(
                icon = icon,
                contentDescription = null,
                size = YardIconSize.BUTTON,
                tint = YardColors.Muted,
            )
        }
        Text(text = text, style = YardTypeScale.small, color = YardColors.Muted)
    }
}
