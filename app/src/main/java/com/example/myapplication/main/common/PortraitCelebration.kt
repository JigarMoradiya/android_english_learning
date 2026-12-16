package com.example.myapplication.main.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

// The celebration for the result popup when the phone is held upright (same as iOS PortraitCelebration.swift):
// balloons float up from the bottom of the screen behind the card, and bursts of stars and confetti shoot out of
// the trophy and fall back with gravity. Landscape keeps the confetti rain.

private fun celeHash(i: Int): Float = (((i * 7919 + 13) * 104729) and 0xFFFF) / 65535f

private val CeleColors = listOf(0xFFFF6F91, 0xFFFFC93C, 0xFF4ECDC4, 0xFF8E74F7, 0xFFFF9F43, 0xFF6BCB77, 0xFF4DA8FF).map { Color(it) }

/** Seconds since this composable entered the composition. */
@Composable
private fun rememberCeleTime(): Float {
    var t by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        while (true) withFrameNanos { t = (it - start) / 1_000_000_000f }
    }
    return t
}

private fun DrawScope.star(c: Offset, r: Float, rot: Float, color: Color) {
    val p = Path()
    for (k in 0 until 10) {
        val rr = if (k % 2 == 0) r else r * 0.48f
        val a = rot + k * PI.toFloat() / 5f - PI.toFloat() / 2f
        val x = c.x + rr * cos(a)
        val y = c.y + rr * sin(a)
        if (k == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    p.close()
    drawPath(p, color)
}

/** Balloons rising from the bottom edge, swaying, then drifting off the top. Played once. */
@Composable
fun CelebrationBalloons(modifier: Modifier = Modifier) {
    val t = rememberCeleTime()
    Canvas(modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val r = min(w * 0.075f, 34.dp.toPx())
        for (i in 0 until 5) {
            val p = (t - i * 0.45f) / (4.2f + celeHash(i * 5) * 1.6f)
            if (p <= 0f || p >= 1f) continue
            val baseX = w * (0.07f + 0.86f * celeHash(i * 3 + 1))
            val x = baseX + sin(t * 1.6f + i) * w * 0.02f
            val y = h + r * 3f - p * (h + r * 6f)
            val col = CeleColors[i % CeleColors.size]
            val s = Path().apply {
                moveTo(x, y + r * 1.25f)
                quadraticBezierTo(x - r * 0.4f, y + r * 2.2f, x + sin(t * 2f + i) * r * 0.3f, y + r * 3.2f)
            }
            drawPath(s, Color.White.copy(alpha = 0.7f), style = Stroke(1.5.dp.toPx()))
            drawOval(col.copy(alpha = 0.95f), Offset(x - r * 0.85f, y - r), Size(r * 1.7f, r * 2.1f))
            drawPath(Path().apply {
                moveTo(x, y + r * 1.05f); lineTo(x - r * 0.18f, y + r * 1.35f); lineTo(x + r * 0.18f, y + r * 1.35f); close()
            }, col)
            drawOval(Color.White.copy(alpha = 0.45f), Offset(x - r * 0.5f, y - r * 0.7f), Size(r * 0.35f, r * 0.55f))
        }
    }
}

/** Stars and confetti that shoot out of a point (the trophy) and fall back. Two bursts, the second a little wider. */
@Composable
fun CelebrationBurst(origin: Offset = Offset.Unspecified, anchorY: Float = 0.5f, single: Boolean = false, modifier: Modifier = Modifier) {
    val t0 = rememberCeleTime()
    Canvas(modifier.fillMaxSize()) {
        val unit = min(size.width, 420.dp.toPx())
        val o = if (origin == Offset.Unspecified) Offset(size.width / 2f, size.height * anchorY) else origin
        val bursts = if (single) listOf(Triple(0.1f, 40, 1.15f)) else listOf(Triple(0.25f, 38, 1.0f), Triple(1.5f, 28, 1.25f))
        for ((b, burst) in bursts.withIndex()) {
            val t = t0 - burst.first
            if (t <= 0f || t > 2.3f) continue
            for (i in 0 until burst.second) {
                val id = b * 100 + i
                val a = celeHash(id * 3 + 1) * 2f * PI.toFloat()
                val v = unit * (0.45f + celeHash(id * 5 + 2) * 0.75f) * burst.third
                val g = unit * 1.1f
                val pos = Offset(o.x + cos(a) * v * t, o.y + sin(a) * v * t + 0.5f * g * t * t)
                val fade = ((2.3f - t) / 0.7f).coerceIn(0f, 1f)
                val col = CeleColors[id % CeleColors.size].copy(alpha = fade)
                val s = unit * (0.014f + 0.016f * celeHash(id * 7 + 3))
                val spin = t * (3f + celeHash(id) * 6f)
                when (i % 3) {
                    0 -> star(pos, s * 1.6f, spin, col)
                    1 -> drawCircle(col, s * 0.6f, pos)
                    else -> rotate(spin * 180f / PI.toFloat(), pos) {
                        drawRoundRect(col, Offset(pos.x - s * 0.5f, pos.y - s), Size(s, s * 2f), CornerRadius(s * 0.2f))
                    }
                }
            }
        }
    }
}
