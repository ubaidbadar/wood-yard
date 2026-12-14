package pk.woodyard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import pk.woodyard.ui.components.YardBottomNavigation
import pk.woodyard.ui.components.YardEntryOptionCard
import pk.woodyard.ui.components.YardTab
import pk.woodyard.ui.home.HomeAction
import pk.woodyard.ui.home.HomeScreen
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.more.MoreScreen
import pk.woodyard.ui.more.MoreSection
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardDimensions
import pk.woodyard.ui.theme.YardShapes
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale
import pk.woodyard.ui.theme.WoodYardTheme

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

private data class InfoMessage(
    val title: String,
    val message: String,
)

private enum class EntryOption(
    val title: String,
    val description: String,
    val icon: YardIcon,
    val containerColor: Color,
    val iconTint: Color,
) {
    NEW_SALE(
        "New sale",
        "Wood to customer",
        YardIcon.FILE,
        YardColors.PositiveContainer,
        YardColors.PositiveContent,
    ),
    WOOD_IN(
        "Wood in",
        "From supplier",
        YardIcon.TRUCK,
        YardColors.AmberContainer,
        YardColors.AmberContent,
    ),
    RECEIVE_MONEY(
        "Receive money",
        "Customer pays you",
        YardIcon.DOWN,
        YardColors.NeutralContainer,
        YardColors.NeutralContent,
    ),
    PAY_MONEY(
        "Pay money",
        "Supplier or labour",
        YardIcon.UP,
        YardColors.DestructiveContainer,
        YardColors.DestructiveContent,
    ),
    EXPENSE(
        "Expense",
        "Diesel, blade, bills",
        YardIcon.WALLET,
        YardColors.AmberContainer,
        YardColors.AmberContent,
    ),
    CALCULATE_WOOD(
        "Calculate wood",
        "Without a bill",
        YardIcon.SCALE,
        YardColors.NeutralContainer,
        YardColors.NeutralContent,
    ),
)

@Composable
private fun WoodYardApp() {
    var selectedTab by rememberSaveable { mutableStateOf(YardTab.HOME) }
    var showEntrySheet by rememberSaveable { mutableStateOf(false) }
    var infoMessage by remember { mutableStateOf<InfoMessage?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(YardColors.Background)
            .statusBarsPadding(),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            when (selectedTab) {
                YardTab.HOME -> HomeScreen(
                    onActionClick = { action ->
                        infoMessage = InfoMessage(
                            title = action.label,
                            message = "This entry screen is not connected yet. No record was created or saved.",
                        )
                    },
                    onNotificationsClick = {
                        infoMessage = InfoMessage(
                            title = "Notifications",
                            message = "Notifications will appear here when business activity and reminders are connected.",
                        )
                    },
                    modifier = Modifier
                        .widthIn(max = YardDimensions.contentMaxWidth)
                        .fillMaxSize(),
                )

                YardTab.MORE -> MoreScreen(
                    onSectionClick = { section ->
                        infoMessage = InfoMessage(
                            title = section.title,
                            message = section.availabilityMessage,
                        )
                    },
                    onUrduClick = {
                        infoMessage = InfoMessage(
                            title = "Language",
                            message = "Urdu translations are not included yet. English remains active.",
                        )
                    },
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxSize(),
                )
            }
        }

        YardBottomNavigation(
            selectedTab = selectedTab,
            onHomeSelected = { selectedTab = YardTab.HOME },
            onMoreSelected = { selectedTab = YardTab.MORE },
            onAddSelected = { showEntrySheet = true },
        )
    }

    if (showEntrySheet) {
        AddEntryBottomSheet(
            onDismiss = { showEntrySheet = false },
            onOptionSelected = { option ->
                showEntrySheet = false
                infoMessage = InfoMessage(
                    title = option.title,
                    message = "This entry workflow is not connected yet. No record was created or saved.",
                )
            },
        )
    }

    infoMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { infoMessage = null },
            title = {
                Text(text = message.title, style = YardTypeScale.headingBold, color = YardColors.Ink)
            },
            text = {
                Text(text = message.message, style = YardTypeScale.body, color = YardColors.Muted)
            },
            confirmButton = {
                TextButton(onClick = { infoMessage = null }) {
                    Text(text = "Got it", color = YardColors.Primary)
                }
            },
            shape = YardShapes.card,
            containerColor = YardColors.Surface,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddEntryBottomSheet(
    onDismiss: () -> Unit,
    onOptionSelected: (EntryOption) -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = YardColors.Surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = YardSpacing.md)
                .padding(bottom = YardSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(YardSpacing.sm),
        ) {
            Text(text = "Add new entry", style = YardTypeScale.title, color = YardColors.Ink)

            EntryOption.values().toList().chunked(2).forEach { rowOptions ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(YardSpacing.sm),
                ) {
                    rowOptions.forEach { option ->
                        YardEntryOptionCard(
                            title = option.title,
                            description = option.description,
                            icon = option.icon,
                            containerColor = option.containerColor,
                            iconTint = option.iconTint,
                            onClick = { onOptionSelected(option) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (rowOptions.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            Text(
                text = "These entry workflows are not connected yet. Selecting one will not save a record.",
                style = YardTypeScale.small,
                color = YardColors.Muted,
            )
        }
    }
}
