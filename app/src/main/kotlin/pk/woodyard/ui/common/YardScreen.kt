package pk.woodyard.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import pk.woodyard.R
import pk.woodyard.ui.components.YardIconButton
import pk.woodyard.ui.components.YardPageHeader
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardDimensions
import pk.woodyard.ui.theme.YardSpacing

/**
 * The one frame every screen uses: header with optional back button, a scrolling body and an optional
 * pinned footer. Keeping it here means safe areas, the keyboard and wide-screen centering behave the same
 * everywhere.
 *
 * Kotlin analogy: a `<Layout>` component that all pages render inside.
 */
@Composable
fun YardScreen(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    scrollable: Boolean = true,
    bottomBar: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(YardColors.Background),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = YardDimensions.contentMaxWidth)
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = YardDimensions.pageHorizontalInset, vertical = YardSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
            ) {
                if (onBack != null) {
                    YardIconButton(
                        icon = YardIcon.BACK,
                        contentDescription = stringResource(R.string.action_back),
                        onClick = onBack,
                    )
                }
                YardPageHeader(title = title, modifier = Modifier.weight(1f), actions = actions)
            }
            val bodyModifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .let { if (scrollable) it.verticalScroll(rememberScrollState()) else it }
                .padding(horizontal = YardDimensions.pageHorizontalInset)
            Column(
                modifier = bodyModifier,
                verticalArrangement = Arrangement.spacedBy(YardSpacing.sm),
            ) {
                content()
                if (scrollable) Spacer(modifier = Modifier.height(YardSpacing.md))
            }
            bottomBar?.invoke()
        }
    }
}
