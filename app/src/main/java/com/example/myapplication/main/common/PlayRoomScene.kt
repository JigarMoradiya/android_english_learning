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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.baloo
import kotlin.math.sin

// The "toy playroom" look for build-the-word games: a cosy room with a window and a rug, a wooden
// shelf with cubby-holes for the word, and chunky alphabet blocks to drag into them. Drawn in code,
// same as iOS PlayRoomScene.swift.

private val BlockColors = listOf(
    Color(0xFFE5484D), Color(0xFF2FA3E6), Color(0xFFFFC72C), Color(0xFF3CCF6E), Color(0xFFB57BFF), Color(0xFFFF8A3D)
)

/** Playroom: striped wallpaper, a window onto a sunny day, a picture rail, a floor and a round rug. */
@Composable
fun PlayRoomBackdrop(modifier: Modifier = Modifier) {
    val time by rememberSceneTime()
    Canvas(modifier.fillMaxSize()) { drawRoomBackdrop(time) }
}

private fun DrawScope.drawRoomBackdrop(time: Float) {
    val w = size.width
    val h = size.height
    // upright the screen is tall: clouds follow a landscape-like height so they are not giant (landscape: unchanged)
    val hu = if (h > w) w else h
    val floorY = h * 0.78f
    // Wallpaper: warm cream with soft vertical stripes and little stars
    drawRect(Color(0xFFFFEFD2), Offset.Zero, Size(w, floorY))
    var x = 0f
    var i = 0
    while (x < w) {
        if (i % 2 == 0) drawRect(Color(0x22F5A25D), Offset(x, 0f), Size(h * 0.09f, floorY))
        x += h * 0.09f
        i++
    }
    for (k in 0 until 18) {
        val sx = hash(k * 5 + 1) * w
        val sy = hash(k * 7 + 3) * floorY * 0.9f
        drawCircle(Color(0x33FFFFFF), h * 0.008f, Offset(sx, sy))
    }
    // Window onto a sunny day, top left
    val wx = w * 0.04f
    val wy = h * 0.2f
    val ww = h * 0.36f
    val wh = h * 0.34f
    drawRoundRect(Color(0xFFFFFFFF), Offset(wx - h * 0.02f, wy - h * 0.02f), Size(ww + h * 0.04f, wh + h * 0.04f), CornerRadius(h * 0.03f))
    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF86CCFA), Color(0xFFE6F6FF)), wy, wy + wh), Offset(wx, wy), Size(ww, wh), CornerRadius(h * 0.02f))
    drawCircle(Color(0xFFFFE27A), h * 0.045f, Offset(wx + ww * 0.72f, wy + wh * 0.28f))
    cloud(wx + ww * 0.34f + sin(time * 0.4f) * h * 0.01f, wy + wh * 0.4f, hu * 0.045f)
    drawRect(Color(0xFFFFFFFF), Offset(wx + ww / 2 - h * 0.006f, wy), Size(h * 0.012f, wh))
    drawRect(Color(0xFFFFFFFF), Offset(wx, wy + wh / 2 - h * 0.006f), Size(ww, h * 0.012f))
    drawRoundRect(Color(0xFFE0B04A), Offset(wx - h * 0.03f, wy + wh + h * 0.01f), Size(ww + h * 0.06f, h * 0.02f), CornerRadius(h * 0.01f))
    // Bunting along the top of the wall
    val bunting = Path().apply {
        moveTo(0f, h * 0.05f)
        quadraticBezierTo(w * 0.5f, h * 0.16f, w, h * 0.05f)
    }
    drawPath(bunting, Color(0xFF8A5A33), style = Stroke(h * 0.004f))
    for (k in 0 until 16) {
        val t = (k + 0.5f) / 16f
        val px = w * t
        val py = h * 0.05f + (h * 0.11f) * 4f * t * (1f - t) * 0.5f
        val flag = Path().apply { moveTo(px - h * 0.022f, py); lineTo(px + h * 0.022f, py); lineTo(px, py + h * 0.05f); close() }
        drawPath(flag, BlockColors[k % BlockColors.size])
    }
    // Skirting board, wooden floor boards and a round rug
    drawRect(Color(0xFFFFFFFF), Offset(0f, floorY - h * 0.02f), Size(w, h * 0.02f))
    drawRect(Brush.verticalGradient(listOf(Color(0xFFE9B97A), Color(0xFFD39A55)), floorY, h), Offset(0f, floorY), Size(w, h - floorY))
    var fy = floorY + h * 0.07f
    while (fy < h) {
        drawRect(Color(0x22000000), Offset(0f, fy), Size(w, h * 0.004f))
        fy += h * 0.07f
    }
    drawOval(Color(0x22000000), Offset(w * 0.2f, h * 0.88f), Size(w * 0.6f, h * 0.15f))
    drawOval(Brush.horizontalGradient(listOf(Color(0xFFFF8A9E), Color(0xFFFFB3BF), Color(0xFFFF8A9E)), w * 0.2f, w * 0.8f), Offset(w * 0.2f, h * 0.86f), Size(w * 0.6f, h * 0.15f))
    drawOval(Color(0x66FFFFFF), Offset(w * 0.25f, h * 0.88f), Size(w * 0.5f, h * 0.11f), style = Stroke(h * 0.006f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(h * 0.03f, h * 0.02f))))
}

enum class CubbyState { Empty, Filled, Right, Wrong }

/** A wooden cubby-hole on the shelf: a dark recess with a dashed outline while empty, or the block sitting in it. */
@Composable
fun ShelfCubby(letter: String?, size: Dp, state: CubbyState, colorIndex: Int, modifier: Modifier = Modifier) {
    Box(modifier.size(size, size * 1.1f), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            // Recess: dark back panel with an inner shadow along the top
            drawRoundRect(Color(0xFFB97A3C), Offset.Zero, Size(w, h), CornerRadius(w * 0.1f))
            drawRoundRect(Color(0xFF8A5A2E), Offset(w * 0.06f, w * 0.06f), Size(w * 0.88f, h - w * 0.1f), CornerRadius(w * 0.07f))
            drawRoundRect(Brush.verticalGradient(listOf(Color(0x66000000), Color.Transparent), w * 0.06f, w * 0.4f), Offset(w * 0.06f, w * 0.06f), Size(w * 0.88f, w * 0.34f), CornerRadius(w * 0.07f))
            if (state == CubbyState.Empty) {
                drawRoundRect(Color(0x99FFFFFF), Offset(w * 0.14f, w * 0.14f), Size(w * 0.72f, h - w * 0.26f), CornerRadius(w * 0.06f),
                    style = Stroke(w * 0.03f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(w * 0.09f, w * 0.06f))))
            }
        }
        if (state != CubbyState.Empty && letter != null) {
            ToyBlock(letter, size * 0.78f, colorIndex, state = if (state == CubbyState.Wrong) BlockState.Wrong else if (state == CubbyState.Right) BlockState.Right else BlockState.Normal)
        }
    }
}

enum class BlockState { Normal, Wrong, Right }

/** A chunky wooden alphabet block: bevelled sides, a lighter top face, a printed letter and a lip underneath. */
@Composable
fun ToyBlock(letter: String, size: Dp, colorIndex: Int, modifier: Modifier = Modifier, state: BlockState = BlockState.Normal) {
    val base = when (state) {
        BlockState.Wrong -> Color(0xFFFF7A6E)
        BlockState.Right -> Color(0xFF3CCF6E)
        BlockState.Normal -> BlockColors[colorIndex.mod(BlockColors.size)]
    }
    Box(modifier.size(size, size * 1.08f), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val face = h - w * 0.1f
            // Lip (the block's depth), then the face with a bevel
            drawRoundRect(Color(0x55000000).compositeOver(base), Offset(0f, w * 0.1f), Size(w, face), CornerRadius(w * 0.16f))
            drawRoundRect(base, Offset.Zero, Size(w, face), CornerRadius(w * 0.16f))
            drawRoundRect(Brush.verticalGradient(listOf(Color(0x55FFFFFF), Color.Transparent), 0f, face * 0.5f), Offset.Zero, Size(w, face), CornerRadius(w * 0.16f))
            drawRoundRect(Color(0x33FFFFFF), Offset(w * 0.07f, w * 0.07f), Size(w * 0.86f, face - w * 0.14f), CornerRadius(w * 0.11f), style = Stroke(w * 0.025f))
            // Printed letter plaque
            drawCircle(Color(0x33FFFFFF), w * 0.32f, Offset(w / 2, face / 2))
        }
        Text(
            text = letter,
            style = MaterialTheme.typography.titleLarge.baloo(),
            fontSize = (size.value * 0.55f).sp,
            color = Color.White,
            modifier = Modifier.padding(bottom = size * 0.06f)
        )
    }
}

private fun Color.compositeOver(background: Color): Color {
    val a = this.alpha
    return Color(
        red = this.red * a + background.red * (1f - a),
        green = this.green * a + background.green * (1f - a),
        blue = this.blue * a + background.blue * (1f - a),
        alpha = 1f
    )
}
