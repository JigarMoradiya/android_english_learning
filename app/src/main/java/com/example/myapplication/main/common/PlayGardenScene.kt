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
    val sun = Offset(w * 0.08f, h * 0.2f)
    drawCircle(Brush.radialGradient(listOf(Color(0x77FFF3B0), Color.Transparent), sun, h * 0.34f), h * 0.34f, sun)
    drawCircle(Color(0xFFFFE27A), h * 0.075f, sun)
    val span = w + h * 0.9f
    fun cx(base: Float, speed: Float) = ((base * span + (time / 100f) * span * speed) % span) - h * 0.45f
    cloud(cx(0.1f, 1f), h * 0.2f, h * 0.07f)
    cloud(cx(0.6f, 0.8f), h * 0.12f, h * 0.055f)
    // Hills
    hills(h, h * 0.66f, h * 0.16f, 1.2f, 0.4f, Color(0xFFA9E08F))
    hills(h, h * 0.78f, h * 0.14f, 1.8f, 1.8f, Color(0xFF7BCB63))
    drawRect(Brush.verticalGradient(listOf(Color(0xFF63B84F), Color(0xFF4FA24F)), h * 0.86f, h), Offset(0f, h * 0.86f), Size(w, h * 0.14f))
    // Flowers along the foreground, swaying a little
    for (i in 0 until 14) {
        val fx = w * (0.02f + 0.07f * i + hash(i) * 0.03f)
        val base = h * (0.9f + 0.08f * hash(i * 3))
        val sway = sin(time * 1.3f + i) * h * 0.012f
        val top = Offset(fx + sway, base - h * (0.07f + 0.04f * hash(i * 5)))
        drawLine(Color(0xFF2E8B3E), Offset(fx, base), top, h * 0.008f, StrokeCap.Round)
        val col = FlowerColors[i % FlowerColors.size]
        val r = h * 0.017f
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
        val s = h * 0.022f
        drawOval(col, Offset(bx - s * 1.6f * flap, by - s), Size(s * 1.6f * flap, s * 1.4f))
        drawOval(col, Offset(bx, by - s), Size(s * 1.6f * flap, s * 1.4f))
        drawLine(Color(0xFF3B2A8F), Offset(bx, by - s * 0.6f), Offset(bx, by + s * 0.8f), s * 0.25f)
    }
}

enum class SegmentState { Empty, Filled, Fixed, Wrong, Right }

/** One body segment of the caterpillar: round and green, with a dashed pale circle when empty. */
@Composable
fun CaterpillarSegment(letter: String?, size: Dp, state: SegmentState, index: Int, modifier: Modifier = Modifier) {
    val base = if (index % 2 == 0) Color(0xFF7ED957) else Color(0xFF5BC236)
    val face = when (state) {
        SegmentState.Empty -> Color.White.copy(alpha = 0.5f)
        SegmentState.Wrong -> Color(0xFFFF8A80)
        SegmentState.Right -> Color(0xFF3CCF6E)
        else -> base
    }
    val ink = when (state) {
        SegmentState.Empty -> Color(0xFF2E7D32).copy(alpha = 0.6f)
        else -> Color.White
    }
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = this.size.width
            // Little legs
            for (dx in listOf(0.3f, 0.7f)) drawLine(Color(0xFF2E7D32), Offset(w * dx, w * 0.9f), Offset(w * dx, w * 1.0f), w * 0.05f, StrokeCap.Round)
            drawCircle(face, w * 0.48f, Offset(w / 2, w / 2))
            if (state == SegmentState.Empty) {
                drawCircle(Color(0xFF2E7D32).copy(alpha = 0.6f), w * 0.46f, Offset(w / 2, w / 2),
                    style = Stroke(w * 0.035f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(w * 0.09f, w * 0.06f))))
            } else {
                drawCircle(Brush.radialGradient(listOf(Color(0x55FFFFFF), Color.Transparent), Offset(w * 0.36f, w * 0.34f), w * 0.4f), w * 0.48f, Offset(w / 2, w / 2))
                drawCircle(Brush.verticalGradient(listOf(Color.Transparent, Color(0x33000000)), w * 0.5f, w), w * 0.48f, Offset(w / 2, w / 2))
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
            drawLine(Color(0xFF2E7D32), Offset(c.x + sgn * r * 0.3f, c.y - r * 0.8f), tip, w * 0.03f, StrokeCap.Round)
            drawCircle(Color(0xFFFF6F91), w * 0.055f, tip)
        }
        drawLine(Color(0xFF2E7D32), Offset(w * 0.2f, h * 0.9f), Offset(w * 0.2f, h), w * 0.04f, StrokeCap.Round)
        drawLine(Color(0xFF2E7D32), Offset(w * 0.8f, h * 0.9f), Offset(w * 0.8f, h), w * 0.04f, StrokeCap.Round)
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
    val tones = listOf(Color(0xFF4CAF50), Color(0xFF66BB6A), Color(0xFF2E9E5B), Color(0xFF8BC34A), Color(0xFF43A047))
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
            drawPath(leaf, Color(0x44000000), style = Stroke(w * 0.015f))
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
