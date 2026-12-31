package com.example.myapplication.main.age_group.phonics.sound_groups

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.myapplication.R
import com.example.myapplication.main.common.rememberSceneTime
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

// What moves in each world, drawn over the still 3D scenery: fish swim, balloons rise, boats bob.
// Same as iOS SoundLife.swift.

/** The pictures the movers use; any that is not ready yet is simply not drawn. */
private class LifeArt(
    val cloud: ImageBitmap?, val rocket: ImageBitmap?, val boat: ImageBitmap?, val parachute: ImageBitmap?,
    val barrel: ImageBitmap?, val loco: ImageBitmap?, val wagon: ImageBitmap?, val spoke: ImageBitmap?,
    val balloons: List<ImageBitmap?>, val fish: List<ImageBitmap?>, val tails: List<ImageBitmap?>
)

@Composable
private fun rememberLifeArt(art: SoundArt): LifeArt {
    @Composable fun pick(needed: Boolean, res: Int) = if (needed) rememberPicture(res) else null
    val sea = art == SoundArt.SEA
    val train = art == SoundArt.STATION
    val balloons = art == SoundArt.PARTY || art == SoundArt.SKY || art == SoundArt.CANDY
    val water = art == SoundArt.HARBOR || art == SoundArt.PIRATES
    return LifeArt(
        cloud = rememberPicture(R.drawable.scene_cloud),
        rocket = pick(art == SoundArt.SPACE, R.drawable.scene_veh_rocket),
        boat = pick(water, R.drawable.scene_veh_boat),
        parachute = pick(art == SoundArt.SKY, R.drawable.scene_veh_parachute),
        barrel = pick(art == SoundArt.PIRATES, R.drawable.scene_veh_barrel),
        loco = pick(train, R.drawable.scene_veh_loco),
        wagon = pick(train, R.drawable.scene_veh_wagon),
        spoke = pick(train, R.drawable.scene_veh_spoke),
        balloons = listOf(
            pick(balloons, R.drawable.scene_veh_balloon0), pick(balloons, R.drawable.scene_veh_balloon1),
            pick(balloons, R.drawable.scene_veh_balloon2), pick(balloons, R.drawable.scene_veh_balloon3),
            pick(balloons, R.drawable.scene_veh_balloon4), pick(balloons, R.drawable.scene_veh_balloon5)
        ),
        fish = listOf(
            pick(sea, R.drawable.scene_veh_fish_orange), pick(sea, R.drawable.scene_veh_fish_pink),
            pick(sea, R.drawable.scene_veh_fish_green), pick(sea, R.drawable.scene_veh_fish_violet)
        ),
        tails = listOf(
            pick(sea, R.drawable.scene_veh_tail_orange), pick(sea, R.drawable.scene_veh_tail_pink),
            pick(sea, R.drawable.scene_veh_tail_green), pick(sea, R.drawable.scene_veh_tail_violet)
        )
    )
}

/** Behind the scenery (sky things) or in front of it. */
internal enum class LifeLayer { SKY, FRONT }

/**
 * One living layer of a theme. [banner] is the short strip on the home board; otherwise it is a whole page.
 * [strength] fades it where it sits behind a page that is mostly text.
 */
@Composable
internal fun SoundLife(art: SoundArt, layer: LifeLayer, modifier: Modifier = Modifier, banner: Boolean = false, strength: Float = 1f) {
    val pictures = rememberLifeArt(art)
    val time by rememberSceneTime()
    Canvas(modifier.clipToBounds().alpha(strength)) {
        Stage(this, pictures, time, banner).draw(art, layer)
    }
}

/** A steady scatter: the same [i] always lands in the same place, and neighbours do not line up. */
private fun hash(i: Int): Float {
    val v = sin(i * 12.9898f) * 43758.547f
    return v - floor(v)
}

/** Places things either in the sky (fractions of the whole canvas) or on the rendered scenery strip. */
private class Stage(val scope: DrawScope, val art: LifeArt, val t: Float, val banner: Boolean) {
    val w = scope.size.width
    val h = scope.size.height
    private val upright = if (banner) w / h < 4f else w < h
    /** Height the scenery strip has on this canvas. */
    private val stripH = if (banner) (if (upright) h * 420f / 390f else h) else (if (upright) w * 420f / 1080f else w * 300f / 2160f)
    /** One pixel of the strip the scenery was rendered at. */
    private val u = stripH / 420f
    /** One unit for things up in the sky. */
    private val s = if (banner) h / 390f else minOf(w, h) / 1080f

    /** The canvas height of a point [fy] of the way down the scenery strip. */
    private fun ground(fy: Float) = h - stripH * (1f - fy)

    private fun loop(speed: Float, phase: Float) = ((t * speed + phase) % 1f + 1f) % 1f
    private fun wave(speed: Float, phase: Float = 0f) = sin(t * speed + phase)

    private fun picture(
        image: ImageBitmap?, cx: Float, cy: Float, height: Float, degrees: Float = 0f, mirrored: Boolean = false, alpha: Float = 1f
    ) {
        image ?: return
        val width = height * image.width / image.height
        scope.translate(cx - width / 2, cy - height / 2) {
            rotate(degrees, Offset(width / 2, height / 2)) {
                scale(if (mirrored) -1f else 1f, 1f, Offset(width / 2, height / 2)) {
                    drawImage(image, IntOffset.Zero, IntSize(image.width, image.height), IntOffset.Zero, IntSize(width.toInt(), height.toInt()), alpha = alpha)
                }
            }
        }
    }

    // ── movers ──────────────────────────────────────────────────────────────

    private fun clouds(count: Int, height: Float = 120f, alpha: Float = 0.95f) {
        repeat(count) { i ->
            val size = height * s * (0.75f + hash(i + 3) * 0.5f)
            val span = w + size * 3
            val x = loop(0.008f + 0.004f * hash(i), i / count.toFloat() + hash(i + 9) * 0.2f) * span - size * 1.5f
            val y = h * (if (banner) 0.18f + 0.22f * hash(i + 5) else 0.09f + 0.16f * hash(i + 5))
            picture(art.cloud, x, y, size, alpha = alpha)
        }
    }

    /** A few balloons, each in its own lane and at its own height: one speed, so they never bunch up. */
    private fun balloons(count: Int) {
        repeat(count) { i ->
            val size = (if (banner) 110f * u else 190f * s) * (0.8f + hash(i + 2) * 0.35f)
            val rise = loop(0.04f, 0.25f + i / count.toFloat())
            val x = floatArrayOf(0.09f, 0.91f, 0.2f)[i % 3] * w + wave(0.9f, i.toFloat()) * size * 0.14f
            val y = h + size - rise * (h + size * 2.2f)
            val tilt = wave(1.1f, i * 2f) * 5f
            picture(art.balloons[i % art.balloons.size], x, y, size, tilt)
            val string = Path().apply {
                moveTo(x, y + size * 0.5f)
                cubicTo(x + size * 0.14f, y + size * 0.7f, x - size * 0.14f, y + size * 0.9f, x + wave(2f, i.toFloat()) * size * 0.08f, y + size * 1.1f)
            }
            scope.drawPath(string, Color(0xAA7A6A5A), style = Stroke(size * 0.018f, cap = StrokeCap.Round))
        }
    }

    private fun swimmer(i: Int, height: Float, y: Float, speed: Float, leftward: Boolean) {
        val body = art.fish[i % art.fish.size] ?: return
        val tail = art.tails[i % art.tails.size] ?: return
        val width = height * body.width / body.height
        val across = loop(speed, hash(i + 11))
        val x = (if (leftward) 1f - across else across) * (w + width * 2) - width
        val bob = wave(1.6f, i * 1.7f) * height * 0.18f
        scope.translate(x - width / 2, y + bob - height / 2) {
            scale(if (leftward) -1f else 1f, 1f, Offset(width / 2, height / 2)) {
                rotate(wave(8f, i.toFloat()) * 10f, Offset(width * 0.22f, height * 0.5f)) {
                    drawImage(tail, IntOffset.Zero, IntSize(tail.width, tail.height), IntOffset.Zero, IntSize(width.toInt(), height.toInt()))
                }
                drawImage(body, IntOffset.Zero, IntSize(body.width, body.height), IntOffset.Zero, IntSize(width.toInt(), height.toInt()))
            }
        }
    }

    private fun bubbles(count: Int) {
        repeat(count) { i ->
            val r = (5f + 13f * hash(i + 1)) * (if (banner) u else s * 1.3f)
            val x = hash(i + 21) * w + wave(1.4f, i.toFloat()) * r
            val y = h + r - loop(0.04f + 0.05f * hash(i + 2), hash(i + 33)) * (h + r * 2)
            scope.drawCircle(Color.White.copy(alpha = 0.22f), r, Offset(x, y))
            scope.drawCircle(Color.White.copy(alpha = 0.75f), r, Offset(x, y), style = Stroke(r * 0.14f))
            scope.drawCircle(Color.White.copy(alpha = 0.9f), r * 0.2f, Offset(x - r * 0.35f, y - r * 0.35f))
        }
    }

    private fun butterflies(count: Int) {
        val colors = listOf(Color(0xFFFF8A3D), Color(0xFFFF5C93), Color(0xFFFFD23F), Color(0xFF8A6CF0), Color(0xFF3FA9F5))
        repeat(count) { i ->
            val size = (if (banner) 30f * u else 40f * s) * (0.8f + hash(i + 6) * 0.4f)
            val across = loop(0.018f + 0.012f * hash(i + 1), i / count.toFloat())
            val x = (if (i % 2 == 0) across else 1f - across) * (w + size * 4) - size * 2
            val base = if (banner) ground(0.45f + 0.3f * hash(i + 8)) else h * (if (i % 2 == 0) 0.62f + 0.3f * hash(i + 8) else 0.1f + 0.2f * hash(i + 8))
            val y = base + wave(2.3f, i * 2.1f) * size * 0.9f + wave(5f, i.toFloat()) * size * 0.2f
            val open = 0.25f + 0.75f * abs(wave(9f, i * 1.3f))
            val color = colors[i % colors.size]
            listOf(-1f, 1f).forEach { side ->
                val wide = size * 0.62f * open
                scope.drawOval(color, Offset(if (side < 0) x - wide else x, y - size * 0.55f), Size(wide, size * 0.62f))
                scope.drawOval(color.copy(alpha = 0.85f), Offset(if (side < 0) x - wide * 0.75f else x, y), Size(wide * 0.75f, size * 0.45f))
                scope.drawCircle(Color.White.copy(alpha = 0.7f), wide * 0.14f, Offset(x + side * wide * 0.55f, y - size * 0.26f))
            }
            scope.drawLine(Color(0xFF4A3A2A), Offset(x, y - size * 0.4f), Offset(x, y + size * 0.35f), size * 0.12f, StrokeCap.Round)
        }
    }

    private fun birds(count: Int, color: Color) {
        repeat(count) { i ->
            val size = (if (banner) 34f * u else 46f * s) * (0.7f + hash(i + 4) * 0.5f)
            val x = loop(0.022f + 0.01f * hash(i), i / count.toFloat() * 0.6f + hash(i + 12) * 0.3f) * (w + size * 6) - size * 3
            val y = h * (if (banner) 0.15f + 0.3f * hash(i + 2) else 0.08f + 0.18f * hash(i + 2)) + wave(1.2f, i.toFloat()) * size * 0.4f
            val flap = wave(6f, i * 1.9f) * size * 0.34f
            val path = Path().apply {
                moveTo(x - size, y - flap)
                quadraticTo(x - size * 0.45f, y - size * 0.5f, x, y)
                quadraticTo(x + size * 0.45f, y - size * 0.5f, x + size, y - flap)
            }
            scope.drawPath(path, color, style = Stroke(size * 0.14f, cap = StrokeCap.Round))
        }
    }

    private fun snow(count: Int) {
        repeat(count) { i ->
            val r = (3f + 7f * hash(i + 1)) * (if (banner) u else s * 1.2f)
            val y = loop(0.03f + 0.04f * hash(i + 2), hash(i + 41)) * (h + r * 2) - r
            val x = hash(i + 17) * w + wave(0.8f + hash(i), i.toFloat()) * r * 4
            scope.drawCircle(Color.White.copy(alpha = 0.92f), r, Offset(x, y))
        }
    }

    private fun leaves(count: Int, colors: List<Color>) {
        repeat(count) { i ->
            val size = (if (banner) 22f * u else 34f * s) * (0.7f + hash(i + 3) * 0.6f)
            val fall = loop(0.03f + 0.03f * hash(i + 2), hash(i + 51))
            val x = hash(i + 27) * w + wave(1.3f, i.toFloat()) * size * 1.6f
            val y = fall * (h + size * 2) - size
            scope.rotate(t * (30f + 40f * hash(i)) + i * 40f, Offset(x, y)) {
                val leaf = Path().apply {
                    moveTo(x - size, y)
                    quadraticTo(x, y - size * 0.75f, x + size, y)
                    quadraticTo(x, y + size * 0.75f, x - size, y)
                    close()
                }
                drawPath(leaf, colors[i % colors.size])
                drawLine(Color.White.copy(alpha = 0.6f), Offset(x - size * 0.8f, y), Offset(x + size * 0.8f, y), size * 0.08f)
            }
        }
    }

    private fun confetti(count: Int) {
        val colors = listOf(Color(0xFFFF6F91), Color(0xFF4DA3FF), Color(0xFFFFC233), Color(0xFF9C5BD6), Color(0xFF43BF6D))
        repeat(count) { i ->
            val size = (if (banner) 9f * u else 14f * s)
            val y = loop(0.04f + 0.05f * hash(i + 2), hash(i + 61)) * (h + size * 4) - size * 2
            val x = hash(i + 71) * w + wave(1.5f, i.toFloat()) * size * 2
            scope.rotate(t * 90f * (if (i % 2 == 0) 1f else -1f) + i * 33f, Offset(x, y)) {
                drawRect(colors[i % colors.size], Offset(x - size, y - size / 3), Size(size * 2, size * 0.66f * abs(wave(3f, i.toFloat())) + 1f))
            }
        }
    }

    private fun stars(count: Int) {
        repeat(count) { i ->
            val glow = 0.5f + 0.5f * wave(1.5f + 2f * hash(i), i * 2.4f)
            val r = (2f + 4f * hash(i + 5)) * (if (banner) u else s * 1.3f) * (0.6f + 0.6f * glow)
            val c = Offset(hash(i + 81) * w, hash(i + 91) * h * 0.75f)
            scope.drawCircle(Color.White.copy(alpha = 0.3f + 0.7f * glow), r, c)
            if (i % 4 == 0) {
                val arm = r * 3f * glow
                scope.drawLine(Color.White.copy(alpha = glow), c - Offset(arm, 0f), c + Offset(arm, 0f), r * 0.4f, StrokeCap.Round)
                scope.drawLine(Color.White.copy(alpha = glow), c - Offset(0f, arm), c + Offset(0f, arm), r * 0.4f, StrokeCap.Round)
            }
        }
    }

    private fun shootingStar() {
        val p = loop(1f / 6f, 0.2f) * 6f
        if (p > 1f) return
        val head = Offset(w * (0.15f + 0.6f * p), h * (0.06f + 0.14f * p))
        val tail = Offset(w * 0.1f, h * 0.025f)
        scope.drawLine(Color.White.copy(alpha = sin(p * PI.toFloat())), head - tail, head, (if (banner) 4f * u else 6f * s), StrokeCap.Round)
    }

    private fun rocket() {
        val size = if (banner) 90f * u else 130f * s
        val p = loop(0.035f, 0.15f)
        val x = -size * 2 + p * (w + size * 4)
        val y = if (banner) h * (0.75f - 0.5f * p) else h * (0.3f - 0.22f * p)
        val angle = if (banner) -10f else -14f
        // the flame flickers behind the rocket
        scope.rotate(angle, Offset(x, y)) {
            val length = size * (0.75f + 0.25f * abs(wave(22f)))
            val flame = Path().apply {
                moveTo(x - size * 1.0f, y - size * 0.17f)
                quadraticTo(x - size * 1.0f - length, y, x - size * 1.0f, y + size * 0.17f)
                close()
            }
            drawPath(flame, Color(0xFFFFB238))
            drawOval(Color(0xFFFFEE9A), Offset(x - size * 1.35f, y - size * 0.08f), Size(size * 0.4f, size * 0.16f))
        }
        picture(art.rocket, x, y, size, angle)
    }

    private fun boat(fx: Float, fy: Float, height: Float, mirrored: Boolean, phase: Float) {
        val size = height * u
        val x = fx * w + wave(0.28f, phase) * size * 0.45f
        val y = ground(fy) + wave(1.4f, phase) * size * 0.035f
        picture(art.boat, x, y, size, wave(1.1f, phase) * 3.5f, mirrored)
        repeat(3) { k ->
            val spread = loop(0.5f, k / 3f + phase)
            val width = size * (0.5f + spread * 1.1f)
            scope.drawOval(
                Color.White.copy(alpha = 0.55f * (1f - spread)),
                Offset(x - width / 2, y + size * 0.46f - width * 0.07f), Size(width, width * 0.14f), style = Stroke(size * 0.02f)
            )
        }
    }

    private fun parachute() {
        val size = if (banner) 180f * u else 260f * s
        val p = loop(0.028f, 0.45f)
        val x = w * 0.84f + wave(0.7f) * size * 0.3f
        val y = -size + p * (h + size * 2)
        picture(art.parachute, x, if (banner) h * 0.45f + wave(0.8f) * size * 0.1f else y, size, wave(0.9f) * 7f)
    }

    private fun train() {
        val loco = art.loco ?: return
        val height = if (banner) 120f * u else 150f * (if (upright) w / 1080f else h / 1080f)
        val locoW = height * loco.width / loco.height
        val carW = locoW * 0.92f
        val span = w + locoW + carW * 2
        // it runs left to right along the rails painted into the strip
        val left = loop(0.045f, 0.3f) * span - (locoW + carW * 2)
        val rail = ground(0.88f)
        val wheel = height * 0.18f
        val turn = left / wheel * (180f / PI.toFloat())
        fun spoke(cx: Float, r: Float) {
            val image = art.spoke ?: return
            picture(image, cx, rail - r, r * 2, turn)
        }
        val colors = listOf(Color(0xFFF25C78), Color(0xFFFFC233))
        repeat(2) { i ->
            val x = left + carW * i
            val bed = rail - height * 0.34f
            scope.drawRoundRect(colors[i], Offset(x + carW * 0.08f, bed - height * 0.42f), Size(carW * 0.84f, height * 0.42f), androidx.compose.ui.geometry.CornerRadius(height * 0.08f))
            repeat(3) { k ->
                scope.drawCircle(Color.White.copy(alpha = 0.85f), height * 0.07f, Offset(x + carW * (0.24f + 0.26f * k), bed - height * 0.21f))
            }
            scope.drawRect(Color(0xFF8A5A30), Offset(x + carW * 0.02f, bed), Size(carW * 0.96f, height * 0.12f))
            spoke(x + carW * 0.24f, wheel)
            spoke(x + carW * 0.76f, wheel)
        }
        val x = left + carW * 2
        picture(loco, x + locoW / 2, rail - height * 0.56f, height)
        spoke(x + locoW * 0.2f, wheel)
        spoke(x + locoW * 0.48f, wheel * 1.25f)
        spoke(x + locoW * 0.76f, wheel * 1.25f)
        repeat(3) { k ->
            val p = loop(0.7f, k / 3f)
            scope.drawCircle(
                Color.White.copy(alpha = (1f - p) * 0.85f), height * (0.07f + 0.15f * p),
                Offset(x + locoW * 0.82f - p * height * 0.8f, rail - height * (1.02f + 0.75f * p))
            )
        }
    }

    private fun tumbleweed() {
        val r = (if (banner) 34f * u else 44f * (if (upright) w / 1080f else h / 1080f))
        val p = loop(0.05f, 0.1f)
        val x = -r * 2 + p * (w + r * 4)
        val y = ground(0.9f) - r - abs(wave(2.6f)) * r * 1.6f
        scope.rotate(t * 160f, Offset(x, y)) {
            repeat(7) { k ->
                rotate(k * 51f, Offset(x, y)) {
                    drawArc(Color(0xFF9A6B34), 20f, 250f, false, Offset(x - r, y - r * 0.62f), Size(r * 2, r * 1.24f), style = Stroke(r * 0.09f, cap = StrokeCap.Round))
                }
            }
        }
    }

    private fun pterodactyl(fy: Float, size: Float, speed: Float, phase: Float, color: Color) {
        val x = loop(speed, phase) * (w + size * 6) - size * 3
        val y = h * fy + wave(0.9f, phase * 9f) * size * 0.3f
        val flap = wave(3.4f, phase * 7f) * size * 0.55f
        val wings = Path().apply {
            moveTo(x - size * 1.3f, y - flap)
            quadraticTo(x - size * 0.6f, y - size * 0.45f - flap * 0.3f, x, y - size * 0.1f)
            quadraticTo(x + size * 0.6f, y - size * 0.45f - flap * 0.3f, x + size * 1.3f, y - flap)
            quadraticTo(x + size * 0.55f, y + size * 0.1f, x, y + size * 0.3f)
            quadraticTo(x - size * 0.55f, y + size * 0.1f, x - size * 1.3f, y - flap)
            close()
        }
        scope.drawPath(wings, color)
        // head with a long beak and crest, pointing the way it flies
        val head = Path().apply {
            moveTo(x + size * 0.05f, y)
            lineTo(x + size * 0.34f, y - size * 0.34f)
            lineTo(x + size * 0.82f, y - size * 0.12f)
            lineTo(x + size * 0.3f, y - size * 0.02f)
            close()
        }
        scope.drawPath(head, color)
        scope.drawLine(color, Offset(x + size * 0.34f, y - size * 0.26f), Offset(x + size * 0.04f, y - size * 0.46f), size * 0.1f, StrokeCap.Round)
        scope.drawCircle(Color.White, size * 0.045f, Offset(x + size * 0.38f, y - size * 0.22f))
    }

    /** Smoke rising from the volcano painted at [fx] of the strip. */
    private fun smoke(fx: Float, fy: Float) {
        val x = fx * w
        val y = ground(fy)
        repeat(5) { k ->
            val p = loop(0.18f, k / 5f)
            val r = (16f + 34f * p) * u
            scope.drawCircle(Color(0xFFD9D2D8).copy(alpha = 0.75f * (1f - p)), r, Offset(x + p * 60f * u + wave(1.2f, k.toFloat()) * 8f * u, y - p * 170f * u))
        }
    }

    private fun sweets(count: Int) {
        val colors = listOf(Color(0xFFFF6F91), Color(0xFF7ED8C3), Color(0xFFFFD23F), Color(0xFFB38CFF))
        repeat(count) { i ->
            val r = (if (banner) 15f * u else 24f * s) * (0.7f + hash(i + 2) * 0.6f)
            val x = hash(i + 101) * w + wave(0.9f, i.toFloat()) * r * 1.5f
            val y = h + r - loop(0.02f + 0.02f * hash(i + 3), hash(i + 111)) * (h + r * 2)
            val c = Offset(x, y)
            scope.drawCircle(colors[i % colors.size], r, c)
            scope.rotate(t * 40f + i * 50f, c) {
                drawArc(Color.White.copy(alpha = 0.9f), 0f, 200f, false, c - Offset(r * 0.62f, r * 0.62f), Size(r * 1.24f, r * 1.24f), style = Stroke(r * 0.22f, cap = StrokeCap.Round))
                drawArc(Color.White.copy(alpha = 0.9f), 180f, 200f, false, c - Offset(r * 0.3f, r * 0.3f), Size(r * 0.6f, r * 0.6f), style = Stroke(r * 0.2f, cap = StrokeCap.Round))
            }
        }
    }

    /** Soft shafts of light swaying under the water. */
    private fun rays() {
        listOf(0.06f to 0.1f, 0.3f to 0.05f, 0.52f to 0.13f, 0.76f to 0.07f, 0.92f to 0.09f).forEachIndexed { i, (fx, wide) ->
            val x = fx * w + wave(0.35f, i * 1.3f) * w * 0.03f
            val path = Path().apply {
                moveTo(x, 0f)
                lineTo(x + wide * w, 0f)
                lineTo(x + wide * w * 1.8f + 0.1f * w, h * 0.85f)
                lineTo(x + 0.1f * w - wide * w * 0.2f, h * 0.85f)
                close()
            }
            scope.drawPath(path, Color(0xFFE1FAFF).copy(alpha = 0.13f + 0.04f * wave(0.8f, i.toFloat())))
        }
    }

    // ── each world ──────────────────────────────────────────────────────────

    fun draw(world: SoundArt, layer: LifeLayer) {
        val few = if (banner) 0.5f else 1f
        fun n(count: Int) = (count * few).toInt().coerceAtLeast(2)
        /** A length on the strip measured from the nearer side, as the scenery itself is laid out. */
        fun edge(px: Float) = px * u / w
        if (layer == LifeLayer.SKY) when (world) {
            SoundArt.GARDEN -> clouds(if (banner) 2 else 3)
            SoundArt.SEA -> rays()
            SoundArt.SPACE -> { stars(n(44)); shootingStar(); rocket() }
            SoundArt.PARTY -> { clouds(2); balloons(if (banner) 2 else 3) }
            SoundArt.HARBOR -> { clouds(if (banner) 2 else 3); birds(n(5), Color(0xFF4A6A8A)) }
            SoundArt.PIRATES -> { clouds(if (banner) 2 else 3); birds(n(4), Color(0xFF3A4A5A)) }
            SoundArt.SKY -> { clouds(if (banner) 3 else 5); balloons(2); parachute(); birds(n(4), Color(0xFF4A6A9A)) }
            SoundArt.JUNGLE -> birds(n(3), Color(0xFFE0453B))
            SoundArt.SNOW -> clouds(2, alpha = 0.8f)
            SoundArt.CASTLE -> { clouds(3); birds(n(6), Color(0xFF4A3A6A)) }
            SoundArt.FARM -> { clouds(3); birds(n(4), Color(0xFF5A4A3A)) }
            SoundArt.DESERT -> { clouds(2, alpha = 0.6f); birds(n(4), Color(0xFF6A4020)) }
            SoundArt.STATION -> { clouds(3); birds(n(3), Color(0xFF4A5A6A)) }
            SoundArt.CANDY -> clouds(3)
            SoundArt.DINO -> {
                clouds(2, alpha = 0.85f)
                smoke(1f - edge(150f), 0.3f)
                pterodactyl(if (banner) 0.32f else 0.12f, if (banner) 40f * u else 70f * s, 0.028f, 0.1f, Color(0xFF8A5A9A))
                pterodactyl(if (banner) 0.55f else 0.22f, if (banner) 28f * u else 46f * s, 0.02f, 0.65f, Color(0xFFB06A3A))
            }
        } else when (world) {
            SoundArt.GARDEN -> butterflies(n(6))
            SoundArt.SEA -> {
                repeat(if (banner) 4 else 6) { i ->
                    val y = if (banner) h * (0.2f + 0.55f * hash(i + 14)) else h * (listOf(0.1f, 0.2f, 0.72f, 0.82f, 0.9f, 0.3f)[i])
                    swimmer(i, (if (banner) 62f * u else 92f * s) * (0.75f + hash(i + 3) * 0.5f), y, 0.022f + 0.018f * hash(i), leftward = i % 2 == 1)
                }
                bubbles(n(16))
            }
            SoundArt.PARTY -> confetti(n(34))
            SoundArt.HARBOR -> {
                boat(edge(330f), 285f / 420f, 150f, false, 0f)
                boat(1f - edge(300f), 275f / 420f, 100f, true, 2.4f)
            }
            SoundArt.PIRATES -> {
                boat(1f - edge(340f), 275f / 420f, 160f, true, 1.1f)
                picture(art.barrel, edge(330f) * w + wave(0.4f) * 12f * u, ground(355f / 420f) + wave(1.8f) * 5f * u, 70f * u, -18f + wave(1.3f) * 9f)
            }
            SoundArt.JUNGLE -> { butterflies(n(7)); leaves(n(14), listOf(Color(0xFF4CAF50), Color(0xFF8BC34A), Color(0xFF2E7D32))) }
            SoundArt.SNOW -> snow(n(70))
            SoundArt.FARM -> butterflies(n(4))
            SoundArt.DESERT -> tumbleweed()
            SoundArt.STATION -> train()
            SoundArt.CANDY -> { sweets(n(14)); confetti(n(20)) }
            SoundArt.DINO -> leaves(n(8), listOf(Color(0xFF6DAA3C), Color(0xFFA9C25A)))
            SoundArt.SPACE, SoundArt.SKY, SoundArt.CASTLE -> Unit
        }
    }
}
