package pk.woodyard.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import pk.woodyard.R
import pk.woodyard.core.query.QueryState
import pk.woodyard.core.text.asString
import pk.woodyard.ui.components.YardEmptyState
import pk.woodyard.ui.components.YardSecondaryButton
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardSpacing

/**
 * Renders the three states of a read the same way on every screen: spinner, error with retry, or content.
 *
 * Kotlin analogy: the `if (isLoading) ... if (error) ... return <Page data={data} />` block of a React query page.
 */
@Composable
fun <T> QueryContent(
    state: QueryState<T>,
    onRetry: (() -> Unit)?,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.(T) -> Unit,
) {
    when (state) {
        is QueryState.Loading -> Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = YardSpacing.lg),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = YardColors.Primary)
        }

        is QueryState.Failure -> Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(YardSpacing.sm),
        ) {
            YardEmptyState(
                title = stringResource(R.string.error_load_title),
                description = state.error.asString(),
                icon = YardIcon.ALERT,
            )
            if (onRetry != null) {
                YardSecondaryButton(text = stringResource(R.string.action_retry), onClick = onRetry)
            }
        }

        is QueryState.Success -> Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(YardSpacing.sm),
        ) {
            content(state.data)
        }
    }
}
