package pk.woodyard.ui.icons

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import pk.woodyard.R

enum class YardIcon(
    @DrawableRes val drawableRes: Int,
    val accessibilityLabel: String,
) {
    HOME(R.drawable.ic_home, "Home"),
    LAYERS(R.drawable.ic_layers, "Layers"),
    BOOK(R.drawable.ic_book, "Book"),
    GRID(R.drawable.ic_grid, "Grid"),
    PLUS(R.drawable.ic_plus, "Add"),
    BACK(R.drawable.ic_back, "Back"),
    CHEVRON(R.drawable.ic_chev, "Chevron"),
    TRUCK(R.drawable.ic_truck, "Truck"),
    TAG(R.drawable.ic_tag, "Tag"),
    SAW(R.drawable.ic_saw, "Saw"),
    USERS(R.drawable.ic_users, "Users"),
    WALLET(R.drawable.ic_wallet, "Wallet"),
    UP(R.drawable.ic_up, "Move up"),
    DOWN(R.drawable.ic_down, "Move down"),
    SEND(R.drawable.ic_send, "Send"),
    SHIELD(R.drawable.ic_shield, "Shield"),
    BELL(R.drawable.ic_bell, "Notifications"),
    LOG(R.drawable.ic_log, "Log"),
    ALERT(R.drawable.ic_alert, "Alert"),
    PHONE(R.drawable.ic_phone, "Phone"),
    USER(R.drawable.ic_user, "User"),
    FILE(R.drawable.ic_file, "File"),
    CHART(R.drawable.ic_chart, "Chart"),
    LOCK(R.drawable.ic_lock, "Lock"),
    CLOUD(R.drawable.ic_cloud, "Cloud"),
    COPY(R.drawable.ic_copy, "Copy"),
    CHECK(R.drawable.ic_check, "Check"),
    SHARE(R.drawable.ic_share, "Share"),
    SEARCH(R.drawable.ic_search, "Search"),
    CLOSE(R.drawable.ic_x, "Close"),
    EDIT(R.drawable.ic_edit, "Edit"),
    TRASH(R.drawable.ic_trash, "Delete"),
    CALENDAR(R.drawable.ic_calendar, "Calendar"),
    DOWNLOAD(R.drawable.ic_download, "Download"),
    FILTER(R.drawable.ic_filter, "Filter"),
    CLOCK(R.drawable.ic_clock, "Clock"),
    SCALE(R.drawable.ic_scale, "Scale"),
    GLOBE(R.drawable.ic_globe, "Globe"),
    SETTINGS(R.drawable.ic_settings, "Settings"),
    QR(R.drawable.ic_qr, "QR code"),
    PRINTER(R.drawable.ic_printer, "Printer"),
}

enum class YardIconSize(val value: Dp) {
    PILL(16.dp),
    CHIP(18.dp),
    BUTTON(20.dp),
    STANDARD(24.dp),
    FLOATING_ACTION(28.dp),
}

@Composable
fun WoodYardIcon(
    icon: YardIcon,
    contentDescription: String? = icon.accessibilityLabel,
    modifier: Modifier = Modifier,
    size: YardIconSize = YardIconSize.STANDARD,
    tint: Color = LocalContentColor.current,
) {
    Icon(
        painter = painterResource(id = icon.drawableRes),
        contentDescription = contentDescription,
        modifier = modifier.size(size.value),
        tint = tint,
    )
}
