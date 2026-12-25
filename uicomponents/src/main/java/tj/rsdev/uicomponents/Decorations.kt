package tj.rsdev.uicomponents

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tj.rsdev.uicomponents.UiConst.DARK_LUMINANCE
import tj.rsdev.uicomponents.UiConst.STAR_SQUARE_FRACTION
import tj.rsdev.uicomponents.UiConst.StarCorner
import tj.rsdev.uicomponents.UiConst.StarStroke

@Composable
fun isDarkScheme(): Boolean = MaterialTheme.colorScheme.background.luminance() < DARK_LUMINANCE

@Composable
fun highlightColors(): HighlightColors {
    val scheme = MaterialTheme.colorScheme
    return if (isDarkScheme()) {
        HighlightColors(container = scheme.primaryContainer, content = scheme.onPrimaryContainer)
    } else {
        HighlightColors(container = scheme.primary, content = scheme.onPrimary)
    }
}

fun segmentShape(index: Int, count: Int): RoundedCornerShape {
    val top = if (index == 0) 24.dp else 6.dp
    val bottom = if (index == count - 1) 24.dp else 6.dp
    return RoundedCornerShape(topStart = top, topEnd = top, bottomEnd = bottom, bottomStart = bottom)
}

@Composable
fun StarBadge(
    color: Color,
    filled: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    corner: Dp = StarCorner,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .size(size)
            .drawBehind { drawStar(color, filled, corner) },
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

private fun DrawScope.drawStar(color: Color, filled: Boolean, corner: Dp) {
    val side = size.minDimension * STAR_SQUARE_FRACTION
    val topLeft = Offset((size.width - side) / 2, (size.height - side) / 2)
    val radius = CornerRadius(corner.toPx())
    val style = if (filled) Fill else Stroke(width = StarStroke.toPx())
    drawRoundRect(color = color, topLeft = topLeft, size = Size(side, side), cornerRadius = radius, style = style)
    rotate(degrees = 45f) {
        drawRoundRect(color = color, topLeft = topLeft, size = Size(side, side), cornerRadius = radius, style = style)
    }
}
