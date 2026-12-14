package pk.woodyard.domain.calculations

import kotlin.math.max

data class SawnWoodSize(
    val lengthFeet: Double,
    val widthInches: Double,
    val thicknessInches: Double,
    val pieces: Int,
)

data class RoundLogSize(
    val lengthFeet: Double,
    val girthInches: Double,
    val pieces: Int,
)

data class WoodWeight(
    val loadedKg: Double,
    val emptyKg: Double,
    val deductionKg: Double = 0.0,
)

/** Sawn timber volume: length(ft) × width(in) × thickness(in) × pieces ÷ 144. */
fun calculateSawnCft(size: SawnWoodSize): Double {
    if (
        size.lengthFeet <= 0.0 ||
        size.widthInches <= 0.0 ||
        size.thicknessInches <= 0.0 ||
        size.pieces <= 0
    ) return 0.0

    return size.lengthFeet * size.widthInches * size.thicknessInches * size.pieces / 144.0
}

/** Hoppus volume for round logs: girth(in)² × length(ft) × pieces ÷ 2304. */
fun calculateRoundLogCft(size: RoundLogSize): Double {
    if (size.lengthFeet <= 0.0 || size.girthInches <= 0.0 || size.pieces <= 0) return 0.0
    return size.girthInches * size.girthInches * size.lengthFeet * size.pieces / 2304.0
}

/** Net weighable quantity; invalid negative results are clamped to zero. */
fun calculateNetWeightKg(weight: WoodWeight): Double =
    max(0.0, weight.loadedKg - weight.emptyKg - weight.deductionKg)

/** The business unit used in the supplied screens: 1 munn = 40 kg. */
fun kilogramsToMunn(kilograms: Double): Double =
    if (kilograms <= 0.0) 0.0 else kilograms / 40.0

fun calculatePiecesCft(cftPerPiece: Double, pieces: Int): Double =
    if (cftPerPiece <= 0.0 || pieces <= 0) 0.0 else cftPerPiece * pieces
