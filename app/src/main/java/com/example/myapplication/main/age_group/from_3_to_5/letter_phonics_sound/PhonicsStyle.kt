package com.example.myapplication.main.age_group.from_3_to_5.letter_phonics_sound

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.myapplication.main.common.hash
import com.example.myapplication.main.common.rememberSceneTime
import kotlin.math.sin
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.myapplication.main.common.contactShadow

// Letter Phonics Sound on a periwinkle wall and a wooden table: white candy cards with a lavender lip,
// colourful candy letter tiles, a round candy speaker button. Same family as the other Letter games.

/** Candy colours for the letter tiles (shared by the learn grid and the practice answers). No blue or purple: the backdrops are blue and violet. */
val PhonicsCandy = listOf(
    Color(0xFFFF6F91), Color(0xFFFFB02E), Color(0xFF3CCF6E), Color(0xFFFF8A3D), Color(0xFFE5484D), Color(0xFF8BC34A)
)

fun phonicsCandyFor(letter: String): Color = PhonicsCandy[((letter.firstOrNull()?.code ?: 0)).mod(PhonicsCandy.size)]

/** A white card standing on the table, with a lavender lip underneath. */
fun Modifier.phonicsCard(corner: Dp = 20.dp, lip: Dp = 6.dp): Modifier = this
    .contactShadow()
    .drawBehind { drawRoundRect(Color(0xFFC9CEF0), Offset(0f, lip.toPx()), size, CornerRadius(corner.toPx())) }
    .clip(RoundedCornerShape(corner))
    .background(Brush.verticalGradient(listOf(Color.White, Color(0xFFF1F2FF))))

/** A candy tile in [color]: lit face and a darker lip underneath. */
fun Modifier.phonicsTile(color: Color, corner: Dp, lip: Dp = 5.dp): Modifier = this
    .drawBehind { drawRoundRect(lerp(color, Color.Black, 0.3f), Offset(0f, lip.toPx()), size, CornerRadius(corner.toPx())) }
    .clip(RoundedCornerShape(corner))
    .background(Brush.verticalGradient(listOf(lerp(color, Color.White, 0.3f), color)))

/**
 * The sound stage: an indigo-to-sky gradient with sound rings pulsing out from the right and music notes
 * drifting up. A full-screen scene of its own (no wall and table), since this module is all about sound.
 */
@Composable
fun PhonicsSoundBackdrop() {
    val time by rememberSceneTime()
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(Color(0xFF5B52E6), Color(0xFF3F86F0), Color(0xFF38B6F2)), 0f, h))
        // Sound rings pulsing out from the right
        val c = Offset(w * 0.78f, h * 0.55f)
        for (k in 0 until 5) {
            val t = ((time * 0.35f + k * 0.2f) % 1f)
            val r = h * (0.12f + 0.9f * t)
            drawCircle(Color.White.copy(alpha = 0.16f * (1f - t)), r, c, style = Stroke(3.dp.toPx()))
        }
        // Music notes drifting up
        for (k in 0 until 9) {
            val speed = 0.018f + hash(k + 3) * 0.02f
            val t = (hash(k * 5 + 1) + time * speed) % 1f
            val x = w * (0.04f + 0.92f * hash(k * 7 + 2)) + sin(time * 0.9f + k) * h * 0.02f
            val y = h * (1.1f - 1.25f * t)
            val r = h * (0.018f + 0.012f * hash(k + 11))
            drawMusicNote(Offset(x, y), r, Color.White.copy(alpha = 0.22f), double = k % 3 == 0)
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawMusicNote(p: Offset, r: Float, color: Color, double: Boolean) {
    fun note(at: Offset) {
        rotate(-20f, at) { drawOval(color, Offset(at.x - r * 0.7f, at.y - r * 0.5f), Size(r * 1.4f, r)) }
        drawLine(color, Offset(at.x + r * 0.62f, at.y - r * 0.1f), Offset(at.x + r * 0.62f, at.y - r * 3.4f), r * 0.22f, StrokeCap.Round)
    }
    note(p)
    if (double) {
        val q = Offset(p.x + r * 2.6f, p.y - r * 0.5f)
        note(q)
        drawLine(color, Offset(p.x + r * 0.62f, p.y - r * 3.4f), Offset(q.x + r * 0.62f, q.y - r * 3.4f), r * 0.5f, StrokeCap.Round)
    } else {
        val flag = Path().apply {
            moveTo(p.x + r * 0.62f, p.y - r * 3.4f)
            quadraticBezierTo(p.x + r * 2.2f, p.y - r * 2.7f, p.x + r * 1.4f, p.y - r * 1.5f)
        }
        drawPath(flag, color, style = Stroke(r * 0.3f, cap = StrokeCap.Round))
    }
}

/**
 * The listening game: a violet-to-pink scene with radar rings pulsing out around the speaker, bubbles rising
 * and twinkling stars. Its own look, so the practice page is not a copy of the learn page's sound stage.
 */
@Composable
fun PhonicsListenBackdrop() {
    val time by rememberSceneTime()
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(Color(0xFF8A4FE0), Color(0xFFC553C8), Color(0xFFF2699E)), 0f, h))
        // Radar rings around the speaker button
        val c = Offset(w * 0.745f, h * 0.36f)
        for (k in 0 until 4) {
            val t = ((time * 0.45f + k * 0.25f) % 1f)
            drawCircle(Color.White.copy(alpha = 0.22f * (1f - t)), h * (0.1f + 0.75f * t), c, style = Stroke(3.dp.toPx()))
        }
        // Bubbles rising
        for (k in 0 until 12) {
            val t = (hash(k * 5 + 1) + time * (0.02f + hash(k + 4) * 0.025f)) % 1f
            val x = w * (0.03f + 0.94f * hash(k * 7 + 2)) + sin(time * 0.8f + k) * h * 0.015f
            val y = h * (1.08f - 1.2f * t)
            drawCircle(Color.White.copy(alpha = 0.2f), h * (0.012f + 0.02f * hash(k + 9)), Offset(x, y), style = Stroke(2.dp.toPx()))
        }
        // Twinkling stars
        for (k in 0 until 10) {
            val sx = w * hash(k * 3 + 5)
            val sy = h * hash(k * 11 + 7)
            val a = 0.15f + 0.25f * (0.5f + 0.5f * sin(time * 1.6f + k * 1.7f))
            val r = h * 0.012f
            drawLine(Color.White.copy(alpha = a), Offset(sx - r, sy), Offset(sx + r, sy), 2.dp.toPx(), StrokeCap.Round)
            drawLine(Color.White.copy(alpha = a), Offset(sx, sy - r), Offset(sx, sy + r), 2.dp.toPx(), StrokeCap.Round)
        }
    }
}
