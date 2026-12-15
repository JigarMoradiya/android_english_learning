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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// The "garden" look for letter-sequence games: a sunny garden with a caterpillar whose body
// segments carry the letters, and leaves with letters to feed it. Drawn in code, same as iOS
// PlayGardenScene.swift.

/** Sunny garden: sky, sun, drifting clouds, hills, swaying flowers and fluttering butterflies. */
@Composable
fun PlayGardenBackdrop(modifier: Modifier = Modifier) {
    val time by rememberSceneTime()
    Canvas(modifier.fillMaxSize()) { drawGardenBackdrop(time) }
}

private val FlowerColors = listOf(
    Color(0xFFFF6F91), Color(0xFFFFC72C), Color(0xFFB57BFF), Color(0xFFFF9F43), Color(0xFFFFFFFF), Color(0xFF2FA3E6)
)

private fun DrawScope.drawGardenBackdrop(time: Float) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF86CCFA), Color(0xFFE6F6FF), Color(0xFFF3F9D8)), 0f, h * 0.75f))
    val hs = if (h > w) w * 0.9f else h // sun and clouds follow a landscape-like height upright
    val sun = Offset(w * 0.08f, h * 0.2f)
    drawCircle(Brush.radialGradient(listOf(Color(0x77FFF3B0), Color.Transparent), sun, hs * 0.34f), hs * 0.34f, sun)
    drawCircle(Color(0xFFFFE27A), hs * 0.075f, sun)
    val span = w + hs * 0.9f
    fun cx(base: Float, speed: Float) = ((base * span + (time / 100f) * span * speed) % span) - hs * 0.45f
    cloud(cx(0.1f, 1f), h * 0.2f, hs * 0.07f)
    cloud(cx(0.6f, 0.8f), h * 0.12f, hs * 0.055f)
    // Hills
    hills(h, h * 0.66f, h * 0.16f, 1.2f, 0.4f, Color(0xFFA9E08F))
    hills(h, h * 0.78f, h * 0.14f, 1.8f, 1.8f, Color(0xFF7BCB63))
    drawRect(Brush.verticalGradient(listOf(Color(0xFF63B84F), Color(0xFF4FA24F)), h * 0.86f, h), Offset(0f, h * 0.86f), Size(w, h * 0.14f))
    // Flowers along the foreground, swaying a little
    // upright the screen is tall, so flower sizes follow a landscape-like height, not the full one
    val hu = if (h > w) w * 0.9f else h
    for (i in 0 until 14) {
        val fx = w * (0.02f + 0.07f * i + hash(i) * 0.03f)
        // upright the flowers stay in the bottom strip, clear of the letter leaves above them
        val base = if (h > w) h * (0.935f + 0.055f * hash(i * 3)) else h * (0.9f + 0.08f * hash(i * 3))
        val sway = sin(time * 1.3f + i) * hu * 0.012f
        val top = Offset(fx + sway, base - hu * (0.07f + 0.04f * hash(i * 5)))
        drawLine(Color(0xFF2E8B3E), Offset(fx, base), top, hu * 0.008f, StrokeCap.Round)
        val col = FlowerColors[i % FlowerColors.size]
        val r = hu * 0.017f
        for (p in 0 until 5) {
            val a = p * 2f * PI.toFloat() / 5f
            drawCircle(col, r, Offset(top.x + cos(a) * r * 1.2f, top.y + sin(a) * r * 1.2f))
        }
        drawCircle(Color(0xFFFFE27A), r * 0.8f, top)
    }
    // Butterflies
    for (b in 0 until 2) {
        val bx = ((hash(b * 7 + 1) + time * 0.02f * (1 + b * 0.4f)) % 1.2f - 0.1f) * w
        val by = h * (0.36f + 0.1f * b) + sin(time * 1.6f + b) * h * 0.03f
        val flap = 0.4f + 0.6f * kotlin.math.abs(sin(time * 9f + b))
        val col = if (b == 0) Color(0xFFFF7A9C) else Color(0xFFFFB23F)
        val s = hu * 0.022f
        drawOval(col, Offset(bx - s * 1.6f * flap, by - s), Size(s * 1.6f * flap, s * 1.4f))
        drawOval(col, Offset(bx, by - s), Size(s * 1.6f * flap, s * 1.4f))
        drawLine(Color(0xFF3B2A8F), Offset(bx, by - s * 0.6f), Offset(bx, by + s * 0.8f), s * 0.25f)
    }
}

enum class SegmentState { Empty, Filled, Fixed, Wrong, Right }

/** One body segment of the caterpillar: round and green, with a dashed pale circle when empty. */
@Composable
fun CaterpillarSegment(letter: String?, size: Dp, state: SegmentState, index: Int, modifier: Modifier = Modifier) {
    // Pink and purple: they stand out against both the green hills and the sky (a green body would melt into the grass)
    val base = if (index % 2 == 0) Color(0xFFFF5C8A) else Color(0xFF9C5BD6)
    val face = when (state) {
        SegmentState.Empty -> Color.White.copy(alpha = 0.5f)
        SegmentState.Wrong -> Color(0xFFFF8A80)
        SegmentState.Right -> Color(0xFF22B85A)
        else -> base
    }
    val ink = when (state) {
        SegmentState.Empty -> Color(0xFF6B7A8F)
        else -> Color.White
    }
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = this.size.width
            // Little legs
            for (dx in listOf(0.3f, 0.7f)) drawLine(Color(0xFF5B3A1E), Offset(w * dx, w * 0.9f), Offset(w * dx, w * 1.0f), w * 0.05f, StrokeCap.Round)
            // A white rim keeps every segment apart from the background, and from its neighbour where they overlap
            drawCircle(Color.White, w * 0.5f, Offset(w / 2, w / 2))
            drawCircle(face, w * 0.46f, Offset(w / 2, w / 2))
            if (state == SegmentState.Empty) {
                drawCircle(Color(0xFF6B7A8F).copy(alpha = 0.8f), w * 0.4f, Offset(w / 2, w / 2),
                    style = Stroke(w * 0.035f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(w * 0.09f, w * 0.06f))))
            } else {
                drawCircle(Brush.radialGradient(listOf(Color(0x55FFFFFF), Color.Transparent), Offset(w * 0.36f, w * 0.34f), w * 0.4f), w * 0.46f, Offset(w / 2, w / 2))
                drawCircle(Brush.verticalGradient(listOf(Color.Transparent, Color(0x33000000)), w * 0.5f, w), w * 0.46f, Offset(w / 2, w / 2))
            }
        }
        if (letter != null) {
            Text(
                text = letter,
                style = MaterialTheme.typography.titleLarge.baloo(),
                fontSize = (size.value * 0.55f).sp,
                color = ink
            )
        }
    }
}

/** The caterpillar's head: friendly face, antennae, and a worried look after a wrong answer. */
@Composable
fun CaterpillarHead(size: Dp, mood: SegmentState, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size * 1.15f, size * 1.25f)) {
        val w = this.size.width
        val h = this.size.height
        val c = Offset(w * 0.5f, h * 0.62f)
        val r = w * 0.46f
        // Antennae
        for (sgn in listOf(-1f, 1f)) {
            val tip = Offset(c.x + sgn * r * 0.55f, h * 0.06f)
            drawLine(Color(0xFF5B3A1E), Offset(c.x + sgn * r * 0.3f, c.y - r * 0.8f), tip, w * 0.03f, StrokeCap.Round)
            drawCircle(Color(0xFFFF6F91), w * 0.055f, tip)
        }
        drawLine(Color(0xFF5B3A1E), Offset(w * 0.2f, h * 0.9f), Offset(w * 0.2f, h), w * 0.04f, StrokeCap.Round)
        drawLine(Color(0xFF5B3A1E), Offset(w * 0.8f, h * 0.9f), Offset(w * 0.8f, h), w * 0.04f, StrokeCap.Round)
        drawCircle(Color.White, r * 1.04f, c)
        drawCircle(Color(0xFFFFB23F), r, c)
        drawCircle(Brush.radialGradient(listOf(Color(0x55FFFFFF), Color.Transparent), Offset(c.x - r * 0.3f, c.y - r * 0.35f), r * 0.8f), r, c)
        // Eyes and cheeks
        for (sgn in listOf(-1f, 1f)) {
            val e = Offset(c.x + sgn * r * 0.36f, c.y - r * 0.12f)
            drawCircle(Color.White, r * 0.22f, e)
            drawCircle(Color(0xFF1B2B4B), r * 0.11f, Offset(e.x + r * 0.03f, e.y + r * 0.02f))
            drawCircle(Color(0x55FF4D6D), r * 0.17f, Offset(c.x + sgn * r * 0.6f, c.y + r * 0.28f))
        }
        // Mouth: smile, or a small worried line
        if (mood == SegmentState.Wrong) {
            drawArc(Color(0xFF7A2E2E), 200f, 140f, false, Offset(c.x - r * 0.22f, c.y + r * 0.34f), Size(r * 0.44f, r * 0.3f), style = Stroke(r * 0.07f, cap = StrokeCap.Round))
        } else {
            drawArc(Color(0xFF7A2E2E), 20f, 140f, false, Offset(c.x - r * 0.28f, c.y + r * 0.05f), Size(r * 0.56f, r * 0.42f), style = Stroke(r * 0.07f, cap = StrokeCap.Round))
        }
    }
}

/** A leaf with a letter on it: tap it to feed the caterpillar. */
@Composable
fun LeafLetter(letter: String, size: Dp, colorIndex: Int, modifier: Modifier = Modifier) {
    // Warm candy colours: green leaves would disappear into the green hills
    val tones = listOf(Color(0xFFFF5C8A), Color(0xFFFF8A3D), Color(0xFFE5484D), Color(0xFF9C5BD6), Color(0xFFD63FAC))
    val base = tones[colorIndex.mod(tones.size)]
    Box(modifier.size(size, size * 1.05f), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val leaf = Path().apply {
                moveTo(w * 0.5f, h)
                cubicTo(w * -0.12f, h * 0.78f, w * -0.05f, h * 0.2f, w * 0.5f, 0f)
                cubicTo(w * 1.05f, h * 0.2f, w * 1.12f, h * 0.78f, w * 0.5f, h)
                close()
            }
            drawPath(leaf, base)
            drawPath(leaf, Brush.horizontalGradient(listOf(Color(0x33000000), Color.Transparent, Color(0x33FFFFFF)), 0f, w))
            drawLine(Color(0x55FFFFFF), Offset(w * 0.5f, h * 0.96f), Offset(w * 0.5f, h * 0.08f), w * 0.02f, StrokeCap.Round)
            drawPath(leaf, Color.White, style = Stroke(w * 0.045f))
        }
        Text(
            text = letter,
            style = MaterialTheme.typography.titleLarge.baloo(),
            fontSize = (size.value * 0.55f).sp,
            color = Color.White,
            modifier = Modifier.padding(top = size * 0.04f)
        )
    }
}


private val CelebrationColors = listOf(
    Color(0xFFFFC233), Color(0xFFFF5C8A), Color(0xFFFF8A3D), Color(0xFF9C5BD6), Color(0xFFFFFFFF)
)

/**
 * The garden celebrating a finished word: a rainbow grows across the sky ([rainbow], drawn behind the caterpillar)
 * and a burst of stars flies out from it ([stars], drawn in front). [t] is the seconds since the word was right.
 */
@Composable
fun GardenCelebration(t: Float, stars: Boolean, modifier: Modifier = Modifier) {
    if (t < 0f) return
    Canvas(modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (!stars) {
            // Rainbow: seven bands growing from the left to the right, fading out at the end
            val grow = (t / 0.55f).coerceIn(0f, 1f)
            val alpha = if (t < 1.3f) 1f else (1f - (t - 1.3f) / 0.4f).coerceIn(0f, 1f)
            if (alpha > 0f) {
                val cx = w / 2
                val cy = h * 0.78f
                val band = h * 0.028f
                val colors = listOf(0xFFFF5C5C, 0xFFFF9F43, 0xFFFFD84D, 0xFF5BD97B, 0xFF58B8FF, 0xFFB57BFF, 0xFFFF8AD0)
                for ((k, c) in colors.withIndex()) {
                    val r = h * 0.56f - k * band
                    drawArc(Color(c).copy(alpha = 0.85f * alpha), 180f, 180f * grow, false, Offset(cx - r, cy - r), Size(r * 2, r * 2), style = Stroke(band * 1.05f))
                }
            }
        } else {
            val c = Offset(w / 2, h * 0.37f)
            val p = (t / 1.4f).coerceIn(0f, 1f)
            if (p < 1f) {
                for (k in 0 until 18) {
                    val a = (k * 20f + hash(k) * 12f) * PI.toFloat() / 180f
                    val d = h * (0.1f + 0.5f * p) * (0.7f + 0.6f * hash(k + 7))
                    val pos = Offset(c.x + cos(a) * d * 1.5f, c.y + sin(a) * d - h * 0.05f * p)
                    drawSparkle(pos, h * 0.035f * (1f - 0.4f * p), CelebrationColors[k % CelebrationColors.size].copy(alpha = 1f - p), p * 120f)
                }
                drawCircle(Color.White.copy(alpha = 0.7f * (1f - p)), h * (0.1f + 0.5f * p), c, style = Stroke(4.dp.toPx() * (1f - p) + 1f))
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSparkle(c: Offset, r: Float, color: Color, rotation: Float) {
    rotate(rotation, c) {
        val path = Path()
        for (k in 0 until 8) {
            val rad = if (k % 2 == 0) r else r * 0.32f
            val a = (-90f + k * 45f) * PI.toFloat() / 180f
            val x = c.x + cos(a) * rad
            val y = c.y + sin(a) * rad
            if (k == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path, color)
    }
}
