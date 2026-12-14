package pk.woodyard.ui.components

import androidx.compose.foundation.shape.CircleShape

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.icons.YardIconSize
import pk.woodyard.ui.icons.WoodYardIcon
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardDimensions
import pk.woodyard.ui.theme.YardShapes
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

/**
 * Three-column field row from DS_Controls: flexible first field, two fixed 72dp fields,
 * and 8dp gaps. Each slot should contain a compact YardInputField.
 */
@Composable
fun YardInputGrid(
    first: @Composable () -> Unit,
    second: @Composable () -> Unit,
    third: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.weight(1f)) { first() }
        Box(modifier = Modifier.width(YardDimensions.inputGridSideColumn)) { second() }
        Box(modifier = Modifier.width(YardDimensions.inputGridSideColumn)) { third() }
    }
}

/** Two-field form row that stacks automatically when the available width is too narrow. */
@Composable
fun YardAdaptiveFieldPair(
    first: @Composable () -> Unit,
    second: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    minimumColumnWidth: Dp = 152.dp,
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val shouldStack = maxWidth < minimumColumnWidth * 2f + YardSpacing.xs
        if (shouldStack) {
            Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                first()
                second()
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
            ) {
                Box(modifier = Modifier.weight(1f)) { first() }
                Box(modifier = Modifier.weight(1f)) { second() }
            }
        }
    }
}

/** Search field sharing the standard control geometry and focus treatment. */
@Composable
fun YardSearchField(
    state: TextFieldState,
    placeholder: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    var isFocused by remember { mutableStateOf(false) }
    val borderColor = if (isFocused) YardColors.Primary else YardColors.ControlBorder
    val borderWidth = if (isFocused) YardDimensions.focusedFieldBorder else 1.dp
    val fieldHeight = maxOf(
        YardDimensions.field,
        YardDimensions.field * LocalDensity.current.fontScale,
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(fieldHeight)
            .background(YardColors.Surface, YardShapes.control)
            .border(borderWidth, borderColor, YardShapes.control)
            .padding(horizontal = YardDimensions.fieldHorizontalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(YardSpacing.sm),
    ) {
        WoodYardIcon(
            icon = YardIcon.SEARCH,
            contentDescription = "Search",
            tint = YardColors.Muted,
        )
        BasicTextField(
            state = state,
            modifier = Modifier
                .weight(1f)
                .onFocusChanged { isFocused = it.isFocused },
            enabled = enabled,
            textStyle = YardTypeScale.body.copy(color = YardColors.Ink),
            lineLimits = TextFieldLineLimits.SingleLine,
            cursorBrush = SolidColor(YardColors.Primary),
            decorator = { innerTextField ->
                Box {
                    if (state.text.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = YardTypeScale.body.copy(color = YardColors.Muted),
                        )
                    }
                    innerTextField()
                }
            },
        )
        if (state.text.isNotEmpty()) {
            androidx.compose.material3.Surface(
                onClick = { state.edit { replace(0, length, "")} },
                modifier = Modifier.size(44.dp),
                enabled = enabled,
                shape = CircleShape,
                color = androidx.compose.ui.graphics.Color.Transparent,
                contentColor = YardColors.Muted,
                shadowElevation = 0.dp,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    WoodYardIcon(
                        icon = YardIcon.CLOSE,
                        contentDescription = "Clear search",
                        size = YardIconSize.BUTTON,
                        tint = YardColors.Muted,
                    )
                }
            }
        }
    }
}

/**
 * State-based field matching DS_Controls. The feature owns and hoists TextFieldState;
 * this component owns only focus, dimensions and visual presentation.
 */
@Composable
fun YardInputField(
    label: String,
    state: TextFieldState,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    supportingText: String? = null,
    placeholder: String? = null,
    largeNumber: Boolean = false,
    compact: Boolean = false,
    trailingIcon: YardIcon? = null,
    onTrailingIconClick: (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    inputTransformation: InputTransformation? = null,
    outputTransformation: OutputTransformation? = null,
) {
    var isFocused by remember { mutableStateOf(false) }
    val baseFieldHeight = when {
        largeNumber -> YardDimensions.largeNumberField
        compact -> YardDimensions.compactField
        else -> YardDimensions.field
    }
    val fontScale = LocalDensity.current.fontScale
    val fieldHeight = maxOf(baseFieldHeight, baseFieldHeight * fontScale)
    val horizontalPadding = if (compact) {
        YardDimensions.compactFieldHorizontalPadding
    } else {
        YardDimensions.fieldHorizontalPadding
    }
    val borderColor = when {
        isError -> YardColors.DestructiveContent
        isFocused -> YardColors.Primary
        else -> YardColors.FieldBorder
    }
    val borderWidth = if (isFocused || isError) {
        YardDimensions.focusedFieldBorder
    } else {
        1.dp
    }
    val contentColor = if (enabled) YardColors.Ink else YardColors.Muted
    val fieldBackground = if (enabled) YardColors.Surface else YardColors.NeutralContainer
    val valueStyle = if (largeNumber) {
        YardTypeScale.title.copy(
            color = contentColor,
            lineHeight = 34.sp,
            letterSpacing = 0.sp,
        )
    } else {
        YardTypeScale.bodySemibold.copy(
            color = contentColor,
            lineHeight = 21.sp,
        )
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(
            if (supportingText != null) YardSpacing.sm else 0.dp,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(fieldHeight)
                .background(fieldBackground, YardShapes.control)
                .border(borderWidth, borderColor, YardShapes.control)
                .padding(horizontal = horizontalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = label,
                    style = YardTypeScale.labelRegular,
                    color = YardColors.Muted,
                )
                BasicTextField(
                    state = state,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isFocused = it.isFocused },
                    enabled = enabled,
                    readOnly = readOnly,
                    textStyle = valueStyle,
                    keyboardOptions = keyboardOptions,
                    lineLimits = TextFieldLineLimits.SingleLine,
                    inputTransformation = inputTransformation,
                    outputTransformation = outputTransformation,
                    cursorBrush = SolidColor(YardColors.Primary),
                    decorator = { innerTextField ->
                        Box {
                            if (state.text.isEmpty() && placeholder != null) {
                                Text(
                                    text = placeholder,
                                    style = valueStyle.copy(color = YardColors.Muted),
                                )
                            }
                            innerTextField()
                        }
                    },
                )
            }
            if (trailingIcon != null) {
                if (onTrailingIconClick != null) {
                    androidx.compose.material3.Surface(
                        onClick = onTrailingIconClick,
                        modifier = Modifier.size(44.dp),
                        enabled = enabled,
                        shape = RoundedCornerShape(4.dp),
                        color = androidx.compose.ui.graphics.Color.Transparent,
                        contentColor = YardColors.Ink,
                        shadowElevation = 0.dp,
                    ) {
                        Box(
                            modifier = Modifier.padding(0.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            WoodYardIcon(
                                icon = trailingIcon,
                                contentDescription = trailingIcon.accessibilityLabel,
                                size = YardIconSize.BUTTON,
                                tint = if (enabled) YardColors.Ink else YardColors.Muted,
                            )
                        }
                    }
                } else {
                    WoodYardIcon(
                        icon = trailingIcon,
                        contentDescription = trailingIcon.accessibilityLabel,
                        size = YardIconSize.BUTTON,
                        tint = if (enabled) YardColors.Ink else YardColors.Muted,
                    )
                }
            }
        }
        if (supportingText != null) {
            Text(
                text = supportingText,
                style = YardTypeScale.small,
                color = if (isError) YardColors.DestructiveContent else YardColors.Muted,
            )
        }
    }
}
