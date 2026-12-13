package pk.woodyard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import pk.woodyard.ui.WoodYardApp
import pk.woodyard.ui.theme.WoodYardTheme
import pk.woodyard.ui.theme.YardColors

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                YardColors.Background.toArgb(),
                YardColors.Background.toArgb(),
            ),
            navigationBarStyle = SystemBarStyle.light(
                YardColors.Background.toArgb(),
                YardColors.Background.toArgb(),
            ),
        )
        setContent {
            WoodYardTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = YardColors.Background,
                ) {
                    Box(Modifier.fillMaxSize().safeDrawingPadding()) {
                        WoodYardApp()
                    }
                }
            }
        }
    }
}
