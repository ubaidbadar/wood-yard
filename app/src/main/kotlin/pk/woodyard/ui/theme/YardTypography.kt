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
        // The supplied CSS also falls back to system-ui when Inter variable fonts are unavailable.
        return FontFamily.SansSerif
    }

    fun face(weight: FontWeight, axisWeight: Int) = Font(
        R.font.inter_variable,
        weight = weight,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(axisWeight),
            // The reference web font exposes only wght; pin the bundled TTF's extra opsz axis
            // to its default so large text is not optically resized differently from the HTML.
            FontVariation.Setting("opsz", 14f),
        ),
    )

    return FontFamily(
        face(FontWeight.W400, 400),
        face(FontWeight.W500, 500),
        face(FontWeight.W600, 600),
        face(FontWeight.W700, 700),
    )
}

/** Bundled Inter Variable 4.001; available offline on Android 8.0 and newer. */
val YardFontFamily: FontFamily by lazy(LazyThreadSafetyMode.PUBLICATION) {
    createInterFontFamily()
}

private fun yardTextStyle(
    size: Float,
    lineHeight: Float,
    weight: FontWeight,
    letterSpacing: Float = 0f,
): TextStyle = TextStyle(
    fontFamily = YardFontFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = letterSpacing.sp,
    fontFeatureSettings = "tnum",
)

object YardTypeScale {
    // CSS type scale. Display has no tracking; the 28px page title uses -0.02em.
    val display = yardTextStyle(36f, 44f, FontWeight.Bold)
    val title = yardTextStyle(28f, 36f, FontWeight.Bold, letterSpacing = -0.56f)
    val heading = yardTextStyle(20f, 28f, FontWeight.SemiBold)
    val headingBold = yardTextStyle(20f, 28f, FontWeight.Bold)
    val body = yardTextStyle(16f, 22f, FontWeight.Normal)
    val bodyMedium = yardTextStyle(16f, 22f, FontWeight.Medium)
    val bodySemibold = yardTextStyle(16f, 22f, FontWeight.SemiBold)
    val small = yardTextStyle(14f, 20f, FontWeight.Normal)
    val smallMedium = yardTextStyle(14f, 20f, FontWeight.Medium)
    val label = yardTextStyle(12f, 16f, FontWeight.SemiBold)
    val statusTag = yardTextStyle(12f, 16.8f, FontWeight.SemiBold)
    val notice = yardTextStyle(14f, 19.6f, FontWeight.Normal)
    val labelRegular = yardTextStyle(12f, 16f, FontWeight.Normal)
    val button = yardTextStyle(16f, 22f, FontWeight.SemiBold)

    // Exact CSS component roles from DS_Type.dc.html.
    val sectionLabel = yardTextStyle(12f, 16.8f, FontWeight.SemiBold, letterSpacing = 0.72f)
    val navigation = yardTextStyle(12f, 16.8f, FontWeight.Medium)
    val navigationSelected = yardTextStyle(12f, 16.8f, FontWeight.Bold)
    val fieldLabel = yardTextStyle(12f, 16.8f, FontWeight.Normal)
    val fieldValue = yardTextStyle(16f, 20.8f, FontWeight.SemiBold)
    val largeNumberFieldValue = yardTextStyle(28f, 33.6f, FontWeight.Bold)
    val chip = yardTextStyle(14f, 19.6f, FontWeight.Medium)
    val segmented = yardTextStyle(14f, 19.6f, FontWeight.Medium)
    val segmentedSelected = yardTextStyle(14f, 19.6f, FontWeight.Bold)
    val avatarLabel = yardTextStyle(14f, 19.6f, FontWeight.Normal)
    val avatarLabelSelected = yardTextStyle(14f, 19.6f, FontWeight.Bold)
}

/** Material 3 roles mapped to the same bundled Inter family and reference scale. */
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
