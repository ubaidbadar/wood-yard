package pk.woodyard.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import androidx.compose.ui.unit.dp
import kotlin.math.pow
import pk.woodyard.ui.components.normalizeProgressValues
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.icons.YardIconSize

class YardDesignSystemTest {
    @Test
    fun referencePaletteIsExact() {
        assertEquals(Color(0xFFF4F1EA), YardColors.Background)
        assertEquals(Color(0xFFFFFFFF), YardColors.Surface)
        assertEquals(Color(0xFF14201A), YardColors.Ink)
        assertEquals(Color(0xFF5E6B63), YardColors.Muted)
        assertEquals(Color(0xFF14442E), YardColors.Primary)
        assertEquals(Color(0xFF0E3322), YardColors.PrimaryPressed)
        assertEquals(Color(0xFFB9C4BD), YardColors.PrimaryDisabled)
        assertEquals(Color(0xFFE8A93B), YardColors.Accent)
        assertEquals(Color(0xFF17694A), YardColors.Positive)
        assertEquals(Color(0xFFC4D8CB), YardColors.OnPrimaryMuted)
        assertEquals(Color(0xFFDAD5C8), YardColors.Track)
        assertEquals(Color(0xFFECE8DE), YardColors.CardBorder)
        assertEquals(Color(0xFFD5D0C3), YardColors.ControlBorder)
        assertEquals(Color(0xFFE3DED2), YardColors.FieldBorder)
        assertEquals(Color(0xFFE8E4D9), YardColors.SegmentedTrack)
        assertEquals(Color(0xFFE1EDE5), YardColors.PositiveContainer)
        assertEquals(Color(0xFF14442E), YardColors.PositiveContent)
        assertEquals(Color(0xFFFFF1D6), YardColors.WarningContainer)
        assertEquals(Color(0xFF7A4300), YardColors.WarningContent)
        assertEquals(Color(0xFFFBE8C8), YardColors.AmberContainer)
        assertEquals(Color(0xFF7A4300), YardColors.AmberContent)
        assertEquals(Color(0xFFECE8DE), YardColors.NeutralContainer)
        assertEquals(Color(0xFF14201A), YardColors.NeutralContent)
        assertEquals(Color(0xFFFADCD5), YardColors.DestructiveContainer)
        assertEquals(Color(0xFF8A1F14), YardColors.DestructiveContent)
    }

    @Test
    fun spacingAndDimensionsMatchReference() {
        assertEquals(4f, YardSpacing.xxs.value, 0f)
        assertEquals(8f, YardSpacing.xs.value, 0f)
        assertEquals(12f, YardSpacing.sm.value, 0f)
        assertEquals(16f, YardSpacing.md.value, 0f)
        assertEquals(24f, YardSpacing.lg.value, 0f)
        assertEquals(40f, YardSpacing.xl.value, 0f)

        assertEquals(48f, YardDimensions.minimumTouchTarget.value, 0f)
        assertEquals(48f, YardDimensions.interactiveTarget.value, 0f)
        assertEquals(44f, YardDimensions.chip.value, 0f)
        assertEquals(44f, YardDimensions.iconButton.value, 0f)
        assertEquals(44f, YardDimensions.header.value, 0f)
        assertEquals(40f, YardDimensions.listIconCircle.value, 0f)
        assertEquals(56f, YardDimensions.field.value, 0f)
        assertEquals(2f, YardDimensions.fieldStateBorder.value, 0f)
        assertEquals(52f, YardDimensions.switchTrackWidth.value, 0f)
        assertEquals(32f, YardDimensions.switchTrackHeight.value, 0f)
        assertEquals(24f, YardDimensions.switchThumb.value, 0f)
        assertEquals(4f, YardDimensions.switchInset.value, 0f)
        assertEquals(80f, YardDimensions.largeNumberField.value, 0f)
        assertEquals(64f, YardDimensions.otpDigit.value, 0f)
        assertEquals(48f, YardDimensions.tableCell.value, 0f)
        assertEquals(56f, YardDimensions.button.value, 0f)
        assertEquals(52f, YardDimensions.segmentedControl.value, 0f)
        assertEquals(44f, YardDimensions.segmentedItemMinHeight.value, 0f)
        assertEquals(56f, YardDimensions.avatar.value, 0f)
        assertEquals(48f, YardDimensions.entryIcon.value, 0f)
        assertEquals(104f, YardDimensions.actionTileMinHeight.value, 0f)
        assertEquals(136f, YardDimensions.entryOptionMinHeight.value, 0f)
        assertEquals(64f, YardDimensions.settingsRowMinHeight.value, 0f)
        assertEquals(80f, YardDimensions.navigationRailWidth.value, 0f)
        assertEquals(64f, YardDimensions.navigationRailItemMinHeight.value, 0f)
        assertEquals(160f, YardDimensions.metricCardMinWidth.value, 0f)
        assertEquals(144f, YardDimensions.actionTileMinWidth.value, 0f)
        assertEquals(240f, YardDimensions.entryOptionMinWidth.value, 0f)
        assertEquals(300f, YardDimensions.contentCardMinWidth.value, 0f)
        assertEquals(72f, YardDimensions.iconGalleryMinCellWidth.value, 0f)
        assertEquals(56f, YardDimensions.emptyStateIcon.value, 0f)
        assertEquals(20f, YardDimensions.heroCardPadding.value, 0f)
        assertEquals(24f, YardDimensions.emptyStatePadding.value, 0f)
        assertEquals(200f, YardDimensions.emptyStateActionMaxWidth.value, 0f)
        assertEquals(14f, YardDimensions.heroStripePeriod.value, 0f)
        assertEquals(2f, YardDimensions.heroStripeWidth.value, 0f)
        assertEquals(3f, YardDimensions.progressLegendRadius.value, 0f)
        assertEquals(12f, YardDimensions.progressBarHeight.value, 0f)
        assertEquals(6f, YardDimensions.progressBarRadius.value, 0f)
        assertEquals(2f, YardDimensions.progressSegmentGap.value, 0f)
        assertEquals(12f, YardDimensions.progressLegendDot.value, 0f)
        assertEquals(84f, YardDimensions.bottomTabBar.value, 0f)
        assertEquals(
            YardDimensions.bottomTabBar.value,
            YardDimensions.hairlineBorder.value + YardDimensions.bottomTabContentHeight.value +
                YardDimensions.bottomActionSafeArea.value,
            0f,
        )
        assertEquals(59f, YardDimensions.bottomTabContentHeight.value, 0f)
        assertEquals(64f, YardDimensions.bottomNavItemWidth.value, 0f)
        assertEquals(56f, YardDimensions.bottomNavItemHeight.value, 0f)
        assertEquals(2f, YardDimensions.bottomNavItemGap.value, 0f)
        assertEquals(56f, YardDimensions.bottomNavActionSlot.value, 0f)
        assertEquals(56f, YardDimensions.bottomNavFab.value, 0f)
        assertEquals(14f, YardDimensions.bottomNavFabLift.value, 0f)
        assertEquals(72f, YardDimensions.tableColumnWidth.value, 0f)
        assertEquals(1f, YardDimensions.hairlineBorder.value, 0f)
        assertEquals(2f, YardDimensions.avatarSelectionBorder.value, 0f)
        assertEquals(4f, YardDimensions.bottomNavFabBorder.value, 0f)
        assertEquals(2f, YardDimensions.statusTagVerticalPadding.value, 0f)
        assertEquals(24f, YardDimensions.bottomActionSafeArea.value, 0f)
    }

    @Test
    fun responsiveWindowClassesUseStandardAdaptiveBreakpoints() {
        fun classify(width: Float, height: Float) = YardWindowSizeClass.from(width.dp, height.dp)

        assertEquals(YardWindowWidthClass.COMPACT, classify(599f, 844f).width)
        assertEquals(YardWindowWidthClass.MEDIUM, classify(600f, 844f).width)
        assertEquals(YardWindowWidthClass.MEDIUM, classify(839f, 844f).width)
        assertEquals(YardWindowWidthClass.EXPANDED, classify(840f, 900f).width)
        assertEquals(YardWindowWidthClass.LARGE, classify(1200f, 900f).width)
        assertEquals(YardWindowWidthClass.EXTRA_LARGE, classify(1600f, 900f).width)
        assertEquals(YardWindowHeightClass.COMPACT, classify(800f, 479f).height)
        assertEquals(YardWindowHeightClass.MEDIUM, classify(800f, 480f).height)
        assertEquals(YardWindowHeightClass.EXPANDED, classify(800f, 900f).height)
    }

    @Test
    fun responsiveLayoutTokensAdaptWithoutScalingComponentSizes() {
        val compact = YardResponsiveLayout.forWindow(
            YardWindowSizeClass(YardWindowWidthClass.COMPACT, YardWindowHeightClass.MEDIUM),
        )
        assertEquals(16f, compact.pageHorizontalInset.value, 0f)
        assertEquals(28f, compact.pageTopInset.value, 0f)
        assertEquals(520f, compact.contentMaxWidth.value, 0f)
        assertEquals(520f, compact.formMaxWidth.value, 0f)
        assertEquals(false, compact.useNavigationRail)

        val medium = YardResponsiveLayout.forWindow(
            YardWindowSizeClass(YardWindowWidthClass.MEDIUM, YardWindowHeightClass.MEDIUM),
        )
        assertEquals(24f, medium.pageHorizontalInset.value, 0f)
        assertEquals(640f, medium.contentMaxWidth.value, 0f)
        assertEquals(560f, medium.formMaxWidth.value, 0f)
        assertEquals(16f, medium.gridSpacing.value, 0f)
        assertTrue(medium.useNavigationRail)

        val expanded = YardResponsiveLayout.forWindow(
            YardWindowSizeClass(YardWindowWidthClass.EXPANDED, YardWindowHeightClass.EXPANDED),
        )
        assertEquals(32f, expanded.pageHorizontalInset.value, 0f)
        assertEquals(880f, expanded.contentMaxWidth.value, 0f)
        assertEquals(640f, expanded.formMaxWidth.value, 0f)
        assertEquals(32f, expanded.pageTopInset.value, 0f)
        assertTrue(expanded.useNavigationRail)
    }

    @Test
    fun adaptiveGridNeverCreatesMoreColumnsThanFit() {
        assertEquals(1, YardResponsiveGrid.columnsFor(288.dp, 160.dp, 8.dp, 3))
        assertEquals(2, YardResponsiveGrid.columnsFor(358.dp, 160.dp, 8.dp, 3))
        assertEquals(3, YardResponsiveGrid.columnsFor(592.dp, 160.dp, 16.dp, 3))
        assertEquals(1, YardResponsiveGrid.columnsFor(472.dp, 300.dp, 40.dp, 2))
        assertEquals(1, YardResponsiveGrid.columnsFor(592.dp, 300.dp, 40.dp, 2))
        assertEquals(2, YardResponsiveGrid.columnsFor(696.dp, 300.dp, 40.dp, 2))
        assertEquals(4, YardResponsiveGrid.columnsFor(1040.dp, 240.dp, 24.dp, 4))
    }

    @Test
    fun progressWeightsAreNormalizedAndInvalidValuesAreIgnored() {
        val weights = normalizeProgressValues(
            listOf(600f, 700f, 330f, 0f, -5f, Float.NaN, Float.POSITIVE_INFINITY),
        )
        assertEquals(3, weights.size)
        assertEquals(600.0 / 1630.0, weights[0].toDouble(), 0.000001)
        assertEquals(700.0 / 1630.0, weights[1].toDouble(), 0.000001)
        assertEquals(330.0 / 1630.0, weights[2].toDouble(), 0.000001)
        assertEquals(1f, weights.sum(), 0.000001f)
        assertTrue(normalizeProgressValues(listOf(0f, -1f, Float.NaN)).isEmpty())
    }

    @Test
    fun lightAndProposedDarkPalettesMeetTextContrastTargets() {
        assertTrue(contrastRatio(YardColors.Surface, YardColors.Ink) >= 4.5)
        assertTrue(contrastRatio(YardColors.Surface, YardColors.Muted) >= 4.5)
        assertTrue(contrastRatio(YardColors.Surface, YardColors.Positive) >= 4.5)
        assertTrue(contrastRatio(YardColors.Primary, YardColors.OnPrimaryMuted) >= 4.5)
        assertTrue(contrastRatio(YardColors.WarningContainer, YardColors.WarningContent) >= 4.5)
        assertTrue(contrastRatio(YardColors.DestructiveContainer, YardColors.DestructiveContent) >= 4.5)
        assertTrue(contrastRatio(YardDarkColors.Background, YardDarkColors.Ink) >= 4.5)
        assertTrue(contrastRatio(YardDarkColors.Surface, YardDarkColors.Muted) >= 4.5)
        assertTrue(contrastRatio(YardDarkColors.Primary, YardDarkColors.OnPrimary) >= 4.5)
        assertTrue(contrastRatio(YardDarkColors.PositiveContainer, YardDarkColors.PositiveContent) >= 4.5)
        assertTrue(contrastRatio(YardDarkColors.WarningContainer, YardDarkColors.WarningContent) >= 4.5)
        assertTrue(contrastRatio(YardDarkColors.DestructiveContainer, YardDarkColors.DestructiveContent) >= 4.5)
    }

    private fun contrastRatio(first: Color, second: Color): Double {
        val firstLuminance = relativeLuminance(first)
        val secondLuminance = relativeLuminance(second)
        val lighter = maxOf(firstLuminance, secondLuminance)
        val darker = minOf(firstLuminance, secondLuminance)
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun relativeLuminance(color: Color): Double {
        val argb = color.toArgb()
        fun linear(channel: Int): Double {
            val srgb = channel / 255.0
            return if (srgb <= 0.04045) srgb / 12.92 else ((srgb + 0.055) / 1.055).pow(2.4)
        }
        val red = linear((argb shr 16) and 0xFF)
        val green = linear((argb shr 8) and 0xFF)
        val blue = linear(argb and 0xFF)
        return 0.2126 * red + 0.7152 * green + 0.0722 * blue
    }
    @Test
    fun radiiMatchReference() {
        assertEquals(8f, YardRadii.tag.value, 0f)
        assertEquals(12f, YardRadii.segment.value, 0f)
        assertEquals(16f, YardRadii.control.value, 0f)
        assertEquals(20f, YardRadii.card.value, 0f)
        assertEquals(24f, YardRadii.hero.value, 0f)
    }

    @Test
    fun shadowTokensMatchReferenceGeometryAndAlpha() {
        assertEquals(Color(0x0D14201A), YardShadows.cardColor)
        assertEquals(0f, YardShadows.cardOffsetX.value, 0f)
        assertEquals(8f, YardShadows.cardOffsetY.value, 0f)
        assertEquals(24f, YardShadows.cardBlurRadius.value, 0f)
        assertEquals(Color(0x5914442E), YardShadows.raisedActionColor)
        assertEquals(0f, YardShadows.raisedActionOffsetX.value, 0f)
        assertEquals(8f, YardShadows.raisedActionOffsetY.value, 0f)
        assertEquals(20f, YardShadows.raisedActionBlurRadius.value, 0f)
        assertEquals(Color(0x2614201A), YardShadows.segmentedKnobColor)
        assertEquals(0f, YardShadows.segmentedKnobOffsetX.value, 0f)
        assertEquals(1f, YardShadows.segmentedKnobOffsetY.value, 0f)
        assertEquals(3f, YardShadows.segmentedKnobBlurRadius.value, 0f)
    }

    @Test
    fun typographyMatchesReferenceScale() {
        assertEquals(36f, YardTypeScale.display.fontSize.value, 0f)
        assertEquals(44f, YardTypeScale.display.lineHeight.value, 0f)
        assertEquals(0f, YardTypeScale.display.letterSpacing.value, 0f)
        assertEquals(FontWeight.Bold, YardTypeScale.display.fontWeight)

        assertEquals(28f, YardTypeScale.title.fontSize.value, 0f)
        assertEquals(36f, YardTypeScale.title.lineHeight.value, 0f)
        assertEquals(-0.56f, YardTypeScale.title.letterSpacing.value, 0f)
        assertEquals(FontWeight.Bold, YardTypeScale.title.fontWeight)

        assertEquals(20f, YardTypeScale.heading.fontSize.value, 0f)
        assertEquals(28f, YardTypeScale.heading.lineHeight.value, 0f)
        assertEquals(FontWeight.SemiBold, YardTypeScale.heading.fontWeight)

        assertEquals(16f, YardTypeScale.body.fontSize.value, 0f)
        assertEquals(22f, YardTypeScale.body.lineHeight.value, 0f)
        assertEquals(14f, YardTypeScale.small.fontSize.value, 0f)
        assertEquals(20f, YardTypeScale.small.lineHeight.value, 0f)
        assertEquals(12f, YardTypeScale.label.fontSize.value, 0f)
        assertEquals(16.8f, YardTypeScale.statusTag.lineHeight.value, 0f)
        assertEquals(16f, YardTypeScale.label.lineHeight.value, 0f)
        assertEquals(16.8f, YardTypeScale.sectionLabel.lineHeight.value, 0f)
        assertEquals(16.8f, YardTypeScale.navigation.lineHeight.value, 0f)
        assertEquals(16.8f, YardTypeScale.fieldLabel.lineHeight.value, 0f)
        assertEquals(20.8f, YardTypeScale.fieldValue.lineHeight.value, 0f)
        assertEquals(33.6f, YardTypeScale.largeNumberFieldValue.lineHeight.value, 0f)
        assertEquals(19.6f, YardTypeScale.chip.lineHeight.value, 0f)
        assertEquals(19.6f, YardTypeScale.segmented.lineHeight.value, 0f)
        assertEquals(19.6f, YardTypeScale.avatarLabel.lineHeight.value, 0f)
        assertEquals(19.6f, YardTypeScale.notice.lineHeight.value, 0f)
        assertEquals(16f, YardTypeScale.button.fontSize.value, 0f)
        assertEquals(22f, YardTypeScale.button.lineHeight.value, 0f)
        assertEquals(FontWeight.SemiBold, YardTypeScale.button.fontWeight)
        assertEquals(0.72f, YardTypeScale.sectionLabel.letterSpacing.value, 0f)
        assertEquals(FontWeight.Medium, YardTypeScale.navigation.fontWeight)
        assertEquals(FontWeight.Bold, YardTypeScale.navigationSelected.fontWeight)
        assertEquals(FontWeight.Normal, YardTypeScale.fieldLabel.fontWeight)
        assertEquals(FontWeight.SemiBold, YardTypeScale.fieldValue.fontWeight)
        assertEquals(FontWeight.Bold, YardTypeScale.largeNumberFieldValue.fontWeight)
        assertEquals("tnum", YardTypeScale.body.fontFeatureSettings)
        assertEquals(YardFontFamily, YardTypography.bodyLarge.fontFamily)
    }

    @Test
    fun iconRegistryAndSizesAreComplete() {
        assertEquals(41, YardIcon.entries.size)
        assertEquals(16f, YardIconSize.PILL.value.value, 0f)
        assertEquals(18f, YardIconSize.CHIP.value.value, 0f)
        assertEquals(20f, YardIconSize.BUTTON.value.value, 0f)
        assertEquals(24f, YardIconSize.STANDARD.value.value, 0f)
        assertEquals(28f, YardIconSize.FLOATING_ACTION.value.value, 0f)
    }
}
