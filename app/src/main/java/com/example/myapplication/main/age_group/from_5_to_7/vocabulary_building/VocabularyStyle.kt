package com.example.myapplication.main.age_group.from_5_to_7.vocabulary_building

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.example.myapplication.main.common.cloud
import com.example.myapplication.main.common.hash
import com.example.myapplication.main.common.rememberSceneTime
import kotlin.math.PI
import kotlin.math.sin

// Vocabulary Building up in the sky: the category hot-air balloons float over drifting clouds, with green land
// and flowers below. Same family as the other Word games, its own look.

private val FlowerTones = listOf(Color(0xFFFF6F91), Color(0xFFFFC233), Color(0xFFFFFFFF), Color(0xFFFF8A3D), Color(0xFFE5484D))

/** A bright sky with a sun glow and drifting clouds, and rolling green land with flowers along the bottom. */
@Composable
fun VocabSkyBackdrop() {
    val time by rememberSceneTime()
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        // upright the screen is tall: decorations follow a landscape-like height so they are not giant (landscape: unchanged)
        val hu = if (h > w) w * 0.9f else h
        drawRect(Brush.verticalGradient(listOf(Color(0xFF5FB9F4), Color(0xFFB9E6FF), Color(0xFFEAF8FF)), 0f, h * 0.85f))
        val sun = Offset(w * 0.9f, h * 0.12f)
        drawCircle(Brush.radialGradient(listOf(Color(0x88FFF3B0), Color.Transparent), sun, hu * 0.5f), hu * 0.5f, sun)
        drawCircle(Color(0xFFFFE27A), hu * 0.07f, sun)
        val span = w + hu * 0.9f
        for (k in 0 until 6) {
            val speed = 0.006f + 0.004f * hash(k + 1)
            val x = ((hash(k * 3 + 1) + time * speed) % 1f) * span - hu * 0.45f
            val y = h * (0.08f + 0.6f * hash(k * 7 + 2))
            cloud(x, y, hu * (0.05f + 0.05f * hash(k + 9)))
        }
        // Land: two rolling hills, the far one lighter
        fun hill(base: Float, amp: Float, phase: Float, freq: Float, top: Color, bottom: Color) {
            val path = Path().apply {
                moveTo(0f, h)
                var x = 0f
                while (x <= w + 8f) {
                    lineTo(x, base + sin(x / w * 2f * PI.toFloat() * freq + phase) * amp)
                    x += 8f
                }
                lineTo(w, h)
                close()
            }
            drawPath(path, Brush.verticalGradient(listOf(top, bottom), base - amp, h))
        }
        hill(h * 0.84f, hu * 0.035f, 0.8f, 1.1f, Color(0xFFA6DB74), Color(0xFF7CC454))
        hill(h * 0.92f, hu * 0.03f, 3.2f, 1.6f, Color(0xFF7FCB55), Color(0xFF58AE3A))
        // Flowers on the front hill
        for (k in 0 until 16) {
            val fx = w * (0.03f + 0.94f * hash(k * 5 + 3))
            val fy = h * (0.94f + 0.05f * hash(k * 9 + 1))
            val sway = sin(time * 1.4f + k) * hu * 0.006f
            val r = hu * (0.012f + 0.006f * hash(k + 20))
            drawLine(Color(0xFF3F8F2E), Offset(fx, fy + r * 3f), Offset(fx + sway, fy), 2.dp.toPx(), StrokeCap.Round)
            drawCircle(FlowerTones[k % FlowerTones.size], r, Offset(fx + sway, fy))
            drawCircle(Color(0xFFFFE27A), r * 0.4f, Offset(fx + sway, fy))
        }
    }
}
