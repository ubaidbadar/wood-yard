package pk.woodyard.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.window.Dialog
import pk.woodyard.R
import pk.woodyard.domain.calc.EpochDays
import pk.woodyard.ui.icons.WoodYardIcon
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.icons.YardIconSize
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardDimensions
import pk.woodyard.ui.theme.YardShapes
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

/** One row in a selection list. [id] is what the caller stores; the other fields are only for display. */
data class PickerOption(
    val id: String,
    val title: String,
    val subtitle: String? = null,
)

/** A field that looks like the text fields but opens something when tapped, instead of taking typed text. */
@Composable
fun YardPickerField(
    label: String,
    value: String?,
    placeholder: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    enabled: Boolean = true,
    icon: YardIcon = YardIcon.DOWN,
) {
    val borderColor = if (errorMessage != null) YardColors.DestructiveContent else YardColors.FieldBorder
    val borderWidth = if (errorMessage != null) YardDimensions.fieldStateBorder else YardDimensions.hairlineBorder
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(if (errorMessage != null) YardSpacing.xs else YardSpacing.xxs),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = YardDimensions.field)
                .clip(YardShapes.control)
                .background(if (enabled) YardColors.Surface else YardColors.NeutralContainer)
                .border(borderWidth, borderColor, YardShapes.control)
                .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
                .padding(horizontal = YardSpacing.md, vertical = YardSpacing.xs)
                .semantics { if (errorMessage != null) error(errorMessage) },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = label, style = YardTypeScale.fieldLabel, color = YardColors.Muted)
                Text(
                    text = value ?: placeholder,
                    style = YardTypeScale.fieldValue,
                    color = if (value == null) YardColors.Muted else YardColors.Ink,
                    maxLines = 1,
                )
            }
            WoodYardIcon(
                icon = icon,
                contentDescription = null,
                tint = YardColors.Muted,
                size = YardIconSize.CHIP,
            )
        }
        if (errorMessage != null) {
            Text(text = errorMessage, style = YardTypeScale.notice, color = YardColors.DestructiveContent)
        }
    }
}

/** Modal list of choices. When [onAddNew] is set, a first row lets the user create a missing option on the spot. */
@Composable
fun YardOptionDialog(
    title: String,
    options: List<PickerOption>,
    selectedId: String?,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
    emptyText: String? = null,
    addNewText: String? = null,
    onAddNew: (() -> Unit)? = null,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = YardShapes.card, color = YardColors.Surface) {
            Column(
                modifier = Modifier.padding(YardSpacing.md),
                verticalArrangement = Arrangement.spacedBy(YardSpacing.xs),
            ) {
                Text(text = title, style = YardTypeScale.heading, color = YardColors.Ink)
                if (options.isEmpty() && emptyText != null) {
                    Text(text = emptyText, style = YardTypeScale.body, color = YardColors.Muted)
                }
                LazyColumn(
                    modifier = Modifier.heightIn(max = LIST_MAX_HEIGHT),
                    verticalArrangement = Arrangement.spacedBy(YardSpacing.xxs),
                ) {
                    items(options, key = { it.id }) { option ->
                        OptionRow(option = option, selected = option.id == selectedId, onClick = { onSelect(option.id) })
                    }
                }
                if (onAddNew != null && addNewText != null) {
                    TextButton(onClick = onAddNew) {
                        Text(text = addNewText, style = YardTypeScale.button, color = YardColors.Primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionRow(option: PickerOption, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = YardDimensions.interactiveTarget)
            .clip(YardShapes.control)
            .background(if (selected) YardColors.PositiveContainer else YardColors.Surface)
            .border(BorderStroke(YardDimensions.hairlineBorder, YardColors.CardBorder), YardShapes.control)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = YardSpacing.sm, vertical = YardSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = option.title, style = YardTypeScale.bodyMedium, color = YardColors.Ink)
            if (option.subtitle != null) {
                Text(text = option.subtitle, style = YardTypeScale.small, color = YardColors.Muted)
            }
        }
        if (selected) {
            WoodYardIcon(
                icon = YardIcon.CHECK,
                contentDescription = null,
                tint = YardColors.Primary,
                size = YardIconSize.CHIP,
            )
        }
    }
}

/** Picker field plus its dialog in one piece: tap, choose, done. */
@Composable
fun YardSelectField(
    label: String,
    placeholder: String,
    options: List<PickerOption>,
    selectedId: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    enabled: Boolean = true,
    emptyText: String? = null,
    addNewText: String? = null,
    onAddNew: (() -> Unit)? = null,
) {
    var open by rememberSaveable { mutableStateOf(false) }
    val selected = options.firstOrNull { it.id == selectedId }
    YardPickerField(
        label = label,
        value = selected?.title,
        placeholder = placeholder,
        onClick = { open = true },
        modifier = modifier,
        errorMessage = errorMessage,
        enabled = enabled,
    )
    if (open) {
        YardOptionDialog(
            title = label,
            options = options,
            selectedId = selectedId,
            onSelect = { id ->
                open = false
                onSelect(id)
            },
            onDismiss = { open = false },
            emptyText = emptyText,
            addNewText = addNewText,
            onAddNew = onAddNew?.let { add ->
                {
                    open = false
                    add()
                }
            },
        )
    }
}

/** Day picker. Entries can be back-dated but never dated in the future, so [maxEpochDay] is normally today. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YardDateField(
    label: String,
    epochDay: Long,
    maxEpochDay: Long,
    onChange: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val formats = rememberFormats()
    var open by rememberSaveable { mutableStateOf(false) }
    YardPickerField(
        label = label,
        value = formats.day(epochDay),
        placeholder = "",
        onClick = { open = true },
        modifier = modifier,
        icon = YardIcon.CALENDAR,
    )
    if (open) {
        val maxMillis = EpochDays.toPickerMillis(maxEpochDay)
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = EpochDays.toPickerMillis(epochDay),
            selectableDates = remember(maxMillis) {
                object : SelectableDates {
                    override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis <= maxMillis + EpochDays.MILLIS_PER_DAY - 1L
                }
            },
        )
        DatePickerDialog(
            onDismissRequest = { open = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { onChange(EpochDays.fromPickerMillis(it)) }
                        open = false
                    },
                ) {
                    Text(stringResource(R.string.action_done), style = YardTypeScale.button, color = YardColors.Primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { open = false }) {
                    Text(stringResource(R.string.action_cancel), style = YardTypeScale.button, color = YardColors.Muted)
                }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}

private val LIST_MAX_HEIGHT = 360.dp
