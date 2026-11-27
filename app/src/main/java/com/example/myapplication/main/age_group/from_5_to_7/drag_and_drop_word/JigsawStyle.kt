package com.example.myapplication.main.age_group.from_5_to_7.drag_and_drop_word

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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.myapplication.main.common.contactShadow
import com.example.myapplication.main.common.hash

// Word Jigsaw as a puzzle mat: a teal board with faint puzzle pieces scattered on it, the empty word slots as
// pale outlines, and the letters as candy puzzle tiles (a knob on the side) in warm colours.

private val TileColors = listOf(
    Color(0xFFFF5C8A), Color(0xFFFFB02E), Color(0xFFFF8A3D), Color(0xFFE5484D), Color(0xFFD63FAC), Color(0xFF9C5BD6)
)

// Cooler tiles for the peach board of Missing Letter
private val CoolTileColors = listOf(
    Color(0xFF7C5CE0), Color(0xFF14A39A), Color(0xFF3B82F6), Color(0xFFD63FAC), Color(0xFF2E9E5B), Color(0xFF5B6CF0)
)

fun jigsawColorFor(letter: String, cool: Boolean = false): Color {
    val tones = if (cool) CoolTileColors else TileColors
    return tones[((letter.firstOrNull()?.code ?: 0)).mod(tones.size)]
}

/** A teal puzzle board with faint puzzle pieces lying about. */
@Composable
fun JigsawBackdrop(top: Color = Color(0xFF8FE3D6), bottom: Color = Color(0xFF4CC3B5)) {
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(top, bottom), 0f, h))
        for (k in 0 until 12) {
            val s = h * (0.11f + 0.08f * hash(k + 3))
            val x = w * (0.03f + 0.9f * hash(k * 5 + 1))
            val y = h * (0.04f + 0.82f * hash(k * 7 + 2))
            rotate((hash(k * 3 + 9) - 0.5f) * 50f, Offset(x + s / 2, y + s / 2)) {
                val c = Color.White.copy(alpha = 0.14f)
                drawRoundRect(c, Offset(x, y), Size(s, s), CornerRadius(s * 0.18f))
                drawCircle(c, s * 0.2f, Offset(x + s, y + s / 2))      // a knob on the right
                drawCircle(c, s * 0.2f, Offset(x + s / 2, y + s))      // and one underneath
            }
        }
    }
}

/** A candy puzzle tile in [color]: lit face, a darker lip underneath and a small knob on the right side. */
fun Modifier.jigsawTile(color: Color, corner: Dp = 12.dp, lip: Dp = 5.dp): Modifier = this
    .contactShadow()
    .drawBehind {
        drawRoundRect(lerp(color, Color.Black, 0.3f), Offset(0f, lip.toPx()), size, CornerRadius(corner.toPx()))
        // The knob, sticking out of the right edge
        val r = size.height * 0.11f
        drawCircle(lerp(color, Color.Black, 0.12f), r, Offset(size.width, size.height / 2))
    }
    .clip(RoundedCornerShape(corner))
    .background(Brush.verticalGradient(listOf(lerp(color, Color.White, 0.3f), color)))
