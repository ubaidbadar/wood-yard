package pk.woodyard.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import pk.woodyard.R
import pk.woodyard.core.action.ActionState
import pk.woodyard.core.text.asString
import pk.woodyard.ui.components.YardBottomActionBar
import pk.woodyard.ui.components.YardPrimaryButton
import pk.woodyard.ui.components.YardWarningNotice
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.theme.YardSpacing

/**
 * Sticky save bar used by every form: shows the failure of the last attempt and disables itself while a
 * save is running, so the same entry cannot be submitted twice.
 */
@Composable
fun YardSaveBar(
    text: String,
    action: ActionState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: YardIcon? = null,
    extra: (@Composable () -> Unit)? = null,
) {
    YardBottomActionBar(modifier = modifier) {
        if (action is ActionState.Failed) {
            YardWarningNotice(text = action.error.asString())
        }
        extra?.invoke()
        YardPrimaryButton(
            text = if (action == ActionState.Running) stringResource(R.string.action_saving) else text,
            onClick = onClick,
            enabled = enabled && action != ActionState.Running,
            leadingIcon = leadingIcon,
        )
    }
}

/** Small column wrapper that groups related fields with the standard gap. */
@Composable
fun YardFieldGroup(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
        content()
    }
}
