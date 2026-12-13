package pk.woodyard.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WoodCalculationTest {
    @Test
    fun sampleSawnSizesMatchTheReferenceCalculation() {
        val sizes = listOf(
            SawnSizeInput("8", "6", "2", "10"),
            SawnSizeInput("10", "8", "1.5", "12"),
            SawnSizeInput("6", "4", "3", "8"),
        )

        assertEquals(6.6666666667, sawnVolumeCft(sizes[0]), 0.0000001)
        assertEquals(10.0, sawnVolumeCft(sizes[1]), 0.0000001)
        assertEquals(4.0, sawnVolumeCft(sizes[2]), 0.0000001)
        assertEquals(20.6666666667, totalSawnVolumeCft(sizes), 0.0000001)
        assertEquals(30, totalSawnPieces(sizes))
    }

    @Test
    fun invalidOrNonPositiveMeasurementsContributeZero() {
        assertEquals(0.0, sawnVolumeCft(SawnSizeInput("", "6", "2", "10")), 0.0)
        assertEquals(0.0, sawnVolumeCft(SawnSizeInput("-8", "6", "2", "10")), 0.0)
        assertEquals(0, totalSawnPieces(listOf(SawnSizeInput("8", "6", "2", "-10"))))
    }

    @Test
    fun totalUsesEverySizeAndIgnoresBlankExtraRows() {
        val sizes = initialTestSizes()
        assertEquals(20.6666666667, totalSawnVolumeCft(sizes), 0.0000001)
    }

    private fun initialTestSizes() = listOf(
        SawnSizeInput("8", "6", "2", "10"),
        SawnSizeInput("10", "8", "1.5", "12"),
        SawnSizeInput("6", "4", "3", "8"),
        SawnSizeInput("", "", "", ""),
    )
}
