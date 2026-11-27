package com.example.myapplication.main.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// A calm indoor "display shelf" look for menu pages: a warm wall with a faint dot pattern, and a
// wooden shelf the cards stand on. Same as iOS PlayShelfScene.swift.

/** Warm cream wall with soft polka dots. */
@Composable
fun PlayWallBackdrop(
    modifier: Modifier = Modifier,
    top: Color = Color(0xFFFFF4E0),
    bottom: Color = Color(0xFFFFE2BC)
) {
    Canvas(modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(top, bottom)), size = Size(w, h))
        val step = h / 7f
        var row = 0
        var y = step * 0.5f
        while (y < h + step) {
            var x = if (row % 2 == 0) step * 0.5f else step
            while (x < w + step) {
                drawCircle(Color(0x33FFFFFF), step * 0.16f, Offset(x, y))
                x += step
            }
            y += step * 0.75f
            row++
        }
        // Soft light from above
        drawRect(Brush.verticalGradient(listOf(Color(0x33FFFFFF), Color.Transparent), 0f, h * 0.5f), size = Size(w, h * 0.5f))
    }
}

/** A chunky wooden shelf plank. Put it behind the cards, aligned to their bottom edge. */
@Composable
fun PlayShelf(modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxWidth().height(34.dp)) {
        val w = size.width
        val h = size.height
        val top = h * 0.42f // the lit top surface; below it the plank's front face
        val r = CornerRadius(8.dp.toPx())
        // Drop shadow on the wall
        drawRoundRect(Color(0x22000000), Offset(6.dp.toPx(), 6.dp.toPx()), Size(w - 12.dp.toPx(), h), r)
        // Front face
        drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFC98B4B), Color(0xFFA9692F)), top, h), Offset(0f, top - 4.dp.toPx()), Size(w, h - top + 4.dp.toPx()), r)
        // Top surface
        drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFF1C991), Color(0xFFE2A866)), 0f, top), Offset(0f, 0f), Size(w, top + 2.dp.toPx()), r)
        // Wood grain
        for (k in 1..5) {
            val gx = w * k / 6f
            drawLine(Color(0x22703A12), Offset(gx - 24.dp.toPx(), top + 6.dp.toPx()), Offset(gx + 24.dp.toPx(), top + 6.dp.toPx()), 2.dp.toPx())
        }
    }
}
