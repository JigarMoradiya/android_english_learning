package com.example.myapplication.main.age_group.from_5_to_7.vocabulary_building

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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.myapplication.main.common.contactShadow
import com.example.myapplication.main.common.hash
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

// Vocabulary Building as a classroom chalkboard: a green board in a wooden frame with eraser smudges and
// chalk doodles in the margins, and candy word cards pinned on it. Same family as the other Word games, its own look.

private val Chalk = Color(0xFFFFF8E1)

@Composable
fun ChalkboardBackdrop() {
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(Brush.radialGradient(listOf(Color(0xFF3B7C6C), Color(0xFF24594E)), Offset(w / 2, h / 2), max(w, h) * 0.75f))
        // Eraser smudges
        for (k in 0 until 8) {
            val x = w * (0.05f + 0.6f * hash(k * 3 + 1))
            val y = h * (0.1f + 0.8f * hash(k * 5 + 2))
            drawLine(Color.White.copy(alpha = 0.045f), Offset(x, y), Offset(x + w * 0.28f, y + h * 0.02f), h * 0.07f, StrokeCap.Round)
        }
        // Chalk doodles in the margins: stars, a squiggle, an arrow, little rings
        val s = h * 0.045f
        drawChalkStar(Offset(w * 0.035f, h * 0.55f), s)
        drawChalkStar(Offset(w * 0.965f, h * 0.2f), s * 0.8f)
        drawChalkStar(Offset(w * 0.5f, h * 0.965f), s * 0.6f)
        val squig = Path().apply {
            val x0 = w * 0.78f
            val y0 = h * 0.955f
            moveTo(x0, y0)
            for (i in 1..14) lineTo(x0 + i * w * 0.012f, y0 + sin(i * 1.1f) * h * 0.012f)
        }
        drawPath(squig, Chalk.copy(alpha = 0.3f), style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        val arrow = Path().apply {
            moveTo(w * 0.04f, h * 0.9f)
            quadraticBezierTo(w * 0.09f, h * 0.8f, w * 0.14f, h * 0.88f)
            moveTo(w * 0.14f, h * 0.88f); lineTo(w * 0.128f, h * 0.835f)
            moveTo(w * 0.14f, h * 0.88f); lineTo(w * 0.103f, h * 0.872f)
        }
        drawPath(arrow, Chalk.copy(alpha = 0.3f), style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        for (k in 0 until 6) {
            drawCircle(Chalk.copy(alpha = 0.22f), h * (0.01f + 0.008f * hash(k + 60)), Offset(w * (0.03f + 0.94f * hash(k * 7 + 9)), h * (0.06f + 0.9f * hash(k * 11 + 4))), style = Stroke(2.dp.toPx()))
        }
        // Wooden frame
        val f = 9.dp.toPx()
        val wood = Color(0xFFB0763C)
        drawRect(wood, Offset.Zero, Size(w, f))
        drawRect(wood, Offset(0f, h - f), Size(w, f))
        drawRect(wood, Offset.Zero, Size(f, h))
        drawRect(wood, Offset(w - f, 0f), Size(f, h))
        val inner = Color(0x55FFE2B8)
        drawRect(inner, Offset(f, f), Size(w - 2 * f, 2.dp.toPx()))
        drawRect(inner, Offset(f, f), Size(2.dp.toPx(), h - 2 * f))
        drawRect(Color(0x33000000), Offset(f, h - f - 3.dp.toPx()), Size(w - 2 * f, 3.dp.toPx()))
    }
}

private fun DrawScope.drawChalkStar(c: Offset, r: Float) {
    val path = Path()
    for (k in 0 until 10) {
        val rad = if (k % 2 == 0) r else r * 0.45f
        val a = (-90f + k * 36f) * PI.toFloat() / 180f
        val x = c.x + cos(a) * rad
        val y = c.y + sin(a) * rad
        if (k == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, Chalk.copy(alpha = 0.32f), style = Stroke(2.5.dp.toPx(), join = StrokeJoin.Round))
}

/** A word card pinned on the board: [face] with a darker [lip] underneath and a soft shadow. */
fun Modifier.vocabCard(face: Color, lip: Color, corner: Dp = 16.dp, lipSize: Dp = 6.dp): Modifier = this
    .contactShadow()
    .drawBehind { drawRoundRect(lip, Offset(0f, lipSize.toPx()), size, CornerRadius(corner.toPx())) }
    .clip(RoundedCornerShape(corner))
    .background(face)

fun darker(c: Color, amount: Float = 0.25f): Color = lerp(c.copy(alpha = 1f), Color.Black, amount)
