package com.example.myapplication.main.age_group.from_6_to_8.common

import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.runtime.remember
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.main.common.contactShadow
import com.example.myapplication.main.common.flashCard
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.utils.extensions.scaled

// Shared building blocks for the Age 6-8 question screens. Same as iOS StoryStyle.swift.

/** A springy press: the tile squishes a little under the finger and pops back (iOS PlayTapBounce). */
@Composable
private fun Modifier.playPress(source: MutableInteractionSource): Modifier {
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.94f else 1f, spring(dampingRatio = 0.5f, stiffness = 600f), label = "press")
    return this.scale(scale)
}

/** A tilted white photo frame with a strip of tape on top; [content] is the picture. */
@Composable
fun StoryPhotoFrame(modifier: Modifier = Modifier, tilt: Float = -1.2f, content: @Composable () -> Unit) {
    androidx.compose.foundation.layout.BoxWithConstraints(
        modifier
            .rotate(tilt)
            .contactShadow()
    ) {
        // the white border, corners and tape all scale with the frame, so a small picture
        // never gets a thick border or a tape strip bigger than itself
        val pad = (maxWidth * 0.055f).coerceIn(3.dp, 8.dp)
        val outer = (maxWidth * 0.1f).coerceIn(8.dp, 16.dp)
        val tapeW = (maxWidth * 0.4f).coerceIn(30.dp, 64.dp)
        val tapeH = tapeW * 0.28f
        Box(Modifier.matchParentSize().background(Color.White, RoundedCornerShape(outer)))
        Box(Modifier.padding(pad)) {
            Box(Modifier.clip(RoundedCornerShape(outer * 0.65f))) { content() }
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = -(pad + tapeH / 2))
                    .rotate(-3f)
                    .size(tapeW, tapeH)
                    .background(Color(0xBFFFC233))
            )
        }
    }
}

enum class StoryOptionState { Idle, Right, Wrong, Dim }

private val OptionLips = listOf(Color(0xFFFF6F91), Color(0xFFFF8A3D), Color(0xFF2FA3E6), Color(0xFF9C5BD6), Color(0xFF3CCF6E))

/** A big candy answer tile. Idle = white with a coloured lip; right = green with a tick; wrong = red with a cross. */
@Composable
fun StoryOptionTile(
    text: String,
    state: StoryOptionState,
    index: Int,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    lipColor: Color? = null,      // overrides the cycling lip colour while idle
    idleIcon: String? = null,     // a mark shown before an answer is picked
    onClick: () -> Unit
) {
    val lip = when (state) {
        StoryOptionState.Right -> Color(0xFF2E9E5B)
        StoryOptionState.Wrong -> Color(0xFFC23B3B)
        else -> lerp(lipColor ?: OptionLips[index % OptionLips.size], Color.Black, 0.1f)
    }
    val face = when (state) {
        StoryOptionState.Right -> Brush.verticalGradient(listOf(Color(0xFF5BDB8A), Color(0xFF3CCF6E)))
        StoryOptionState.Wrong -> Brush.verticalGradient(listOf(Color(0xFFFF8A80), Color(0xFFE5484D)))
        else -> Brush.verticalGradient(listOf(Color.White, Color.White))
    }
    val scale by animateFloatAsState(if (state == StoryOptionState.Right) 1.05f else 1f, spring(dampingRatio = 0.55f), label = "optScale")
    val rot by animateFloatAsState(if (state == StoryOptionState.Wrong) -2f else 0f, spring(dampingRatio = 0.55f), label = "optRot")
    val colored = state == StoryOptionState.Right || state == StoryOptionState.Wrong
    val source = remember { MutableInteractionSource() }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        modifier = modifier
            // alpha sits outside the bottom padding so its layer includes the lip
            .alpha(if (state == StoryOptionState.Dim) 0.55f else 1f)
            .padding(bottom = 6.dp)
            .scale(scale)
            .playPress(source)
            .rotate(rot)
            .drawBehind { drawRoundRect(lip, Offset(0f, 6.dp.toPx()), size, CornerRadius(18.dp.toPx())) }
            .background(face, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable(interactionSource = source, indication = null, enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 12.dp)
    ) {
        if (idleIcon != null && (state == StoryOptionState.Idle || state == StoryOptionState.Dim)) {
            Text(idleIcon, color = lipColor ?: PlayPalette.Ink, fontSize = 20.sp)
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleLarge.scaled().baloo(),
            color = if (colored) Color.White else PlayPalette.Ink,
            maxLines = 1
        )
        if (colored) Text(if (state == StoryOptionState.Right) "✓" else "✕", color = Color.White, fontSize = 20.sp)
    }
}

/** A candy "Next" pill; grey while not available. */
@Composable
fun StoryNextButton(text: String, enabled: Boolean, onClick: () -> Unit) {
    val lip = if (enabled) Color(0xFFCC6A1F) else Color(0xFF9A96A8)
    val face = if (enabled) listOf(Color(0xFFFFB020), Color(0xFFFF8A3D)) else listOf(Color(0xFFCFCBDA), Color(0xFFB9B4C8))
    val source = remember { MutableInteractionSource() }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .playPress(source)
            .padding(bottom = 4.dp)
            .drawBehind { drawRoundRect(lip, Offset(0f, 4.dp.toPx()), size, CornerRadius(size.height / 2f)) }
            .background(Brush.verticalGradient(face), CircleShape)
            .clip(CircleShape)
            .clickable(interactionSource = source, indication = null, enabled = enabled, onClick = onClick)
            .padding(horizontal = 26.dp, vertical = 10.dp)
    ) {
        Text(text, color = Color.White, style = MaterialTheme.typography.titleSmall.scaled().baloo())
        Text("›", color = Color.White, fontSize = 20.sp)
    }
}

/** "3/8" with a row of dots: done = green, current = orange. */
@Composable
fun StoryProgressPill(current: Int, total: Int, modifier: Modifier = Modifier, emoji: String? = null) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .padding(bottom = 4.dp)
            .flashCard(Color(0xFFFF8A3D), corner = 20.dp, lipSize = 4.dp)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        // upright: a small icon of the module in front of the count
        if (emoji != null && com.example.myapplication.main.common.isPortraitNow()) Text(emoji, fontSize = 16.sp)
        Text("${minOf(current + 1, total)}/$total", color = Color(0xFF7A4519), style = MaterialTheme.typography.labelMedium.scaled().baloo())
        if (com.example.myapplication.main.common.isPortraitNow()) {
            // upright the pill shares the header line with the title, so progress is a short bar instead of a dot per question
            val frac = (minOf(current + 1, total).toFloat() / maxOf(total, 1)).coerceIn(0f, 1f)
            Box(Modifier.width(44.dp).height(8.dp).background(Color(0x33A0612B), CircleShape)) {
                Box(Modifier.fillMaxHeight().fillMaxWidth(frac).background(Color(0xFFFF8A3D), CircleShape))
            }
        } else
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            for (i in 0 until maxOf(total, 1)) {
                val c = when {
                    i < current -> Color(0xFF3CCF6E)
                    i == current -> Color(0xFFFF8A3D)
                    else -> Color(0x33A0612B)
                }
                Box(Modifier.width(if (i == current) 16.dp else 8.dp).height(8.dp).background(c, CircleShape))
            }
        }
    }
}

/** The question: a white card with a coloured lip and a "?" medal. */
@Composable
fun StoryQuestionCard(text: String, modifier: Modifier = Modifier, tint: Color = Color(0xFF17B8A6), icon: String = "?") {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp)
            .flashCard(tint, corner = 20.dp)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(46.dp)
                .background(Brush.verticalGradient(listOf(tint.copy(alpha = 0.75f), tint)), CircleShape)
                .border(3.dp, Color.White, CircleShape)
        ) {
            Text(icon, color = Color.White, style = MaterialTheme.typography.titleLarge.scaled().baloo())
        }
        Text(text, color = PlayPalette.Ink, style = MaterialTheme.typography.titleLarge.scaled().baloo(), modifier = Modifier.weight(1f, fill = false))
    }
}

/** A chunky word tile with a lip underneath. [face] null = white. */
@Composable
fun StoryWordTile(
    text: String,
    lip: Color,
    modifier: Modifier = Modifier,
    face: List<Color>? = null,
    textColor: Color = PlayPalette.Ink,
    hPad: Dp = 14.dp,           // upright screens pass roomier values
    vPad: Dp = 6.dp,
    textStyle: TextStyle? = null,
    onClick: (() -> Unit)? = null
) {
    val source = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .playPress(source)
            .padding(bottom = 5.dp)
            .drawBehind { drawRoundRect(lerp(lip, Color.Black, 0.1f), Offset(0f, 5.dp.toPx()), size, CornerRadius(14.dp.toPx())) }
            .background(Brush.verticalGradient(face ?: listOf(Color.White, Color.White)), RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .then(if (onClick != null) Modifier.clickable(interactionSource = source, indication = null) { onClick() } else Modifier)
            .padding(horizontal = hPad, vertical = vPad)
    ) {
        Text(text, color = textColor, style = textStyle ?: MaterialTheme.typography.titleLarge.scaled().baloo())
    }
}
