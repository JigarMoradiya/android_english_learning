package com.example.myapplication.main.age_group.phonics.sound_groups

import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.customFonts

internal val Ink = Color(0xFF2B2350)
internal val Wood = Color(0xFFC58B52)
internal val WoodEdge = Color(0xFF8A5A30)
internal val Cream = Color(0xFFFFF4DC)

internal fun soundText(size: TextUnit, color: Color = Ink, weight: FontWeight = FontWeight.Bold) =
    TextStyle(fontFamily = customFonts, fontWeight = weight, fontSize = size, color = color)

/** Presses in a little when tapped. */
internal fun Modifier.tapBounce(enabled: Boolean = true, onClick: () -> Unit): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.93f else 1f, spring(dampingRatio = 0.5f, stiffness = 600f), label = "press")
    graphicsLayer { scaleX = scale; scaleY = scale }.clickable(source, indication = null, enabled = enabled, onClick = onClick)
}

/** A solid edge under a rounded shape, like the lip of a toy button. */
internal fun Modifier.lip(color: Color, depth: Dp, corner: Dp) = drawBehind {
    drawRoundRect(color, Offset(0f, depth.toPx()), size, CornerRadius(corner.toPx()))
}

/**
 * Fades a view together with its raised edge. `Modifier.alpha` would cut off whatever is drawn below
 * the view's own bounds, which is where [lip] draws.
 */
internal fun Modifier.fade(alpha: Float): Modifier = if (alpha >= 1f) this else drawWithContent {
    val spare = 16.dp.toPx()
    drawIntoCanvas { canvas ->
        canvas.saveLayer(Rect(-spare, -spare, size.width + spare, size.height + spare), Paint().apply { this.alpha = alpha })
        drawContent()
        canvas.restore()
    }
}

/** Cream board in a frame (wooden in the garden), the same look as the Listen page. */
internal fun Modifier.woodBoard(corner: Dp = 22.dp, frame: Color = Wood, edge: Color = WoodEdge) = lip(edge, 6.dp, corner)
    .background(Cream, RoundedCornerShape(corner))
    .border(5.dp, frame, RoundedCornerShape(corner))

@Composable
internal fun SoundStarPill(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.lip(Wood, 3.dp, 50.dp).background(Color.White, RoundedCornerShape(50)).padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFFFC107), modifier = Modifier.size(19.dp))
        Text(text, style = soundText(15.sp))
    }
}

