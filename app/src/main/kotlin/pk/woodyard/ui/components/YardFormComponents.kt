package pk.woodyard.ui.components

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
            .heightIn(min = YardDimensions.header),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = YardTypeScale.title,
            color = YardColors.Ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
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
        pressedContainerColor = YardColors.PrimaryPressed,
        disabledContainerColor = YardColors.PrimaryDisabled,
        disabledContentColor = YardColors.Surface,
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
        pressedContainerColor = YardColors.NeutralContainer,
        disabledContainerColor = YardColors.NeutralContainer,
        disabledContentColor = YardColors.Muted,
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
    pressedContainerColor: Color,
    disabledContainerColor: Color,
    disabledContentColor: Color,
    leadingIcon: YardIcon?,
    trailingIcon: YardIcon?,
    enabled: Boolean,
) {
    val shape = YardShapes.control
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val resolvedContainer = when {
        !enabled -> disabledContainerColor
        pressed -> pressedContainerColor
        else -> containerColor
    }
    val resolvedContent = if (enabled) contentColor else disabledContentColor

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = YardDimensions.button)
            .clip(shape)
            .background(resolvedContainer)
            .then(
                if (borderColor != null) Modifier.border(YardDimensions.hairlineBorder, borderColor, shape)
                else Modifier,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(vertical = YardSpacing.xxs),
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
                    tint = resolvedContent,
                    size = YardIconSize.BUTTON,
                )
            }
            Text(text = text, style = YardTypeScale.button, color = resolvedContent)
            if (trailingIcon != null) {
                WoodYardIcon(
                    icon = trailingIcon,
                    contentDescription = null,
                    tint = resolvedContent,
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
    isError: Boolean = false,
    errorMessage: String? = null,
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
        isError = isError || errorMessage != null,
        errorMessage = errorMessage,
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
    isError: Boolean = false,
    errorMessage: String? = null,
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
        isError = isError || errorMessage != null,
        errorMessage = errorMessage,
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
    isError: Boolean = false,
    errorMessage: String? = null,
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
        isError = isError || errorMessage != null,
        errorMessage = errorMessage,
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
    isError: Boolean,
    errorMessage: String?,
) {
    var isFocused by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val shape = YardShapes.control
    val borderColor = when {
        isError -> YardColors.DestructiveContent
        isFocused -> YardColors.Primary
        else -> YardColors.FieldBorder
    }
    val borderWidth = if (isError || isFocused) {
        YardDimensions.fieldStateBorder
    } else {
        YardDimensions.hairlineBorder
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(
            if (errorMessage != null) YardSpacing.sm else 0.dp,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = height)
                .clip(shape)
                .background(if (enabled) YardColors.Surface else YardColors.NeutralContainer)
                .border(borderWidth, borderColor, shape)
                .padding(horizontal = horizontalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                Text(
                    text = label,
                    modifier = Modifier.clickable(
                        interactionSource = null,
                        indication = null,
                        enabled = enabled,
                        onClick = { focusRequester.requestFocus() },
                    ),
                    style = YardTypeScale.fieldLabel,
                    color = YardColors.Muted,
                )
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .onFocusChanged { isFocused = it.isFocused }
                        .semantics { if (errorMessage != null) error(errorMessage) },
                    enabled = enabled,
                    singleLine = true,
                    textStyle = valueStyle.copy(
                        color = if (enabled) YardColors.Ink else YardColors.Muted,
                    ),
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
        if (errorMessage != null) {
            Text(
                text = errorMessage,
                style = YardTypeScale.notice,
                color = YardColors.DestructiveContent,
            )
        }
    }
}

@Composable
fun YardChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: YardIcon? = null,
) {
    val container = if (selected) YardColors.Primary else YardColors.Surface
    val content = if (selected) YardColors.Surface else YardColors.Ink
    val border = if (selected) YardColors.Primary else YardColors.ControlBorder

    Box(
        modifier = modifier
            .heightIn(min = YardDimensions.interactiveTarget)
            .clip(CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { this.selected = selected },
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = YardDimensions.chip)
                .clip(CircleShape)
                .background(container)
                .border(YardDimensions.hairlineBorder, border, CircleShape)
                .padding(horizontal = YardSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
        ) {
            if (leadingIcon != null) {
                WoodYardIcon(
                    icon = leadingIcon,
                    contentDescription = null,
                    tint = content,
                    size = YardIconSize.CHIP,
                )
            }
            Text(text = text, style = YardTypeScale.chip, color = content)
        }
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
            .heightIn(min = YardDimensions.segmentedControl)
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
                    .heightIn(min = YardDimensions.segmentedItemMinHeight)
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
                    .clickable(role = Role.Button) { onOptionSelected(option) }
                    .semantics { this.selected = selected },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = option,
                    style = if (selected) YardTypeScale.segmentedSelected else YardTypeScale.segmented,
                    color = YardColors.Ink,
                    maxLines = 2,
                )
            }
        }
    }
}

/**
 * Reference switch: 52×32dp track, 24dp white thumb and 4dp inset.
 * The caller owns the boolean value; the component owns only its visual mechanics.
 */
@Composable
fun YardSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val trackColor = if (checked) YardColors.Primary else YardColors.ControlBorder
    val thumbOffset = if (checked) {
        YardDimensions.switchTrackWidth - YardDimensions.switchThumb - YardDimensions.switchInset
    } else {
        YardDimensions.switchInset
    }

    Box(
        modifier = modifier
            .sizeIn(
                minWidth = YardDimensions.switchTrackWidth,
                minHeight = YardDimensions.interactiveTarget,
            )
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .semantics { this.contentDescription = listOf(contentDescription) },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .width(YardDimensions.switchTrackWidth)
                .height(YardDimensions.switchTrackHeight)
                .clip(CircleShape)
                .background(trackColor),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = thumbOffset)
                    .size(YardDimensions.switchThumb)
                    .background(YardColors.Surface, CircleShape),
            )
        }
    }
}

@Composable
fun YardWarningNotice(
    text: String,
    modifier: Modifier = Modifier,
) {
    YardMessageBanner(
        text = text,
        tone = YardMessageTone.WARNING,
        modifier = modifier,
    )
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
        modifier = modifier
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { this.selected = selected },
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
