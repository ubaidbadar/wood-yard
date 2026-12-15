package pk.woodyard.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import java.util.Locale
import pk.woodyard.ui.icons.WoodYardIcon
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.icons.YardIconSize
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardDimensions
import pk.woodyard.ui.theme.YardShadows
import pk.woodyard.ui.theme.YardShapes
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

@Composable
fun YardPageHeader(
    title: String,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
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
            maxLines = 1,
        )
        actions()
    }
}

@Composable
fun YardSectionLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text.uppercase(Locale.ROOT),
        modifier = modifier,
        style = YardTypeScale.sectionLabel,
        color = YardColors.Muted,
    )
}

@Composable
fun YardPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: YardIcon? = null,
    trailingIcon: YardIcon? = null,
    enabled: Boolean = true,
) {
    YardButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        containerColor = YardColors.Primary,
        contentColor = YardColors.Surface,
        borderColor = null,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        enabled = enabled,
    )
}

@Composable
fun YardSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: YardIcon? = null,
    trailingIcon: YardIcon? = null,
    enabled: Boolean = true,
) {
    YardButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        containerColor = YardColors.Surface,
        contentColor = YardColors.Primary,
        borderColor = YardColors.ControlBorder,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        enabled = enabled,
    )
}

@Composable
private fun YardButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color?,
    leadingIcon: YardIcon?,
    trailingIcon: YardIcon?,
    enabled: Boolean,
) {
    val shape = YardShapes.control
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(YardDimensions.button)
            .clip(shape)
            .background(containerColor)
            .then(
                if (borderColor != null) Modifier.border(YardDimensions.hairlineBorder, borderColor, shape)
                else Modifier,
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
        ) {
            if (leadingIcon != null) {
                WoodYardIcon(
                    icon = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    size = YardIconSize.BUTTON,
                )
            }
            Text(text = text, style = YardTypeScale.button, color = contentColor)
            if (trailingIcon != null) {
                WoodYardIcon(
                    icon = trailingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    size = YardIconSize.BUTTON,
                )
            }
        }
    }
}

@Composable
fun YardTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    trailingContent: (@Composable RowScope.() -> Unit)? = null,
) {
    YardLabeledField(
        label = label,
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        placeholder = placeholder,
        enabled = enabled,
        keyboardOptions = keyboardOptions,
        height = YardDimensions.field,
        horizontalPadding = YardSpacing.md,
        valueStyle = YardTypeScale.fieldValue,
        trailingContent = trailingContent,
    )
}

@Composable
fun YardLargeNumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    trailingContent: (@Composable RowScope.() -> Unit)? = null,
) {
    YardLabeledField(
        label = label,
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        placeholder = placeholder,
        enabled = enabled,
        keyboardOptions = keyboardOptions,
        height = YardDimensions.largeNumberField,
        horizontalPadding = YardSpacing.md,
        valueStyle = YardTypeScale.largeNumberFieldValue,
        trailingContent = trailingContent,
    )
}

@Composable
fun YardTableCellField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    YardLabeledField(
        label = label,
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        placeholder = placeholder,
        enabled = enabled,
        keyboardOptions = keyboardOptions,
        height = YardDimensions.tableCell,
        horizontalPadding = YardSpacing.sm,
        valueStyle = YardTypeScale.fieldValue,
        trailingContent = null,
    )
}

@Composable
private fun YardLabeledField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier,
    placeholder: String?,
    enabled: Boolean,
    keyboardOptions: KeyboardOptions,
    height: Dp,
    horizontalPadding: Dp,
    valueStyle: TextStyle,
    trailingContent: (@Composable RowScope.() -> Unit)?,
) {
    val shape = YardShapes.control
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(YardColors.Surface)
            .border(YardDimensions.hairlineBorder, YardColors.FieldBorder, shape)
            .padding(horizontal = horizontalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            Text(text = label, style = YardTypeScale.fieldLabel, color = YardColors.Muted)
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                enabled = enabled,
                singleLine = true,
                textStyle = valueStyle.copy(color = YardColors.Ink),
                keyboardOptions = keyboardOptions,
                cursorBrush = SolidColor(YardColors.Primary),
                decorationBox = { innerTextField ->
                    Box {
                        if (value.isEmpty() && placeholder != null) {
                            Text(
                                text = placeholder,
                                style = valueStyle.copy(color = YardColors.Muted),
                                maxLines = 1,
                            )
                        }
                        innerTextField()
                    }
                },
            )
        }
        trailingContent?.invoke(this)
    }
}

@Composable
fun YardChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val container = if (selected) YardColors.Primary else YardColors.Surface
    val content = if (selected) YardColors.Surface else YardColors.Ink
    val border = if (selected) YardColors.Primary else YardColors.ControlBorder

    Box(
        modifier = modifier
            .height(YardDimensions.chip)
            .clip(CircleShape)
            .background(container)
            .border(YardDimensions.hairlineBorder, border, CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = YardSpacing.sm),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, style = YardTypeScale.chip, color = content)
    }
}

@Composable
fun YardSegmentedControl(
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(YardDimensions.segmentedControl)
            .clip(YardShapes.control)
            .background(YardColors.SegmentedTrack)
            .padding(YardSpacing.xxs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        options.forEach { option ->
            val selected = option == selectedOption
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .then(
                        if (selected) {
                            Modifier.dropShadow(
                                shape = YardShapes.segment,
                                shadow = Shadow(
                                    radius = YardShadows.segmentedKnobBlurRadius,
                                    color = YardShadows.segmentedKnobColor,
                                    offset = DpOffset(
                                        YardShadows.segmentedKnobOffsetX,
                                        YardShadows.segmentedKnobOffsetY,
                                    ),
                                ),
                            )
                        } else {
                            Modifier
                        },
                    )
                    .clip(YardShapes.segment)
                    .background(if (selected) YardColors.Surface else Color.Transparent)
                    .clickable(role = Role.Button) { onOptionSelected(option) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = option,
                    style = if (selected) YardTypeScale.segmentedSelected else YardTypeScale.segmented,
                    color = YardColors.Ink,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun YardWarningNotice(
    text: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(YardShapes.control)
            .background(YardColors.WarningContainer)
            .padding(YardSpacing.sm),
    ) {
        Text(text = text, style = YardTypeScale.notice, color = YardColors.WarningContent)
    }
}

enum class YardTagTone {
    POSITIVE,
    AMBER,
    NEUTRAL,
    DESTRUCTIVE,
}

@Composable
fun YardStatusTag(
    text: String,
    tone: YardTagTone,
    modifier: Modifier = Modifier,
) {
    val (container, content) = when (tone) {
        YardTagTone.POSITIVE -> YardColors.PositiveContainer to YardColors.PositiveContent
        YardTagTone.AMBER -> YardColors.AmberContainer to YardColors.AmberContent
        YardTagTone.NEUTRAL -> YardColors.NeutralContainer to YardColors.NeutralContent
        YardTagTone.DESTRUCTIVE -> YardColors.DestructiveContainer to YardColors.DestructiveContent
    }

    Box(
        modifier = modifier
            .clip(YardShapes.tag)
            .background(container)
            .padding(horizontal = YardSpacing.xs, vertical = YardDimensions.statusTagVerticalPadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, style = YardTypeScale.statusTag, color = content, maxLines = 1)
    }
}

@Composable
fun YardAvatar(
    initials: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.clickable(role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(YardSpacing.xxs),
    ) {
        Box(
            modifier = Modifier
                .size(YardDimensions.avatar)
                .clip(CircleShape)
                .background(if (selected) YardColors.PositiveContainer else YardColors.NeutralContainer)
                .border(
                    width = YardDimensions.avatarSelectionBorder,
                    color = if (selected) YardColors.Primary else Color.Transparent,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = initials,
                style = YardTypeScale.heading,
                color = if (selected) YardColors.PositiveContent else YardColors.Ink,
                textAlign = TextAlign.Center,
            )
        }
        Text(
            text = label,
            style = if (selected) YardTypeScale.avatarLabelSelected else YardTypeScale.avatarLabel,
            color = YardColors.Ink,
            maxLines = 1,
        )
    }
}

/** Sticky action footer; Android's navigation inset replaces the reference's fixed 24px safe area. */
@Composable
fun YardBottomActionBar(
    modifier: Modifier = Modifier,
    applyNavigationInsets: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(YardColors.Surface)
            .then(
                if (applyNavigationInsets) Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                else Modifier,
            ),
    ) {
        androidx.compose.material3.HorizontalDivider(color = YardColors.CardBorder, thickness = YardDimensions.hairlineBorder)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = YardSpacing.md,
                    top = YardSpacing.sm,
                    end = YardSpacing.md,
                    bottom = if (applyNavigationInsets) 0.dp else YardDimensions.bottomActionSafeArea,
                ),
            verticalArrangement = Arrangement.spacedBy(YardSpacing.xs),
            content = content,
        )
    }
}
