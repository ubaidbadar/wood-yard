package pk.woodyard.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.icons.YardIconSize
import pk.woodyard.ui.icons.WoodYardIcon
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardDimensions
import pk.woodyard.ui.theme.YardRadii
import pk.woodyard.ui.theme.YardShapes
import pk.woodyard.ui.theme.YardShadows
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

/** 44dp pill chip: white/unselected, primary/selected, with the exact control border. */
@Composable
fun YardChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: YardIcon? = null,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(YardDimensions.chip),
        enabled = enabled,
        shape = CircleShape,
        color = when {
            !enabled -> YardColors.NeutralContainer
            selected -> YardColors.Primary
            else -> YardColors.Surface
        },
        contentColor = if (selected && enabled) YardColors.Surface else YardColors.Ink,
        border = BorderStroke(
            1.dp,
            if (selected && enabled) YardColors.Primary else YardColors.ControlBorder,
        ),
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = YardSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                WoodYardIcon(
                    icon = leadingIcon,
                    contentDescription = null,
                    size = YardIconSize.CHIP,
                    tint = if (selected && enabled) YardColors.Surface else YardColors.Ink,
                )
            }
            Text(
                text = text,
                style = YardTypeScale.smallMedium,
                color = if (selected && enabled) YardColors.Surface else YardColors.Ink,
            )
        }
    }
}

/** 52dp segmented track with 4dp inset and a white 12dp-corner selected segment. */
@Composable
fun YardSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    require(options.isNotEmpty()) { "A segmented control needs at least one option." }
    require(selectedIndex in options.indices) { "selectedIndex must identify an existing option." }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(YardDimensions.segmentedControl)
            .clip(YardShapes.control)
            .background(YardColors.SegmentedTrack)
            .padding(YardDimensions.segmentedInset),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        options.forEachIndexed { index, option ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .then(
                        if (selected) {
                            Modifier.shadow(
                                elevation = YardShadows.segmentedKnobElevation,
                                shape = YardShapesForSegment,
                                ambientColor = YardShadows.segmentedKnobColor,
                                spotColor = YardShadows.segmentedKnobColor,
                            )
                        } else {
                            Modifier
                        },
                    )
                    .clip(YardShapesForSegment)
                    .background(if (selected) YardColors.Surface else androidx.compose.ui.graphics.Color.Transparent)
                    .clickable { onSelectedIndexChange(index) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = option,
                    style = YardTypeScale.smallMedium.copy(
                        fontWeight = if (selected) androidx.compose.ui.text.font.FontWeight.Bold
                        else androidx.compose.ui.text.font.FontWeight.Medium,
                    ),
                    color = YardColors.Ink,
                )
            }
        }
    }
}

/** 56dp avatar selector with a 2dp primary outline when selected. */
@Composable
fun YardAvatar(
    name: String,
    initials: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Column(
        modifier = modifier.clickable(enabled = enabled, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(YardDimensions.avatarLabelGap),
    ) {
        Surface(
            modifier = Modifier.size(YardDimensions.avatar),
            shape = CircleShape,
            color = if (selected) YardColors.PositiveContainer else YardColors.NeutralContainer,
            contentColor = if (selected) YardColors.Primary else YardColors.Ink,
            border = if (selected) BorderStroke(2.dp, YardColors.Primary) else null,
            shadowElevation = 0.dp,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(text = initials, style = YardTypeScale.bodySemibold.copy(fontSize = 20.sp))
            }
        }
        Text(
            text = name,
            style = YardTypeScale.smallMedium.copy(
                fontWeight = if (selected) androidx.compose.ui.text.font.FontWeight.Bold
                else androidx.compose.ui.text.font.FontWeight.Medium,
            ),
            color = YardColors.Ink,
        )
    }
}

private val YardShapesForSegment = RoundedCornerShape(YardRadii.segment)
