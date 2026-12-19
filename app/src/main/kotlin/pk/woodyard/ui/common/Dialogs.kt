package pk.woodyard.ui.common

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import pk.woodyard.R
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardShapes
import pk.woodyard.ui.theme.YardTypeScale

/** Asks the user to confirm a step that cannot be taken back, such as voiding an entry. */
@Composable
fun YardConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = false,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = YardShapes.card,
        containerColor = YardColors.Surface,
        title = { Text(text = title, style = YardTypeScale.heading, color = YardColors.Ink) },
        text = { Text(text = message, style = YardTypeScale.body, color = YardColors.Muted) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = confirmText,
                    style = YardTypeScale.button,
                    color = if (destructive) YardColors.DestructiveContent else YardColors.Primary,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.action_cancel),
                    style = YardTypeScale.button,
                    color = YardColors.Muted,
                )
            }
        },
    )
}
