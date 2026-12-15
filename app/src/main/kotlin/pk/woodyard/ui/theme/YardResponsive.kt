package pk.woodyard.ui.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.floor

enum class YardWindowWidthClass {
    COMPACT,
    MEDIUM,
    EXPANDED,
    LARGE,
    EXTRA_LARGE,
}

enum class YardWindowHeightClass {
    COMPACT,
    MEDIUM,
    EXPANDED,
}

/**
 * Classifies the available app window, not the physical device model or raw pixel resolution.
 * The result can change while the app is running (rotation, fold/unfold and multi-window).
 */
data class YardWindowSizeClass(
    val width: YardWindowWidthClass,
    val height: YardWindowHeightClass,
) {
    companion object {
        fun from(width: Dp, height: Dp): YardWindowSizeClass = YardWindowSizeClass(
            width = when {
                width < 600.dp -> YardWindowWidthClass.COMPACT
                width < 840.dp -> YardWindowWidthClass.MEDIUM
                width < 1200.dp -> YardWindowWidthClass.EXPANDED
                width < 1600.dp -> YardWindowWidthClass.LARGE
                else -> YardWindowWidthClass.EXTRA_LARGE
            },
            height = when {
                height < 480.dp -> YardWindowHeightClass.COMPACT
                height < 900.dp -> YardWindowHeightClass.MEDIUM
                else -> YardWindowHeightClass.EXPANDED
            },
        )
    }
}

data class YardResponsiveSpec(
    val widthClass: YardWindowWidthClass,
    val heightClass: YardWindowHeightClass,
    val pageHorizontalInset: Dp,
    val pageTopInset: Dp,
    val contentMaxWidth: Dp,
    val formMaxWidth: Dp,
    val sectionSpacing: Dp,
    val gridSpacing: Dp,
    val navigationRailWidth: Dp,
    val useNavigationRail: Boolean,
)

/** Responsive layout values live here; component sizes remain fixed design tokens in dp. */
object YardResponsiveLayout {
    fun forWindow(sizeClass: YardWindowSizeClass): YardResponsiveSpec {
        val horizontalInset = when (sizeClass.width) {
            YardWindowWidthClass.COMPACT -> 16.dp
            YardWindowWidthClass.MEDIUM -> 24.dp
            YardWindowWidthClass.EXPANDED -> 32.dp
            YardWindowWidthClass.LARGE -> 40.dp
            YardWindowWidthClass.EXTRA_LARGE -> 48.dp
        }
        val contentMaxWidth = when (sizeClass.width) {
            YardWindowWidthClass.COMPACT -> 520.dp
            YardWindowWidthClass.MEDIUM -> 640.dp
            YardWindowWidthClass.EXPANDED -> 880.dp
            YardWindowWidthClass.LARGE -> 1040.dp
            YardWindowWidthClass.EXTRA_LARGE -> 1200.dp
        }
        val formMaxWidth = when (sizeClass.width) {
            YardWindowWidthClass.COMPACT -> 520.dp
            YardWindowWidthClass.MEDIUM -> 560.dp
            YardWindowWidthClass.EXPANDED -> 640.dp
            YardWindowWidthClass.LARGE -> 720.dp
            YardWindowWidthClass.EXTRA_LARGE -> 800.dp
        }
        val gridSpacing = when (sizeClass.width) {
            YardWindowWidthClass.COMPACT -> 8.dp
            YardWindowWidthClass.MEDIUM -> 16.dp
            YardWindowWidthClass.EXPANDED -> 24.dp
            YardWindowWidthClass.LARGE -> 24.dp
            YardWindowWidthClass.EXTRA_LARGE -> 32.dp
        }
        val sectionSpacing = when (sizeClass.width) {
            YardWindowWidthClass.LARGE, YardWindowWidthClass.EXTRA_LARGE -> 32.dp
            else -> 24.dp
        }

        return YardResponsiveSpec(
            widthClass = sizeClass.width,
            heightClass = sizeClass.height,
            pageHorizontalInset = horizontalInset,
            pageTopInset = when (sizeClass.height) {
                YardWindowHeightClass.COMPACT -> 12.dp
                YardWindowHeightClass.MEDIUM -> 28.dp
                YardWindowHeightClass.EXPANDED -> 32.dp
            },
            contentMaxWidth = contentMaxWidth,
            formMaxWidth = formMaxWidth,
            sectionSpacing = sectionSpacing,
            gridSpacing = gridSpacing,
            navigationRailWidth = YardDimensions.navigationRailWidth,
            useNavigationRail = sizeClass.width != YardWindowWidthClass.COMPACT,
        )
    }

    val compact = forWindow(
        YardWindowSizeClass(
            width = YardWindowWidthClass.COMPACT,
            height = YardWindowHeightClass.MEDIUM,
        ),
    )
}

/**
 * Finds how many cards fit without making any card narrower than minItemWidth.
 * N = floor((availableWidth + spacing) / (minItemWidth + spacing)).
 */
object YardResponsiveGrid {
    fun columnsFor(
        availableWidth: Dp,
        minItemWidth: Dp,
        spacing: Dp,
        maxColumns: Int,
    ): Int {
        require(availableWidth >= 0.dp && availableWidth.value.isFinite()) { "availableWidth must be finite and non-negative" }
        require(minItemWidth > 0.dp && minItemWidth.value.isFinite()) { "minItemWidth must be positive" }
        require(spacing >= 0.dp && spacing.value.isFinite()) { "spacing cannot be negative" }
        require(maxColumns >= 1) { "maxColumns must be at least one" }

        val denominator = minItemWidth.value + spacing.value
        val columns = floor((availableWidth.value + spacing.value) / denominator).toInt()
        return columns.coerceIn(1, maxColumns)
    }
}
