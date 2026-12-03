package com.example.myapplication.main.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// The lesson pages (Opposite Words, Singular & Plural) as a page of a school notebook: ruled paper with a red
// margin line and punched holes, the explanations as sticky notes taped on, the examples as flash cards.

/** Ruled notebook paper: faint blue lines, a red margin line and punched holes down the left edge. */
@Composable
fun LessonNotebookBackdrop() {
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(Color(0xFFFFFCF5), Color(0xFFFFF3DF)), 0f, h))
        var y = h * 0.16f
        while (y < h) {
            drawLine(Color(0xFFA9CCEE).copy(alpha = 0.45f), Offset(0f, y), Offset(w, y), 1.5.dp.toPx())
            y += h * 0.075f
        }
        drawLine(Color(0xFFF29A9A).copy(alpha = 0.55f), Offset(w * 0.045f, 0f), Offset(w * 0.045f, h), 2.dp.toPx())
        for (f in listOf(0.2f, 0.5f, 0.8f)) {
            val c = Offset(w * 0.018f, h * f)
            drawCircle(Color(0xFFE9DCC8), h * 0.02f, c)
            drawCircle(Color(0x22000000), h * 0.02f, c, style = androidx.compose.ui.graphics.drawscope.Stroke(1.5.dp.toPx()))
        }
    }
}

/** A sticky note: a pastel square with a slight tilt, a soft shadow and a strip of tape across the top. */
fun Modifier.stickyNote(color: Color, tilt: Float = 0f, corner: Dp = 10.dp): Modifier = this
    .rotate(tilt)
    .contactShadow()
    .drawWithContent {
        drawContent()
        // Tape across the top edge, half over the note
        rotate(-3f, Offset(size.width / 2, 0f)) {
            drawRect(Color(0xCCFFFFFF).copy(alpha = 0.7f), Offset(size.width / 2 - 28.dp.toPx(), -8.dp.toPx()), Size(56.dp.toPx(), 16.dp.toPx()))
        }
    }
    .clip(RoundedCornerShape(corner))
    .background(color)

/** A candy surface: a [face] with a flat [lip] colour showing underneath. The lip height is added to the layout. */
fun Modifier.candyCard(lip: Color, face: Color = Color.White, corner: Dp = 16.dp, lipSize: Dp = 4.dp): Modifier = this
    .padding(bottom = lipSize)
    .drawBehind { drawRoundRect(lip, Offset(0f, lipSize.toPx()), size, CornerRadius(corner.toPx())) }
    .clip(RoundedCornerShape(corner))
    .background(face)

/** Same as [candyCard] but the face is a gradient [brush]. */
fun Modifier.candyBox(lip: Color, brush: androidx.compose.ui.graphics.Brush, corner: Dp = 16.dp, lipSize: Dp = 4.dp): Modifier = this
    .padding(bottom = lipSize)
    .drawBehind { drawRoundRect(lip, Offset(0f, lipSize.toPx()), size, CornerRadius(corner.toPx())) }
    .clip(RoundedCornerShape(corner))
    .background(brush)

/** A flash card: white with a [lip] in the card colour underneath and a soft shadow. */
fun Modifier.flashCard(lip: Color, corner: Dp = 16.dp, lipSize: Dp = 6.dp): Modifier = this
    .contactShadow()
    .drawBehind { drawRoundRect(lerp(lip, Color.Black, 0.15f), Offset(0f, lipSize.toPx()), size, CornerRadius(corner.toPx())) }
    .clip(RoundedCornerShape(corner))
    .background(Color.White)
