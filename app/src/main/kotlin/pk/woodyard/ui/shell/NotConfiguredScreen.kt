package pk.woodyard.ui.shell

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import pk.woodyard.R
import pk.woodyard.ui.common.YardScreen
import pk.woodyard.ui.components.YardEmptyState
import pk.woodyard.ui.components.YardSurfaceCard
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardTypeScale

/** Shown when the build has no Firebase keys. Only developers meet this screen; it says exactly what to set. */
@Composable
fun NotConfiguredScreen() {
    YardScreen(title = stringResource(R.string.app_name)) {
        YardEmptyState(
            title = stringResource(R.string.not_configured_title),
            description = stringResource(R.string.not_configured_description),
            icon = YardIcon.CLOUD,
        )
        YardSurfaceCard {
            Text(text = "FIREBASE_API_KEY", style = YardTypeScale.small, color = YardColors.Ink)
            Text(text = "FIREBASE_APP_ID", style = YardTypeScale.small, color = YardColors.Ink)
            Text(text = "FIREBASE_PROJECT_ID", style = YardTypeScale.small, color = YardColors.Ink)
            Text(text = stringResource(R.string.not_configured_hint), style = YardTypeScale.small, color = YardColors.Muted)
        }
    }
}
