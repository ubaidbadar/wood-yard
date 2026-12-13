package pk.woodyard.domain

import java.util.Locale

internal data class SawnSizeInput(
    val lengthFeet: String,
    val widthInches: String,
    val thicknessInches: String,
    val pieces: String,
)

internal fun sawnVolumeCft(input: SawnSizeInput): Double {
    val length = input.lengthFeet.toDoubleOrNull() ?: return 0.0
    val width = input.widthInches.toDoubleOrNull() ?: return 0.0
    val thickness = input.thicknessInches.toDoubleOrNull() ?: return 0.0
    val pieces = input.pieces.toDoubleOrNull() ?: return 0.0

    if (!length.isFinite() || !width.isFinite() || !thickness.isFinite() || !pieces.isFinite()) return 0.0
    if (length <= 0.0 || width <= 0.0 || thickness <= 0.0 || pieces <= 0.0) return 0.0
    return length * width * thickness * pieces / 144.0
}

internal fun totalSawnVolumeCft(sizes: List<SawnSizeInput>): Double =
    sizes.sumOf(::sawnVolumeCft)

internal fun totalSawnPieces(sizes: List<SawnSizeInput>): Int =
    sizes.sumOf { it.pieces.toIntOrNull()?.coerceAtLeast(0) ?: 0 }

internal fun formatCft(value: Double): String = String.format(Locale.US, "%.2f", value)
