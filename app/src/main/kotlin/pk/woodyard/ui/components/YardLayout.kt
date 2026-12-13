package pk.woodyard.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import pk.woodyard.ui.theme.*

@Composable
internal fun YardScreen(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().background(YardColors.Background).imePadding(), content = content)
}

@Composable
internal fun ColumnScope.YardScrollBody(
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
            .padding(horizontal = YardSpacing.Screen),
        horizontalAlignment = horizontalAlignment,
        content = content,
    )
}

@Composable
internal fun YardPartyCard(
    title: String,
    subtitle: String,
    leading: @Composable () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
) {
    YardCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(YardSpacing.Item),
        ) {
            leading()
            Column(Modifier.weight(1f)) {
                Text(title, color = YardColors.Ink, style = MaterialTheme.typography.titleLarge)
                Text(subtitle, color = YardColors.Muted, style = MaterialTheme.typography.bodyMedium)
            }
            trailing?.invoke()
        }
    }
}

@Composable
internal fun YardDivider(dashed: Boolean = false) {
    Canvas(Modifier.fillMaxWidth().height(1.dp)) {
        drawLine(
            color = YardColors.Border,
            start = Offset.Zero,
            end = Offset(size.width, 0f),
            strokeWidth = 1.dp.toPx(),
            pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx())) else null,
        )
    }
}

@Composable
internal fun YardSegmentedControl(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(YardShapes.Card).background(YardColors.SegmentedTrack).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        options.forEach { option ->
            Box(
                modifier = Modifier.weight(1f).clip(YardShapes.Field)
                    .background(if (selected == option) YardColors.Surface else Color.Transparent)
                    .clickable { onSelect(option) }
                    .heightIn(min = YardSizes.TouchTarget).padding(4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(option, color = if (selected == option) YardColors.Ink else YardColors.Muted,
                    style = YardType.actionLabel(), textAlign = TextAlign.Center)
            }
        }
    }
}


internal enum class YardStatusTone {
    Positive,
    Warning,
    Negative,
    Info,
    Neutral,
}

@Composable
internal fun YardStatusPill(
    label: String,
    tone: YardStatusTone = YardStatusTone.Neutral,
) {
    val (background, foreground) = when (tone) {
        YardStatusTone.Positive -> YardColors.Mint to YardColors.Primary
        YardStatusTone.Warning -> YardColors.Sand to YardColors.Brown
        YardStatusTone.Negative -> YardColors.Pink to YardColors.Red
        YardStatusTone.Info -> YardColors.BlueSoft to YardColors.Blue
        YardStatusTone.Neutral -> YardColors.GraySoft to YardColors.Muted
    }
    Surface(
        color = background,
        contentColor = foreground,
        shape = RoundedCornerShape(50),
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelMedium,
        )
    }
}
