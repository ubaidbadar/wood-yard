package pk.woodyard.ui.shell

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import pk.woodyard.R
import pk.woodyard.app.AppLanguage
import pk.woodyard.ui.common.PickerOption
import pk.woodyard.ui.common.YardOptionDialog

/** Language names are always written in their own language so a user who cannot read the current one can still find theirs. */
@Composable
fun LanguageDialog(current: AppLanguage, onSelect: (AppLanguage) -> Unit, onDismiss: () -> Unit) {
    YardOptionDialog(
        title = stringResource(R.string.language_change),
        options = AppLanguage.entries.map { PickerOption(it.tag, if (it == AppLanguage.URDU) "اردو" else "English") },
        selectedId = current.tag,
        onSelect = { tag -> onSelect(AppLanguage.fromTag(tag)) },
        onDismiss = onDismiss,
    )
}
