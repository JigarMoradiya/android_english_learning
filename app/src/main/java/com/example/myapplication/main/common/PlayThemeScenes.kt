package com.example.myapplication.main.common

import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// The look of a playable game screen. Every theme is drawn in code (no art files, so iOS can
// match it) and works the same way: a vehicle runs in for each question, the right answer rides
// on it, and it runs out again. Same as iOS PlayThemeScenes.swift.

enum class PlayTheme { TRAIN, ROCKET, SUBMARINE, BUS, PARACHUTE, BOAT }

/** Where the vehicle rests, as a fraction of the screen width. */
fun PlayTheme.restCenter(): Float = when (this) {
    PlayTheme.TRAIN -> PLAY_TRAIN_REST_CENTER
    PlayTheme.PARACHUTE -> 0.74f // lives in the right half; the question and answers take the left
    else -> 0.5f
}

/** Themes whose vehicle moves up and down, so the screen is split: question left, vehicle right. */
fun PlayTheme.isSplit(): Boolean = this == PlayTheme.PARACHUTE

/** Dispatches to the scene for [theme]. [scale] shrinks the vehicle when a game needs room above it. */
@Composable
fun PlayThemeScene(
    theme: PlayTheme,
    xFraction: Float,
    cargo: String?,
    cargoPop: Float,
    shake: Float,
    modifier: Modifier = Modifier,
    scale: Float = 1f,
    flight: Float = 0f,
    flightFrom: androidx.compose.ui.geometry.Rect = androidx.compose.ui.geometry.Rect.Zero
) {
    when (theme) {
        PlayTheme.TRAIN -> PlayTrainScene(xFraction, cargo, cargoPop, shake, modifier, scale, flight, flightFrom)
        else -> VehicleScene(theme, xFraction, cargo, cargoPop, shake, modifier, scale)
    }
}

/** Seconds since the scene appeared, for twinkling stars, bubbles, flames and propellers. */
@Composable
internal fun rememberSceneTime(): State<Float> {
    val t = rememberInfiniteTransition(label = "sceneTime")
    return t.animateFloat(0f, 100_000f, infiniteRepeatable(tween(100_000_000, easing = LinearEasing)), label = "sceneSeconds")
}

internal fun hash(i: Int): Float = (((i * 7919 + 13) * 104729) and 0xFFFF) / 65535f

// Plaque (where the answer shows) as fractions of the vehicle box: x, y, width, height
private fun plaque(theme: PlayTheme): FloatArray = when (theme) {
    PlayTheme.SUBMARINE -> floatArrayOf(0.3f, 0.33f, 0.4f, 0.44f)
    PlayTheme.BUS -> floatArrayOf(0.28f, 0.5f, 0.44f, 0.3f)
    PlayTheme.PARACHUTE -> floatArrayOf(0.22f, 0.17f, 0.56f, 0.26f)
    PlayTheme.BOAT -> floatArrayOf(0.31f, 0.3f, 0.38f, 0.27f)
    else -> floatArrayOf(0.3f, 0.28f, 0.4f, 0.44f) // rocket
}

private const val PLAQUE_X = 0.3f
private const val PLAQUE_Y = 0.28f
private const val PLAQUE_W = 0.4f
private const val PLAQUE_H = 0.44f

@Composable
private fun VehicleScene(
    theme: PlayTheme,
    xFraction: Float,
    cargo: String?,
    cargoPop: Float,
    shake: Float,
    modifier: Modifier,
    scale: Float
) {
    val time by rememberSceneTime()
    BoxWithConstraints(modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight
        Canvas(Modifier.fillMaxSize()) {
            when (theme) {
                PlayTheme.ROCKET -> drawSpaceBackdrop(time)
                PlayTheme.BUS -> drawRoadBackdrop(time)
                PlayTheme.PARACHUTE -> drawSkyBackdrop(time)
                PlayTheme.BOAT -> drawHarborBackdrop(time)
                else -> drawSeaBackdrop(time)
            }
        }

        // Size of the vehicle box, and where it sits: ground vehicles stand on their surface
        // Held upright the screen is tall and narrow: the vehicle keeps the proportions it has in landscape
        // (about 2.5 : 1 for the bus) but is sized from the WIDTH, so it neither stretches nor shrinks to a sliver
        val portrait = h > w
        val (vw, vh) = if (portrait) when (theme) {
            PlayTheme.BUS -> (w * 0.92f * scale).let { it to it / 2.5f }
            PlayTheme.PARACHUTE -> (w * 0.78f * scale).let { it to it }
            PlayTheme.BOAT -> (w * 0.78f * scale).let { it to it / 1.8f }
            else -> (w * 0.9f * scale).let { it to it / 2.6f }
        } else when (theme) {
            PlayTheme.BUS -> (w * 0.5f * scale) to (h * 0.42f * scale)
            PlayTheme.PARACHUTE -> (h * 0.62f * scale) to (h * 0.62f * scale)
            PlayTheme.BOAT -> (w * 0.4f * scale) to (h * 0.46f * scale)
            else -> (w * 0.5f * scale) to (h * 0.34f * scale)
        }
        val restC = if (portrait) 0.5f else theme.restCenter()
        val shakeDp = (sin(shake * PI * 7).toFloat() * (1f - shake) * 8f).dp
        val moving = minOf(1f, abs(xFraction) * 4f)
        val bob = when (theme) {
            PlayTheme.ROCKET -> (sin(time * 60f) * 1.2f * moving).dp
            PlayTheme.BUS -> (sin(xFraction * 90f) * 1.4f * moving).dp
            PlayTheme.PARACHUTE -> (sin(time * 1.4f) * 6f).dp
            PlayTheme.BOAT -> (sin(time * 2f) * 4f).dp
            else -> (sin(time * 1.6f) * 5f).dp
        }
        val top = if (portrait) when (theme) {
            // upright the answers are a 2 x 2 block that starts at ~76% of the height, so the ground vehicles stand above it
            PlayTheme.BUS -> h * 0.72f - vh
            PlayTheme.BOAT -> h * 0.72f - vh
            PlayTheme.PARACHUTE -> h * 0.5f - vh / 2
            else -> h * 0.5f - vh / 2
        } else when (theme) {
            PlayTheme.BUS -> h * 0.77f - vh
            PlayTheme.BOAT -> h * 0.80f - vh
            PlayTheme.PARACHUTE -> h * 0.58f - vh / 2
            PlayTheme.ROCKET -> h * (0.52f + (1f - scale) * 0.25f) - vh / 2
            else -> h * (0.5f + (1f - scale) * 0.25f) - vh / 2
        }
        val pl = plaque(theme)
        // Each vehicle arrives and leaves the way it really would: the parachute rises in and floats
        // up and away, the rocket blasts off nose-up, the submarine dives; the rest go along a line
        val exit = maxOf(xFraction, 0f)
        val dx = when (theme) {
            PlayTheme.PARACHUTE -> exit * 0.1f
            PlayTheme.ROCKET -> if (xFraction > 0f) xFraction * 0.7f else xFraction
            PlayTheme.SUBMARINE -> if (xFraction > 0f) xFraction * 0.9f else xFraction
            else -> xFraction
        }
        val dy = when (theme) {
            PlayTheme.PARACHUTE -> -xFraction * (if (xFraction > 0f) 0.7f else 0.9f)
            PlayTheme.ROCKET -> -exit * 0.9f
            PlayTheme.SUBMARINE -> exit * 0.5f
            else -> 0f
        }
        val tilt = when (theme) {
            PlayTheme.ROCKET -> -35f * minOf(1f, exit * 3f)
            PlayTheme.SUBMARINE -> 15f * minOf(1f, exit * 3f)
            PlayTheme.PARACHUTE -> sin(time * 1.7f) * 4f // sways under the canopy
            else -> 0f
        }
        Box(
            Modifier
                .offset(x = w * restC - vw / 2 + w * dx + shakeDp, y = top + h * dy + bob)
                .graphicsLayer {
                    rotationZ = tilt
                    // A parachute swings from its canopy, everything else turns about its centre
                    transformOrigin = if (theme == PlayTheme.PARACHUTE) TransformOrigin(0.5f, 0.1f) else TransformOrigin.Center
                }
                .size(vw, vh)
        ) {
            Canvas(Modifier.fillMaxSize()) {
                when (theme) {
                    PlayTheme.ROCKET -> drawRocket(time, moving, cargo != null)
                    PlayTheme.BUS -> drawBus(xFraction * 900f, cargo != null)
                    PlayTheme.PARACHUTE -> drawParachute(time, cargo != null)
                    PlayTheme.BOAT -> drawBoat(time, cargo != null)
                    else -> drawSubmarine(time, cargo != null)
                }
            }
            if (cargo != null) {
                Box(
                    Modifier
                        .align(Alignment.TopStart)
                        .offset(x = vw * pl[0], y = vh * pl[1])
                        .size(vw * pl[2], vh * pl[3])
                        .graphicsLayer {
                            scaleX = cargoPop
                            scaleY = cargoPop
                            alpha = cargoPop.coerceIn(0f, 1f)
                            transformOrigin = TransformOrigin(0.5f, 0.5f)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val lenF = if (cargo.length <= 3) 1f else (3.2f / cargo.length).coerceAtLeast(0.4f)
                    Text(
                        text = cargo,
                        style = TextStyle(fontSize = (vh.value * pl[3] * 0.8f * lenF).sp, color = PlayPalette.Ink).baloo(),
                        softWrap = false,
                        overflow = TextOverflow.Visible,
                        modifier = Modifier.wrapContentSize(unbounded = true)
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------- space

private fun DrawScope.drawSpaceBackdrop(time: Float) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF140C52), Color(0xFF2E1A86), Color(0xFF6B3FC0)), 0f, h))
    // Nebula glow
    drawCircle(Brush.radialGradient(listOf(Color(0x55FF6FB5), Color.Transparent), Offset(w * 0.2f, h * 0.35f), h * 0.45f), h * 0.45f, Offset(w * 0.2f, h * 0.35f))
    drawCircle(Brush.radialGradient(listOf(Color(0x4437C8FF), Color.Transparent), Offset(w * 0.72f, h * 0.2f), h * 0.5f), h * 0.5f, Offset(w * 0.72f, h * 0.2f))
    // Twinkling stars
    for (i in 0 until 90) {
        val x = hash(i * 3 + 1) * w
        val y = hash(i * 5 + 2) * h * 0.86f
        val r = (0.5f + hash(i * 7 + 3) * 1.5f) * h / 320f
        val a = 0.35f + 0.65f * (0.5f + 0.5f * sin(time * (1f + hash(i) * 2f) + i))
        drawCircle(Color.White.copy(alpha = a), r, Offset(x, y))
    }
    // Ringed planet, lower right
    val pc = Offset(w * 0.9f, h * 0.8f)
    val pr = h * 0.2f
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFFC66B), Color(0xFFE8742B)), pc - Offset(pr * 0.3f, pr * 0.3f), pr * 1.4f), pr, pc)
    rotate(-18f, pc) {
        drawOval(Color(0xFFFFE2A8).copy(alpha = 0.85f), Offset(pc.x - pr * 1.6f, pc.y - pr * 0.3f), Size(pr * 3.2f, pr * 0.6f), style = Stroke(pr * 0.08f))
    }
    // Small moon, upper left
    val mc = Offset(w * 0.1f, h * 0.27f)
    val mr = h * 0.065f
    drawCircle(Brush.radialGradient(listOf(Color(0xFFF2F2FA), Color(0xFFB9BBD6)), mc - Offset(mr * 0.3f, mr * 0.3f), mr * 1.5f), mr, mc)
    drawCircle(Color(0x33000000), mr * 0.2f, mc + Offset(mr * 0.3f, mr * 0.1f))
    drawCircle(Color(0x33000000), mr * 0.14f, mc + Offset(-mr * 0.35f, mr * 0.35f))
    drawCircle(Color(0x33000000), mr * 0.12f, mc + Offset(-mr * 0.1f, -mr * 0.4f))
    // Lunar surface along the bottom
    val surface = Path().apply {
        moveTo(0f, h)
        lineTo(0f, h * 0.9f)
        var x = 0f
        while (x <= w + 8f) {
            lineTo(x, h * 0.88f + sin(x / w * 2f * PI.toFloat() * 1.6f + 0.8f) * h * 0.02f)
            x += 8f
        }
        lineTo(w, h)
        close()
    }
    drawPath(surface, Brush.verticalGradient(listOf(Color(0xFF7A66B8), Color(0xFF4B3C8A)), h * 0.86f, h))
    for ((fx, fy, fr) in listOf(Triple(0.18f, 0.95f, 0.045f), Triple(0.5f, 0.97f, 0.035f), Triple(0.78f, 0.94f, 0.05f))) {
        drawOval(Color(0x33281A5E), Offset(w * fx - h * fr * 1.6f, h * fy - h * fr * 0.5f), Size(h * fr * 3.2f, h * fr))
    }
}

private fun DrawScope.drawRocket(time: Float, moving: Float, hasCargo: Boolean) {
    val w = size.width
    val h = size.height
    val cy = h * 0.5f
    // Engine flame, longer and hotter while it flies
    val flick = 0.82f + 0.18f * sin(time * 42f)
    val len = w * (0.1f + 0.06f * moving) * flick
    val flameOuter = Path().apply {
        moveTo(w * 0.18f, cy - h * 0.11f)
        quadraticBezierTo(w * 0.18f - len * 0.6f, cy - h * 0.08f, w * 0.18f - len, cy)
        quadraticBezierTo(w * 0.18f - len * 0.6f, cy + h * 0.08f, w * 0.18f, cy + h * 0.11f)
        close()
    }
    drawPath(flameOuter, Brush.horizontalGradient(listOf(Color(0xFFFF7A18), Color(0xFFFFC93C)), w * 0.18f - len, w * 0.18f))
    val flameInner = Path().apply {
        moveTo(w * 0.18f, cy - h * 0.05f)
        quadraticBezierTo(w * 0.18f - len * 0.35f, cy - h * 0.03f, w * 0.18f - len * 0.55f, cy)
        quadraticBezierTo(w * 0.18f - len * 0.35f, cy + h * 0.03f, w * 0.18f, cy + h * 0.05f)
        close()
    }
    drawPath(flameInner, Color(0xFFFFF4B0))
    // Fins
    val red = Color(0xFFE5484D)
    drawPath(Path().apply { moveTo(w * 0.27f, cy - h * 0.25f); lineTo(w * 0.2f, cy - h * 0.5f); lineTo(w * 0.44f, cy - h * 0.25f); close() }, red)
    drawPath(Path().apply { moveTo(w * 0.27f, cy + h * 0.25f); lineTo(w * 0.2f, cy + h * 0.5f); lineTo(w * 0.44f, cy + h * 0.25f); close() }, red)
    // Nozzle
    drawRoundRect(Color(0xFF59607A), Offset(w * 0.15f, cy - h * 0.1f), Size(w * 0.06f, h * 0.2f), CornerRadius(h * 0.03f))
    // Fuselage
    drawRoundRect(
        Brush.verticalGradient(listOf(Color(0xFFFAFCFF), Color(0xFFC9D4EA)), cy - h * 0.26f, cy + h * 0.26f),
        Offset(w * 0.2f, cy - h * 0.26f), Size(w * 0.68f, h * 0.52f), CornerRadius(h * 0.26f)
    )
    // Nose cone
    drawPath(
        Path().apply {
            moveTo(w * 0.8f, cy - h * 0.26f)
            cubicTo(w * 0.93f, cy - h * 0.22f, w * 1.0f, cy - h * 0.08f, w * 1.0f, cy)
            cubicTo(w * 1.0f, cy + h * 0.08f, w * 0.93f, cy + h * 0.22f, w * 0.8f, cy + h * 0.26f)
            close()
        },
        Brush.verticalGradient(listOf(Color(0xFFFF6B6F), Color(0xFFC93036)), cy - h * 0.26f, cy + h * 0.26f)
    )
    drawRect(red, Offset(w * 0.74f, cy - h * 0.26f), Size(w * 0.04f, h * 0.52f))
    // Window / answer plaque
    val px = w * PLAQUE_X
    val py = h * PLAQUE_Y
    val pw = w * PLAQUE_W
    val ph = h * PLAQUE_H
    drawRoundRect(Color(0xFF7F93B8), Offset(px - h * 0.03f, py - h * 0.03f), Size(pw + h * 0.06f, ph + h * 0.06f), CornerRadius(h * 0.12f))
    if (hasCargo) {
        drawRoundRect(Color(0xFFE9B949), Offset(px - h * 0.012f, py - h * 0.012f), Size(pw + h * 0.024f, ph + h * 0.024f), CornerRadius(h * 0.1f))
        drawRoundRect(Color(0xFFFFFBEF), Offset(px, py), Size(pw, ph), CornerRadius(h * 0.09f))
    } else {
        drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFB7E6FA), Color(0xFF58AEE0)), py, py + ph), Offset(px, py), Size(pw, ph), CornerRadius(h * 0.09f))
        drawLine(Color(0x88FFFFFF), Offset(px + pw * 0.12f, py + ph * 0.8f), Offset(px + pw * 0.3f, py + ph * 0.2f), h * 0.03f, StrokeCap.Round)
    }
}

// ---------------------------------------------------------------- sea

private fun DrawScope.drawSeaBackdrop(time: Float) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF7ADCF7), Color(0xFF2AA3DE), Color(0xFF0B5AA8)), 0f, h))
    // Soft light rays from above
    for (k in 0 until 4) {
        val x0 = w * (0.08f + 0.26f * k) + sin(time * 0.3f + k) * w * 0.02f
        val ray = Path().apply {
            moveTo(x0, 0f); lineTo(x0 + w * 0.07f, 0f); lineTo(x0 + w * 0.2f, h * 0.85f); lineTo(x0 + w * 0.06f, h * 0.85f); close()
        }
        drawPath(ray, Color(0x14FFFFFF))
    }
    // Rising bubbles
    for (i in 0 until 24) {
        val speed = 0.04f + hash(i * 2) * 0.05f
        val by = h * 1.05f - ((time * speed + hash(i * 5)) % 1.1f) * h
        val bx = hash(i * 3 + 1) * w + sin(time * 0.9f + i) * h * 0.012f
        val r = (1.5f + hash(i * 7) * 4.5f) * h / 360f
        drawCircle(Color(0x22FFFFFF), r, Offset(bx, by))
        drawCircle(Color(0x88FFFFFF), r, Offset(bx, by), style = Stroke(h * 0.003f))
    }
    // Fish swimming across, far behind the submarine
    for (f in 0 until 3) {
        val fx = (((time * (0.018f + f * 0.006f) + f * 0.37f) % 1.3f) - 0.15f) * w
        // upright the fish keep clear of the submarine (it sits mid-screen): two just under the question, one low
        val fy = if (h > w) h * (if (f == 0) 0.31f else if (f == 1) 0.37f else 0.7f) else h * (0.2f + f * 0.17f)
        val fs = h * (0.035f + 0.01f * f)
        val col = if (f % 2 == 0) Color(0xFFFF9F43) else Color(0xFFFF6F91)
        drawOval(col, Offset(fx - fs, fy - fs * 0.55f), Size(fs * 2f, fs * 1.1f))
        drawPath(Path().apply { moveTo(fx - fs * 0.9f, fy); lineTo(fx - fs * 1.7f, fy - fs * 0.6f); lineTo(fx - fs * 1.7f, fy + fs * 0.6f); close() }, col)
        drawCircle(Color.White, fs * 0.17f, Offset(fx + fs * 0.55f, fy - fs * 0.12f))
        drawCircle(Color(0xFF1B2B4B), fs * 0.08f, Offset(fx + fs * 0.6f, fy - fs * 0.12f))
    }
    // Sandy seabed with seaweed and coral. Upright, the sand, weed and coral are sized from the WIDTH (hu) so they stay
    // small instead of growing with the tall screen; they all stand on the bottom edge.
    val hu = if (h > w) w else h
    val floor = h - hu * 0.11f
    val sand = Path().apply {
        moveTo(0f, h)
        lineTo(0f, floor - hu * 0.01f)
        var x = 0f
        while (x <= w + 8f) {
            lineTo(x, floor + sin(x / w * 2f * PI.toFloat() * 1.4f) * hu * 0.015f)
            x += 8f
        }
        lineTo(w, h)
        close()
    }
    drawPath(sand, Brush.verticalGradient(listOf(Color(0xFFF2D49B), Color(0xFFD9B070)), floor - hu * 0.02f, h))
    for (i in 0 until 7) {
        val bx = w * (0.04f + 0.15f * i + hash(i) * 0.04f)
        val sway = sin(time * 1.2f + i) * hu * 0.02f
        val base = floor + hu * 0.03f
        val top = base - hu * (0.19f + hash(i * 3) * 0.06f)
        val weed = Path().apply {
            moveTo(bx, base)
            cubicTo(bx - hu * 0.03f + sway, base - hu * 0.07f, bx + hu * 0.03f + sway, base - hu * 0.14f, bx + sway * 1.5f, top)
        }
        drawPath(weed, Color(0xFF2FAE5A), style = Stroke(hu * 0.018f, cap = StrokeCap.Round))
    }
    for ((cx, col) in listOf(0.12f to Color(0xFFFF6F91), 0.52f to Color(0xFFFF9F43), 0.86f to Color(0xFFB57BFF))) {
        val bx = w * cx
        val by = floor + hu * 0.045f
        for (a in listOf(-0.5f, 0f, 0.5f)) {
            val ex = bx + sin(a) * hu * 0.07f
            val ey = by - cos(a) * hu * 0.09f
            drawLine(col, Offset(bx, by), Offset(ex, ey), hu * 0.02f, StrokeCap.Round)
            drawCircle(col, hu * 0.016f, Offset(ex, ey))
        }
    }
}

private fun DrawScope.drawSubmarine(time: Float, hasCargo: Boolean) {
    val w = size.width
    val h = size.height
    val cy = h * 0.55f
    val yellow = Color(0xFFFFD84D)
    val yellowDark = Color(0xFFF0A81C)
    val steel = Color(0xFF59607A)
    val prop = Offset(w * 0.075f, cy)
    // A couple of small bubbles drifting up from the propeller
    for (b in 0 until 3) {
        val ph = (time * 0.7f + b * 0.33f) % 1f
        drawCircle(Color(0x66FFFFFF), h * 0.014f, Offset(prop.x - w * 0.02f - ph * w * 0.05f, prop.y - ph * h * 0.14f))
    }
    // Tapered stern cone, shaft and a small five-blade propeller
    drawPath(Path().apply {
        moveTo(w * 0.24f, cy - h * 0.2f); lineTo(w * 0.1f, cy - h * 0.07f); lineTo(w * 0.1f, cy + h * 0.07f); lineTo(w * 0.24f, cy + h * 0.2f); close()
    }, yellowDark)
    drawRect(steel, Offset(w * 0.075f, cy - h * 0.02f), Size(w * 0.04f, h * 0.04f))
    rotate(time * 540f, prop) {
        for (k in 0 until 5) {
            rotate(k * 72f, prop) {
                drawOval(Color(0xFF7B8499), Offset(prop.x - h * 0.022f, prop.y - h * 0.13f), Size(h * 0.044f, h * 0.12f))
            }
        }
    }
    drawCircle(steel, h * 0.035f, prop)
    // One small dorsal fin on the stern cone (not a symmetric pair, which looked like cat ears)
    drawPath(Path().apply { moveTo(w * 0.24f, cy - h * 0.2f); lineTo(w * 0.2f, cy - h * 0.3f); lineTo(w * 0.3f, cy - h * 0.25f); close() }, yellowDark)
    // Conning tower and periscope (kept inside the vehicle box so nothing is clipped)
    drawRoundRect(yellowDark, Offset(w * 0.52f, cy - h * 0.44f), Size(w * 0.2f, h * 0.3f), CornerRadius(h * 0.08f))
    drawRoundRect(yellow, Offset(w * 0.53f, cy - h * 0.43f), Size(w * 0.18f, h * 0.15f), CornerRadius(h * 0.06f))
    drawLine(steel, Offset(w * 0.66f, cy - h * 0.44f), Offset(w * 0.66f, cy - h * 0.53f), h * 0.04f, StrokeCap.Round)
    drawLine(steel, Offset(w * 0.66f, cy - h * 0.53f), Offset(w * 0.72f, cy - h * 0.53f), h * 0.04f, StrokeCap.Round)
    drawCircle(Color(0xFFB7E6FA), h * 0.032f, Offset(w * 0.725f, cy - h * 0.53f))
    // Hull
    drawOval(
        Brush.verticalGradient(listOf(Color(0xFFFFE680), yellow, yellowDark), cy - h * 0.3f, cy + h * 0.3f),
        Offset(w * 0.2f, cy - h * 0.3f), Size(w * 0.78f, h * 0.6f)
    )
    drawArc(Color(0x33FFFFFF), 200f, 100f, false, Offset(w * 0.26f, cy - h * 0.27f), Size(w * 0.64f, h * 0.5f), style = Stroke(h * 0.03f, cap = StrokeCap.Round))
    // Rivets along the belly
    for (i in 0 until 8) {
        drawCircle(Color(0x33B26A00), h * 0.011f, Offset(w * (0.34f + i * 0.07f), cy + h * 0.235f - abs(i - 3.5f) * h * 0.006f))
    }
    // Side portholes and a headlight at the bow
    for (fx in listOf(0.8f, 0.9f)) {
        drawCircle(Color(0xFF7B8499), h * 0.055f, Offset(w * fx, cy + h * 0.03f))
        drawCircle(Brush.verticalGradient(listOf(Color(0xFFB7E6FA), Color(0xFF58AEE0)), cy - h * 0.03f, cy + h * 0.09f), h * 0.04f, Offset(w * fx, cy + h * 0.03f))
    }
    drawCircle(Color(0xFFFFF4B0), h * 0.025f, Offset(w * 0.965f, cy))
    // Answer window on the hull
    val px = w * PLAQUE_X
    val py = h * 0.33f
    val pw = w * PLAQUE_W
    val ph = h * PLAQUE_H
    drawRoundRect(Color(0xFF7B8499), Offset(px - h * 0.03f, py - h * 0.03f), Size(pw + h * 0.06f, ph + h * 0.06f), CornerRadius(h * 0.13f))
    if (hasCargo) {
        drawRoundRect(Color(0xFFFFFBEF), Offset(px, py), Size(pw, ph), CornerRadius(h * 0.1f))
    } else {
        drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFB7E6FA), Color(0xFF58AEE0)), py, py + ph), Offset(px, py), Size(pw, ph), CornerRadius(h * 0.1f))
        drawLine(Color(0x88FFFFFF), Offset(px + pw * 0.12f, py + ph * 0.8f), Offset(px + pw * 0.28f, py + ph * 0.2f), h * 0.03f, StrokeCap.Round)
    }
}


/** The underwater scene on its own (no vehicle), for games where the answers swim around. */
@Composable
fun PlaySeaBackdrop(modifier: Modifier = Modifier) {
    val time by rememberSceneTime()
    Canvas(modifier.fillMaxSize()) { drawSeaBackdrop(time) }
}


// ---------------------------------------------------------------- road (school bus)

private fun DrawScope.drawRoadBackdrop(time: Float) {
    val w = size.width
    val h = size.height
    // sun, clouds and birds are sized from the width on a tall (upright) screen, so they do not balloon with the height
    val hu = if (h > w) w else h
    drawRect(Brush.verticalGradient(listOf(Color(0xFF8ED0FF), Color(0xFFFFEBC9)), 0f, h * 0.55f), size = Size(w, h * 0.56f))
    val sun = Offset(w * 0.82f, h * 0.2f)
    drawCircle(Brush.radialGradient(listOf(Color(0x66FFF3B0), Color.Transparent), sun, hu * 0.3f), hu * 0.3f, sun)
    drawCircle(Color(0xFFFFE27A), hu * 0.075f, sun)
    val span = w + hu * 0.8f
    fun cx(base: Float) = ((base * span + (time / 100f) * span) % span) - hu * 0.4f
    cloud(cx(0.1f), h * 0.18f, hu * 0.07f)
    cloud(cx(0.55f), h * 0.1f, hu * 0.055f)
    // Skyline of simple buildings
    var x = 0f
    var i = 0
    while (x < w) {
        val bw = h * (0.1f + hash(i) * 0.08f)
        val bh = h * (0.14f + hash(i + 40) * 0.22f)
        val tone = if (i % 2 == 0) Color(0xFFB9B4E3) else Color(0xFFA6C4EA)
        drawRoundRect(tone, Offset(x, h * 0.58f - bh), Size(bw, bh), CornerRadius(h * 0.01f))
        var wy = h * 0.58f - bh + h * 0.025f
        while (wy < h * 0.56f) {
            var wx = x + bw * 0.15f
            while (wx < x + bw * 0.8f) {
                drawRect(Color(0x66FFFFFF), Offset(wx, wy), Size(bw * 0.14f, h * 0.018f))
                wx += bw * 0.26f
            }
            wy += h * 0.05f
        }
        x += bw + h * 0.008f
        i++
    }
    // Grass verge, kerb, road with dashed centre line
    drawRect(Brush.verticalGradient(listOf(Color(0xFF8ED45A), Color(0xFF63B040)), h * 0.58f, h * 0.66f), Offset(0f, h * 0.58f), Size(w, h * 0.09f))
    drawRect(Color(0xFFD9D6CF), Offset(0f, h * 0.665f), Size(w, h * 0.02f))
    drawRect(Brush.verticalGradient(listOf(Color(0xFF6B7280), Color(0xFF4B5563)), h * 0.685f, h), Offset(0f, h * 0.685f), Size(w, h * 0.315f))
    var dx = 0f
    while (dx < w) {
        drawRoundRect(Color(0xFFFFE27A), Offset(dx, h * 0.84f), Size(h * 0.11f, h * 0.016f), CornerRadius(h * 0.008f))
        dx += h * 0.22f
    }
    // Lamp posts
    for (k in 0 until 3) {
        val lx = w * (0.18f + 0.34f * k)
        drawRect(Color(0xFF4B5563), Offset(lx, h * 0.42f), Size(h * 0.012f, h * 0.25f))
        drawRoundRect(Color(0xFFFFD84D), Offset(lx - h * 0.02f, h * 0.41f), Size(h * 0.05f, h * 0.02f), CornerRadius(h * 0.01f))
    }
}

private fun DrawScope.drawBus(wheelDeg: Float, hasCargo: Boolean) {
    val w = size.width
    val h = size.height
    val yellow = Color(0xFFFFC72C)
    val yellowDark = Color(0xFFE59E0F)
    val dark = Color(0xFF2B3440)
    // Shadow on the road
    drawOval(Color(0x33000000), Offset(w * 0.05f, h * 0.88f), Size(w * 0.9f, h * 0.1f))
    // Body
    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFFFDA5C), yellow, yellowDark), h * 0.08f, h * 0.84f), Offset(w * 0.03f, h * 0.08f), Size(w * 0.94f, h * 0.74f), CornerRadius(h * 0.1f))
    // Black rub-rail stripes
    drawRect(dark, Offset(w * 0.03f, h * 0.46f), Size(w * 0.94f, h * 0.025f))
    drawRect(dark, Offset(w * 0.03f, h * 0.78f), Size(w * 0.94f, h * 0.025f))
    // Window row and windscreen
    var wx = w * 0.07f
    for (k in 0 until 5) {
        drawRoundRect(dark, Offset(wx, h * 0.14f), Size(w * 0.125f, h * 0.27f), CornerRadius(h * 0.03f))
        drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFC9ECFF), Color(0xFF6FBDF0)), h * 0.15f, h * 0.4f), Offset(wx + w * 0.008f, h * 0.15f), Size(w * 0.109f, h * 0.25f), CornerRadius(h * 0.025f))
        wx += w * 0.14f
    }
    drawRoundRect(dark, Offset(w * 0.78f, h * 0.14f), Size(w * 0.16f, h * 0.31f), CornerRadius(h * 0.04f))
    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFC9ECFF), Color(0xFF6FBDF0)), h * 0.15f, h * 0.44f), Offset(w * 0.788f, h * 0.15f), Size(w * 0.144f, h * 0.29f), CornerRadius(h * 0.035f))
    // Answer panel on the side
    val px = w * 0.28f
    val py = h * 0.5f
    val pw = w * 0.44f
    val ph = h * 0.3f
    drawRoundRect(dark, Offset(px - h * 0.02f, py - h * 0.02f), Size(pw + h * 0.04f, ph + h * 0.04f), CornerRadius(h * 0.06f))
    drawRoundRect(if (hasCargo) Color(0xFFFFFBEF) else Color(0xFFFFF1B8), Offset(px, py), Size(pw, ph), CornerRadius(h * 0.05f))
    // Lights and bumpers
    drawCircle(Color(0xFFFFF4B0), h * 0.04f, Offset(w * 0.955f, h * 0.6f))
    drawRoundRect(Color(0xFFE5484D), Offset(w * 0.05f, h * 0.05f), Size(w * 0.05f, h * 0.035f), CornerRadius(h * 0.015f))
    drawRoundRect(Color(0xFFE5484D), Offset(w * 0.9f, h * 0.05f), Size(w * 0.05f, h * 0.035f), CornerRadius(h * 0.015f))
    drawRoundRect(dark, Offset(w * 0.0f, h * 0.72f), Size(w * 0.07f, h * 0.06f), CornerRadius(h * 0.02f))
    drawRoundRect(dark, Offset(w * 0.93f, h * 0.72f), Size(w * 0.07f, h * 0.06f), CornerRadius(h * 0.02f))
    // Wheels
    for (cx in listOf(w * 0.22f, w * 0.76f)) {
        val c = Offset(cx, h * 0.82f)
        val r = h * 0.14f
        drawCircle(Color(0xFF1B2028), r, c)
        drawCircle(Color(0xFFB7BCC6), r * 0.55f, c)
        rotate(wheelDeg, c) {
            for (k in 0 until 4) rotate(k * 90f, c) { drawLine(Color(0xFF7B8499), c, Offset(c.x, c.y - r * 0.5f), r * 0.12f) }
        }
        drawCircle(Color(0xFF59607A), r * 0.16f, c)
    }
}

// ---------------------------------------------------------------- sky (parachute)

private fun DrawScope.drawSkyBackdrop(time: Float) {
    val w = size.width
    val h = size.height
    // sun, clouds and birds are sized from the width on a tall (upright) screen, so they do not balloon with the height
    val hu = if (h > w) w else h
    drawRect(Brush.verticalGradient(listOf(Color(0xFF66BDF5), Color(0xFFCDEBFF), Color(0xFFFFEFD2)), 0f, h))
    val sun = Offset(w * 0.14f, h * 0.2f)
    drawCircle(Brush.radialGradient(listOf(Color(0x77FFF3B0), Color.Transparent), sun, hu * 0.34f), hu * 0.34f, sun)
    drawCircle(Color(0xFFFFE27A), hu * 0.075f, sun)
    val span = w + hu * 0.9f
    fun cx(base: Float, speed: Float) = ((base * span + (time / 100f) * span * speed) % span) - hu * 0.45f
    cloud(cx(0.05f, 1f), h * 0.22f, hu * 0.075f)
    cloud(cx(0.4f, 0.7f), h * 0.12f, hu * 0.06f)
    cloud(cx(0.72f, 0.9f), h * 0.36f, hu * 0.07f)
    // Birds
    for (b in 0 until 3) {
        val bx = ((hash(b * 9) + time * 0.012f * (1 + b * 0.2f)) % 1.2f - 0.1f) * w
        val by = h * (0.16f + 0.08f * b) + sin(time * 2f + b) * h * 0.01f
        val flap = sin(time * 8f + b) * h * 0.012f
        drawPath(Path().apply {
            moveTo(bx - h * 0.025f, by + flap); quadraticBezierTo(bx - h * 0.01f, by - h * 0.012f, bx, by)
            quadraticBezierTo(bx + h * 0.01f, by - h * 0.012f, bx + h * 0.025f, by + flap)
        }, Color(0xFF3B4A6B), style = Stroke(h * 0.006f, cap = StrokeCap.Round))
    }
    // Land: three hill layers that each fill all the way to the bottom edge, with field furrows that
    // follow the contour, and houses and trees standing on the hill surface
    class Hill(val baseY: Float, val amp: Float, val waves: Float, val phase: Float, val color: Color, val furrow: Color)
    val hillsList = listOf(
        Hill(h * 0.74f, h * 0.2f, 1.2f, 0.6f, Color(0xFFA9E08F), Color(0x1A2E7D32)),
        Hill(h * 0.82f, h * 0.16f, 1.9f, 2.0f, Color(0xFF7BCB63), Color(0x242E7D32)),
        Hill(h * 0.92f, h * 0.1f, 2.6f, 3.3f, Color(0xFF58AD4E), Color(0x2E1B5E20))
    )
    fun hillY(hl: Hill, x: Float): Float {
        val u = x * (2f * PI.toFloat() * hl.waves / w)
        return hl.baseY - hl.amp * (0.5f + 0.35f * sin(u + hl.phase) + 0.15f * sin(u * 2.3f + hl.phase * 1.7f))
    }
    for ((idx, hl) in hillsList.withIndex()) {
        hills(h, hl.baseY, hl.amp, hl.waves, hl.phase, hl.color)
        // Furrows following the hill's contour
        for (k in 1..3) {
            val path = Path()
            var x = 0f
            while (x <= w + 8f) {
                val y = hillY(hl, x) + k * h * (0.035f - idx * 0.006f)
                if (x == 0f) path.moveTo(x, y) else path.lineTo(x, y)
                x += 8f
            }
            drawPath(path, hl.furrow, style = Stroke(h * 0.006f))
        }
        if (idx == 1) {
            // Houses on the middle hill
            for ((fx, col) in listOf(0.1f to Color(0xFFE5484D), 0.36f to Color(0xFFFFB23F), 0.66f to Color(0xFF7C6CF0), 0.9f to Color(0xFF2FA3E6))) {
                val hx = w * fx
                val hy = hillY(hl, hx) + h * 0.012f
                drawRect(col, Offset(hx - h * 0.03f, hy - h * 0.035f), Size(h * 0.06f, h * 0.035f))
                drawRect(Color(0x55FFFFFF), Offset(hx - h * 0.008f, hy - h * 0.022f), Size(h * 0.016f, h * 0.022f))
                drawPath(Path().apply { moveTo(hx - h * 0.04f, hy - h * 0.035f); lineTo(hx, hy - h * 0.075f); lineTo(hx + h * 0.04f, hy - h * 0.035f); close() }, Color(0xFF9B5A3A))
            }
        }
        if (idx == 2) {
            // Round trees on the near hill
            for ((tx, ts) in listOf(0.06f to 1f, 0.22f to 0.8f, 0.48f to 0.9f, 0.62f to 0.75f, 0.8f to 1.05f, 0.95f to 0.8f)) {
                val x0 = w * tx
                val y0 = hillY(hl, x0) + h * 0.01f
                val r = h * 0.04f * ts
                drawRect(Color(0xFF7A4B26), Offset(x0 - r * 0.12f, y0 - r * 1.1f), Size(r * 0.24f, r * 1.1f))
                drawCircle(Color(0xFF2E8B3E), r, Offset(x0, y0 - r * 1.55f))
                drawCircle(Color(0xFF4FB05A), r * 0.7f, Offset(x0 - r * 0.25f, y0 - r * 1.8f))
            }
        }
    }
}

private fun DrawScope.drawParachute(time: Float, hasCargo: Boolean) {
    val w = size.width
    val h = size.height
    // Canopy: the top half of an ellipse with a scalloped lower edge (six scallops, one per panel)
    val baseY = h * 0.5f
    val edgeX = List(7) { w * (0.96f - 0.92f * it / 6f) } // right to left
    val canopy = Path().apply {
        moveTo(w * 0.04f, baseY)
        arcTo(androidx.compose.ui.geometry.Rect(Offset(w * 0.04f, h * 0.02f), Size(w * 0.92f, h * 0.96f)), 180f, 180f, false)
        for (i in 0 until 6) {
            quadraticBezierTo((edgeX[i] + edgeX[i + 1]) / 2f, baseY - h * 0.055f, edgeX[i + 1], baseY)
        }
        close()
    }
    // Suspension lines from every seam down to the harness (drawn first, so the canopy overlaps them)
    val risersTop = Offset(w * 0.5f, h * 0.66f)
    val line = Color(0xFF6B7280)
    for (x in edgeX) drawLine(line, Offset(x, baseY), risersTop, h * 0.006f)
    drawLine(line, risersTop, Offset(w * 0.5f - h * 0.035f, h * 0.78f), h * 0.008f)
    drawLine(line, risersTop, Offset(w * 0.5f + h * 0.035f, h * 0.78f), h * 0.008f)
    // The kid hanging in the harness
    val kx = w * 0.5f
    val skin = Color(0xFFFFD2A6)
    drawRoundRect(Color(0xFF3B4A6B), Offset(kx - h * 0.034f, h * 0.9f), Size(h * 0.027f, h * 0.075f), CornerRadius(h * 0.012f))
    drawRoundRect(Color(0xFF3B4A6B), Offset(kx + h * 0.007f, h * 0.9f), Size(h * 0.027f, h * 0.075f), CornerRadius(h * 0.012f))
    drawRoundRect(Color(0xFFE5484D), Offset(kx - h * 0.04f, h * 0.96f), Size(h * 0.036f, h * 0.025f), CornerRadius(h * 0.01f))
    drawRoundRect(Color(0xFFE5484D), Offset(kx + h * 0.004f, h * 0.96f), Size(h * 0.036f, h * 0.025f), CornerRadius(h * 0.01f))
    drawRoundRect(Color(0xFF2FA3E6), Offset(kx - h * 0.045f, h * 0.8f), Size(h * 0.09f, h * 0.11f), CornerRadius(h * 0.03f))
    drawLine(skin, Offset(kx - h * 0.04f, h * 0.82f), Offset(kx - h * 0.07f, h * 0.68f), h * 0.022f, StrokeCap.Round)
    drawLine(skin, Offset(kx + h * 0.04f, h * 0.82f), Offset(kx + h * 0.07f, h * 0.68f), h * 0.022f, StrokeCap.Round)
    drawCircle(skin, h * 0.052f, Offset(kx, h * 0.755f))
    drawArc(Color(0xFFFFC72C), 180f, 180f, true, Offset(kx - h * 0.058f, h * 0.693f), Size(h * 0.116f, h * 0.1f)) // helmet
    drawCircle(Color(0xFF1B2B4B), h * 0.006f, Offset(kx - h * 0.02f, h * 0.762f))
    drawCircle(Color(0xFF1B2B4B), h * 0.006f, Offset(kx + h * 0.02f, h * 0.762f))
    drawArc(Color(0xFFB8454A), 20f, 140f, false, Offset(kx - h * 0.018f, h * 0.762f), Size(h * 0.036f, h * 0.022f), style = Stroke(h * 0.005f, cap = StrokeCap.Round))
    // Panels: alternating red and white wedges meeting at the top, shaded round the dome
    drawPath(canopy, Color.White)
    clipPath(canopy) {
        for (i in 0 until 6 step 2) {
            val l = edgeX[i + 1]
            val r = edgeX[i]
            drawPath(Path().apply {
                moveTo(w * 0.5f, -h * 0.08f); lineTo(l - (w * 0.5f - l) * 0.15f, baseY + h * 0.05f); lineTo(r + (r - w * 0.5f) * 0.15f, baseY + h * 0.05f); close()
            }, Color(0xFFE5484D))
        }
        for (i in 1 until 6) {
            drawLine(Color(0x33000000), Offset(w * 0.5f, h * 0.0f), Offset(edgeX[i] + (edgeX[i] - w * 0.5f) * 0.12f, baseY + h * 0.05f), h * 0.004f)
        }
        drawRect(Brush.horizontalGradient(listOf(Color(0x40000000), Color.Transparent, Color(0x33FFFFFF)), w * 0.04f, w * 0.96f), Offset.Zero, size)
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color(0x33000000)), baseY - h * 0.15f, baseY), Offset(0f, baseY - h * 0.15f), Size(w, h * 0.2f))
    }
    drawPath(canopy, Color(0x55000000), style = Stroke(h * 0.006f))
    // Answer banner across the canopy
    val px = w * 0.22f
    val py = h * 0.17f
    val pw = w * 0.56f
    val ph = h * 0.26f
    drawRoundRect(Color(0xFFE9B949), Offset(px - h * 0.014f, py - h * 0.014f), Size(pw + h * 0.028f, ph + h * 0.028f), CornerRadius(h * 0.05f))
    drawRoundRect(if (hasCargo) Color(0xFFFFFBEF) else Color(0xE6FFFFFF), Offset(px, py), Size(pw, ph), CornerRadius(h * 0.04f))
}

// ---------------------------------------------------------------- harbour (sailboat)

private fun DrawScope.drawHarborBackdrop(time: Float) {
    val w = size.width
    val h = size.height
    // sun, clouds and birds are sized from the width on a tall (upright) screen, so they do not balloon with the height
    val hu = if (h > w) w else h
    val horizon = h * 0.52f
    drawRect(Brush.verticalGradient(listOf(Color(0xFF5BB8F0), Color(0xFFD8F0FF)), 0f, horizon), size = Size(w, horizon + 2f))
    val sun = Offset(w * 0.84f, h * 0.24f)
    drawCircle(Brush.radialGradient(listOf(Color(0x77FFF3B0), Color.Transparent), sun, hu * 0.32f), hu * 0.32f, sun)
    drawCircle(Color(0xFFFFE27A), hu * 0.08f, sun)
    val span = w + hu * 0.8f
    fun cx(base: Float, speed: Float) = ((base * span + (time / 100f) * span * speed) % span) - hu * 0.4f
    cloud(cx(0.08f, 1f), h * 0.2f, hu * 0.07f)
    cloud(cx(0.5f, 0.8f), h * 0.1f, hu * 0.055f)
    // Far shore with a lighthouse
    hills(horizon, horizon, h * 0.1f, 1.6f, 0.9f, Color(0xFF8FC9A6))
    val lx = w * 0.1f
    drawRect(Color(0xFFFFFFFF), Offset(lx, horizon - h * 0.2f), Size(h * 0.05f, h * 0.2f))
    for (k in 0 until 3) drawRect(Color(0xFFE5484D), Offset(lx, horizon - h * 0.19f + h * 0.065f * k), Size(h * 0.05f, h * 0.025f))
    drawRect(Color(0xFF3B4A6B), Offset(lx - h * 0.008f, horizon - h * 0.23f), Size(h * 0.066f, h * 0.03f))
    drawCircle(Color(0xFFFFE27A), h * 0.012f, Offset(lx + h * 0.025f, horizon - h * 0.215f))
    // Sea with sparkling waves
    drawRect(Brush.verticalGradient(listOf(Color(0xFF3FB5E9), Color(0xFF1F7DC4), Color(0xFF0E4F96)), horizon, h), Offset(0f, horizon), Size(w, h - horizon))
    for (band in 0 until 5) {
        val y = horizon + h * (0.06f + 0.095f * band)
        val amp = h * (0.008f + 0.004f * band)
        val path = Path().apply {
            moveTo(0f, y)
            var x = 0f
            while (x <= w + 8f) {
                lineTo(x, y + sin(x / w * 2f * PI.toFloat() * (3f + band) + time * (1.2f + band * 0.2f)) * amp)
                x += 8f
            }
        }
        drawPath(path, Color.White.copy(alpha = 0.3f - band * 0.04f), style = Stroke(h * 0.006f, cap = StrokeCap.Round))
    }
    // Seagulls
    for (b in 0 until 2) {
        val bx = ((hash(b * 5 + 3) + time * 0.015f * (1 + b * 0.3f)) % 1.2f - 0.1f) * w
        val by = h * (0.14f + 0.1f * b) + sin(time * 2f + b) * h * 0.01f
        val flap = sin(time * 7f + b) * h * 0.012f
        drawPath(Path().apply {
            moveTo(bx - h * 0.03f, by + flap); quadraticBezierTo(bx - h * 0.012f, by - h * 0.014f, bx, by)
            quadraticBezierTo(bx + h * 0.012f, by - h * 0.014f, bx + h * 0.03f, by + flap)
        }, Color.White, style = Stroke(h * 0.007f, cap = StrokeCap.Round))
    }
}

private fun DrawScope.drawBoat(time: Float, hasCargo: Boolean) {
    val w = size.width
    val h = size.height
    val sway = sin(time * 2f) * 1.2f
    rotate(sway, Offset(w * 0.5f, h * 0.9f)) {
        val hullTop = h * 0.78f
        // Mast and flag
        drawLine(Color(0xFF6E4524), Offset(w * 0.5f, h * 0.02f), Offset(w * 0.5f, hullTop), h * 0.018f, StrokeCap.Round)
        drawPath(Path().apply { moveTo(w * 0.5f, h * 0.02f); lineTo(w * 0.62f + sin(time * 5f) * h * 0.01f, h * 0.06f); lineTo(w * 0.5f, h * 0.1f); close() }, Color(0xFFE5484D))
        // Main sail with the answer plaque, jib sail in front
        drawPath(Path().apply { moveTo(w * 0.53f, h * 0.1f); quadraticBezierTo(w * 0.86f, h * 0.4f, w * 0.88f, hullTop - h * 0.03f); lineTo(w * 0.53f, hullTop - h * 0.03f); close() },
            Brush.horizontalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFEAF3FB)), w * 0.53f, w * 0.88f))
        drawPath(Path().apply { moveTo(w * 0.47f, h * 0.16f); quadraticBezierTo(w * 0.2f, h * 0.45f, w * 0.12f, hullTop - h * 0.03f); lineTo(w * 0.47f, hullTop - h * 0.03f); close() },
            Brush.horizontalGradient(listOf(Color(0xFFFFE6A8), Color(0xFFFFFFFF)), w * 0.12f, w * 0.47f))
        val px = w * 0.31f
        val py = h * 0.3f
        val pw = w * 0.38f
        val ph = h * 0.27f
        drawRoundRect(Color(0xFFE9B949), Offset(px - h * 0.015f, py - h * 0.015f), Size(pw + h * 0.03f, ph + h * 0.03f), CornerRadius(h * 0.05f))
        drawRoundRect(if (hasCargo) Color(0xFFFFFBEF) else Color(0xCCFFFFFF), Offset(px, py), Size(pw, ph), CornerRadius(h * 0.04f))
        // Hull
        drawPath(Path().apply {
            moveTo(w * 0.04f, hullTop); lineTo(w * 0.96f, hullTop)
            quadraticBezierTo(w * 0.88f, h * 0.97f, w * 0.7f, h * 0.97f); lineTo(w * 0.28f, h * 0.97f)
            quadraticBezierTo(w * 0.12f, h * 0.97f, w * 0.04f, hullTop); close()
        }, Brush.verticalGradient(listOf(Color(0xFFFF6B5E), Color(0xFFC93A33)), hullTop, h * 0.97f))
        drawRect(Color(0xFFFFFFFF), Offset(w * 0.05f, hullTop + h * 0.045f), Size(w * 0.9f, h * 0.025f))
        for (k in 0 until 3) drawCircle(Color(0xFFFFFBEF), h * 0.022f, Offset(w * (0.3f + 0.2f * k), hullTop + h * 0.12f))
    }
    // Foam where the hull meets the water
    drawOval(Color(0x66FFFFFF), Offset(w * 0.0f, h * 0.93f), Size(w * 1.0f, h * 0.07f))
}
