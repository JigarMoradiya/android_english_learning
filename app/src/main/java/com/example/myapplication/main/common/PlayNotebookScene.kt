package com.example.myapplication.main.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate

// The "notebook page" look for line-drawing games: warm paper, faint blue ruled lines, a pink margin,
// punch holes and two strips of washi tape. Deliberately quiet so the letters and pictures are what
// the eye lands on. Same as iOS PlayNotebookScene.swift.

@Composable
fun PlayNotebookBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxSize()) { drawNotebook() }
}

private fun DrawScope.drawNotebook() {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFFF9EA), Color(0xFFFFF2D6))), size = Size(w, h))
    // Ruled lines
    val step = h / 11f
    var y = step * 1.5f
    while (y < h) {
        drawLine(Color(0x2A5C9BE0), Offset(0f, y), Offset(w, y), 2.5f)
        y += step
    }
    // Margin
    drawLine(Color(0x38E5606E), Offset(w * 0.075f, 0f), Offset(w * 0.075f, h), 3f)
    // Punch holes
    for (f in listOf(0.2f, 0.5f, 0.8f)) {
        drawCircle(Color(0xFFEBDDBB), h * 0.026f, Offset(w * 0.03f, h * f))
    }
    // Washi tape
    rotate(-6f, Offset(w * 0.3f, 0f)) {
        drawRect(Color(0x66FF9DB4), Offset(w * 0.24f, -h * 0.02f), Size(w * 0.12f, h * 0.06f))
    }
    rotate(5f, Offset(w * 0.78f, 0f)) {
        drawRect(Color(0x669AD8F5), Offset(w * 0.72f, -h * 0.02f), Size(w * 0.12f, h * 0.06f))
    }
}
