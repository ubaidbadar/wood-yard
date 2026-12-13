package pk.woodyard.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardShapes
import pk.woodyard.ui.theme.YardSizes
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardType

@Composable
internal fun YardCard(
    modifier: Modifier = Modifier,
    padding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = YardColors.Surface,
        shape = YardShapes.Card,
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.padding(padding), content = content)
    }
}

@Composable
internal fun YardPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().heightIn(min = YardSizes.PrimaryActionHeight),
        shape = YardShapes.Button,
        colors = ButtonDefaults.buttonColors(
            containerColor = YardColors.Primary,
            contentColor = Color.White,
            disabledContainerColor = YardColors.Primary.copy(alpha = 0.35f),
            disabledContentColor = Color.White,
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 18.dp, vertical = 14.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(21.dp))
            Spacer(Modifier.width(10.dp))
        }
        Text(text, style = YardType.buttonLabel(), textAlign = TextAlign.Center)
    }
}

@Composable
internal fun YardSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    contentColor: Color = YardColors.Ink,
    borderColor: Color = YardColors.Border,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 58.dp),
        shape = YardShapes.Button,
        border = BorderStroke(1.dp, borderColor),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 12.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
    }
}

@Composable
internal fun YardIconTile(
    icon: ImageVector,
    tint: Color,
    background: Color,
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    iconSize: Dp = 30.dp,
) {
    Surface(
        modifier = modifier.size(size),
        color = background,
        shape = YardShapes.IconTile,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(iconSize))
        }
    }
}

@Composable
internal fun YardPageHeader(
    title: String,
    onBack: () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(YardSizes.TouchTarget)) {
            Icon(Icons.Outlined.ChevronLeft, contentDescription = "Back", tint = YardColors.Ink, modifier = Modifier.size(28.dp))
        }
        Text(
            title,
            modifier = Modifier.weight(1f),
            style = YardType.pageTitle(),
            color = YardColors.Ink,
        )
        trailing?.invoke()
    }
}

@Composable
internal fun YardReadOnlyField(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    onClick: (() -> Unit)? = null,
    compact: Boolean = false,
) {
    Surface(
        modifier = modifier.then(
            if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier,
        ),
        shape = YardShapes.Field,
        color = YardColors.Surface,
        border = BorderStroke(1.dp, YardColors.Border),
    ) {
        Column(
            Modifier.padding(
                horizontal = if (compact) 10.dp else 12.dp,
                vertical = if (compact) 8.dp else 10.dp,
            ),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (icon != null) Icon(icon, contentDescription = null, tint = YardColors.Muted, modifier = Modifier.size(16.dp))
                Text(
                    label,
                    color = YardColors.Muted,
                    style = if (compact) MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp) else MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.size(if (compact) 2.dp else 3.dp))
            Text(
                value,
                color = YardColors.Ink,
                style = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                maxLines = 1,
            )
        }
    }
}

@Composable
internal fun YardInputField(
    modifier: Modifier = Modifier,
    label: String? = null,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    textAlign: TextAlign = TextAlign.Start,
    textStyle: TextStyle = MaterialTheme.typography.titleMedium,
    minHeight: Dp = YardSizes.InputHeight,
    error: String? = null,
    leadingIcon: ImageVector? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    readOnly: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    Column(modifier) {
        if (label != null) {
            Text(
                label,
                color = YardColors.Muted,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
            )
            Spacer(Modifier.size(6.dp))
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = minHeight),
            visualTransformation = visualTransformation,
            singleLine = true,
            readOnly = readOnly,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            placeholder = placeholder?.let { { Text(it) } },
            leadingIcon = leadingIcon?.let { icon ->
                { Icon(icon, contentDescription = null, tint = YardColors.Muted) }
            },
            trailingIcon = trailingIcon,
            isError = error != null,
            textStyle = textStyle.copy(color = YardColors.Ink, textAlign = textAlign),
            shape = YardShapes.Field,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = YardColors.Primary,
                unfocusedBorderColor = YardColors.Border,
                focusedContainerColor = YardColors.Surface,
                unfocusedContainerColor = YardColors.Surface,
                cursorColor = YardColors.Primary,
                errorBorderColor = YardColors.Red,
            ),
        )
        if (error != null) {
            Text(
                error,
                color = YardColors.Red,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp),
            )
        }
    }
}

@Composable
internal fun YardNumberField(
    modifier: Modifier = Modifier,
    label: String? = null,
    value: String,
    onValueChange: (String) -> Unit,
    textAlign: TextAlign = TextAlign.Center,
    keyboardType: KeyboardType = KeyboardType.Decimal,
    minHeight: Dp = 54.dp,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    YardInputField(
        label = label,
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        keyboardType = keyboardType,
        textAlign = textAlign,
        textStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        minHeight = minHeight,
        visualTransformation = visualTransformation,
    )
}

@Composable
internal fun YardSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search",
) {
    YardInputField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        placeholder = placeholder,
        leadingIcon = Icons.Outlined.Search,
        trailingIcon = if (value.isNotEmpty()) {
            {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(Icons.Outlined.Close, contentDescription = "Clear search", tint = YardColors.Muted)
                }
            }
        } else {
            null
        },
        textStyle = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
        minHeight = YardSizes.SearchHeight,
    )
}

@Composable
internal fun YardUnitSelector(
    label: String,
    value: String,
    options: List<String>,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier) {
        Text(label, color = YardColors.Muted, style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.size(6.dp))
        Box {
            Surface(
                modifier = Modifier.fillMaxWidth().heightIn(min = YardSizes.InputHeight).clickable { expanded = true },
                color = YardColors.Surface,
                shape = YardShapes.Field,
                border = BorderStroke(1.dp, YardColors.Border),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(value, modifier = Modifier.weight(1f), color = YardColors.Ink, style = MaterialTheme.typography.titleLarge)
                    Icon(Icons.Outlined.ExpandMore, contentDescription = "Choose $label", tint = YardColors.Ink)
                }
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onValueChange(option)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
internal fun YardInfoBanner(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Outlined.Info,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = YardColors.PrimarySoft,
        shape = RoundedCornerShape(18.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(icon, contentDescription = null, tint = YardColors.Primary, modifier = Modifier.size(22.dp))
            Text(text, color = YardColors.PrimaryDark, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
internal fun YardStickyFooter(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = YardColors.Surface,
        shadowElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(
                horizontal = YardSpacing.Screen,
                vertical = 10.dp,
            ),
            content = content,
        )
    }
}

@Composable
internal fun YardAmountRow(
    label: String,
    amount: String,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
    color: Color = YardColors.Ink,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            label,
            modifier = Modifier.weight(1f),
            color = color,
            style = if (emphasized) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge,
        )
        Text(
            amount,
            color = color,
            style = if (emphasized) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.End,
        )
    }
}

@Composable
internal fun YardDashedPhotoPicker(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(YardColors.Background)
            .drawBehind {
                drawRoundRect(
                    color = YardColors.Primary.copy(alpha = 0.48f),
                    style = Stroke(
                        width = 1.6.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 5.dp.toPx())),
                    ),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(20.dp.toPx()),
                )
            }
            .clickable(onClick = onClick)
            .defaultMinSize(minHeight = 64.dp)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Outlined.PhotoCamera, contentDescription = null, tint = YardColors.Primary, modifier = Modifier.size(YardSizes.Icon))
            Text(label, color = YardColors.Primary, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
internal fun YardPhotoActionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        color = YardColors.Surface,
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Outlined.PhotoCamera, contentDescription = null, tint = YardColors.Ink)
            Text(label, color = YardColors.Ink, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
internal fun YardSectionTitle(title: String, modifier: Modifier = Modifier) {
    Text(title, modifier = modifier, style = MaterialTheme.typography.titleLarge, color = YardColors.Ink)
}

internal enum class YardTab(val label: String, val icon: ImageVector) {
    Home("Home", Icons.Outlined.Home),
    Sales("Sales", Icons.AutoMirrored.Outlined.ReceiptLong),
    Khata("Khata", Icons.Outlined.AccountBalanceWallet),
    More("More", Icons.Outlined.GridView),
}

@Composable
internal fun YardBottomBar(
    selected: YardTab,
    onSelect: (YardTab) -> Unit,
    onAdd: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxWidth()
            .height(YardSizes.BottomBarHeight)
            .background(YardColors.Surface)
            .drawBehind {
                // DrawScope provides drawLine as a receiver member.
                drawLine(
                    color = YardColors.Divider,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx(),
                )
            },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp).align(Alignment.Center),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            YardBottomItem(YardTab.Home, selected, onSelect, Modifier.weight(1f))
            YardBottomItem(YardTab.Sales, selected, onSelect, Modifier.weight(1f))
            Spacer(Modifier.weight(1f))
            YardBottomItem(YardTab.Khata, selected, onSelect, Modifier.weight(1f))
            YardBottomItem(YardTab.More, selected, onSelect, Modifier.weight(1f))
        }
        Surface(
            modifier = Modifier.align(Alignment.TopCenter).offset(y = (-16).dp).size(YardSizes.BottomAction),
            color = YardColors.Primary,
            shape = CircleShape,
            shadowElevation = 4.dp,
            border = BorderStroke(2.dp, YardColors.Surface),
        ) {
            IconButton(onClick = onAdd, modifier = Modifier.size(YardSizes.BottomAction)) {
                Icon(Icons.Outlined.Add, contentDescription = "Add new entry", tint = Color.White, modifier = Modifier.size(34.dp))
            }
        }
    }
}

@Composable
private fun YardBottomItem(
    tab: YardTab,
    selected: YardTab,
    onSelect: (YardTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val active = tab == selected
    Column(
        modifier = modifier.height(66.dp).clickable { onSelect(tab) }.padding(top = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            tab.icon,
            contentDescription = null,
            tint = if (active) YardColors.Primary else YardColors.Muted,
            modifier = Modifier.size(23.dp),
        )
        Spacer(Modifier.size(3.dp))
        Text(
            tab.label,
            color = if (active) YardColors.Primary else YardColors.Muted,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
        )
    }
}

internal fun formatAmount(amount: Long): String = String.format(Locale.US, "%,d", amount)
internal fun formatRupees(amount: Long): String = "Rs ${formatAmount(amount)}"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun YardModalBottomSheet(
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        ),
        containerColor = YardColors.Surface,
        contentColor = YardColors.Ink,
        shape = YardShapes.Sheet,
        scrimColor = YardColors.PrimaryDark.copy(alpha = 0.72f),
        dragHandle = { BottomSheetDefaults.DragHandle(color = YardColors.Border) },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().imePadding(),
            content = content,
        )
    }
}
