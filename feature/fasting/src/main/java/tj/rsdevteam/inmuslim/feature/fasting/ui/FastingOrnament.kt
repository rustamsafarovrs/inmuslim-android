package tj.rsdevteam.inmuslim.feature.fasting.ui

import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.InfiniteTransition
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageBitmapConfig
import androidx.compose.ui.graphics.LinearGradientShader
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.RadialGradientShader
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import tj.rsdev.uicomponents.UiConst.TileSize
import tj.rsdev.uicomponents.girihPath
import tj.rsdev.uicomponents.isDarkScheme
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.BREATH_MILLIS
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.BREATH_MIN_ALPHA
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.CLEARING_SOLID
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.FASTING_CHANGE_MILLIS
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.GLEAM_END_MILLIS
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.GLEAM_MILLIS
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.GLEAM_START_MILLIS
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.GLOW_ALPHA
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.GOLD_ALPHA_DARK
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.GOLD_ALPHA_LIGHT
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.GOLD_FILL
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.GOLD_NEAR_SUN
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.GirihTop
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.GleamSlope
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.GleamWidth
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.GlowColor
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.GoldDark
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.GoldLight
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.ORNAMENT_ALPHA_DARK
import tj.rsdevteam.inmuslim.feature.fasting.FastingConst.ORNAMENT_ALPHA_LIGHT
import kotlin.math.ceil

@Composable
internal fun FastingOrnament(
    isEve: Boolean,
    isOver: Boolean,
    isGolden: Boolean,
    sunProgress: () -> Float,
    modifier: Modifier = Modifier,
) {
    val isDark = isDarkScheme()
    val base = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) ORNAMENT_ALPHA_DARK else ORNAMENT_ALPHA_LIGHT)
    val gold = if (isDark) GoldDark.copy(alpha = GOLD_ALPHA_DARK) else GoldLight.copy(alpha = GOLD_ALPHA_LIGHT)
    val goldFill = animateFloatAsState(
        targetValue = if (isGolden) GOLD_FILL else 0f,
        animationSpec = tween(FASTING_CHANGE_MILLIS),
        label = "gold",
    )
    val transition = rememberInfiniteTransition(label = "ornament")
    val breath = transition.animateBreath()
    val gleam = transition.animateGleam()
    Spacer(
        modifier = modifier.drawWithCache {
            val mask = girihMask(isEve, isOver)
            val basePaint = Paint().apply { color = base }
            val fillPaint = Paint()
            val sunPaint = Paint().apply { shader = sunShader(gold) }
            val gleamPaint = Paint().apply { shader = gleamShader(gold) }
            val glowRadius = 130.dp.toPx()
            val glow = Brush.radialGradient(
                colors = listOf(GlowColor.copy(alpha = GLOW_ALPHA), GlowColor.copy(alpha = 0f)),
                center = Offset.Zero,
                radius = glowRadius,
            )
            onDrawBehind {
                val sun = when {
                    isEve -> Offset(size.width / 2, 52.dp.toPx())
                    isOver -> Offset(size.width / 2, 26.dp.toPx())
                    else -> Offset(sunCenterX(size.width, sunProgress()), 26.dp.toPx())
                }
                val gleamX = lerp(-260.dp.toPx(), size.width + 56.dp.toPx(), gleam.value)
                translate(sun.x, sun.y) { drawCircle(glow, glowRadius, Offset.Zero, alpha = breath.value) }
                drawIntoCanvas { canvas ->
                    canvas.drawImage(mask, Offset.Zero, basePaint)
                    fillPaint.color = gold.copy(alpha = gold.alpha * goldFill.value)
                    canvas.drawImage(mask, Offset.Zero, fillPaint)
                    canvas.drawLit(mask, sunPaint, sun)
                    canvas.drawLit(mask, gleamPaint, Offset(gleamX, 0f))
                }
            }
        },
    )
}

@Composable
private fun InfiniteTransition.animateBreath(): State<Float> = animateFloat(
    initialValue = BREATH_MIN_ALPHA,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(tween(BREATH_MILLIS, easing = EaseInOut), RepeatMode.Reverse),
    label = "breath",
)

@Composable
private fun InfiniteTransition.animateGleam(): State<Float> = animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
        keyframes {
            durationMillis = GLEAM_MILLIS
            0f at GLEAM_START_MILLIS using EaseInOut
            1f at GLEAM_END_MILLIS
        },
    ),
    label = "gleam",
)

// Moves the shader, not the mask
private fun Canvas.drawLit(mask: ImageBitmap, paint: Paint, light: Offset) {
    save()
    translate(light.x, light.y)
    drawImage(mask, -light, paint)
    restore()
}

private fun CacheDrawScope.sunShader(gold: Color) = RadialGradientShader(
    center = Offset.Zero,
    radius = 150.dp.toPx(),
    colors = listOf(gold.copy(alpha = gold.alpha * GOLD_NEAR_SUN), gold.copy(alpha = 0f)),
)

private fun CacheDrawScope.gleamShader(gold: Color) = LinearGradientShader(
    from = Offset.Zero,
    to = GleamSlope * GleamWidth.toPx(),
    colors = listOf(gold.copy(alpha = 0f), gold, gold.copy(alpha = 0f)),
)

private fun CacheDrawScope.girihMask(isEve: Boolean, isOver: Boolean): ImageBitmap {
    val image = ImageBitmap(ceil(size.width).toInt(), ceil(size.height).toInt(), ImageBitmapConfig.Alpha8)
    val tile = TileSize.toPx()
    val origin = Offset((size.width % tile - tile) / 2, GirihTop.toPx())
    CanvasDrawScope().draw(this, layoutDirection, Canvas(image), size) {
        drawPath(girihPath(size, this, depth = 1f, origin = origin), Color.Black, style = Stroke(1.1.dp.toPx()))
        clearTimes(isEve, isOver)
    }
    return image
}

private fun DrawScope.clearTimes(isEve: Boolean, isOver: Boolean) {
    val middle = size.width / 2
    if (isEve) {
        val row = size.height - 30.dp.toPx()
        clear(Offset(middle, 52.dp.toPx()), 168.dp, 46.dp)
        clear(Offset(86.dp.toPx(), row), 104.dp, 32.dp)
        clear(Offset(size.width - 60.dp.toPx(), row), 74.dp, 32.dp)
    } else if (isOver) {
        val times = 60.dp.toPx()
        val row = size.height - 36.dp.toPx()
        clear(Offset(58.dp.toPx(), times), 84.dp, 46.dp)
        clear(Offset(middle, 66.dp.toPx()), 88.dp, 26.dp)
        clear(Offset(size.width - 50.dp.toPx(), times), 76.dp, 46.dp)
        clear(Offset(70.dp.toPx(), row), 88.dp, 38.dp)
        clear(Offset(middle, row), 88.dp, 26.dp)
        clear(Offset(size.width - 62.dp.toPx(), row), 84.dp, 38.dp)
    } else {
        val times = 67.dp.toPx()
        clear(Offset(58.dp.toPx(), times), 82.dp, 46.dp)
        clear(Offset(size.width - 50.dp.toPx(), times), 68.dp, 46.dp)
    }
}

private fun DrawScope.clear(center: Offset, radiusX: Dp, radiusY: Dp) {
    val radius = radiusY.toPx()
    val fade = Brush.radialGradient(
        CLEARING_SOLID to Color.Black,
        1f to Color.Transparent,
        center = Offset.Zero,
        radius = radius,
    )
    withTransform({
        translate(center.x, center.y)
        scale(radiusX / radiusY, 1f, Offset.Zero)
    }) {
        drawCircle(fade, radius, Offset.Zero, blendMode = BlendMode.DstOut)
    }
}
