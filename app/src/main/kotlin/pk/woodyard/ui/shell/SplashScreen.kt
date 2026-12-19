package pk.woodyard.ui.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import pk.woodyard.ui.theme.YardColors

/** Shown while the sign-in state or the ledger is first loading. */
@Composable
fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(YardColors.Background),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(color = YardColors.Primary)
    }
}
