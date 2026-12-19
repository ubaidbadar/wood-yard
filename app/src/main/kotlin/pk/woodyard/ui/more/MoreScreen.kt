package pk.woodyard.ui.more

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import pk.woodyard.R
import pk.woodyard.ui.common.YardScreen
import pk.woodyard.ui.components.YardSettingsRow
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.nav.AppNavigator

@Composable
fun MoreScreen(nav: AppNavigator, onChangeLanguage: () -> Unit) {
    YardScreen(title = stringResource(R.string.more_title)) {
        YardSettingsRow(
            title = stringResource(R.string.reports_title),
            subtitle = stringResource(R.string.more_reports_subtitle),
            icon = YardIcon.CHART,
            onClick = nav::reports,
        )
        YardSettingsRow(
            title = stringResource(R.string.dues_title),
            subtitle = stringResource(R.string.more_dues_subtitle),
            icon = YardIcon.BELL,
            onClick = nav::dues,
        )
        YardSettingsRow(
            title = stringResource(R.string.activity_title),
            subtitle = stringResource(R.string.more_activity_subtitle),
            icon = YardIcon.LOG,
            onClick = { nav.activity() },
        )
        YardSettingsRow(
            title = stringResource(R.string.verify_title),
            subtitle = stringResource(R.string.more_verify_subtitle),
            icon = YardIcon.QR,
            onClick = nav::verify,
        )
        YardSettingsRow(
            title = stringResource(R.string.settings_profile_title),
            subtitle = stringResource(R.string.more_profile_subtitle),
            icon = YardIcon.SETTINGS,
            onClick = nav::settingsProfile,
        )
        YardSettingsRow(
            title = stringResource(R.string.settings_data_title),
            subtitle = stringResource(R.string.more_data_subtitle),
            icon = YardIcon.CLOUD,
            onClick = nav::settingsData,
        )
        YardSettingsRow(
            title = stringResource(R.string.language_change),
            subtitle = stringResource(R.string.more_language_subtitle),
            icon = YardIcon.GLOBE,
            onClick = onChangeLanguage,
        )
        YardSettingsRow(
            title = stringResource(R.string.settings_account_title),
            subtitle = stringResource(R.string.more_account_subtitle),
            icon = YardIcon.LOCK,
            onClick = nav::settingsAccount,
        )
    }
}
