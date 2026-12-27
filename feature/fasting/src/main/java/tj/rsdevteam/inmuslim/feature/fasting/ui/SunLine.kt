package tj.rsdevteam.inmuslim.feature.fasting.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import tj.rsdev.uicomponents.isDarkScheme
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.FASTING_TRACK_ALPHA
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.SUN_MIN_SCALE
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.SUN_RISE_MILLIS
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.SUN_SET_MILLIS
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.SunDark
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.SunEdge
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.SunGap
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.SunLight
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.SunSize
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.WaveHeight
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.WaveInset
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.WaveLength
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.WaveSpeed
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.WaveStroke
import tj.rsdevteam.inmuslim.res.R

@Composable
internal fun SunLine(isFasting: Boolean, sunProgress: () -> Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Wave(sunProgress)
        AnimatedContent(
            targetState = isFasting,
            transitionSpec = {
                val rise = tween<Float>(SUN_RISE_MILLIS, delayMillis = SUN_SET_MILLIS)
                val set = tween<Float>(SUN_SET_MILLIS)
                fadeIn(rise) + scaleIn(rise, SUN_MIN_SCALE) togetherWith fadeOut(set) + scaleOut(set, SUN_MIN_SCALE)
            },
            label = "phase",
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { translationX = sunCenterX(size.width, sunProgress()) - SunSize.toPx() / 2 }
                .wrapContentWidth(Alignment.Start),
        ) { isSun ->
            Icon(
                painter = painterResource(if (isSun) R.drawable.ic_zuhr_filled_24 else R.drawable.ic_isha_filled_24),
                contentDescription = null,
                tint = when {
                    !isSun -> MaterialTheme.colorScheme.primary
                    isDarkScheme() -> SunDark
                    else -> SunLight
                },
                modifier = Modifier.size(SunSize),
            )
        }
    }
}

@Composable
private fun Wave(sunProgress: () -> Float, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.primary
    val density = LocalDensity.current
    val stroke = remember(density) { Stroke(with(density) { WaveStroke.toPx() }, cap = StrokeCap.Round) }
    var width by remember { mutableIntStateOf(0) }
    LinearWavyProgressIndicator(
        progress = {
            if (width == 0) 0f else with(density) { sunInWave(width.toFloat(), sunProgress()) - SunGap.toPx() } / width
        },
        modifier = modifier
            .padding(horizontal = WaveInset)
            .fillMaxWidth()
            .height(WaveHeight)
            .clearAndSetSemantics {}
            .onSizeChanged { width = it.width }
            .graphicsLayer()
            .leaveRoomForSun(sunProgress),
        color = color,
        trackColor = color.copy(alpha = FASTING_TRACK_ALPHA),
        stroke = stroke,
        trackStroke = stroke,
        gapSize = SunGap * 2 - WaveStroke,
        stopSize = WaveStroke,
        amplitude = { 1f },
        wavelength = WaveLength,
        waveSpeed = WaveSpeed,
    )
}

// Near both ends the indicator would draw its track or stop dot under the sun
private fun Modifier.leaveRoomForSun(sunProgress: () -> Float) = drawWithCache {
    val gap = SunGap.toPx()
    val cap = WaveStroke.toPx() / 2
    val place = Path().apply { addRect(Rect(cap - gap, 0f, gap, size.height)) }
    val trackEnd = Path().apply { addOval(Rect(Offset(gap, size.height / 2), cap)) }
    val cutOut = Path.combine(PathOperation.Difference, place, trackEnd)
    onDrawWithContent {
        val sun = sunInWave(size.width, sunProgress())
        withTransform({
            if (sun + gap < size.width - cap) {
                translate(left = sun)
                clipPath(cutOut, ClipOp.Difference)
                translate(left = -sun)
            } else {
                clipRect(right = sun)
            }
        }) {
            this@onDrawWithContent.drawContent()
        }
    }
}

private fun Density.sunInWave(width: Float, progress: Float): Float {
    val inset = WaveInset.toPx()
    return sunCenterX(width + 2 * inset, progress) - inset
}

internal fun Density.sunCenterX(width: Float, progress: Float): Float =
    lerp(SunEdge.toPx(), width - SunEdge.toPx(), progress)
