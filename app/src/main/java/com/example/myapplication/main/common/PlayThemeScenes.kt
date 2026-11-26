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

enum class PlayTheme { TRAIN, ROCKET, SUBMARINE }

/** Where the vehicle rests, as a fraction of the screen width. */
fun PlayTheme.restCenter(): Float = if (this == PlayTheme.TRAIN) PLAY_TRAIN_REST_CENTER else 0.5f

/** Dispatches to the scene for [theme]. [scale] shrinks the vehicle when a game needs room above it. */
@Composable
fun PlayThemeScene(
    theme: PlayTheme,
    xFraction: Float,
    cargo: String?,
    cargoPop: Float,
    shake: Float,
    modifier: Modifier = Modifier,
    scale: Float = 1f
) {
    when (theme) {
        PlayTheme.TRAIN -> PlayTrainScene(xFraction, cargo, cargoPop, shake, modifier, scale)
        PlayTheme.ROCKET -> VehicleScene(PlayTheme.ROCKET, xFraction, cargo, cargoPop, shake, modifier, scale)
        PlayTheme.SUBMARINE -> VehicleScene(PlayTheme.SUBMARINE, xFraction, cargo, cargoPop, shake, modifier, scale)
    }
}

/** Seconds since the scene appeared, for twinkling stars, bubbles, flames and propellers. */
@Composable
internal fun rememberSceneTime(): State<Float> {
    val t = rememberInfiniteTransition(label = "sceneTime")
    return t.animateFloat(0f, 100_000f, infiniteRepeatable(tween(100_000_000, easing = LinearEasing)), label = "sceneSeconds")
}

internal fun hash(i: Int): Float = (((i * 7919 + 13) * 104729) and 0xFFFF) / 65535f

// Plaque (where the answer shows) as fractions of the vehicle box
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
            if (theme == PlayTheme.ROCKET) drawSpaceBackdrop(time) else drawSeaBackdrop(time)
        }

        val vw = w * 0.5f * scale
        val vh = h * 0.34f * scale
        val shakeDp = (sin(shake * PI * 7).toFloat() * (1f - shake) * 8f).dp
        // Rockets buzz while flying, submarines drift up and down
        val moving = minOf(1f, abs(xFraction) * 4f)
        val bob = if (theme == PlayTheme.ROCKET) (sin(time * 60f) * 1.2f * moving).dp else (sin(time * 1.6f) * 5f).dp
        // A smaller vehicle sits lower, leaving room above it for a question card
        val centerY = (if (theme == PlayTheme.ROCKET) 0.52f else 0.5f) + (1f - scale) * 0.25f
        Box(
            Modifier
                .offset(x = w * 0.5f - vw / 2 + w * xFraction + shakeDp, y = h * centerY - vh / 2 + bob)
                .size(vw, vh)
        ) {
            Canvas(Modifier.fillMaxSize()) {
                if (theme == PlayTheme.ROCKET) drawRocket(time, moving, cargo != null)
                else drawSubmarine(time, cargo != null)
            }
            if (cargo != null) {
                Box(
                    Modifier
                        .align(Alignment.TopStart)
                        .offset(x = vw * PLAQUE_X, y = vh * (PLAQUE_Y + if (theme == PlayTheme.SUBMARINE) 0.05f else 0f))
                        .size(vw * PLAQUE_W, vh * PLAQUE_H)
                        .graphicsLayer {
                            scaleX = cargoPop
                            scaleY = cargoPop
                            alpha = cargoPop.coerceIn(0f, 1f)
                            transformOrigin = TransformOrigin(0.5f, 0.5f)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val lenF = if (cargo.length <= 2) 1f else (2.4f / cargo.length).coerceAtLeast(0.3f)
                    Text(
                        text = cargo,
                        style = TextStyle(fontSize = (vh.value * PLAQUE_H * 0.8f * lenF).sp, color = PlayPalette.Ink).baloo(),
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
        val fy = h * (0.2f + f * 0.17f)
        val fs = h * (0.035f + 0.01f * f)
        val col = if (f % 2 == 0) Color(0xFFFF9F43) else Color(0xFFFF6F91)
        drawOval(col, Offset(fx - fs, fy - fs * 0.55f), Size(fs * 2f, fs * 1.1f))
        drawPath(Path().apply { moveTo(fx - fs * 0.9f, fy); lineTo(fx - fs * 1.7f, fy - fs * 0.6f); lineTo(fx - fs * 1.7f, fy + fs * 0.6f); close() }, col)
        drawCircle(Color.White, fs * 0.17f, Offset(fx + fs * 0.55f, fy - fs * 0.12f))
        drawCircle(Color(0xFF1B2B4B), fs * 0.08f, Offset(fx + fs * 0.6f, fy - fs * 0.12f))
    }
    // Sandy seabed with seaweed and coral
    val sand = Path().apply {
        moveTo(0f, h)
        lineTo(0f, h * 0.9f)
        var x = 0f
        while (x <= w + 8f) {
            lineTo(x, h * 0.89f + sin(x / w * 2f * PI.toFloat() * 1.4f) * h * 0.015f)
            x += 8f
        }
        lineTo(w, h)
        close()
    }
    drawPath(sand, Brush.verticalGradient(listOf(Color(0xFFF2D49B), Color(0xFFD9B070)), h * 0.88f, h))
    for (i in 0 until 7) {
        val bx = w * (0.04f + 0.15f * i + hash(i) * 0.04f)
        val sway = sin(time * 1.2f + i) * h * 0.02f
        val top = h * (0.7f + hash(i * 3) * 0.06f)
        val weed = Path().apply {
            moveTo(bx, h * 0.92f)
            cubicTo(bx - h * 0.03f + sway, h * 0.85f, bx + h * 0.03f + sway, h * 0.78f, bx + sway * 1.5f, top)
        }
        drawPath(weed, Color(0xFF2FAE5A), style = Stroke(h * 0.018f, cap = StrokeCap.Round))
    }
    for ((cx, col) in listOf(0.12f to Color(0xFFFF6F91), 0.52f to Color(0xFFFF9F43), 0.86f to Color(0xFFB57BFF))) {
        val bx = w * cx
        val by = h * 0.93f
        for (a in listOf(-0.5f, 0f, 0.5f)) {
            val ex = bx + sin(a) * h * 0.07f
            val ey = by - cos(a) * h * 0.09f
            drawLine(col, Offset(bx, by), Offset(ex, ey), h * 0.02f, StrokeCap.Round)
            drawCircle(col, h * 0.016f, Offset(ex, ey))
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
    val py = h * PLAQUE_Y + h * 0.05f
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
