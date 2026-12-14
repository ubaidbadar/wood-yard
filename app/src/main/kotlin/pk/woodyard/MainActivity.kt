package pk.woodyard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.icons.YardIconSize
import pk.woodyard.ui.icons.WoodYardIcon
import pk.woodyard.ui.theme.WoodYardTheme
import pk.woodyard.ui.theme.YardColors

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
                    Column(
                        modifier = Modifier.fillMaxSize().safeDrawingPadding(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        WoodYardIcon(
                            icon = YardIcon.LAYERS,
                            contentDescription = "Wood Yard",
                            size = YardIconSize.FLOATING_ACTION,
                            tint = YardColors.Primary,
                        )
                        Text(
                            text = "Wood Yard",
                            style = MaterialTheme.typography.headlineMedium,
                            color = YardColors.Ink,
                        )
                        Text(
                            text = "Project foundation ready",
                            style = MaterialTheme.typography.bodyMedium,
                            color = YardColors.Muted,
                        )
                    }
                }
            }
        }
    }
}
