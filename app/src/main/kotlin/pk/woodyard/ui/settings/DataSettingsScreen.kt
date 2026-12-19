package pk.woodyard.ui.settings

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import pk.woodyard.R
import pk.woodyard.core.share.Sharing
import pk.woodyard.core.text.uiText
import pk.woodyard.core.viewmodel.appViewModel
import pk.woodyard.domain.export.CsvExporter
import pk.woodyard.ui.common.QueryContent
import pk.woodyard.ui.common.YardScreen
import pk.woodyard.ui.components.YardPrimaryButton
import pk.woodyard.ui.components.YardStatusTag
import pk.woodyard.ui.components.YardSurfaceCard
import pk.woodyard.ui.components.YardTagTone
import pk.woodyard.ui.home.LedgerViewModel
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.nav.AppNavigator
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardTypeScale

@Composable
fun DataSettingsScreen(nav: AppNavigator) {
    val viewModel = appViewModel { app, _ -> LedgerViewModel(app) }
    val state by viewModel.summary.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    YardScreen(title = stringResource(R.string.settings_data_title), onBack = nav::back) {
        QueryContent(state = state, onRetry = viewModel::retry) { summary ->
            YardSurfaceCard {
                Text(text = stringResource(R.string.data_sync_title), style = YardTypeScale.bodySemibold, color = YardColors.Ink)
                if (summary.ledger.hasPendingWrites) {
                    YardStatusTag(text = stringResource(R.string.sync_pending), tone = YardTagTone.AMBER)
                    Text(text = stringResource(R.string.data_sync_pending_hint), style = YardTypeScale.small, color = YardColors.Muted)
                } else {
                    YardStatusTag(text = stringResource(R.string.sync_done), tone = YardTagTone.POSITIVE)
                    Text(text = stringResource(R.string.data_sync_done_hint), style = YardTypeScale.small, color = YardColors.Muted)
                }
            }
            YardSurfaceCard {
                Text(text = stringResource(R.string.data_export_title), style = YardTypeScale.bodySemibold, color = YardColors.Ink)
                Text(text = stringResource(R.string.data_export_hint), style = YardTypeScale.small, color = YardColors.Muted)
            }
            val exportTitle = stringResource(R.string.data_export_button)
            YardPrimaryButton(
                text = exportTitle,
                onClick = {
                    scope.launch {
                        val shared = try {
                            val file = withContext(Dispatchers.IO) {
                                Sharing.newSharedFile(context, "woodyard-history.csv").also { it.writeText(CsvExporter.entries(summary.ledger)) }
                            }
                            Sharing.shareFile(context, file, "text/csv", exportTitle)
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (failure: Exception) {
                            false
                        }
                        if (!shared) viewModel.showMessage(uiText(R.string.error_share))
                    }
                },
                leadingIcon = YardIcon.DOWNLOAD,
            )
        }
    }
}
