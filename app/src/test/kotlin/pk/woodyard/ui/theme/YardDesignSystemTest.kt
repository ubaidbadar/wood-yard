package pk.woodyard.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import org.junit.Assert.assertEquals
import org.junit.Test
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
        assertEquals(Color(0xFFECE8DE), YardColors.CardBorder)
        assertEquals(Color(0xFFD5D0C3), YardColors.ControlBorder)
        assertEquals(Color(0xFFE3DED2), YardColors.FieldBorder)
        assertEquals(Color(0xFFE8E4D9), YardColors.SegmentedTrack)
        assertEquals(Color(0xFFE1EDE5), YardColors.PositiveContainer)
        assertEquals(Color(0xFFFFF1D6), YardColors.WarningContainer)
        assertEquals(Color(0xFF7A4300), YardColors.WarningContent)
        assertEquals(Color(0xFFFBE8C8), YardColors.AmberContainer)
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

        assertEquals(44f, YardDimensions.minimumTouchTarget.value, 0f)
        assertEquals(40f, YardDimensions.listIconCircle.value, 0f)
        assertEquals(56f, YardDimensions.field.value, 0f)
        assertEquals(80f, YardDimensions.largeNumberField.value, 0f)
        assertEquals(64f, YardDimensions.otpDigit.value, 0f)
        assertEquals(48f, YardDimensions.tableCell.value, 0f)
        assertEquals(56f, YardDimensions.button.value, 0f)
        assertEquals(52f, YardDimensions.segmentedControl.value, 0f)
        assertEquals(56f, YardDimensions.avatar.value, 0f)
        assertEquals(84f, YardDimensions.bottomTabBar.value, 0f)
        assertEquals(16f, YardDimensions.pageHorizontalInset.value, 0f)
        assertEquals(52f, YardDimensions.pageTopSpace.value, 0f)
    }

    @Test
    fun typographyMatchesReferenceScale() {
        assertEquals(36f, YardTypeScale.display.fontSize.value, 0f)
        assertEquals(44f, YardTypeScale.display.lineHeight.value, 0f)
        assertEquals(FontWeight.Bold, YardTypeScale.display.fontWeight)

        assertEquals(28f, YardTypeScale.title.fontSize.value, 0f)
        assertEquals(36f, YardTypeScale.title.lineHeight.value, 0f)
        assertEquals(FontWeight.Bold, YardTypeScale.title.fontWeight)

        assertEquals(20f, YardTypeScale.heading.fontSize.value, 0f)
        assertEquals(28f, YardTypeScale.heading.lineHeight.value, 0f)
        assertEquals(FontWeight.SemiBold, YardTypeScale.heading.fontWeight)

        assertEquals(16f, YardTypeScale.body.fontSize.value, 0f)
        assertEquals(22f, YardTypeScale.body.lineHeight.value, 0f)
        assertEquals(14f, YardTypeScale.small.fontSize.value, 0f)
        assertEquals(20f, YardTypeScale.small.lineHeight.value, 0f)
        assertEquals(12f, YardTypeScale.label.fontSize.value, 0f)
        assertEquals(16f, YardTypeScale.label.lineHeight.value, 0f)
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
