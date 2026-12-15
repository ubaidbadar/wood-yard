package pk.woodyard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import pk.woodyard.ui.components.YardBottomNavigation
import pk.woodyard.ui.components.YardTab
import pk.woodyard.ui.preview.DesignSystemPreview
import pk.woodyard.ui.theme.WoodYardTheme
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardDimensions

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        DesignSystemPreview(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = YardDimensions.contentMaxWidth)
                .fillMaxWidth(),
        )

        // Navigation is showcased as a reusable component; destinations are intentionally absent.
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
