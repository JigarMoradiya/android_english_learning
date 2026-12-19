package com.example.myapplication.main.age_group.from_3_to_5.match_letter_with_image.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.main.common.getImageResFromWord
import com.example.myapplication.ui.theme.PrimaryGreen

// Big picture cards and thick lines for the 3-5 "Match with Image" screen (the shared line/card
// components stay as they are for the 5-7 games).

private val HintGold = Color(0xFFFFB300)

@Composable
fun PlayPictureRow(
    images: List<Pair<String, String>>,
    matchedLetters: Set<String>,
    hintedLetters: Set<String>,
    size: Dp,
    gap: Dp,
    rootCoords: LayoutCoordinates?,
    onUpdateImagePosition: (String, Offset) -> Unit,
    onUpdateImageRect: (String, Rect) -> Unit,
    // upright: one picture under the other (the line comes in from the left) instead of side by side (from above)
    vertical: Boolean = false
) {
    if (vertical) {
        Column(
            modifier = Modifier.fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            images.forEach { (letter, word) ->
                PlayPictureCard(
                    letter = letter,
                    word = word,
                    isMatched = matchedLetters.contains(letter),
                    isHinted = hintedLetters.contains(letter),
                    size = size,
                    rootCoords = rootCoords,
                    onUpdateImagePosition = onUpdateImagePosition,
                    onUpdateImageRect = onUpdateImageRect,
                    vertical = true
                )
            }
        }
        return
    }
    Row(horizontalArrangement = Arrangement.spacedBy(gap), verticalAlignment = Alignment.Top) {
        images.forEach { (letter, word) ->
            PlayPictureCard(
                letter = letter,
                word = word,
                isMatched = matchedLetters.contains(letter),
                isHinted = hintedLetters.contains(letter),
                size = size,
                rootCoords = rootCoords,
                onUpdateImagePosition = onUpdateImagePosition,
                onUpdateImageRect = onUpdateImageRect
            )
        }
    }
}

@Composable
fun PlayPictureCard(
    letter: String,
    word: String,
    isMatched: Boolean,
    isHinted: Boolean,
    size: Dp,
    rootCoords: LayoutCoordinates?,
    onUpdateImagePosition: (String, Offset) -> Unit,
    onUpdateImageRect: (String, Rect) -> Unit,
    vertical: Boolean = false
) {
    val res = getImageResFromWord(word)

    // Pulsing gold border after 2 wrong tries on this pair: a nudge, not an auto-solve
    val hintAlpha = if (isHinted) {
        val transition = rememberInfiniteTransition(label = "hint")
        val a by transition.animateFloat(0.4f, 1f, infiniteRepeatable(tween(600), RepeatMode.Reverse), label = "hintAlpha")
        a
    } else 1f

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Box(Modifier.size(size), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .matchParentSizeCompat()
                    .shadow(6.dp, RoundedCornerShape(size * 0.16f))
                    .clip(RoundedCornerShape(size * 0.16f))
                    .background(Color.White)
                    .border(
                        width = if (isMatched || isHinted) 5.dp else 2.dp,
                        color = when {
                            isMatched -> PrimaryGreen
                            isHinted -> HintGold.copy(alpha = hintAlpha)
                            else -> Color(0xFFEADFC8)
                        },
                        shape = RoundedCornerShape(size * 0.16f)
                    )
                    .onGloballyPositioned { coords ->
                        val root = rootCoords ?: return@onGloballyPositioned
                        val pos = root.localPositionOf(coords, Offset.Zero)
                        val sz = coords.size
                        onUpdateImagePosition(letter, if (vertical) Offset(pos.x, pos.y + sz.height / 2f) else Offset(pos.x + sz.width / 2f, pos.y))
                        onUpdateImageRect(letter, Rect(pos, Size(sz.width.toFloat(), sz.height.toFloat())))
                    },
                contentAlignment = Alignment.Center
            ) {
                res?.let {
                    Image(painter = painterResource(it), contentDescription = null, modifier = Modifier.fillMaxSize(0.84f))
                }
            }
            // End dot of the line
            Box(
                Modifier
                    .align(if (vertical) Alignment.CenterStart else Alignment.TopCenter)
                    .offset(x = if (vertical) (-5).dp else 0.dp, y = if (vertical) 0.dp else (-5).dp)
                    .size(10.dp)
                    .background(Color(0xFF5B4B3A), CircleShape)
            )
        }
        Text(
            text = word.replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.titleMedium,
            fontSize = (size.value * 0.165f).sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF2B2B2B),
            maxLines = 1,
            modifier = Modifier.alpha(if (isMatched) 1f else 0f)
        )
    }
}

private fun Modifier.matchParentSizeCompat(): Modifier = this.fillMaxSize()

fun DrawScope.drawThickMatched(
    matchedOrder: List<String>,
    letterPositions: Map<String, Offset>,
    imagePositions: Map<String, Offset>,
    colorOf: (String) -> Color
) {
    matchedOrder.forEach { letter ->
        val start = letterPositions[letter] ?: return@forEach
        val end = imagePositions[letter] ?: return@forEach
        drawThickLine(start, end, colorOf(letter))
    }
}

fun DrawScope.drawThickDrag(start: Offset?, end: Offset?, color: Color) {
    if (start == null || end == null) return
    drawThickLine(start, end, color)
    drawCircle(color, 16f, end)
}

private fun DrawScope.drawThickLine(start: Offset, end: Offset, color: Color) {
    drawLine(color.copy(alpha = 0.25f), start, end, 26f, StrokeCap.Round)
    drawLine(color, start, end, 11f, StrokeCap.Round)
}
