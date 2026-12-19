package com.example.myapplication.main.common

import com.example.myapplication.utils.AudioPlayerManager
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.PlayButtonLip
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.utils.extensions.scaled
import kotlin.math.min

// Header and answer-button pieces shared by every playable game screen (Speed Round and the
// other tap-to-answer games). Same as iOS PlayGameHeader.swift.

fun Modifier.candyPill(): Modifier = this
    .shadow(4.dp, RoundedCornerShape(50), ambientColor = PlayPalette.Ink.copy(alpha = 0.2f))
    .background(Color.White, RoundedCornerShape(50))

/** Small round close button; the full back pill and title are hidden while a game runs. */
@Composable
fun PlayExitButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(44.dp)
            .candyPill()
            .clip(CircleShape)
            .clickable { AudioPlayerManager.playSoundBtnBack(); onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Rounded.Close, contentDescription = null, tint = PlayPalette.Purple, modifier = Modifier.size(24.dp))
    }
}

/** The prompt, in the header centre. If [onClick] is set a speaker icon shows and tapping replays the sound. */
@Composable
fun PlayPromptPill(text: String, onClick: (() -> Unit)?, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .candyPill()
            .clip(RoundedCornerShape(50))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(start = if (onClick != null) 6.dp else 18.dp, end = 18.dp, top = 6.dp, bottom = 6.dp)
    ) {
        if (onClick != null) {
            Box(
                Modifier.size(32.dp).clip(CircleShape).background(Color(0xFFE67639)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
        // Some prompts are HTML (bold/coloured key words); plain strings pass through unchanged
        Text(
            text = AnnotatedString.fromHtml(text),
            style = MaterialTheme.typography.titleSmall.scaled().baloo(),
            color = PlayPalette.Ink
        )
    }
}

/** Shown in the same centre slot after an answer: dark text on white, number in a coloured disc. */
@Composable
fun PlayCountdownPill(count: Int, label: String, modifier: Modifier = Modifier) {
    val disc = when (count) {
        3 -> PlayPalette.Green
        2 -> Color(0xFFFF9F1C)
        else -> PlayPalette.Coral
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .candyPill()
            .padding(start = 18.dp, end = 6.dp, top = 6.dp, bottom = 6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.scaled().baloo(),
            color = PlayPalette.Ink
        )
        Box(Modifier.size(32.dp).clip(CircleShape).background(disc), contentAlignment = Alignment.Center) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleSmall.baloo(),
                color = Color.White
            )
        }
    }
}

/** Dots for the round: done ones are sun-yellow, the current one has a purple ring. */
@Composable
fun PlayRoundProgress(done: Int, total: Int, modifier: Modifier = Modifier) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.candyPill().padding(horizontal = 10.dp, vertical = 8.5.dp)
    ) {
        for (i in 0 until total) {
            val filled = i < done
            val current = i == done
            val pop by animateFloatAsState(if (filled) 1f else 0.85f, tween(250), label = "dotPop")
            Box(
                Modifier
                    .size(11.dp)
                    .scale(pop)
                    .clip(CircleShape)
                    .background(
                        when {
                            filled -> PlayPalette.Sun
                            current -> Color.White
                            else -> PlayPalette.Ink.copy(alpha = 0.12f)
                        }
                    )
                    .then(if (current) Modifier.border(2.5.dp, PlayPalette.Purple, CircleShape) else Modifier)
            )
        }
    }
}

enum class PlayChoiceState { Normal, Correct, Wrong }

/**
 * Where the right answer's tile is on screen, and whether it has taken off. The train game (held upright)
 * flies that tile up onto the passenger car, so the tile reports its box here and hides while it is flying.
 */
/** Upright, all the answer buttons of a question share ONE text size (the smallest any of them needs). */
class ChoiceFontSync { val sizes = androidx.compose.runtime.mutableStateMapOf<String, Float>() }
val LocalChoiceFont = androidx.compose.runtime.compositionLocalOf<ChoiceFontSync?> { null }

class AnswerAnchor {
    var rect by androidx.compose.runtime.mutableStateOf(androidx.compose.ui.geometry.Rect.Zero)
    var flying by androidx.compose.runtime.mutableStateOf(false)
}
val LocalAnswerAnchor = androidx.compose.runtime.compositionLocalOf<AnswerAnchor?> { null }

/**
 * Cream candy answer button with a gold lip; green when it is the right answer, coral when it
 * was tapped wrongly. Text shrinks to fit so words work as well as single letters.
 */
@Composable
fun PlayChoiceButton(
    text: String,
    width: Dp,
    height: Dp,
    state: PlayChoiceState,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    wood: Boolean = false // the train Speed Round: each button is a block of wood
) {
    val reveal = state != PlayChoiceState.Normal
    val face = when (state) {
        PlayChoiceState.Correct -> PlayPalette.Green
        PlayChoiceState.Wrong -> PlayPalette.Coral
        PlayChoiceState.Normal -> if (wood) Color(0xFFE9B979) else Color(0xFFFFF6E6)
    }
    val lip = when (state) {
        PlayChoiceState.Correct -> Color(0xFF22A04D)
        PlayChoiceState.Wrong -> Color(0xFFD44A3F)
        PlayChoiceState.Normal -> if (wood) Color(0xFF9A5F2B) else Color(0xFFE0B04A)
    }
    val scale by animateFloatAsState(
        targetValue = if (state == PlayChoiceState.Correct) 1.12f else 1f,
        animationSpec = tween(200),
        label = "choiceScale"
    )
    val fontPx = min(height.value * 0.62f, width.value * 0.86f / (text.length.coerceAtLeast(1) * 0.74f))
    val anchor = LocalAnswerAnchor.current
    val sync = LocalChoiceFont.current
    var shownPx = fontPx
    if (sync != null) {
        androidx.compose.runtime.DisposableEffect(text, fontPx) {
            sync.sizes[text] = fontPx
            onDispose { sync.sizes.remove(text) }
        }
        shownPx = minOf(fontPx, sync.sizes.values.minOrNull() ?: fontPx)
    }
    Box(
        modifier = modifier
            .size(width, height)
            .onGloballyPositioned { if (state == PlayChoiceState.Correct) anchor?.rect = it.boundsInRoot() }
            .graphicsLayer { alpha = if (state == PlayChoiceState.Correct && anchor?.flying == true) 0f else 1f }
            .scale(scale)
            .drawBehind {
                drawRoundRect(lip, Offset(0f, PlayButtonLip.toPx()), size, CornerRadius(16.dp.toPx()))
            }
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (wood && state == PlayChoiceState.Normal) Brush.verticalGradient(listOf(Color(0xFFF2CB92), Color(0xFFDDA566)))
                else Brush.verticalGradient(listOf(face, face))
            )
            .then(
                if (wood && state == PlayChoiceState.Normal) Modifier.drawBehind {
                    // lit top edge and wood grain
                    drawRoundRect(Color(0x66FFFFFF), Offset(8.dp.toPx(), 4.dp.toPx()), androidx.compose.ui.geometry.Size(size.width - 16.dp.toPx(), 3.dp.toPx()), CornerRadius(2.dp.toPx()))
                    for (k in 0 until 6) {
                        val gy = size.height * (0.28f + 0.6f * ((k * 37) % 6) / 6f)
                        val gx = size.width * ((k * 53) % 70) / 100f
                        drawLine(Color(0x22703A12), Offset(gx, gy), Offset(gx + size.width * 0.25f, gy), 2.dp.toPx(), androidx.compose.ui.graphics.StrokeCap.Round)
                    }
                } else Modifier
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleLarge.baloo(),
            fontSize = shownPx.sp.scaled(),
            maxLines = 1,
            color = if (reveal) Color.White else if (wood) Color(0xFF4A2812) else Color(0xFF4A2E12)
        )
    }
}
