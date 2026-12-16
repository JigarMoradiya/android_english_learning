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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.baloo
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// The "farmyard" look for pairing games: mama hens standing in a row on the grass and their chicks
// below. Drawn in code, same as iOS PlayFarmScene.swift.

/** Sunny farm: sky, a red barn and a windmill in the distance, haystacks, hills, a fence and sunflowers. */
@Composable
fun PlayFarmBackdrop(modifier: Modifier = Modifier) {
    val time by rememberSceneTime()
    Canvas(modifier.fillMaxSize()) { drawFarmBackdrop(time) }
}

private fun DrawScope.drawFarmBackdrop(time: Float) {
    val w = size.width
    val h = size.height
    // upright the screen is tall: clouds follow a landscape-like height so they are not giant (landscape: unchanged)
    val hu = if (h > w) w else h
    drawRect(Brush.verticalGradient(listOf(Color(0xFF86CCFA), Color(0xFFE6F6FF), Color(0xFFFFF6D6)), 0f, h * 0.62f), size = Size(w, h * 0.65f))
    val sun = Offset(w * 0.9f, h * 0.14f)
    drawCircle(Brush.radialGradient(listOf(Color(0x77FFF3B0), Color.Transparent), sun, h * 0.3f), h * 0.3f, sun)
    drawCircle(Color(0xFFFFE27A), h * 0.07f, sun)
    val span = w + h * 0.9f
    fun cx(base: Float, speed: Float) = ((base * span + (time / 100f) * span * speed) % span) - h * 0.45f
    cloud(cx(0.1f, 1f), h * 0.13f, hu * 0.06f)
    cloud(cx(0.55f, 0.8f), h * 0.2f, hu * 0.05f)
    hills(h * 0.64f, h * 0.64f, h * 0.14f, 1.3f, 0.5f, Color(0xFFA9E08F))
    drawRect(Color(0xFF8ED45A), Offset(0f, h * 0.6f), Size(w, h * 0.4f)) // field behind the front hills, so no sky shows through
    // Soft, calm land: just gentle hills and a meadow, so the letters are what the eye lands on
    drawRect(Color(0xFF8ED45A), Offset(0f, h * 0.6f), Size(w, h * 0.4f))
    hills(h, h * 0.78f, h * 0.1f, 1.7f, 2.0f, Color(0xFF7BCB63))
    drawRect(Brush.verticalGradient(listOf(Color(0xFF69BC52), Color(0xFF58AB48)), h * 0.84f, h), Offset(0f, h * 0.84f), Size(w, h * 0.16f))
}

enum class FarmState { Normal, Selected, Matched, Wrong }

/** A mother hen with a big letter on her chest. [state] lifts her when selected and makes her proud when matched. */
@Composable
fun MamaHen(letter: String, size: Dp, state: FarmState, colorIndex: Int, modifier: Modifier = Modifier) {
    val tones = listOf(Color(0xFFFFFFFF), Color(0xFFFFE8C4), Color(0xFFE8B98A), Color(0xFFF7D9D2), Color(0xFFD9D2F2))
    val body = tones[colorIndex.mod(tones.size)]
    Box(modifier.size(size, size * 1.05f), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            if (state == FarmState.Selected) drawOval(Color(0x88FFE27A), Offset(-w * 0.04f, h * 0.1f), Size(w * 1.08f, h * 0.9f))
            // Legs
            for (dx in listOf(0.38f, 0.58f)) {
                drawLine(Color(0xFFFF9F1C), Offset(w * dx, h * 0.8f), Offset(w * dx, h * 0.96f), w * 0.035f, StrokeCap.Round)
                drawLine(Color(0xFFFF9F1C), Offset(w * dx - w * 0.05f, h * 0.97f), Offset(w * dx + w * 0.06f, h * 0.97f), w * 0.03f, StrokeCap.Round)
            }
            // Tail feathers
            for ((i, a) in listOf(-40f, -15f, 10f).withIndex()) {
                rotate(a, Offset(w * 0.18f, h * 0.55f)) {
                    drawOval(body.copy(alpha = 1f).let { Color(it.red * 0.9f, it.green * 0.9f, it.blue * 0.9f) }, Offset(w * 0.0f, h * (0.28f + i * 0.02f)), Size(w * 0.2f, h * 0.38f))
                }
            }
            // Body
            drawOval(Brush.verticalGradient(listOf(body, Color(body.red * 0.88f, body.green * 0.88f, body.blue * 0.88f)), h * 0.2f, h * 0.85f), Offset(w * 0.1f, h * 0.32f), Size(w * 0.78f, h * 0.55f))
            // Wing
            drawOval(Color(0x22000000), Offset(w * 0.2f, h * 0.5f), Size(w * 0.3f, h * 0.24f))
            // Head, comb, beak, wattle, eye
            val head = Offset(w * 0.78f, h * 0.3f)
            for (k in 0 until 3) drawCircle(Color(0xFFE5484D), w * 0.045f, Offset(head.x - w * 0.05f + k * w * 0.05f, head.y - w * 0.13f))
            drawCircle(body, w * 0.13f, head)
            drawPath(Path().apply { moveTo(head.x + w * 0.1f, head.y - w * 0.02f); lineTo(head.x + w * 0.2f, head.y + w * 0.02f); lineTo(head.x + w * 0.1f, head.y + w * 0.06f); close() }, Color(0xFFFFA726))
            drawCircle(Color(0xFFE5484D), w * 0.03f, Offset(head.x + w * 0.07f, head.y + w * 0.09f))
            drawCircle(Color(0xFF1B2B4B), w * 0.018f, Offset(head.x + w * 0.04f, head.y - w * 0.02f))
            if (state == FarmState.Matched) {
                // Proud little hearts
                for (k in 0 until 2) drawCircle(Color(0xFFFF6F91), w * 0.03f, Offset(head.x - w * 0.12f + k * w * 0.12f, head.y - w * 0.22f - k * w * 0.05f))
            }
        }
        // Letter badge on the chest
        Box(
            Modifier.padding(bottom = size * 0.04f, end = size * 0.02f).size(size * 0.5f),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(Color(0xFFFFFBEF), this.size.width / 2)
                drawCircle(if (state == FarmState.Matched) Color(0xFF3CCF6E) else Color(0xFFE9B949), this.size.width / 2, style = Stroke(this.size.width * 0.07f))
            }
            Text(text = letter, style = MaterialTheme.typography.titleLarge.baloo(), fontSize = (size.value * 0.4f).sp, color = Color(0xFF4A2E12))
        }
    }
}

/** A baby chick with a small letter on its tummy. */
@Composable
fun BabyChick(letter: String, size: Dp, state: FarmState, modifier: Modifier = Modifier) {
    Box(modifier.size(size, size * 1.05f), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            if (state == FarmState.Selected) drawOval(Color(0x88FFE27A), Offset(-w * 0.1f, h * 0.05f), Size(w * 1.2f, h * 0.95f))
            for (dx in listOf(0.38f, 0.6f)) {
                drawLine(Color(0xFFFF9F1C), Offset(w * dx, h * 0.84f), Offset(w * dx, h * 0.97f), w * 0.04f, StrokeCap.Round)
                drawLine(Color(0xFFFF9F1C), Offset(w * dx - w * 0.06f, h * 0.98f), Offset(w * dx + w * 0.07f, h * 0.98f), w * 0.035f, StrokeCap.Round)
            }
            val tone = if (state == FarmState.Wrong) Color(0xFFFFB38A) else Color(0xFFFFD84D)
            drawOval(Brush.verticalGradient(listOf(Color(0xFFFFE680), tone, Color(0xFFF0B429)), h * 0.1f, h * 0.9f), Offset(w * 0.1f, h * 0.2f), Size(w * 0.8f, h * 0.68f))
            drawOval(Color(0x22E58E00), Offset(w * 0.1f, h * 0.45f), Size(w * 0.3f, h * 0.25f)) // wing
            drawPath(Path().apply { moveTo(w * 0.5f, h * 0.0f); lineTo(w * 0.46f, h * 0.12f); lineTo(w * 0.58f, h * 0.1f); close() }, Color(0xFFF0B429)) // tuft
            drawPath(Path().apply { moveTo(w * 0.8f, h * 0.36f); lineTo(w * 0.97f, h * 0.41f); lineTo(w * 0.8f, h * 0.47f); close() }, Color(0xFFFFA726))
            drawCircle(Color(0xFF1B2B4B), w * 0.035f, Offset(w * 0.66f, h * 0.34f))
            drawCircle(Color.White, w * 0.012f, Offset(w * 0.67f, h * 0.33f))
            drawCircle(Color(0x66FF6F91), w * 0.05f, Offset(w * 0.55f, h * 0.45f))
        }
        Box(Modifier.padding(top = size * 0.26f).size(size * 0.5f), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(Color(0xFFFFFBEF), this.size.width / 2)
                drawCircle(if (state == FarmState.Matched) Color(0xFF3CCF6E) else Color(0xFFE9B949), this.size.width / 2, style = Stroke(this.size.width * 0.08f))
            }
            Text(text = letter, style = MaterialTheme.typography.titleLarge.baloo(), fontSize = (size.value * 0.38f).sp, color = Color(0xFF4A2E12))
        }
    }
}
