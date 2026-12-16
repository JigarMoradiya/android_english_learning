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

private const val HORIZON = 0.50f // grass starts here, as a fraction of the height
private const val TRACK_TOP = 0.665f
private const val TRACK_H = 0.075f
private const val WAGON_BOTTOM = 0.71f // wheels sit on the front rail
private const val WAGON_H = 0.47f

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
            Canvas(Modifier.fillMaxSize()) { drawWagon(wheelDeg) }
            if (cargo != null) {
                val carW = wagonW * 0.9f
                val carH = wagonH * 0.47f
                Box(
                    Modifier
                        .offset(x = (wagonW - carW) / 2, y = wagonH * 0.52f - carH)
                        .size(carW, carH)
                        .graphicsLayer {
                            val cp = if (portrait) flight else cargoPop
                            scaleY = cp
                            alpha = cp.coerceIn(0f, 1f)
                            transformOrigin = TransformOrigin(0.5f, 1f)
                        },
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Canvas(Modifier.fillMaxSize()) { drawPassengerCar() }
                    if (!portrait) Box(
                        Modifier
                            .align(Alignment.TopStart)
                            .offset(x = carW * 0.2f, y = carH * 0.38f)
                            .size(carW * 0.6f, carH * 0.52f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cargo,
                            style = TextStyle(
                                fontSize = (carH.value * 0.5f * (if (cargo.length <= 2) 1f else (2.2f / cargo.length).coerceAtLeast(0.32f))).sp,
                                color = PlayPalette.Ink
                            ).baloo(),
                            // Never clip the glyph to the plaque-sized box (it cut the bottom off)
                            softWrap = false,
                            overflow = TextOverflow.Visible,
                            modifier = Modifier.wrapContentSize(unbounded = true)
                        )
                    }
                }
            }
        }
        // Upright, the answer tile (the same green block the child tapped) flies up from the answer row in an arc
        // and lands on the passenger car with a squash
        if (portrait && cargo != null && !flightFrom.isEmpty) {
            val badge = wagonW * 0.5f
            val sx = with(density) { flightFrom.center.x.toDp() }
            val sy = with(density) { flightFrom.center.y.toDp() }
            val sw = with(density) { flightFrom.width.toDp() }
            val sh = with(density) { flightFrom.height.toDp() }
            val ex = wagonLeft + wagonW / 2
            val ey = bottom - wagonH + bob + wagonH * 0.05f - badge / 2 - 10.dp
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
            Canvas(Modifier.fillMaxSize()) { drawLoco(wheelDeg, puff) }
        }
    }
}

/** Sky, sun, clouds (the only thing that drifts), hills, trees and grass. */
@Composable
fun PlayBackdrop(modifier: Modifier = Modifier) {
    val drift = rememberInfiniteTransition(label = "clouds")
    val t by drift.animateFloat(0f, 1f, infiniteRepeatable(tween(100_000, easing = LinearEasing), RepeatMode.Restart), label = "cloudDrift")
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        // upright the screen is tall: clouds follow a landscape-like height so they are not giant (landscape: unchanged)
        val hu = if (h > w) w else h
        val horizon = h * HORIZON

        drawRect(
            Brush.verticalGradient(listOf(Color(0xFF86C8F5), Color(0xFFE6F4FD)), 0f, horizon),
            size = Size(w, horizon + 2f)
        )
        val sun = Offset(w * 0.8f, h * 0.26f)
        val sunR = if (h > w) hu * 0.07f else h * 0.085f   // upright: sized from the width, like the clouds
        // Minor glow: a wide faint halo, a tighter warm one, then the disc
        drawCircle(Brush.radialGradient(listOf(Color(0x4DFFF3B0), Color.Transparent), sun, sunR * 3.4f), sunR * 3.4f, sun)
        drawCircle(Brush.radialGradient(listOf(Color(0x99FFE98A), Color.Transparent), sun, sunR * 1.9f), sunR * 1.9f, sun)
        drawCircle(Color(0xFFFFE27A), sunR, sun)

        // Clouds drift right slowly and wrap round. One shared speed and spaced starting points,
        // so they keep their distance and never pass through each other.
        val span = w + h * 0.8f
        fun cx(base: Float) = ((base * span + t * span) % span) - h * 0.4f
        cloud(cx(0.04f), h * 0.22f, hu * 0.08f)
        cloud(cx(0.38f), h * 0.1f, hu * 0.062f)
        cloud(cx(0.7f), h * 0.3f, hu * 0.056f)

        // upright the screen is tall: hills and trees follow the width so they stay small (landscape: unchanged)
        val u = if (h > w) 0.55f else 1f
        val hv = if (h > w) hu else h
        // upright: a few birds flap across the open sky (landscape: unchanged)
        if (h > w) {
            val sec = t * 100f
            fun bx(base: Float, speed: Float) = (((base + sec * speed) % 1.2f) - 0.1f) * w
            fun fl(phase: Float) = sin((sec * 9f + phase).toDouble()).toFloat()
            bird(bx(0.10f, 0.020f), h * 0.20f + sin(sec * 1.3f) * h * 0.004f, hu * 0.030f, fl(0f))
            bird(bx(0.45f, 0.016f), h * 0.14f, hu * 0.024f, fl(1.7f))
            bird(bx(0.75f, 0.022f), h * 0.27f, hu * 0.034f, fl(3.1f))
            bird(bx(0.30f, 0.018f), h * 0.32f, hu * 0.022f, fl(4.6f))
        }

        hills(horizon, horizon - hv * 0.02f * u, hv * 0.2f * u, 1.3f, 0.4f, Color(0xFFB5DDC4))
        hills(horizon, horizon, hv * 0.16f * u, 2.1f, 1.7f, Color(0xFF8ECF8F))
        hills(horizon, horizon + hv * 0.02f * u, hv * 0.1f * u, 3.2f, 3.1f, Color(0xFF6DB85A))
        tree(w * 0.07f, horizon + hv * 0.016f * u, hv * 0.21f * (if (h > w) 0.62f else 1f))
        pine(w * 0.94f, horizon + hv * 0.012f * u, hv * 0.22f * (if (h > w) 0.62f else 1f))

        drawRect(
            Brush.verticalGradient(listOf(Color(0xFF86C74F), Color(0xFF5BA343)), horizon, h),
            Offset(0f, horizon),
            Size(w, h - horizon)
        )
    }
}

/** A little flying bird: two curved wings that flap (flap -1..1). */
private fun DrawScope.bird(cx: Float, cy: Float, s: Float, flap: Float) {
    val dy = s * 0.55f * flap
    val path = Path().apply {
        moveTo(cx - s, cy - dy)
        quadraticBezierTo(cx - s * 0.45f, cy - dy * 0.2f - s * 0.25f, cx, cy)
        quadraticBezierTo(cx + s * 0.45f, cy - dy * 0.2f - s * 0.25f, cx + s, cy - dy)
    }
    drawPath(path, Color(0xFF455A64), style = Stroke(width = s * 0.2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

internal fun DrawScope.cloud(cx: Float, cy: Float, s: Float) {
    // One crisp white cumulus: bumpy top, flat rounded base, a single gentle blue-grey shade
    // fading in along the bottom (clipped to the cloud, so it can never look like a 2nd cloud).
    val shape = Path().apply {
        fun bump(dx: Float, dy: Float, r: Float) = addOval(Rect(Offset(cx + dx * s, cy + dy * s), r * s))
        bump(-1.0f, 0.3f, 0.5f)
        bump(-0.5f, 0.02f, 0.68f)
        bump(0.1f, -0.14f, 0.85f)
        bump(0.75f, 0.04f, 0.66f)
        bump(1.2f, 0.3f, 0.48f)
        addRoundRect(RoundRect(cx - 1.48f * s, cy + 0.14f * s, cx + 1.68f * s, cy + 0.78f * s, 0.32f * s, 0.32f * s))
    }
    drawPath(shape, Color.White)
    clipPath(shape) {
        drawRect(
            Brush.verticalGradient(listOf(Color.Transparent, Color(0x40A9C4E2)), startY = cy + 0.1f * s, endY = cy + 0.8f * s),
            Offset(cx - 2f * s, cy - 1.2f * s), Size(4.2f * s, 2.1f * s)
        )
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

/** Broadleaf tree: soft ground shadow, tapered trunk with two branches, layered shaded foliage. */
private fun DrawScope.tree(x: Float, baseY: Float, s: Float) {
    drawOval(Color(0x33264D1A), Offset(x - s * 0.4f, baseY - s * 0.035f), Size(s * 0.8f, s * 0.11f))
    val bark = Color(0xFF6E4524)
    val trunk = Path().apply {
        moveTo(x - s * 0.075f, baseY)
        lineTo(x - s * 0.035f, baseY - s * 0.55f)
        lineTo(x + s * 0.035f, baseY - s * 0.55f)
        lineTo(x + s * 0.075f, baseY)
        close()
    }
    drawPath(trunk, Brush.horizontalGradient(listOf(Color(0xFF5C381C), Color(0xFF8F5E34), Color(0xFF5C381C)), x - s * 0.075f, x + s * 0.075f))
    drawLine(bark, Offset(x, baseY - s * 0.4f), Offset(x - s * 0.17f, baseY - s * 0.58f), s * 0.04f, StrokeCap.Round)
    drawLine(bark, Offset(x, baseY - s * 0.32f), Offset(x + s * 0.18f, baseY - s * 0.52f), s * 0.04f, StrokeCap.Round)
    // Foliage: dark back layer, mid layer, then lighter highlights toward the sun (up-left)
    val blobs = listOf(
        Triple(-0.26f, 0.64f, 0.27f), Triple(0.26f, 0.63f, 0.27f), Triple(0f, 0.66f, 0.3f),
        Triple(-0.2f, 0.84f, 0.24f), Triple(0.2f, 0.83f, 0.24f), Triple(0f, 0.96f, 0.26f)
    )
    for ((dx, dy, r) in blobs) drawCircle(Color(0xFF357F31), s * (r + 0.02f), Offset(x + dx * s + s * 0.02f, baseY - dy * s + s * 0.03f))
    for ((dx, dy, r) in blobs) drawCircle(Color(0xFF55A83D), s * r, Offset(x + dx * s, baseY - dy * s))
    for ((dx, dy, r) in blobs) drawCircle(Color(0xFF86D15A), s * r * 0.55f, Offset(x + dx * s - s * 0.06f, baseY - dy * s - s * 0.07f))
}

/** Pine tree: ground shadow, short trunk and three stacked, shaded tiers. */
private fun DrawScope.pine(x: Float, baseY: Float, s: Float) {
    drawOval(Color(0x33264D1A), Offset(x - s * 0.3f, baseY - s * 0.03f), Size(s * 0.6f, s * 0.1f))
    drawRoundRect(Color(0xFF6E4524), Offset(x - s * 0.04f, baseY - s * 0.22f), Size(s * 0.08f, s * 0.22f), CornerRadius(s * 0.015f))
    val tiers = listOf(Triple(0.2f, 0.62f, 0.34f), Triple(0.42f, 0.5f, 0.3f), Triple(0.62f, 0.36f, 0.28f))
    val cols = listOf(Color(0xFF2B7338), Color(0xFF39893F), Color(0xFF4A9C4B))
    tiers.forEachIndexed { i, (yOff, halfW, tierH) ->
        val bottom = baseY - s * yOff
        val top = bottom - s * (tierH + 0.1f)
        val tri = Path().apply {
            moveTo(x, top); lineTo(x + s * halfW * 0.5f, bottom); lineTo(x - s * halfW * 0.5f, bottom); close()
        }
        drawPath(tri, cols[i])
        // Lit left side
        val lit = Path().apply { moveTo(x, top); lineTo(x - s * halfW * 0.5f, bottom); lineTo(x - s * halfW * 0.08f, bottom); close() }
        drawPath(lit, Color(0x2AFFFFFF))
    }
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

private fun DrawScope.spokeWheel(c: Offset, r: Float, deg: Float) {
    drawCircle(Color(0xFF2C3440), r, c)
    drawCircle(Color(0xFF3F4A5A), r * 0.86f, c)
    for (s in 0 until 6) {
        rotate(deg + s * 60f, c) {
            drawLine(Color(0xFF1F262E), c, Offset(c.x, c.y - r * 0.84f), r * 0.1f)
        }
    }
    drawCircle(Color(0xFF2C3440), r * 0.34f, c)
    drawCircle(Color(0xFFC4274A), r * 0.28f, c)
    drawCircle(Color(0xFFE9B949), r * 0.13f, c)
}

/** Wooden flatbed wagon: deck, teal frame, couplers and two wheels. */
private fun DrawScope.drawWagon(wheelDeg: Float) {
    val w = size.width
    val h = size.height
    val r = h * 0.24f
    val deckTop = h * 0.52f
    val deckH = h * 0.13f

    drawRoundRect(Color(0xFF3A3436), Offset(0f, deckTop + deckH * 0.5f), Size(w * 0.06f, h * 0.04f), CornerRadius(h * 0.02f))
    drawRoundRect(Color(0xFF3A3436), Offset(w * 0.94f, deckTop + deckH * 0.5f), Size(w * 0.06f, h * 0.04f), CornerRadius(h * 0.02f))
    drawRoundRect(
        Brush.verticalGradient(listOf(Color(0xFFDDA45E), Color(0xFFB9783A)), deckTop, deckTop + deckH),
        Offset(w * 0.04f, deckTop), Size(w * 0.92f, deckH), CornerRadius(h * 0.025f)
    )
    for (k in 1..2) {
        drawRect(Color(0x33000000), Offset(w * 0.05f, deckTop + deckH * k / 3f), Size(w * 0.9f, h * 0.004f))
    }
    drawRect(Color(0x99F5C98A), Offset(w * 0.06f, deckTop + h * 0.006f), Size(w * 0.88f, h * 0.008f))
    drawRect(Color(0xFF2F7F86), Offset(w * 0.07f, deckTop + deckH), Size(w * 0.86f, h * 0.06f))
    drawRect(Color(0xFF5BB0B4), Offset(w * 0.07f, deckTop + deckH), Size(w * 0.86f, h * 0.01f))
    spokeWheel(Offset(w * 0.22f, h - r), r, wheelDeg)
    spokeWheel(Offset(w * 0.78f, h - r), r, wheelDeg)
}

/** Red passenger car riding on the wagon. The answer plaque is a Text laid over the middle. */
private fun DrawScope.drawPassengerCar() {
    val w = size.width
    val h = size.height
    val corner = h * 0.16f
    clipRect(0f, 0f, w, h) {
        drawRoundRect(
            Brush.verticalGradient(listOf(Color(0xFFD94545), Color(0xFFA82A2A)), 0f, h),
            Offset.Zero, Size(w, h + corner), CornerRadius(corner)
        )
    }
    // Cream roof edge and trim lines
    drawRoundRect(Color(0xFFF6E3B8), Offset(-w * 0.01f, 0f), Size(w * 1.02f, h * 0.09f), CornerRadius(h * 0.04f))
    drawRect(Color(0xFFF6E3B8), Offset(w * 0.02f, h * 0.93f), Size(w * 0.96f, h * 0.025f))
    // Window row
    val win = Color(0xFF2B3A52)
    val winLight = Color(0x33FFFFFF)
    for (x in listOf(0.3f, 0.45f, 0.6f)) {
        drawRoundRect(win, Offset(w * x, h * 0.16f), Size(w * 0.12f, h * 0.2f), CornerRadius(h * 0.03f))
        drawRect(winLight, Offset(w * x + w * 0.012f, h * 0.17f), Size(w * 0.02f, h * 0.18f))
    }
    // End doors
    for (x in listOf(0.06f, 0.82f)) {
        drawRoundRect(Color(0xFFF6E3B8), Offset(w * x, h * 0.15f), Size(w * 0.12f, h * 0.76f), CornerRadius(h * 0.04f))
        drawRoundRect(win, Offset(w * x + w * 0.012f, h * 0.2f), Size(w * 0.096f, h * 0.36f), CornerRadius(h * 0.03f))
    }
    // Answer plaque: cream with a gold rim so the letter is the thing the eye lands on
    drawRoundRect(Color(0xFFE9B949), Offset(w * 0.2f - h * 0.03f, h * 0.38f - h * 0.03f), Size(w * 0.6f + h * 0.06f, h * 0.52f + h * 0.06f), CornerRadius(h * 0.12f))
    drawRoundRect(Color(0xFFFFFBEF), Offset(w * 0.2f, h * 0.38f), Size(w * 0.6f, h * 0.52f), CornerRadius(h * 0.1f))
}

/** Steam locomotive facing right: cab, boiler, stack, dome, cowcatcher, drivers and steam puffs. */
private fun DrawScope.drawLoco(wheelDeg: Float, puff: Float) {
    val w = size.width
    val h = size.height
    val teal = Color(0xFF2F8F93)
    val tealDark = Color(0xFF256F78)
    val red = Color(0xFFC4274A)
    val gold = Color(0xFFE9B949)

    // Chassis
    drawRoundRect(red, Offset(w * 0.04f, h * 0.62f), Size(w * 0.95f, h * 0.1f), CornerRadius(h * 0.02f))
    // Cowcatcher
    val cow = Path().apply {
        moveTo(w * 0.96f, h * 0.7f); lineTo(w * 1.0f, h * 0.84f); lineTo(w * 0.9f, h * 0.84f); lineTo(w * 0.9f, h * 0.7f); close()
    }
    drawPath(cow, Color(0xFF3A3436))
    // Boiler
    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF45B0B3), teal, tealDark), h * 0.36f, h * 0.66f), Offset(w * 0.34f, h * 0.36f), Size(w * 0.62f, h * 0.3f), CornerRadius(h * 0.1f))
    for (x in listOf(0.5f, 0.74f)) drawRect(red, Offset(w * x, h * 0.36f), Size(w * 0.03f, h * 0.3f))
    drawRect(gold, Offset(w * 0.34f, h * 0.5f), Size(w * 0.6f, h * 0.012f))
    drawCircle(gold, h * 0.022f, Offset(w * 0.94f, h * 0.51f))
    // Smokestack, dome, headlamp
    drawRect(red, Offset(w * 0.8f, h * 0.2f), Size(w * 0.075f, h * 0.18f))
    drawRoundRect(gold, Offset(w * 0.785f, h * 0.17f), Size(w * 0.105f, h * 0.05f), CornerRadius(h * 0.02f))
    drawCircle(Color(0xFF45B0B3), h * 0.09f, Offset(w * 0.6f, h * 0.36f))
    drawRect(gold, Offset(w * 0.575f, h * 0.27f), Size(w * 0.05f, h * 0.03f))
    drawCircle(Color(0xFFFFE9A0), h * 0.032f, Offset(w * 0.985f, h * 0.45f))
    // Cab
    drawRoundRect(tealDark, Offset(w * 0.06f, h * 0.13f), Size(w * 0.3f, h * 0.51f), CornerRadius(h * 0.03f))
    drawRoundRect(red, Offset(w * 0.02f, h * 0.08f), Size(w * 0.38f, h * 0.07f), CornerRadius(h * 0.03f))
    drawRoundRect(Color(0xFF123A44), Offset(w * 0.12f, h * 0.22f), Size(w * 0.16f, h * 0.3f), CornerRadius(h * 0.04f))
    // Wheels: two big drivers with a coupling rod, a small leading and trailing wheel
    val rBig = h * 0.2f
    val rSmall = h * 0.13f
    spokeWheel(Offset(w * 0.18f, h - rSmall), rSmall, wheelDeg * 1.5f)
    spokeWheel(Offset(w * 0.9f, h - rSmall), rSmall, wheelDeg * 1.5f)
    spokeWheel(Offset(w * 0.45f, h - rBig), rBig, wheelDeg)
    spokeWheel(Offset(w * 0.72f, h - rBig), rBig, wheelDeg)
    drawLine(gold, Offset(w * 0.45f, h - rBig), Offset(w * 0.72f, h - rBig), h * 0.018f)

    // Steam puffs from the stack
    for (k in 0..2) {
        val p = (puff + k / 3f) % 1f
        val c = Offset(w * 0.84f - p * h * 0.14f, h * 0.17f - p * h * 0.3f)
        drawCircle(Color.White.copy(alpha = (1f - p) * 0.85f), h * (0.03f + 0.07f * p), c)
    }
}
