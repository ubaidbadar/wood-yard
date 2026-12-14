package pk.woodyard.ui.components

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardDimensions
import pk.woodyard.ui.theme.YardRadii
import pk.woodyard.ui.theme.YardSpacing

class YardComponentsDesignTest {
    @Test
    fun buttonAndInputStatesMatchReference() {
        assertEquals(Color(0xFF14442E), YardColors.Primary)
        assertEquals(Color(0xFF0E3322), YardColors.PrimaryPressed)
        assertEquals(Color(0xFFB9C4BD), YardColors.PrimaryDisabled)
        assertEquals(Color(0xFFE3DED2), YardColors.FieldBorder)
        assertEquals(Color(0xFF8A1F14), YardColors.DestructiveContent)
        assertEquals(Color(0xFF17694A), YardColors.PositiveValue)
        assertEquals(Color(0xFFE8A93B), YardColors.ProgressAmber)
        assertEquals(56f, YardDimensions.button.value, 0f)
        assertEquals(56f, YardDimensions.field.value, 0f)
        assertEquals(80f, YardDimensions.largeNumberField.value, 0f)
        assertEquals(48f, YardDimensions.compactField.value, 0f)
        assertEquals(72f, YardDimensions.inputGridSideColumn.value, 0f)
        assertEquals(44f, YardDimensions.chip.value, 0f)
        assertEquals(52f, YardDimensions.segmentedControl.value, 0f)
    }

    @Test
    fun cardAndNavigationGeometryMatchReference() {
        assertEquals(Color(0xFFECE8DE), YardColors.CardBorder)
        assertEquals(Color(0xFFE8E4D9), YardColors.SegmentedTrack)
        assertEquals(Color(0xFFD5D0C3), YardColors.ControlBorder)
        assertEquals(Color(0xFFDAD5C8), YardColors.ProgressTrack)
        assertEquals(20f, YardRadii.card.value, 0f)
        assertEquals(24f, YardRadii.hero.value, 0f)
        assertEquals(16f, YardDimensions.cardPadding.value, 0f)
        assertEquals(20f, YardDimensions.heroPadding.value, 0f)
        assertEquals(40f, YardDimensions.listIconCircle.value, 0f)
        assertEquals(56f, YardDimensions.avatar.value, 0f)
        assertEquals(56f, YardDimensions.floatingAction.value, 0f)
        assertEquals(4f, YardDimensions.floatingActionBorder.value, 0f)
        assertEquals(44f, YardDimensions.iconButton.value, 0f)
        assertEquals(20f, YardDimensions.buttonIcon.value, 0f)
        assertEquals(24f, YardDimensions.icon.value, 0f)
        assertEquals(36f, YardDimensions.homeLogo.value, 0f)
        assertEquals(52f, YardDimensions.pageTopSpace.value, 0f)
        assertEquals(12f, YardDimensions.bottomActionTopPadding.value, 0f)
        assertEquals(24f, YardDimensions.bottomActionBottomPadding.value, 0f)
        assertEquals(2f, YardDimensions.focusedFieldBorder.value, 0f)
        assertEquals(16f, YardRadii.control.value, 0f)
        assertEquals(8f, YardRadii.tag.value, 0f)
        assertEquals(22f, YardRadii.chip.value, 0f)
        assertEquals(16f, YardRadii.notice.value, 0f)
        assertEquals(16f, YardRadii.toast.value, 0f)
        assertEquals(64f, YardDimensions.navigationItemWidth.value, 0f)
        assertEquals(56f, YardDimensions.navigationItemHeight.value, 0f)
        assertEquals(2f, YardDimensions.navigationLabelGap.value, 0f)
        assertEquals(60f, YardDimensions.bottomNavigationContent.value, 0f)
        assertEquals(84f, YardDimensions.bottomTabBar.value, 0f)
        assertEquals(24f, YardDimensions.bottomNavigationInset.value, 0f)
    }

    @Test
    fun sharedSpacingRemainsOnTheApprovedScale() {
        assertEquals(4f, YardSpacing.xxs.value, 0f)
        assertEquals(8f, YardSpacing.xs.value, 0f)
        assertEquals(12f, YardSpacing.sm.value, 0f)
        assertEquals(16f, YardSpacing.md.value, 0f)
        assertEquals(24f, YardSpacing.lg.value, 0f)
    }

    @Test
    fun navigationHasFourDestinationsAroundTheCentralCreateAction() {
        assertEquals(listOf("Home", "Stock", "Ledger", "More"), YardTab.entries.map { it.label })
        assertEquals(4, YardTab.entries.size)
    }
}
