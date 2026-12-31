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
import androidx.compose.ui.graphics.ImageBitmap
import com.example.myapplication.R
import androidx.compose.ui.res.imageResource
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
import kotlin.math.min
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
    val vehicles = rememberVehicleArt()
    val seaFish = rememberSeaFish()
    BoxWithConstraints(modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight
        val world = when (theme) {
            PlayTheme.ROCKET -> SceneArt.SPACE
            PlayTheme.BUS -> SceneArt.ROAD
            PlayTheme.PARACHUTE -> SceneArt.SKY
            PlayTheme.BOAT -> SceneArt.HARBOR
            else -> SceneArt.SEA
        }
        SceneBackdrop(world, Modifier.fillMaxSize()) {
            when (theme) {
                PlayTheme.ROCKET -> drawSpaceLife(time)
                PlayTheme.BUS -> drawRoadLife(time)
                PlayTheme.PARACHUTE -> drawSkyLife(time)
                PlayTheme.BOAT -> drawHarborLife(time)
                else -> drawSeaLife(time, seaFish)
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
                    PlayTheme.ROCKET -> drawRocket(time, moving, cargo != null, vehicles.rocket)
                    PlayTheme.BUS -> drawBus(xFraction * 900f, cargo != null, vehicles.bus, vehicles.wheel)
                    PlayTheme.PARACHUTE -> drawParachute(cargo != null, vehicles.parachute)
                    PlayTheme.BOAT -> drawBoat(time, cargo != null, vehicles.boat)
                    else -> drawSubmarine(time, cargo != null, vehicles.sub)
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

private fun DrawScope.drawSpaceLife(time: Float) {
    val w = size.width
    val h = size.height
    // a few stars that twinkle over the painted sky
    for (i in 0 until 24) {
        val x = hash(i * 3 + 1) * w
        val y = hash(i * 5 + 2) * h * 0.6f
        val r = (0.8f + hash(i * 7 + 3) * 1.6f) * min(w, h) / 320f
        val a = 0.15f + 0.85f * (0.5f + 0.5f * sin(time * (1f + hash(i) * 2f) + i))
        drawCircle(Color.White.copy(alpha = a), r, Offset(x, y))
    }
}

private fun DrawScope.drawRocket(time: Float, moving: Float, hasCargo: Boolean, art: ImageBitmap) {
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
    sprite(art)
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

/** The far-off fish: body and tail pictures. */
@Composable
private fun rememberSeaFish(): List<Pair<ImageBitmap, ImageBitmap>> = listOf(
    ImageBitmap.imageResource(R.drawable.scene_veh_fish_orange) to ImageBitmap.imageResource(R.drawable.scene_veh_tail_orange),
    ImageBitmap.imageResource(R.drawable.scene_veh_fish_pink) to ImageBitmap.imageResource(R.drawable.scene_veh_tail_pink)
)

private fun DrawScope.drawSeaLife(time: Float, fish: List<Pair<ImageBitmap, ImageBitmap>>) {
    val w = size.width
    val h = size.height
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
        // the same 3D fish as the word fish, smaller and without a word
        val (body, tail) = fish[f % fish.size]
        val fw = fs * 2.5f
        val fh = fw * 0.55f
        val left = fx - fw / 2
        val top = fy - fh / 2
        rotate(sin(time * 9f + f) * 9f, Offset(left + fw * 0.22f, fy)) { sprite(tail, left, top, fw, fh) }
        sprite(body, left, top, fw, fh)
    }
}

private fun DrawScope.drawSubmarine(time: Float, hasCargo: Boolean, art: ImageBitmap) {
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
    rotate(time * 540f, prop) {
        for (k in 0 until 5) {
            rotate(k * 72f, prop) {
                drawOval(Color(0xFF7B8499), Offset(prop.x - h * 0.022f, prop.y - h * 0.13f), Size(h * 0.044f, h * 0.12f))
            }
        }
    }
    drawCircle(steel, h * 0.035f, prop)
    sprite(art)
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


/** The underwater world on its own, for games that draw their own creatures on it. */
@Composable
fun PlaySeaBackdrop(modifier: Modifier = Modifier) {
    val time by rememberSceneTime()
    val seaFish = rememberSeaFish()
    SceneBackdrop(SceneArt.SEA, modifier.fillMaxSize()) { drawSeaLife(time, seaFish) }
}


// ---------------------------------------------------------------- road (school bus)

private fun DrawScope.drawRoadLife(time: Float) {
    val w = size.width
    val h = size.height
    val hu = if (h > w) w else h
    val span = w + hu * 0.8f
    fun cx(base: Float) = ((base * span + (time / 100f) * span) % span) - hu * 0.4f
    cloud(cx(0.1f), h * 0.16f, hu * 0.07f)
    cloud(cx(0.55f), h * 0.08f, hu * 0.055f)
}

private fun DrawScope.drawBus(wheelDeg: Float, hasCargo: Boolean, art: ImageBitmap, wheel: ImageBitmap) {
    val w = size.width
    val h = size.height
    val yellow = Color(0xFFFFC72C)
    val yellowDark = Color(0xFFE59E0F)
    val dark = Color(0xFF2B3440)
    // Shadow on the road
    drawOval(Color(0x33000000), Offset(w * 0.05f, h * 0.88f), Size(w * 0.9f, h * 0.1f))
    sprite(art)
    // Answer panel on the side
    val px = w * 0.28f
    val py = h * 0.5f
    val pw = w * 0.44f
    val ph = h * 0.3f
    drawRoundRect(dark, Offset(px - h * 0.02f, py - h * 0.02f), Size(pw + h * 0.04f, ph + h * 0.04f), CornerRadius(h * 0.06f))
    drawRoundRect(if (hasCargo) Color(0xFFFFFBEF) else Color(0xFFFFF1B8), Offset(px, py), Size(pw, ph), CornerRadius(h * 0.05f))
    // Wheels
    for (cx in listOf(w * 0.22f, w * 0.76f)) spinning(wheel, Offset(cx, h * 0.82f), h * 0.14f, wheelDeg)
}

// ---------------------------------------------------------------- sky (parachute)

private fun DrawScope.drawSkyLife(time: Float) {
    val w = size.width
    val h = size.height
    val hu = if (h > w) w else h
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
}

private fun DrawScope.drawParachute(hasCargo: Boolean, art: ImageBitmap) {
    val w = size.width
    val h = size.height
    sprite(art)
    // Answer banner across the canopy
    val px = w * 0.22f
    val py = h * 0.17f
    val pw = w * 0.56f
    val ph = h * 0.26f
    drawRoundRect(Color(0xFFE9B949), Offset(px - h * 0.014f, py - h * 0.014f), Size(pw + h * 0.028f, ph + h * 0.028f), CornerRadius(h * 0.05f))
    drawRoundRect(if (hasCargo) Color(0xFFFFFBEF) else Color(0xE6FFFFFF), Offset(px, py), Size(pw, ph), CornerRadius(h * 0.04f))
}

// ---------------------------------------------------------------- harbour (sailboat)

private fun DrawScope.drawHarborLife(time: Float) {
    val w = size.width
    val h = size.height
    val hu = if (h > w) w else h
    val span = w + hu * 0.8f
    fun cx(base: Float, speed: Float) = ((base * span + (time / 100f) * span * speed) % span) - hu * 0.4f
    cloud(cx(0.08f, 1f), h * 0.18f, hu * 0.07f)
    cloud(cx(0.5f, 0.8f), h * 0.09f, hu * 0.055f)
    for (b in 0 until 2) {
        val bx = ((hash(b * 5 + 3) + time * 0.015f * (1 + b * 0.3f)) % 1.2f - 0.1f) * w
        val by = h * (0.14f + 0.1f * b) + sin(time * 2f + b) * h * 0.01f
        val flap = sin(time * 7f + b) * h * 0.012f
        drawPath(Path().apply {
            moveTo(bx - h * 0.03f, by + flap); quadraticBezierTo(bx - h * 0.012f, by - h * 0.014f, bx, by)
            quadraticBezierTo(bx + h * 0.012f, by - h * 0.014f, bx + h * 0.03f, by + flap)
        }, Color(0xFF51607F), style = Stroke(h * 0.007f, cap = StrokeCap.Round))
    }
}

private fun DrawScope.drawBoat(time: Float, hasCargo: Boolean, art: ImageBitmap) {
    val w = size.width
    val h = size.height
    val sway = sin(time * 2f) * 1.2f
    rotate(sway, Offset(w * 0.5f, h * 0.9f)) {
        val hullTop = h * 0.78f
        // Flag, then the boat in front of it
        drawPath(Path().apply { moveTo(w * 0.5f, h * 0.02f); lineTo(w * 0.62f + sin(time * 5f) * h * 0.01f, h * 0.06f); lineTo(w * 0.5f, h * 0.1f); close() }, Color(0xFFE5484D))
        sprite(art)
        val px = w * 0.31f
        val py = h * 0.3f
        val pw = w * 0.38f
        val ph = h * 0.27f
        drawRoundRect(Color(0xFFE9B949), Offset(px - h * 0.015f, py - h * 0.015f), Size(pw + h * 0.03f, ph + h * 0.03f), CornerRadius(h * 0.05f))
        drawRoundRect(if (hasCargo) Color(0xFFFFFBEF) else Color(0xCCFFFFFF), Offset(px, py), Size(pw, ph), CornerRadius(h * 0.04f))
    }
    // Foam where the hull meets the water
    drawOval(Color(0x66FFFFFF), Offset(w * 0.0f, h * 0.93f), Size(w * 1.0f, h * 0.07f))
}
