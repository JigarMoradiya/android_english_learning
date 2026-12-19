package com.example.myapplication.main.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.baloo
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// The "frog pond" look for put-in-order games: a sunny pond with banks on both sides, lily pads
// that carry the letters as a path across the water, and a frog that hops along it. Drawn in
// code, same as iOS PlayPondScene.swift.

/** Sunny pond: sky, hills, pond with ripples, reeds on the banks, a dragonfly and water lilies. */
@Composable
fun PlayPondBackdrop(modifier: Modifier = Modifier, waterTop: Float = POND_WATER_TOP) {
    val time by rememberSceneTime()
    Canvas(modifier.fillMaxSize()) { drawPondBackdrop(time, waterTop) }
}

/** Where the water starts, as a fraction of the height. */
const val POND_WATER_TOP = 0.34f

/** Upright the screen is tall, so the water starts higher and the lily-pad path has room inside it. */
const val POND_WATER_TOP_PORTRAIT = 0.27f

private fun DrawScope.drawPondBackdrop(time: Float, waterTop: Float) {
    val w = size.width
    val h = size.height
    // upright the screen is tall: clouds follow a landscape-like height so they are not giant (landscape: unchanged)
    val hu = if (h > w) w else h
    val waterY = h * waterTop
    drawRect(Brush.verticalGradient(listOf(Color(0xFF86CCFA), Color(0xFFDDF3FF)), 0f, waterY), size = Size(w, waterY + 2f))
    val sun = Offset(w * 0.86f, h * 0.14f)
    drawCircle(Brush.radialGradient(listOf(Color(0x77FFF3B0), Color.Transparent), sun, h * 0.3f), h * 0.3f, sun)
    drawCircle(Color(0xFFFFE27A), h * 0.07f, sun)
    val span = w + h * 0.9f
    fun cx(base: Float, speed: Float) = ((base * span + (time / 100f) * span * speed) % span) - h * 0.45f
    cloud(cx(0.1f, 1f), h * 0.12f, hu * 0.06f)
    cloud(cx(0.6f, 0.8f), h * 0.2f, hu * 0.05f)
    // Far shore: soft hills and, only at the far left and far right, a couple of real trees (so the frog is never hidden)
    hills(waterY, waterY, h * 0.1f, 1.6f, 0.9f, Color(0xFF9BD6A2))
    val ts = hu * 0.2f
    pondTree(w * 0.15f, waterY - h * 0.006f, ts * 0.7f)
    pondTree(w * 0.05f, waterY, ts)
    pondTree(w * 0.85f, waterY - h * 0.006f, ts * 0.65f)
    pondTree(w * 0.95f, waterY, ts * 0.9f)
    // Pond water, light at the far end, deeper in front
    drawRect(Brush.verticalGradient(listOf(Color(0xFF8FE3DD), Color(0xFF39B5C9), Color(0xFF1F8FB5)), waterY, h), Offset(0f, waterY), Size(w, h - waterY))
    // Soft reflections of the sun
    for (k in 0 until 5) {
        val ry = waterY + h * (0.02f + 0.05f * k)
        val rw = w * (0.18f - 0.02f * k)
        drawRoundRect(Color(0x33FFFFFF), Offset(sun.x - rw / 2, ry), Size(rw, h * 0.008f), CornerRadius(h * 0.004f))
    }
    // Drifting ripple lines
    for (band in 0 until 6) {
        val y = waterY + h * (0.1f + 0.13f * band)
        val amp = h * (0.006f + 0.003f * band)
        val path = Path().apply {
            moveTo(0f, y)
            var x = 0f
            while (x <= w + 8f) {
                lineTo(x, y + sin(x / w * 2f * PI.toFloat() * (3f + band) + time * (0.9f + band * 0.15f)) * amp)
                x += 8f
            }
        }
        drawPath(path, Color.White.copy(alpha = 0.22f - band * 0.025f), style = Stroke(h * 0.005f, cap = StrokeCap.Round))
    }
    // Banks left and right with reeds and cattails
    for (side in listOf(0, 1)) {
        val bx = if (side == 0) 0f else w
        val dir = if (side == 0) 1f else -1f
        val bank = Path().apply {
            moveTo(bx, h * 0.52f)
            cubicTo(bx + dir * w * 0.12f, h * 0.5f, bx + dir * w * 0.17f, h * 0.62f, bx + dir * w * 0.13f, h * 0.76f)
            cubicTo(bx + dir * w * 0.11f, h * 0.9f, bx + dir * w * 0.05f, h, bx, h)
            close()
        }
        drawPath(bank, Brush.horizontalGradient(if (side == 0) listOf(Color(0xFF6CC067), Color(0xFF8ED45A)) else listOf(Color(0xFF8ED45A), Color(0xFF6CC067)), 0f, w))
        for (k in 0 until 5) {
            val rx = bx + dir * w * (0.02f + 0.022f * k)
            val base = h * (0.55f + 0.1f * hash(k + side * 7))
            val sway = sin(time * 1.4f + k + side * 3) * h * 0.012f
            val top = Offset(rx + sway, base - h * (0.12f + 0.05f * hash(k * 3 + side)))
            drawLine(Color(0xFF3E8B3E), Offset(rx, base), top, h * 0.009f, StrokeCap.Round)
            if (k % 2 == 0) drawRoundRect(Color(0xFF8A5A33), Offset(top.x - h * 0.012f, top.y - h * 0.045f), Size(h * 0.024f, h * 0.06f), CornerRadius(h * 0.012f))
        }
    }
    // Dragonfly
    val dx = ((hash(4) + time * 0.03f) % 1.2f - 0.1f) * w
    val dy = h * 0.3f + sin(time * 2f) * h * 0.03f
    val flap = sin(time * 30f) * h * 0.006f
    drawLine(Color(0xFF3B6FE0), Offset(dx - h * 0.025f, dy), Offset(dx + h * 0.025f, dy), h * 0.006f, StrokeCap.Round)
    drawOval(Color(0x88FFFFFF), Offset(dx - h * 0.015f, dy - h * 0.018f - flap), Size(h * 0.03f, h * 0.012f))
    drawOval(Color(0x88FFFFFF), Offset(dx - h * 0.015f, dy + h * 0.006f + flap), Size(h * 0.03f, h * 0.012f))
}

enum class PadState { Empty, Filled, Right, Wrong }

private val PadTones = listOf(Color(0xFF3FAE4E), Color(0xFF4CBB5B), Color(0xFF34A04A), Color(0xFF5CC46A), Color(0xFF2E9645))

/** A lily pad carrying a letter; an empty slot is just a ripple ring on the water. */
@Composable
fun LilyPad(letter: String?, size: Dp, state: PadState, colorIndex: Int, modifier: Modifier = Modifier) {
    val base = when (state) {
        PadState.Wrong -> Color(0xFFE88A6E)
        PadState.Right -> Color(0xFF39C96B)
        else -> PadTones[colorIndex.mod(PadTones.size)]
    }
    Box(modifier.size(size, size * 0.8f), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            if (state == PadState.Empty) {
                drawOval(Color(0x33FFFFFF), Offset(w * 0.04f, h * 0.1f), Size(w * 0.92f, h * 0.8f))
                drawOval(Color(0xAAFFFFFF), Offset(w * 0.06f, h * 0.12f), Size(w * 0.88f, h * 0.76f),
                    style = Stroke(w * 0.03f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(w * 0.08f, w * 0.06f))))
            } else {
                // Shadow on the water, the pad with a notch cut into it, a vein and a soft highlight
                drawOval(Color(0x33000000), Offset(w * 0.06f, h * 0.2f), Size(w * 0.9f, h * 0.8f))
                val pad = Path().apply {
                    moveTo(w * 0.5f, h * 0.5f)
                    arcTo(androidx.compose.ui.geometry.Rect(Offset(w * 0.02f, h * 0.02f), Size(w * 0.96f, h * 0.88f)), -62f, 322f, false)
                    close()
                }
                drawPath(pad, base)
                drawPath(pad, Brush.radialGradient(listOf(Color(0x55FFFFFF), Color.Transparent), Offset(w * 0.38f, h * 0.3f), w * 0.5f))
                drawPath(pad, Color(0x44000000), style = Stroke(w * 0.015f))
                for (a in listOf(30f, 100f, 170f, 230f)) {
                    val r = a * PI.toFloat() / 180f
                    drawLine(Color(0x22000000), Offset(w * 0.5f, h * 0.5f), Offset(w * 0.5f + cos(r) * w * 0.42f, h * 0.46f + sin(r) * h * 0.38f), w * 0.012f)
                }
            }
        }
        if (letter != null && state != PadState.Empty) {
            Text(
                text = letter,
                style = MaterialTheme.typography.titleLarge.baloo(),
                fontSize = (size.value * 0.5f).sp,
                color = Color.White,
                modifier = Modifier.padding(bottom = size * 0.04f)
            )
        }
    }
}

enum class FrogMood { Happy, Worried, Jumping }

/** A friendly green frog, drawn sitting. [mood] changes the mouth and eyes. */
@Composable
fun PondFrog(size: Dp, mood: FrogMood, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size, size * 0.9f)) {
        val w = this.size.width
        val h = this.size.height
        val green = Color(0xFF4CC34F)
        val dark = Color(0xFF2E9A38)
        // Back legs, folded
        drawOval(dark, Offset(w * 0.02f, h * 0.55f), Size(w * 0.34f, h * 0.38f))
        drawOval(dark, Offset(w * 0.64f, h * 0.55f), Size(w * 0.34f, h * 0.38f))
        drawOval(Color(0xFF3FB146), Offset(w * 0.0f, h * 0.82f), Size(w * 0.26f, h * 0.14f))
        drawOval(Color(0xFF3FB146), Offset(w * 0.74f, h * 0.82f), Size(w * 0.26f, h * 0.14f))
        // Body and belly
        drawOval(Brush.verticalGradient(listOf(Color(0xFF6BDC62), green, dark), h * 0.2f, h * 0.95f), Offset(w * 0.12f, h * 0.2f), Size(w * 0.76f, h * 0.75f))
        drawOval(Color(0xFFE9F8B8), Offset(w * 0.28f, h * 0.5f), Size(w * 0.44f, h * 0.4f))
        // Front feet
        drawOval(Color(0xFF3FB146), Offset(w * 0.24f, h * 0.88f), Size(w * 0.18f, h * 0.1f))
        drawOval(Color(0xFF3FB146), Offset(w * 0.58f, h * 0.88f), Size(w * 0.18f, h * 0.1f))
        // Eye bumps
        for (sgn in listOf(-1f, 1f)) {
            val c = Offset(w * 0.5f + sgn * w * 0.2f, h * 0.2f)
            drawCircle(green, w * 0.15f, c)
            drawCircle(Color.White, w * 0.115f, c)
            drawCircle(Color(0xFF1B2B4B), w * 0.06f, Offset(c.x + sgn * w * 0.005f, c.y + if (mood == FrogMood.Worried) w * 0.025f else w * 0.01f))
            drawCircle(Color.White, w * 0.02f, Offset(c.x - w * 0.015f, c.y - w * 0.02f))
        }
        // Cheeks and mouth
        for (sgn in listOf(-1f, 1f)) drawCircle(Color(0x55FF6F91), w * 0.055f, Offset(w * 0.5f + sgn * w * 0.26f, h * 0.45f))
        val mouthW = w * 0.34f
        if (mood == FrogMood.Worried) {
            drawArc(Color(0xFF6B2E2E), 200f, 140f, false, Offset(w * 0.5f - mouthW / 2, h * 0.5f), Size(mouthW, h * 0.14f), style = Stroke(w * 0.02f, cap = StrokeCap.Round))
        } else {
            drawArc(Color(0xFF6B2E2E), 20f, 140f, false, Offset(w * 0.5f - mouthW / 2, h * 0.34f), Size(mouthW, h * 0.2f), style = Stroke(w * 0.022f, cap = StrokeCap.Round))
        }
    }
}

/** A small splash ring that expands and fades, shown where something drops into the water. */
@Composable
fun PondSplash(progress: Float, size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        if (progress <= 0f || progress >= 1f) return@Canvas
        val r = this.size.width * (0.2f + 0.45f * progress)
        val a = (1f - progress).coerceIn(0f, 1f)
        drawOval(Color.White.copy(alpha = a * 0.8f), Offset(this.size.width / 2 - r, this.size.height / 2 - r * 0.4f), Size(r * 2, r * 0.8f), style = Stroke(this.size.width * 0.03f))
        for (k in 0 until 6) {
            val ang = k * PI.toFloat() / 3f
            val d = r * 0.9f
            val up = abs(sin(progress * PI.toFloat())) * this.size.width * 0.25f
            drawCircle(Color.White.copy(alpha = a), this.size.width * 0.02f, Offset(this.size.width / 2 + cos(ang) * d, this.size.height / 2 - up + sin(ang) * d * 0.3f))
        }
    }
}

/** Broadleaf tree: ground shadow, tapered trunk with two branches, layered shaded foliage. */
private fun DrawScope.pondTree(x: Float, baseY: Float, s: Float) {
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

/** A small grassy bank the frog sits on at the start and the end of the path (upright, where the pond has no side banks). */
@Composable
fun PondMound(width: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(width, width * 0.34f)) {
        drawOval(Color(0x33000000), Offset(size.width * 0.02f, size.height * 0.18f), Size(size.width * 0.96f, size.height * 0.82f))
        drawOval(Color(0xFF4FA84F), Offset(0f, 0f), Size(size.width, size.height * 0.86f))
        drawOval(Color(0xFF7CCB5A), Offset(size.width * 0.07f, size.height * 0.04f), Size(size.width * 0.86f, size.height * 0.6f))
    }
}
