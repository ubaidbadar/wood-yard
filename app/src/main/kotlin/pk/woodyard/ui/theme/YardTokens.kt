package pk.woodyard.ui.theme

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** The single source of truth for the supplied Lakri / Wood Yard visual system. */
object YardColors {
    val Background = Color(0xFFF4F1EA)
    val Surface = Color(0xFFFFFFFF)
    val Ink = Color(0xFF14201A)
    val Muted = Color(0xFF5E6B63)
    val Primary = Color(0xFF14442E)
    val PrimaryPressed = Color(0xFF0E3322)
    val PrimaryDisabled = Color(0xFFB9C4BD)
    val Accent = Color(0xFFE8A93B)
    val Positive = Color(0xFF17694A)
    val OnPrimaryMuted = Color(0xFFC4D8CB)
    val Track = Color(0xFFDAD5C8)

    val CardBorder = Color(0xFFECE8DE)
    val ControlBorder = Color(0xFFD5D0C3)
    val FieldBorder = Color(0xFFE3DED2)
    val SegmentedTrack = Color(0xFFE8E4D9)

    val PositiveContainer = Color(0xFFE1EDE5)
    val PositiveContent = Color(0xFF14442E)
    val WarningContainer = Color(0xFFFFF1D6)
    val WarningContent = Color(0xFF7A4300)
    val AmberContainer = Color(0xFFFBE8C8)
    val AmberContent = Color(0xFF7A4300)
    val NeutralContainer = Color(0xFFECE8DE)
    val NeutralContent = Color(0xFF14201A)
    val DestructiveContainer = Color(0xFFFADCD5)
    val DestructiveContent = Color(0xFF8A1F14)
}

/**
 * Proposed dark palette from DS_Colors.dc.html.
 * These tokens are prepared for a future theme; the app continues to use light mode only.
 */
object YardDarkColors {
    val Background = Color(0xFF0E1713)
    val Surface = Color(0xFF16231C)
    val Ink = Color(0xFFEEF3EE)
    val Muted = Color(0xFF9DB0A4)
    val Primary = Color(0xFF5CC795)
    val OnPrimary = Color(0xFF06281A)
    val Accent = Color(0xFFF0B84F)
    val PositiveContainer = Color(0xFF1F3A2B)
    val PositiveContent = Color(0xFF8FD9B1)
    val WarningContainer = Color(0xFF3A2C12)
    val WarningContent = Color(0xFFF2C879)
    val DestructiveContainer = Color(0xFF3F1E19)
    val DestructiveContent = Color(0xFFF4A79C)
    val CardBorder = Color(0xFF243329)
}

object YardSpacing {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 40.dp
}

object YardDimensions {
    val minimumTouchTarget = 48.dp
    val interactiveTarget = minimumTouchTarget
    val chip = 44.dp
    val iconButton = 44.dp
    val header = 44.dp
    val listIconCircle = 40.dp
    val field = 56.dp
    val fieldStateBorder = 2.dp
    val switchTrackWidth = 52.dp
    val switchTrackHeight = 32.dp
    val switchThumb = 24.dp
    val switchInset = 4.dp
    val largeNumberField = 80.dp
    val otpDigit = 64.dp
    val tableCell = 48.dp
    val button = 56.dp
    val actionTileMinHeight = 104.dp
    val entryOptionMinHeight = 136.dp
    val settingsRowMinHeight = 64.dp
    val navigationRailWidth = 80.dp
    val navigationRailItemMinHeight = 64.dp
    val metricCardMinWidth = 160.dp
    val actionTileMinWidth = 144.dp
    val entryOptionMinWidth = 240.dp
    val contentCardMinWidth = 300.dp
    val iconGalleryMinCellWidth = 72.dp
    val emptyStateIcon = 56.dp
    val heroCardPadding = 20.dp
    val emptyStatePadding = 24.dp
    val emptyStateActionMaxWidth = 200.dp
    val heroStripePeriod = 14.dp
    val heroStripeWidth = 2.dp
    val progressLegendRadius = 3.dp
    val progressBarHeight = 12.dp
    val progressBarRadius = 6.dp
    val progressSegmentGap = 2.dp
    val progressLegendDot = 12.dp
    val entryIcon = 48.dp
    val segmentedControl = 52.dp
    val segmentedItemMinHeight = 44.dp
    val avatar = 56.dp
    val tableColumnWidth = 72.dp
    val hairlineBorder = 1.dp
    val avatarSelectionBorder = 2.dp
    val bottomNavFabBorder = 4.dp
    val statusTagVerticalPadding = 2.dp
    val bottomActionSafeArea = 24.dp

    // The reference bottom bar is 84px high: 1px divider + 59px content + 24px safe area.
    val bottomTabBar = 84.dp
    val bottomTabContentHeight = 59.dp
    val bottomNavItemWidth = 64.dp
    val bottomNavItemHeight = 56.dp
    val bottomNavItemGap = 2.dp
    val bottomNavActionSlot = 56.dp
    val bottomNavFab = 56.dp
    val bottomNavFabLift = 14.dp
}

object YardRadii {
    val tag = 8.dp
    val segment = 12.dp
    val control = 16.dp
    val card = 20.dp
    val hero = 24.dp
}

object YardShapes {
    val tag: CornerBasedShape = RoundedCornerShape(YardRadii.tag)
    val pill: CornerBasedShape = tag
    val segment: CornerBasedShape = RoundedCornerShape(YardRadii.segment)
    val control: CornerBasedShape = RoundedCornerShape(YardRadii.control)
    val card: CornerBasedShape = RoundedCornerShape(YardRadii.card)
    val hero: CornerBasedShape = RoundedCornerShape(YardRadii.hero)
}

object YardShadows {
    // CSS reference: 0 8px 24px rgba(20, 32, 26, 0.05).
    val cardColor = Color(0x0D14201A)
    val cardOffsetX = 0.dp
    val cardOffsetY = 8.dp
    val cardBlurRadius = 24.dp

    // CSS reference: 0 8px 20px rgba(20, 68, 46, 0.35).
    val raisedActionColor = Color(0x5914442E)
    val raisedActionOffsetX = 0.dp
    val raisedActionOffsetY = 8.dp
    val raisedActionBlurRadius = 20.dp

    // CSS reference: 0 1px 3px rgba(20, 32, 26, 0.15).
    val segmentedKnobColor = Color(0x2614201A)
    val segmentedKnobOffsetX = 0.dp
    val segmentedKnobOffsetY = 1.dp
    val segmentedKnobBlurRadius = 3.dp
}
