package pk.woodyard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import pk.woodyard.ui.components.YardBottomNavigation
import pk.woodyard.ui.components.YardNavigationRail
import pk.woodyard.ui.components.YardTab
import pk.woodyard.ui.preview.DesignSystemPreview
import pk.woodyard.ui.theme.WoodYardTheme
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardResponsiveLayout
import pk.woodyard.ui.theme.YardWindowSizeClass

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WoodYardTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = YardColors.Background,
                ) {
                    WoodYardApp()
                }
            }
        }
    }
}

@Composable
private fun WoodYardApp() {
    var selectedTab by rememberSaveable { mutableStateOf(YardTab.HOME) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
    ) {
        val windowSizeClass = YardWindowSizeClass.from(maxWidth, maxHeight)
        val layout = YardResponsiveLayout.forWindow(windowSizeClass)

        Row(modifier = Modifier.fillMaxSize().imePadding()) {
            if (layout.useNavigationRail) {
                YardNavigationRail(
                    selectedTab = selectedTab,
                    onHomeSelected = { selectedTab = YardTab.HOME },
                    onStockSelected = { selectedTab = YardTab.STOCK },
                    onLedgerSelected = { selectedTab = YardTab.LEDGER },
                    onMoreSelected = { selectedTab = YardTab.MORE },
                    onAddSelected = {},
                    modifier = Modifier.navigationBarsPadding(),
                )
            }
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                DesignSystemPreview(
                    modifier = Modifier.weight(1f).fillMaxWidth()
                        .then(if (layout.useNavigationRail) Modifier.navigationBarsPadding() else Modifier),
                    layout = layout,
                )
                if (!layout.useNavigationRail) {
                    YardBottomNavigation(
                        selectedTab = selectedTab,
                        onHomeSelected = { selectedTab = YardTab.HOME },
                        onStockSelected = { selectedTab = YardTab.STOCK },
                        onLedgerSelected = { selectedTab = YardTab.LEDGER },
                        onMoreSelected = { selectedTab = YardTab.MORE },
                        onAddSelected = {},
                    )
                }
            }
        }
    }
}
