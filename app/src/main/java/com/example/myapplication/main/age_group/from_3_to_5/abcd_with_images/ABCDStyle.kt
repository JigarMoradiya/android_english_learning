package com.example.myapplication.main.age_group.from_3_to_5.abcd_with_images

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.myapplication.main.common.contactShadow

// ABCD with Images as a picture-book page: lemon striped wallpaper, the pictures pinned up as flash cards
// (white, golden lip, a red pin, a slight tilt). Same family as the other Letter games, with its own look.

/** Lemon wallpaper stripes with tiny white dots. */
@Composable
fun ABCDBackdrop() {
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(Color(0xFFFFF7D6))
        val stripe = h * 0.11f
        var x = 0f
        var i = 0
        while (x < w) {
            if (i % 2 == 0) drawRect(Color(0xFFFFEDA6).copy(alpha = 0.55f), Offset(x, 0f), Size(stripe, h))
            x += stripe
            i++
        }
        val step = h / 6f
        var row = 0
        var y = step * 0.5f
        while (y < h) {
            var dx = if (row % 2 == 0) step * 0.5f else step
            while (dx < w + step) {
                drawCircle(Color.White.copy(alpha = 0.7f), step * 0.05f, Offset(dx, y))
                dx += step
            }
            y += step * 0.75f
            row++
        }
    }
}

/** A flash card pinned to the wall: white, with a golden lip, a soft shadow, a tilt and a red pin at the top. */
@Composable
fun PinnedCard(
    modifier: Modifier = Modifier,
    tilt: Float = 0f,
    corner: Dp = 20.dp,
    pin: Boolean = true,
    // The tap lives inside the rounded shape, so the press effect is clipped to the card's corners
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier.rotate(tilt)) {
        Box(
            Modifier
                .contactShadow()
                .drawBehind { drawRoundRect(Color(0xFFF0D77A), Offset(0f, 6.dp.toPx()), size, CornerRadius(corner.toPx())) }
                .clip(RoundedCornerShape(corner))
                .background(Color.White)
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
            contentAlignment = Alignment.Center,
            content = content
        )
        if (pin) {
            Canvas(Modifier.matchParentSize()) {
                val c = Offset(size.width / 2, 4.dp.toPx())
                drawCircle(Color(0x33000000), 7.dp.toPx(), Offset(c.x + 1.5.dp.toPx(), c.y + 3.dp.toPx()))
                drawCircle(Color(0xFFE5484D), 7.dp.toPx(), c)
                drawCircle(Color(0x88FFFFFF), 2.5.dp.toPx(), Offset(c.x - 2.dp.toPx(), c.y - 2.dp.toPx()))
            }
        }
    }
}

/** A white pill with a golden lip, for the "A for Ant" line. */
fun Modifier.abcdPill(): Modifier = this
    .contactShadow()
    .drawBehind { drawRoundRect(Color(0xFFF0D77A), Offset(0f, 4.dp.toPx()), size, CornerRadius(size.height / 2)) }
    .clip(RoundedCornerShape(50))
    .background(Color.White)
