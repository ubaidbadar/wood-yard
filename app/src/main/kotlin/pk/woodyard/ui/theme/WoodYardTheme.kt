package pk.woodyard.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal object YardColors {
    val Background = Color(0xFFF5F4F1)
    val Surface = Color(0xFFFFFFFF)
    val Ink = Color(0xFF18211D)
    val Muted = Color(0xFF68716C)
    val Primary = Color(0xFF155A43)
    val PrimaryDark = Color(0xFF104A37)
    val PrimarySoft = Color(0xFFE4F0E9)
    val Border = Color(0xFFD0D4D0)
    val Divider = Color(0xFFE6E8E4)

    val Mint = Color(0xFFE5F1EB)
    val MintStrong = Color(0xFFDCEDE5)
    val Peach = Color(0xFFF5E8DD)
    val Sand = Color(0xFFF9ECDD)
    val BlueSoft = Color(0xFFE5EFF8)
    val Lavender = Color(0xFFF0EAF8)
    val Pink = Color(0xFFFBE8E6)
    val GraySoft = Color(0xFFECEFED)
    val TealSoft = Color(0xFFE1F1EF)

    val Brown = Color(0xFF955018)
    val Blue = Color(0xFF27658F)
    val Purple = Color(0xFF68499A)
    val Red = Color(0xFFB43B33)
    val Teal = Color(0xFF14756D)
    val Orange = Color(0xFFB85B12)
    val LowStockSurface = Color(0xFFF8EBDD)
    val LowStockText = Color(0xFF955018)
    val WoodAccent = Color(0xFFE9D8A8)
}

internal object YardShapes {
    val Card = RoundedCornerShape(20.dp)
    val LargeCard = RoundedCornerShape(28.dp)
    val Button = RoundedCornerShape(18.dp)
    val Field = RoundedCornerShape(14.dp)
    val IconTile = RoundedCornerShape(18.dp)
    val Sheet = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
}

internal object YardSpacing {
    val Screen = 20.dp
    val Section = 16.dp
    val Card = 18.dp
    val Item = 12.dp
}

internal object YardSizes {
    val TouchTarget = 48.dp
    val PrimaryActionHeight = 56.dp
    val InputHeight = 56.dp
    val SearchHeight = 64.dp
    val Thumbnail = 64.dp
    val Icon = 24.dp
    val HomeLogo = 48.dp
    val NotificationButton = 46.dp
    val QuickActionTile = 56.dp
    val BottomBarHeight = 76.dp
    val BottomAction = 64.dp
}

private val YardTypography = Typography().run {
    copy(
        displayLarge = displayLarge.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold),
        displayMedium = displayMedium.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold),
        headlineLarge = headlineLarge.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 30.sp),
        headlineMedium = headlineMedium.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold),
        headlineSmall = headlineSmall.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold),
        titleLarge = titleLarge.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold),
        titleMedium = titleMedium.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold),
        titleSmall = titleSmall.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold),
        bodyLarge = bodyLarge.copy(fontFamily = FontFamily.SansSerif),
        bodyMedium = bodyMedium.copy(fontFamily = FontFamily.SansSerif),
        bodySmall = bodySmall.copy(fontFamily = FontFamily.SansSerif),
        labelLarge = labelLarge.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold),
        labelMedium = labelMedium.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium),
    )
}

private val YardColorScheme = lightColorScheme(
    primary = YardColors.Primary,
    onPrimary = Color.White,
    primaryContainer = YardColors.PrimarySoft,
    onPrimaryContainer = YardColors.Ink,
    secondary = YardColors.Brown,
    onSecondary = Color.White,
    background = YardColors.Background,
    onBackground = YardColors.Ink,
    surface = YardColors.Surface,
    onSurface = YardColors.Ink,
    surfaceVariant = YardColors.Mint,
    onSurfaceVariant = YardColors.Muted,
    outline = YardColors.Border,
    outlineVariant = YardColors.Divider,
    error = YardColors.Red,
    onError = Color.White,
)

@Composable
internal fun WoodYardTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = YardColorScheme,
        typography = YardTypography,
        content = content,
    )
}


internal object YardType {
    @Composable
    fun pageTitle() = MaterialTheme.typography.headlineMedium.copy(
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
    )

    @Composable
    fun heroAmount() = MaterialTheme.typography.displayMedium.copy(
        fontSize = 38.sp,
        fontWeight = FontWeight.ExtraBold,
    )

    @Composable
    fun actionLabel() = MaterialTheme.typography.titleSmall.copy(
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
    )

    @Composable
    fun buttonLabel() = MaterialTheme.typography.titleLarge.copy(
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
    )
}
