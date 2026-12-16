package com.example.myapplication.main.common

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.PlayButtonLip
import com.example.myapplication.ui.theme.baloo
import kotlin.math.PI
import kotlin.math.sin

// The "balloon party" look for drag-the-letters games: party sky, pennant flags for the slots and
// balloons for the letters you drag. Drawn in code, same as iOS PlayPartyScene.swift.

private val BalloonColors = listOf(
    Color(0xFFE5484D), Color(0xFF2FA3E6), Color(0xFFFFC72C), Color(0xFF3CCF6E), Color(0xFFB57BFF), Color(0xFFFF7A9C)
)

/** Party sky with drifting balloons, confetti specks, a sun and rolling hills. */
@Composable
fun PlayPartyBackdrop(modifier: Modifier = Modifier) {
    val time by rememberSceneTime()
    Canvas(modifier.fillMaxSize()) { drawPartyBackdrop(time) }
}

private fun DrawScope.drawPartyBackdrop(time: Float) {
    val w = size.width
    val h = size.height
    // upright the screen is tall: decorations follow a landscape-like height so they are not giant
    val hu = if (h > w) w * 0.9f else h
    drawRect(Brush.verticalGradient(listOf(Color(0xFF7FC6F5), Color(0xFFFFE0EE), Color(0xFFFFF3D6)), 0f, h))
    val sun = Offset(w * 0.9f, h * 0.2f)
    drawCircle(Brush.radialGradient(listOf(Color(0x77FFF3B0), Color.Transparent), sun, hu * 0.34f), hu * 0.34f, sun)
    drawCircle(Color(0xFFFFE27A), hu * 0.07f, sun)
    val span = w + hu * 0.9f
    fun cx(base: Float, speed: Float) = ((base * span + (time / 100f) * span * speed) % span) - hu * 0.45f
    cloud(cx(0.05f, 1f), h * 0.3f, hu * 0.07f)
    cloud(cx(0.55f, 0.8f), h * 0.2f, hu * 0.06f)
    // Faint balloons drifting up in the distance
    for (i in 0 until 7) {
        val bx = w * (0.08f + 0.14f * i + hash(i) * 0.04f)
        val rise = (hash(i * 3) + time * (0.012f + 0.004f * (i % 3))) % 1f
        val by = h * (1.05f - rise * 1.2f)
        val r = hu * (0.035f + 0.012f * (i % 3))
        val col = BalloonColors[i % BalloonColors.size].copy(alpha = 0.35f)
        drawOval(col, Offset(bx - r, by - r * 1.15f), Size(r * 2f, r * 2.3f))
        drawLine(Color(0x33FFFFFF), Offset(bx, by + r * 1.15f), Offset(bx + sin(time + i) * r * 0.3f, by + r * 2.6f), hu * 0.003f)
    }
    // Confetti specks
    for (i in 0 until 26) {
        val px = hash(i * 5 + 1) * w
        val py = hash(i * 7 + 2) * h * 0.7f
        drawCircle(BalloonColors[i % BalloonColors.size].copy(alpha = 0.55f), hu * 0.006f, Offset(px, py))
    }
    // Land
    hills(h, h * 0.82f, h * 0.12f, 1.3f, 0.8f, Color(0xFF9ED98B))
    hills(h, h * 0.9f, h * 0.08f, 2.1f, 2.4f, Color(0xFF6CC067))
}

enum class PennantState { Empty, Filled, Fixed, Wrong, Right }

/** A pennant flag for a slot in the word: dashed and pale when empty, solid with the letter when filled. */
@Composable
fun PartyPennant(letter: String?, size: Dp, state: PennantState, modifier: Modifier = Modifier) {
    val face = when (state) {
        PennantState.Empty -> Color.White.copy(alpha = 0.5f)
        PennantState.Filled -> Color(0xFFFFF6E6)
        PennantState.Fixed -> Color(0xFF8EE08A)
        PennantState.Wrong -> Color(0xFFFFD7D2)
        PennantState.Right -> Color(0xFF8EE08A)
    }
    val rim = when (state) {
        PennantState.Empty -> Color.White.copy(alpha = 0.85f)
        PennantState.Wrong -> Color(0xFFE5484D)
        PennantState.Fixed, PennantState.Right -> Color(0xFF2FA35A)
        else -> Color(0xFFE0B04A)
    }
    val ink = when (state) {
        PennantState.Wrong -> Color(0xFFD44A3F)
        PennantState.Fixed, PennantState.Right -> Color(0xFF14532D)
        else -> Color(0xFF3B2A8F)
    }
    Box(modifier.size(size, size * 1.15f), contentAlignment = Alignment.TopCenter) {
        Canvas(Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val flag = Path().apply {
                moveTo(w * 0.04f, 0f); lineTo(w * 0.96f, 0f); lineTo(w * 0.96f, h * 0.62f); lineTo(w * 0.5f, h); lineTo(w * 0.04f, h * 0.62f); close()
            }
            drawPath(flag, face)
            val dashed = state == PennantState.Empty
            drawPath(flag, rim, style = Stroke(h * 0.035f, cap = StrokeCap.Round, pathEffect = if (dashed) androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(h * 0.08f, h * 0.06f)) else null))
        }
        if (letter != null) {
            Text(
                text = letter,
                style = MaterialTheme.typography.titleLarge.baloo(),
                fontSize = (size.value * 0.62f).sp,
                color = ink,
                modifier = Modifier.padding(top = size * 0.06f)
            )
        }
    }
}

/** A letter balloon: shiny body, knot and a wavy string. Colour comes from [colorIndex]. */
@Composable
fun PartyBalloon(letter: String, size: Dp, colorIndex: Int, modifier: Modifier = Modifier) {
    val base = BalloonColors[colorIndex.mod(BalloonColors.size)]
    Box(modifier.size(size, size * 1.5f), contentAlignment = Alignment.TopCenter) {
        Canvas(Modifier.fillMaxSize()) {
            val w = this.size.width
            val bodyH = w * 1.12f
            drawLine(Color(0x99555C70), Offset(w / 2, bodyH), Offset(w / 2 + w * 0.06f, bodyH + w * 0.2f), w * 0.015f)
            val string = Path().apply {
                moveTo(w / 2, bodyH + w * 0.06f)
                cubicTo(w * 0.35f, bodyH + w * 0.18f, w * 0.65f, bodyH + w * 0.3f, w / 2, bodyH + w * 0.42f)
            }
            drawPath(string, Color(0x99555C70), style = Stroke(w * 0.015f, cap = StrokeCap.Round))
            // Body
            drawOval(base, Offset(0f, 0f), Size(w, bodyH))
            drawOval(
                Brush.radialGradient(listOf(Color(0x66FFFFFF), Color.Transparent), Offset(w * 0.34f, bodyH * 0.3f), w * 0.5f),
                Offset(0f, 0f), Size(w, bodyH)
            )
            drawOval(Brush.verticalGradient(listOf(Color.Transparent, Color(0x33000000)), bodyH * 0.55f, bodyH), Offset(0f, 0f), Size(w, bodyH))
            // Knot
            drawPath(Path().apply {
                moveTo(w / 2 - w * 0.06f, bodyH + w * 0.03f); lineTo(w / 2 + w * 0.06f, bodyH + w * 0.03f); lineTo(w / 2, bodyH - w * 0.03f); close()
            }, base)
            drawOval(Color(0x80FFFFFF), Offset(w * 0.2f, bodyH * 0.12f), Size(w * 0.14f, w * 0.22f))
        }
        Text(
            text = letter,
            style = MaterialTheme.typography.titleLarge.baloo(),
            fontSize = (size.value * 0.58f).sp,
            color = Color.White,
            modifier = Modifier.padding(top = size * 0.2f)
        )
    }
}

/** A burst of confetti falling over the screen when [play] turns true. */
@Composable
fun PartyConfetti(play: Boolean, modifier: Modifier = Modifier) {
    val t = remember { Animatable(0f) }
    LaunchedEffect(play) {
        if (play) {
            t.snapTo(0f)
            t.animateTo(1f, tween(1800, easing = LinearEasing))
        } else t.snapTo(0f)
    }
    if (!play) return
    // Upright: one burst of stars and confetti instead of confetti falling over the whole screen
    if (isPortraitNow()) { CelebrationBurst(anchorY = 0.4f, single = true, modifier = modifier); return }
    Canvas(modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        for (i in 0 until 70) {
            val x = hash(i * 3 + 1) * w + sin(t.value * 6f + i) * w * 0.02f
            val y = (hash(i * 5 + 2) * 0.3f + t.value * (0.7f + hash(i) * 0.5f)) * h - h * 0.1f
            val s = h * (0.012f + 0.01f * hash(i * 11))
            val a = (1f - t.value).coerceIn(0f, 1f)
            drawRoundRect(BalloonColors[i % BalloonColors.size].copy(alpha = a), Offset(x, y), Size(s, s * 1.6f), CornerRadius(s * 0.2f))
        }
    }
}
