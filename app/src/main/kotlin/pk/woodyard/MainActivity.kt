package pk.woodyard

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import pk.woodyard.app.LocaleContext
import pk.woodyard.app.WoodYardApplication
import pk.woodyard.ui.shell.WoodYardRoot
import pk.woodyard.ui.theme.WoodYardTheme
import pk.woodyard.ui.theme.YardColors

class MainActivity : ComponentActivity() {
    /** Applies the saved language before any screen reads a string; Urdu also flips the layout to right-to-left. */
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleContext.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as WoodYardApplication).container
        setContent {
            WoodYardTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = YardColors.Background) {
                    WoodYardRoot(container)
                }
            }
        }
    }
}
