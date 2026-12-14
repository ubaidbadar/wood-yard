package pk.woodyard.ui.theme

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * The single source of truth for the supplied Lakri / Wood Yard references.
 * Component values mirror the reference HTML/CSS; do not introduce screen-local variants.
 */
object YardColors {
    val Background = Color(0xFFF4F1EA)
    val Surface = Color(0xFFFFFFFF)
    val Ink = Color(0xFF14201A)
    val Muted = Color(0xFF5E6B63)
    val Primary = Color(0xFF14442E)
    val PrimaryPressed = Color(0xFF0E3322)
    val PrimaryDisabled = Color(0xFFB9C4BD)

    val CardBorder = Color(0xFFECE8DE)
    val ControlBorder = Color(0xFFD5D0C3)
    val FieldBorder = Color(0xFFE3DED2)
    val SegmentedTrack = Color(0xFFE8E4D9)

    val PositiveContainer = Color(0xFFE1EDE5)
    val PositiveContent = Color(0xFF14442E)
    val PositiveValue = Color(0xFF17694A)
    val ProgressAmber = Color(0xFFE8A93B)

    val WarningContainer = Color(0xFFFFF1D6)
    val WarningContent = Color(0xFF7A4300)
    val AmberContainer = Color(0xFFFBE8C8)
    val AmberContent = Color(0xFF7A4300)

    val NeutralContainer = Color(0xFFECE8DE)
    val NeutralContent = Color(0xFF14201A)
    val ProgressTrack = Color(0xFFDAD5C8)
    val HeroSupporting = Color(0xFFC4D8CB)

    val DestructiveContainer = Color(0xFFFADCD5)
    val DestructiveContent = Color(0xFF8A1F14)
}

object YardSpacing {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 24.dp
}

object YardDimensions {
    val minimumTouchTarget = 44.dp
    val chip = 44.dp
    val iconButton = 44.dp
    val header = 44.dp
    val listIconCircle = 40.dp
    val field = 56.dp
    val compactField = 48.dp
    val inputGridSideColumn = 72.dp
    val largeNumberField = 80.dp
    val otpDigit = 64.dp
    val tableCell = 48.dp
    val button = 56.dp
    val buttonIcon = 20.dp
    val icon = 24.dp
    val segmentedControl = 52.dp
    val avatar = 56.dp
    val floatingAction = 56.dp
    val floatingActionBorder = 4.dp
    val navigationItemWidth = 64.dp
    val navigationItemHeight = 56.dp
    val bottomTabBar = 84.dp
    val bottomNavigationInset = 24.dp
    val bottomNavigationContent = 60.dp
    val bottomActionTopPadding = 12.dp
    val bottomActionBottomPadding = 24.dp
    val homeLogo = 36.dp
    val pageTopSpace = 52.dp
    val pageHorizontalInset = 16.dp
    val heroPadding = 20.dp
    val cardPadding = 16.dp
    val fieldHorizontalPadding = 16.dp
    val compactFieldHorizontalPadding = 12.dp
    val focusedFieldBorder = 2.dp
    val segmentedInset = 4.dp
    val statusPillHorizontalPadding = 8.dp
    val statusPillVerticalPadding = 2.dp
    val avatarLabelGap = 4.dp
    val navigationLabelGap = 2.dp
    val metricTileGap = 4.dp
}

object YardRadii {
    val tag = 8.dp
    val segment = 12.dp
    val control = 16.dp
    val card = 20.dp
    val iconButton = 22.dp
    val chip = 22.dp
    val avatar = 28.dp
    val floatingAction = 28.dp
    val hero = 24.dp
    val notice = 16.dp
    val toast = 16.dp
}

object YardShapes {
    val tag: CornerBasedShape = RoundedCornerShape(YardRadii.tag)
    val segment: CornerBasedShape = RoundedCornerShape(YardRadii.segment)
    val control: CornerBasedShape = RoundedCornerShape(YardRadii.control)
    val card: CornerBasedShape = RoundedCornerShape(YardRadii.card)
    val hero: CornerBasedShape = RoundedCornerShape(YardRadii.hero)
    val notice: CornerBasedShape = RoundedCornerShape(YardRadii.notice)
    val toast: CornerBasedShape = RoundedCornerShape(YardRadii.toast)
    val pill: CornerBasedShape = RoundedCornerShape(50)
}

object YardShadows {
    // CSS: 0 8px 24px rgba(20, 32, 26, 0.05)
    val cardColor = Color(0x0D14201A)
    val cardElevation = 8.dp

    // CSS: 0 8px 20px rgba(20, 68, 46, 0.35)
    val raisedActionColor = Color(0x5914442E)
    val raisedActionElevation = 8.dp

    // CSS: 0 1px 3px rgba(20, 32, 26, 0.15)
    val segmentedKnobColor = Color(0x2614201A)
    val segmentedKnobElevation = 1.dp
}
