package pk.woodyard.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.icons.YardIconSize
import pk.woodyard.ui.icons.WoodYardIcon
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardDimensions
import pk.woodyard.ui.theme.YardShapes
import pk.woodyard.ui.theme.YardShadows
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

/**
 * Primary action from DS_Controls: 56dp high, 16dp corners, 16sp/600 label,
 * 20dp optional icon and full-width layout by default.
 */
@Composable
fun YardPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    fillMaxWidth: Boolean = true,
    leadingIcon: YardIcon? = null,
    contentHorizontalPadding: Dp = YardSpacing.md,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val containerColor = when {
        !enabled -> YardColors.PrimaryDisabled
        pressed -> YardColors.PrimaryPressed
        else -> YardColors.Primary
    }
    val buttonModifier = modifier
        .height(YardDimensions.button)
        .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)

    Button(
        onClick = onClick,
        modifier = buttonModifier,
        enabled = enabled,
        shape = YardShapes.control,
        border = null,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = YardColors.Surface,
            disabledContainerColor = YardColors.PrimaryDisabled,
            disabledContentColor = YardColors.Surface,
        ),
        elevation = null,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            horizontal = contentHorizontalPadding,
            vertical = 0.dp,
        ),
        interactionSource = interactionSource,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                WoodYardIcon(
                    icon = leadingIcon,
                    contentDescription = null,
                    size = YardIconSize.BUTTON,
                    tint = YardColors.Surface,
                )
            }
            Text(text = text, style = YardTypeScale.button)
        }
    }
}

/** White secondary action with the exact 1dp control-border treatment. */
@Composable
fun YardSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    fillMaxWidth: Boolean = true,
    leadingIcon: YardIcon? = null,
) {
    val buttonModifier = modifier
        .height(YardDimensions.button)
        .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)

    Button(
        onClick = onClick,
        modifier = buttonModifier,
        enabled = enabled,
        shape = YardShapes.control,
        border = BorderStroke(
            1.dp,
            if (enabled) YardColors.ControlBorder else YardColors.CardBorder,
        ),
        colors = ButtonDefaults.buttonColors(
            containerColor = YardColors.Surface,
            contentColor = YardColors.Primary,
            disabledContainerColor = YardColors.NeutralContainer,
            disabledContentColor = YardColors.Muted,
        ),
        elevation = null,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            horizontal = YardSpacing.md,
            vertical = 0.dp,
        ),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                WoodYardIcon(
                    icon = leadingIcon,
                    contentDescription = null,
                    size = YardIconSize.BUTTON,
                    tint = if (enabled) YardColors.Primary else YardColors.Muted,
                )
            }
            Text(text = text, style = YardTypeScale.button)
        }
    }
}

/** 44dp circular icon control with a white surface and field-border outline. */
@Composable
fun YardIconButton(
    icon: YardIcon,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String? = icon.accessibilityLabel,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.size(YardDimensions.iconButton),
        enabled = enabled,
        shape = CircleShape,
        color = if (enabled) YardColors.Surface else YardColors.NeutralContainer,
        contentColor = YardColors.Ink,
        border = BorderStroke(1.dp, YardColors.FieldBorder),
        shadowElevation = 0.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            WoodYardIcon(
                icon = icon,
                contentDescription = contentDescription,
                size = YardIconSize.STANDARD,
                tint = if (enabled) YardColors.Ink else YardColors.Muted,
            )
        }
    }
}

/** 56dp circular raised action used in the centre of the five-place tab bar. */
@Composable
fun YardFloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = "New",
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .size(YardDimensions.floatingAction)
            .shadow(
                elevation = YardShadows.raisedActionElevation,
                shape = CircleShape,
                ambientColor = YardShadows.raisedActionColor,
                spotColor = YardShadows.raisedActionColor,
            ),
        shape = CircleShape,
        color = YardColors.Primary,
        contentColor = YardColors.Surface,
        border = BorderStroke(YardDimensions.floatingActionBorder, YardColors.Surface),
        shadowElevation = 0.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            WoodYardIcon(
                icon = YardIcon.PLUS,
                contentDescription = contentDescription,
                size = YardIconSize.FLOATING_ACTION,
                tint = Color.White,
            )
        }
    }
}
