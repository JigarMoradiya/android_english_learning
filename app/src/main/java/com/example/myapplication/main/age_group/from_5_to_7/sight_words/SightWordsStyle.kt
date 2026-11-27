package com.example.myapplication.main.age_group.from_5_to_7.sight_words

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.myapplication.main.common.hash

// Sight Words as a wall of speech bubbles: a warm peach page with faint speech bubbles floating on it, the word
// on a big flash card and the sentences as flash cards. Same family as the other Word games, its own look.

/** Warm peach with faint speech bubbles of different sizes scattered around the edges. */
@Composable
fun SightWordsBackdrop() {
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(Color(0xFFFFEAD8), Color(0xFFFFD8C6)), 0f, h))
        for (k in 0 until 9) {
            val bw = h * (0.16f + 0.12f * hash(k + 3))
            val bh = bw * 0.62f
            val x = w * (0.03f + 0.86f * hash(k * 5 + 1))
            val y = h * (0.04f + 0.82f * hash(k * 7 + 2))
            bubble(Offset(x, y), bw, bh, flip = k % 2 == 0, Color.White.copy(alpha = 0.32f))
        }
    }
}

private fun DrawScope.bubble(topLeft: Offset, w: Float, h: Float, flip: Boolean, color: Color) {
    drawRoundRect(color, topLeft, Size(w, h), CornerRadius(h * 0.4f))
    val tail = Path().apply {
        val tx = if (flip) topLeft.x + w * 0.2f else topLeft.x + w * 0.8f
        moveTo(tx - h * 0.18f, topLeft.y + h * 0.9f)
        lineTo(tx + (if (flip) -h * 0.1f else h * 0.1f), topLeft.y + h * 1.28f)
        lineTo(tx + h * 0.18f, topLeft.y + h * 0.9f)
        close()
    }
    drawPath(tail, color)
}
