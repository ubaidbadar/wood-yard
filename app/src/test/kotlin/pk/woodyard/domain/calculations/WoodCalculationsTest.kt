package pk.woodyard.domain.calculations

import org.junit.Assert.assertEquals
import org.junit.Test

class WoodCalculationsTest {
    @Test
    fun sawnSizesMatchTheSuppliedCftExamples() {
        val sizes = listOf(
            SawnWoodSize(8.0, 6.0, 2.0, 10),
            SawnWoodSize(10.0, 8.0, 1.5, 12),
            SawnWoodSize(6.0, 4.0, 3.0, 8),
        )

        val total = sizes.sumOf(::calculateSawnCft)

        assertEquals(6.67, calculateSawnCft(sizes[0]), 0.01)
        assertEquals(10.0, calculateSawnCft(sizes[1]), 0.001)
        assertEquals(4.0, calculateSawnCft(sizes[2]), 0.001)
        assertEquals(20.67, total, 0.01)
    }

    @Test
    fun roundLogFormulaMatchesTheSuppliedTwelveLogExample() {
        assertEquals(
            120.0,
            calculateRoundLogCft(RoundLogSize(lengthFeet = 10.0, girthInches = 48.0, pieces = 12)),
            0.001,
        )
    }

    @Test
    fun weightCalculationSubtractsTareAndDeduction() {
        val net = calculateNetWeightKg(
            WoodWeight(loadedKg = 5_200.0, emptyKg = 1_200.0, deductionKg = 0.0),
        )

        assertEquals(4_000.0, net, 0.001)
        assertEquals(100.0, kilogramsToMunn(net), 0.001)
    }

    @Test
    fun invalidMeasurementsReturnZeroInsteadOfNegativeVolume() {
        assertEquals(0.0, calculateSawnCft(SawnWoodSize(8.0, 0.0, 2.0, 10)), 0.0)
        assertEquals(0.0, calculateRoundLogCft(RoundLogSize(10.0, 48.0, 0)), 0.0)
        assertEquals(0.0, calculateNetWeightKg(WoodWeight(100.0, 200.0)), 0.0)
        assertEquals(0.0, calculatePiecesCft(2.0, 0), 0.0)
    }
}
