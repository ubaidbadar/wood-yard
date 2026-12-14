package pk.woodyard.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pk.woodyard.R
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.icons.YardIconSize
import pk.woodyard.ui.icons.WoodYardIcon
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardDimensions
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
    val fontScale = LocalDensity.current.fontScale
    val itemHeight = maxOf(YardDimensions.navigationItemHeight, YardDimensions.navigationItemHeight * fontScale)
    val barHeight = maxOf(YardDimensions.bottomTabBar, itemHeight + YardDimensions.bottomNavigationInset)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight)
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
        YardNavigationItem(YardTab.HOME, selected == YardTab.HOME, onSelected, itemHeight)
        YardNavigationItem(YardTab.STOCK, selected == YardTab.STOCK, onSelected, itemHeight)
        YardFloatingActionButton(
            onClick = onCreate,
            modifier = Modifier.offset(y = (-28).dp),
        )
        YardNavigationItem(YardTab.LEDGER, selected == YardTab.LEDGER, onSelected, itemHeight)
        YardNavigationItem(YardTab.MORE, selected == YardTab.MORE, onSelected, itemHeight)
    }
}

@Composable
private fun RowScope.YardNavigationItem(
    tab: YardTab,
    selected: Boolean,
    onSelected: (YardTab) -> Unit,
    itemHeight: androidx.compose.ui.unit.Dp,
) {
    Column(
        modifier = Modifier
            .width(YardDimensions.navigationItemWidth)
            .height(itemHeight)
            .clickable { onSelected(tab) },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            YardDimensions.navigationLabelGap,
            Alignment.CenterVertically,
        ),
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
    val headerHeight = maxOf(YardDimensions.header, YardDimensions.header * LocalDensity.current.fontScale)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(headerHeight),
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
    val headerHeight = maxOf(YardDimensions.header, YardDimensions.header * LocalDensity.current.fontScale)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(headerHeight),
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
    val headerHeight = maxOf(YardDimensions.header, YardDimensions.header * LocalDensity.current.fontScale)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(headerHeight),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(YardSpacing.sm),
    ) {
        Image(
            painter = painterResource(R.drawable.ic_brand_mark),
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
                start = YardDimensions.pageHorizontalInset,
                end = YardDimensions.pageHorizontalInset,
                top = YardDimensions.pageTopSpace,
            ),
        verticalArrangement = Arrangement.spacedBy(YardSpacing.sm),
        content = content,
    )
}

/** Responsive scroll container with a sticky footer slot and a centered tablet content width. */
@Composable
fun YardScrollablePage(
    modifier: Modifier = Modifier,
    bottomContent: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(YardColors.Background)
            .imePadding(),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            val horizontalInset = if (maxWidth < 360.dp) 12.dp else YardDimensions.pageHorizontalInset
            Column(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        start = horizontalInset,
                        end = horizontalInset,
                        top = YardDimensions.pageTopSpace,
                        bottom = YardSpacing.md,
                    ),
                verticalArrangement = Arrangement.spacedBy(YardSpacing.sm),
                content = content,
            )
        }
        if (bottomContent != null) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(max = 840.dp)
                        .fillMaxWidth(),
                ) {
                    bottomContent()
                }
            }
        }
    }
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
