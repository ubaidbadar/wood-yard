package pk.woodyard.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import pk.woodyard.ui.theme.YardColors

internal enum class YardWoodType(
    val label: String,
    val fill: Color,
    val grain: Color,
    val isSawdust: Boolean = false,
) {
    Sheesham("Sheesham", Color(0xFF8F4B2A), Color(0xFF5D2F1B)),
    Kikar("Kikar", Color(0xFFA9682E), Color(0xFF75431F)),
    Deodar("Deodar", Color(0xFFC99F5E), Color(0xFF8C6936)),
    Poplar("Poplar", Color(0xFFE7D3A6), Color(0xFFB39A68)),
    Safeda("Safeda", Color(0xFFD2B297), Color(0xFF9C795F)),
    Bura("Bura (sawdust)", Color(0xFFD9B878), Color(0xFF9D783F), isSawdust = true);

    companion object {
        fun fromName(name: String): YardWoodType =
            entries.firstOrNull { name.contains(it.label, ignoreCase = true) || it.label.equals(name, ignoreCase = true) }
                ?: Kikar
    }
}

@Composable
internal fun YardWoodArtwork(
    type: YardWoodType,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(type.fill),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            if (type.isSawdust) {
                val dots = listOf(
                    Offset(0.12f, 0.28f) to 0.035f,
                    Offset(0.34f, 0.70f) to 0.055f,
                    Offset(0.59f, 0.38f) to 0.04f,
                    Offset(0.82f, 0.76f) to 0.05f,
                    Offset(0.91f, 0.15f) to 0.028f,
                )
                dots.forEach { (position, radius) ->
                    drawCircle(
                        color = type.grain.copy(alpha = 0.72f),
                        radius = size.minDimension * radius,
                        center = Offset(position.x * size.width, position.y * size.height),
                    )
                }
            } else {
                val center = Offset(size.width / 2f, size.height / 2f)
                val strokeWidth = (size.minDimension * 0.012f).coerceIn(1.dp.toPx(), 3.dp.toPx())
                listOf(0.14f, 0.29f, 0.46f, 0.66f).forEach { fraction ->
                    drawCircle(
                        color = type.grain.copy(alpha = 0.72f),
                        radius = size.minDimension * fraction,
                        center = center,
                        style = Stroke(strokeWidth),
                    )
                }
            }
        }
    }
}

