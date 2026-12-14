package pk.woodyard.ui.theme

import android.os.Build
import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import pk.woodyard.R

@OptIn(ExperimentalTextApi::class)
private fun createInterFontFamily(): FontFamily {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
        // Android variable-font support starts at API 26. Keep the app compatible
        // with minSdk 24; API 24-25 use the platform sans-serif fallback.
        return FontFamily.SansSerif
    }

    fun face(weight: FontWeight, axisWeight: Int) = Font(
        R.font.inter_variable,
        weight = weight,
        variationSettings = FontVariation.Settings(FontVariation.weight(axisWeight)),
    )

    return FontFamily(
        face(FontWeight.W400, 400),
        face(FontWeight.W500, 500),
        face(FontWeight.W600, 600),
        face(FontWeight.W700, 700),
    )
}

/** Bundled Inter 4.1 variable font; works offline on Android 8.0 and newer. */
val YardFontFamily: FontFamily by lazy(LazyThreadSafetyMode.PUBLICATION) {
    createInterFontFamily()
}

private fun yardTextStyle(
    size: Int,
    lineHeight: Int,
    weight: FontWeight,
    letterSpacing: Float = 0f,
): TextStyle = TextStyle(
    fontFamily = YardFontFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = letterSpacing.sp,
    // The reference uses tabular figures for aligned money and quantity columns.
    fontFeatureSettings = "tnum",
)

object YardTypeScale {
    val display = yardTextStyle(36, 44, FontWeight.Bold, letterSpacing = -0.72f)
    val title = yardTextStyle(28, 36, FontWeight.Bold, letterSpacing = -0.56f)
    val heading = yardTextStyle(20, 28, FontWeight.SemiBold)
    val headingBold = yardTextStyle(20, 28, FontWeight.Bold)
    val body = yardTextStyle(16, 22, FontWeight.Normal)
    val bodyMedium = yardTextStyle(16, 22, FontWeight.Medium)
    val bodySemibold = yardTextStyle(16, 22, FontWeight.SemiBold)
    val small = yardTextStyle(14, 20, FontWeight.Normal)
    val smallMedium = yardTextStyle(14, 20, FontWeight.Medium)
    val label = yardTextStyle(12, 16, FontWeight.SemiBold)
    val labelRegular = yardTextStyle(12, 16, FontWeight.Normal)
    val button = yardTextStyle(16, 22, FontWeight.SemiBold)
}

/**
 * Material 3 component roles mapped to the six reference type roles.
 * Every role explicitly uses the same bundled Inter family.
 */
val YardTypography: Typography by lazy(LazyThreadSafetyMode.PUBLICATION) {
    Typography(
        displayLarge = YardTypeScale.display,
        displayMedium = YardTypeScale.display,
        displaySmall = YardTypeScale.title,
        headlineLarge = YardTypeScale.title,
        headlineMedium = YardTypeScale.heading,
        headlineSmall = YardTypeScale.heading,
        titleLarge = YardTypeScale.heading,
        titleMedium = YardTypeScale.bodySemibold,
        titleSmall = YardTypeScale.smallMedium,
        bodyLarge = YardTypeScale.body,
        bodyMedium = YardTypeScale.small,
        bodySmall = YardTypeScale.labelRegular,
        labelLarge = YardTypeScale.button,
        labelMedium = YardTypeScale.label,
        labelSmall = YardTypeScale.label,
    )
}
