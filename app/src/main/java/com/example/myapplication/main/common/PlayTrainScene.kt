package com.example.myapplication.main.common

import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.BalooFamily
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

// A full-screen playable scene, drawn in code (no art files, so iOS can match it exactly):
// sky, sun, drifting clouds, parallax hills, grass and a rail track with a steam
// locomotive pulling a wooden wagon. The game drives the train: it runs in for each
// question, the right answer rides on a red passenger car, and the train runs out.
// Same as iOS PlayTrainScene.swift.

private const val TRACK_TOP = 0.665f
private const val TRACK_H = 0.075f
private const val WAGON_BOTTOM = 0.71f // wheels sit on the front rail
private const val WAGON_H = 0.47f
private const val DECK_TOP = 0.52f // where the wagon's deck starts, as a fraction of the wagon's height
private const val CAR_H = 0.30f // the passenger car's height as a fraction of the wagon's (no slot inside it for the letter)

/** Where the wagon (and so the question card above it) rests, as a fraction of the width. */
const val PLAY_TRAIN_REST_CENTER = 0.34f

/**
 * @param xFraction train position in screen widths: 0 = resting, -1.3 = off left, 1.4 = off right
 * @param shake 0..1 wiggle of the train after a wrong answer
 * @param cargo answer shown on the red car riding on the wagon (null = empty wagon)
 * @param cargoPop 0..1 pop-up of the car
 * @param scale shrinks the train (the track stays put) when a game needs room above it
 */
@Composable
fun PlayTrainScene(
    xFraction: Float,
    cargo: String?,
    cargoPop: Float,
    shake: Float,
    modifier: Modifier = Modifier,
    scale: Float = 1f,
    flight: Float = 0f,
    flightFrom: androidx.compose.ui.geometry.Rect = androidx.compose.ui.geometry.Rect.Zero
) {
    val puffAnim = rememberInfiniteTransition(label = "steam")
    val puff by puffAnim.animateFloat(0f, 1f, infiniteRepeatable(tween(1700, easing = LinearEasing), RepeatMode.Restart), label = "puff")

    val vehicles = rememberVehicleArt()

    BoxWithConstraints(modifier.fillMaxSize()) {
        val h = maxHeight
        val w = maxWidth
        val density = LocalDensity.current

        PlayBackdrop(Modifier.fillMaxSize())
        TrackCanvas(Modifier.fillMaxSize())

        // upright: the whole train (wagon + loco, ~1.95 wagons long) is sized from the width and rests centred
        val portrait = h > w
        val wagonW = (if (portrait) w * 0.46f else (w * 0.36f).coerceAtMost(h * 1.5f)) * scale
        val wagonH = if (portrait) wagonW / 1.6f else h * WAGON_H * scale
        val locoW = wagonW * 0.98f
        val locoH = wagonH * 1.14f
        val shakeDp = (sin(shake * PI * 7).toFloat() * (1f - shake) * 8f).dp
        val wagonLeft = (if (portrait) (w - wagonW * 1.95f) / 2 else w * PLAY_TRAIN_REST_CENTER - wagonW / 2) + w * xFraction + shakeDp
        val bottom = h * WAGON_BOTTOM
        val wheelR = wagonH * 0.24f
        // Slight bounce while the train is moving, none when it rests
        val bob = (sin(xFraction * 90f) * 1.6f * minOf(1f, abs(xFraction) * 5f)).dp
        val wheelDeg = with(density) { (xFraction * w.toPx()) / wheelR.toPx() * (180f / PI.toFloat()) }

        // Wagon
        Box(Modifier.offset(x = wagonLeft, y = bottom - wagonH + bob).size(wagonW, wagonH)) {
            Canvas(Modifier.fillMaxSize()) { drawWagon(wheelDeg, vehicles.wagon, vehicles.spoke) }
            if (cargo != null) {
                val carW = wagonW * 0.9f
                val carH = wagonH * CAR_H
                Box(
                    Modifier
                        .offset(x = (wagonW - carW) / 2, y = wagonH * DECK_TOP - carH)
                        .size(carW, carH)
                        .graphicsLayer {
                            scaleY = flight
                            alpha = flight.coerceIn(0f, 1f)
                            transformOrigin = TransformOrigin(0.5f, 1f)
                        }
                ) {
                    Canvas(Modifier.fillMaxSize()) { sprite(vehicles.car) }
                }
            }
        }
        // The answer tile (the same green block the child tapped) flies up from the answer row in an arc
        // and lands on top of the passenger car with a squash (the same in both orientations)
        if (cargo != null && !flightFrom.isEmpty) {
            val badge = minOf(wagonW * 0.5f, h * 0.15f)
            val sx = with(density) { flightFrom.center.x.toDp() }
            val sy = with(density) { flightFrom.center.y.toDp() }
            val sw = with(density) { flightFrom.width.toDp() }
            val sh = with(density) { flightFrom.height.toDp() }
            val ex = wagonLeft + wagonW / 2
            // the tile ends up standing right on the car's roof
            val ey = bottom - wagonH + bob + wagonH * (DECK_TOP - CAR_H) - badge / 2 - 6.dp
            val t = flight.coerceIn(0f, 1f)
            // quadratic arc: the control point is up and between the two ends
            val cx = (sx + ex) / 2
            val cy = minOf(sy, ey) - h * 0.12f
            val u = 1f - t
            val px = u * u * sx.value + 2 * u * t * cx.value + t * t * ex.value
            val py = u * u * sy.value + 2 * u * t * cy.value + t * t * ey.value
            val bw = (sw.value + (badge.value - sw.value) * t).dp
            val bh = (sh.value + (badge.value - sh.value) * t).dp
            val landed = flight >= 1f
            val squash = if (landed) cargoPop.coerceAtMost(1.4f) else 1f
            val sqX = if (landed) 1.22f - 0.22f * squash else 1f
            val sqY = if (landed) 0.72f + 0.28f * squash else 1f
            Box(
                Modifier
                    .offset(x = px.dp - bw / 2, y = py.dp - bh / 2)
                    .size(bw, bh)
                    .graphicsLayer {
                        scaleX = sqX; scaleY = sqY
                        transformOrigin = TransformOrigin(0.5f, 1f)
                        rotationZ = if (landed) 0f else (1f - t) * -10f
                    }
                    .drawBehind {
                        drawRoundRect(Color(0xFF22A04D), Offset(0f, 6.dp.toPx()), size, androidx.compose.ui.geometry.CornerRadius(20.dp.toPx()))
                    }
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF3CCF6E)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = cargo,
                    style = TextStyle(
                        fontSize = (minOf(bh.value * 0.62f, bw.value * 0.86f / (cargo.length.coerceAtLeast(1) * 0.74f))).sp,
                        color = Color.White
                    ).baloo(),
                    softWrap = false,
                    overflow = TextOverflow.Visible,
                    modifier = Modifier.wrapContentSize(unbounded = true)
                )
            }
        }
        // Locomotive, coupled to the front (right) of the wagon
        Box(Modifier.offset(x = wagonLeft + wagonW * 0.97f, y = bottom - locoH + bob).size(locoW, locoH)) {
            Canvas(Modifier.fillMaxSize()) { drawLoco(wheelDeg, puff, vehicles.loco, vehicles.spoke) }
        }
    }
}

/** Train country: the 3D meadow with clouds drifting over it. */
@Composable
fun PlayBackdrop(modifier: Modifier = Modifier) {
    val drift = rememberInfiniteTransition(label = "clouds")
    val t by drift.animateFloat(0f, 1f, infiniteRepeatable(tween(100_000, easing = LinearEasing), RepeatMode.Restart), label = "cloudDrift")
    SceneBackdrop(SceneArt.TRAIN, modifier) {
        val w = size.width
        val h = size.height
        val hu = if (h > w) w else h
        // one shared speed and spaced starting points, so the clouds never pass through each other
        val span = w + h * 0.8f
        fun cx(base: Float) = ((base * span + t * span) % span) - h * 0.4f
        cloud(cx(0.04f), h * 0.2f, hu * 0.08f)
        cloud(cx(0.38f), h * 0.09f, hu * 0.062f)
        cloud(cx(0.7f), h * 0.28f, hu * 0.056f)
    }
}



internal fun DrawScope.hills(horizon: Float, baseY: Float, amp: Float, waves: Float, phase: Float, color: Color) {
    val freq = (2 * PI * waves / size.width).toFloat()
    val path = Path().apply {
        moveTo(0f, horizon + 4f)
        var x = 0f
        while (x <= size.width + 8f) {
            val u = x * freq
            val y = baseY - amp * (0.5f + 0.35f * sin(u + phase) + 0.15f * sin(u * 2.3f + phase * 1.7f))
            lineTo(x, y)
            x += 8f
        }
        lineTo(size.width, horizon + 4f)
        close()
    }
    drawPath(path, color)
}



/** Ballast, sleepers and two rails. */
@Composable
private fun TrackCanvas(modifier: Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val y0 = h * TRACK_TOP
        val th = h * TRACK_H
        drawRect(Color(0xFF9B948C), Offset(0f, y0), Size(w, th))
        drawRect(Color(0x33000000), Offset(0f, y0), Size(w, th * 0.14f))
        // Pebbles
        val pStep = h * 0.025f
        var i = 0
        while (i * pStep < w) {
            val px = i * pStep
            run {
                val py = y0 + th * (0.18f + 0.7f * (((i * 53) % 100) / 100f))
                drawCircle(if (i % 2 == 0) Color(0xFF7E7872) else Color(0xFFB8B2AA), h * 0.004f, Offset(px, py))
            }
            i++
        }
        // Sleepers
        val step = h * 0.078f
        var sx = step * 0.2f
        while (sx < w) {
            drawRoundRect(Color(0xFF8A5527), Offset(sx, y0 + th * 0.06f), Size(h * 0.034f, th * 0.94f), CornerRadius(h * 0.004f))
            drawRoundRect(Color(0xFFB67738), Offset(sx + h * 0.004f, y0 + th * 0.06f), Size(h * 0.028f, th * 0.9f), CornerRadius(h * 0.004f))
            sx += step
        }
        val rail = h * 0.011f
        drawRect(Color(0xFF6E747B), Offset(0f, y0 + th * 0.22f), Size(w, rail * 1.3f))
        drawRect(Color(0xFFC5CAD0), Offset(0f, y0 + th * 0.22f), Size(w, rail))
        drawRect(Color(0xFF6E747B), Offset(0f, y0 + th * 0.62f), Size(w, rail * 1.4f))
        drawRect(Color(0xFFD7DBE0), Offset(0f, y0 + th * 0.62f), Size(w, rail))
    }
}

/** Wooden flatbed wagon: deck, teal frame, couplers and two wheels. */
private fun DrawScope.drawWagon(wheelDeg: Float, art: ImageBitmap, spoke: ImageBitmap) {
    val w = size.width
    val h = size.height
    val r = h * 0.24f
    sprite(art)
    spinning(spoke, Offset(w * 0.22f, h - r), r, wheelDeg)
    spinning(spoke, Offset(w * 0.78f, h - r), r, wheelDeg)
}

/** Steam locomotive facing right: cab, boiler, stack, dome, cowcatcher, drivers and steam puffs. */
private fun DrawScope.drawLoco(wheelDeg: Float, puff: Float, art: ImageBitmap, spoke: ImageBitmap) {
    val w = size.width
    val h = size.height
    val gold = Color(0xFFE9B949)
    sprite(art)

    // Wheels: two big drivers with a coupling rod, a small leading and trailing wheel
    val rBig = h * 0.2f
    val rSmall = h * 0.13f
    spinning(spoke, Offset(w * 0.18f, h - rSmall), rSmall, wheelDeg * 1.5f)
    spinning(spoke, Offset(w * 0.9f, h - rSmall), rSmall, wheelDeg * 1.5f)
    spinning(spoke, Offset(w * 0.45f, h - rBig), rBig, wheelDeg)
    spinning(spoke, Offset(w * 0.72f, h - rBig), rBig, wheelDeg)
    drawLine(gold, Offset(w * 0.45f, h - rBig), Offset(w * 0.72f, h - rBig), h * 0.018f)

    // Steam puffs from the stack
    for (k in 0..2) {
        val p = (puff + k / 3f) % 1f
        val c = Offset(w * 0.84f - p * h * 0.14f, h * 0.17f - p * h * 0.3f)
        drawCircle(Color.White.copy(alpha = (1f - p) * 0.85f), h * (0.03f + 0.07f * p), c)
    }
}
