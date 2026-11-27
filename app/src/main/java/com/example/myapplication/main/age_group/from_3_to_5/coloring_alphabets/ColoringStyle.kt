package com.example.myapplication.main.age_group.from_3_to_5.coloring_alphabets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.myapplication.main.common.contactShadow
import com.example.myapplication.main.common.hash
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Coloring Alphabets as an art studio: warm paper with soft paint splats in the margins, white paper cards
// with a lilac lip, and a white paint palette. Same family as the other Letter games, with its own look.

private val SplatColors = listOf(
    Color(0xFFFF6F91), Color(0xFF4DA3FF), Color(0xFFFFC233), Color(0xFF3CCF6E), Color(0xFF9C5BD6), Color(0xFFFF8A3D)
)

/** Warm paper with big soft paint splats at the edges and a little confetti. */
@Composable
fun ColoringBackdrop() {
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(Color(0xFFFFFCF7), Color(0xFFFFF1E4)), 0f, h))
        // Splats sit in the margins, so the drawing area stays calm
        drawSplat(Offset(w * 0.02f, h * 0.97f), h * 0.2f, SplatColors[0], 0)
        drawSplat(Offset(w * 0.5f, h * 1.04f), h * 0.14f, SplatColors[2], 1)
        drawSplat(Offset(w * 0.985f, h * 0.9f), h * 0.17f, SplatColors[4], 2)
        drawSplat(Offset(w * 0.01f, h * 0.38f), h * 0.1f, SplatColors[3], 3)
        drawSplat(Offset(w * 0.62f, h * -0.03f), h * 0.1f, SplatColors[1], 4)
        for (k in 0 until 22) {
            drawCircle(
                SplatColors[k % SplatColors.size].copy(alpha = 0.28f), h * (0.006f + 0.006f * hash(k + 40)),
                Offset(w * hash(k * 3 + 1), h * hash(k * 5 + 2))
            )
        }
    }
}

/** One paint splat: a blob, flecks around it and a drip. */
private fun DrawScope.drawSplat(c: Offset, r: Float, color: Color, seed: Int) {
    val a = 0.2f
    drawCircle(color.copy(alpha = a), r, c)
    for (k in 0 until 7) {
        val ang = (k * 51f + hash(seed * 9 + k) * 30f) * PI.toFloat() / 180f
        val d = r * (1.25f + 0.3f * hash(seed * 7 + k + 3))
        drawCircle(color.copy(alpha = a), r * (0.1f + 0.12f * hash(seed * 5 + k + 8)), Offset(c.x + cos(ang) * d, c.y + sin(ang) * d))
    }
    drawRoundRect(color.copy(alpha = a), Offset(c.x - r * 0.1f, c.y), Size(r * 0.2f, r * 1.5f), CornerRadius(r * 0.1f))
    drawCircle(color.copy(alpha = a), r * 0.13f, Offset(c.x, c.y + r * 1.5f))
}

/** A white paper card with a lilac lip and a soft shadow on the page. */
fun Modifier.coloringCard(corner: Dp = 20.dp, lip: Dp = 6.dp): Modifier = this
    .contactShadow()
    .drawBehind { drawRoundRect(Color(0xFFD8CFF0), Offset(0f, lip.toPx()), size, CornerRadius(corner.toPx())) }
    .clip(RoundedCornerShape(corner))
    .background(Color.White)
