package tj.rsdevteam.inmuslim.feature.fasting

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp

internal object FastingConst {

    val UntrimmedLineHeight = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)

    const val FASTING_CARD_ALPHA = 0.45f
    const val FASTING_BORDER_ALPHA = 0.6f
    const val FASTING_ROW_ALPHA = 0.55f
    const val FASTING_ROW_HIGHLIGHT_ALPHA = 0.4f
    const val EID_ROW_ALPHA = 0.16f
    const val EID_NIGHT_ROW_ALPHA = 0.26f
    const val EID_BORDER_ALPHA = 0.45f
    const val FASTING_TRACK_ALPHA = 0.24f
    const val FASTING_FADE_MILLIS = 400
    const val FASTING_CHANGE_MILLIS = 1200

    const val ORNAMENT_ALPHA_LIGHT = 0.15f
    const val ORNAMENT_ALPHA_DARK = 0.2f
    const val GOLD_ALPHA_LIGHT = 0.55f
    const val GOLD_ALPHA_DARK = 0.5f
    const val GOLD_FILL = 0.38f
    const val GOLD_NEAR_SUN = 0.95f
    const val GLOW_ALPHA = 0.34f
    const val CLEARING_SOLID = 0.55f
    const val BREATH_MIN_ALPHA = 0.65f
    const val BREATH_MILLIS = 3000
    const val GLEAM_MILLIS = 6000
    const val GLEAM_START_MILLIS = 1200
    const val GLEAM_END_MILLIS = 4800
    const val SUN_MIN_SCALE = 0.4f
    const val SUN_SET_MILLIS = 400
    const val SUN_RISE_MILLIS = 800
    val GoldLight = Color(0xFFD98200)
    val GoldDark = Color(0xFFFFC463)
    val OnGoldDark = Color(0xFF2A1800)
    val GlowColor = Color(0xFFFFC04D)
    val SunLight = Color(0xFFE07B00)
    val SunDark = Color(0xFFFFC463)
    val GirihTop = (-12).dp
    val GleamWidth = 170.dp

    // cos² 18° and cos 18° · sin 18°: the band leans by 18°
    val GleamSlope = Offset(0.9045f, 0.2939f)
    val SunSize = 28.dp
    val SunEdge = 34.dp
    val SunGap = 18.dp
    val WaveInset = 20.5.dp
    val WaveHeight = 11.dp
    val WaveStroke = 5.dp
    val WaveLength = 20.dp
    val WaveSpeed = 10.dp
}
