package com.example.myapplication.main.age_group.from_3_to_5.alphabet_tracing.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.myapplication.main.common.contactShadow
import com.example.myapplication.ui.theme.baloo

// Alphabet Tracing on a butter wall and a wooden desk: the tracing sheet is paper held down with two
// strips of washi tape, the letter guide and the picture sit on cream cards, and the phonics and the
// word are on colour pills. Same family as the other Letter games, with its own paper-on-a-desk look.

/** A sheet of paper lying on the desk, taped at the top corners. Content (guide lines, canvases) goes inside. */
@Composable
fun TracingPaper(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(modifier.contactShadow()) {
        Box(
            Modifier
                .matchParentSize()
                .drawBehind { drawRoundRect(Color(0xFFD9C79C), Offset(0f, 6.dp.toPx()), size, CornerRadius(16.dp.toPx())) }
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White),
            content = content
        )
        // Washi tape across the two top corners, sticking out over the edge of the sheet
        Canvas(Modifier.matchParentSize()) {
            val tapeW = 64.dp.toPx()
            val tapeH = 24.dp.toPx()
            for ((cx, angle, color) in listOf(
                Triple(6.dp.toPx(), -38f, Color(0xE6FFC94D)),
                Triple(size.width - 6.dp.toPx(), 38f, Color(0xE6FF8FB1))
            )) {
                rotate(angle, Offset(cx, 4.dp.toPx())) {
                    drawRect(color, Offset(cx - tapeW / 2, 4.dp.toPx() - tapeH / 2), Size(tapeW, tapeH))
                    drawRect(Color(0x33FFFFFF), Offset(cx - tapeW / 2, 4.dp.toPx() - tapeH / 2), Size(tapeW, tapeH / 3))
                }
            }
        }
    }
}

/** A cream card standing on the desk, wrapping its content (the letter guide, the picture). */
@Composable
fun TracingCard(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier
            .contactShadow()
            .drawBehind { drawRoundRect(Color(0xFFE6D3A3), Offset(0f, 6.dp.toPx()), size, CornerRadius(20.dp.toPx())) }
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFFFFFDF6), Color(0xFFFFF3D6))))
            .padding(horizontal = 18.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
        content = content
    )
}

/** A rounded pill in the letter's colour, for the phonics sound and the word. */
@Composable
fun TracingPill(text: String, color: Color, textColor: Color = Color.White, modifier: Modifier = Modifier) {
    Box(
        modifier
            .wrapContentSize()
            .drawBehind { drawRoundRect(color.copy(alpha = 1f).let { Color(it.red * 0.72f, it.green * 0.72f, it.blue * 0.72f) }, Offset(0f, 4.dp.toPx()), size, CornerRadius(size.height / 2)) }
            .clip(RoundedCornerShape(50))
            .background(color)
            .padding(horizontal = 18.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = textColor, style = MaterialTheme.typography.titleLarge.baloo())
    }
}
