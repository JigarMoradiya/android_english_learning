package com.example.myapplication.main.age_group.from_6_to_8.mixed_grammar_challenge

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.example.myapplication.data.model.DeviceInfo
import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.utils.AudioPlayerManager

/** One Grammar Challenge level: its colour, its picture and how many of the three stars it has. */
data class ChallengeLevel(
    val title: String,
    val subtitle: String,
    val stars: Int,
    val face: Color,
    val lip: Color,
    val pale: Color,
    @DrawableRes val picture: Int,
    val onClick: () -> Unit
)

private val StarYellow = Color(0xFFFFD43B)
private val Gold = Color(0xFFFFC928)
private val Wood = Color(0xFF96623A)
private val WoodLight = Color(0xFFB07842)

/**
 * The three levels as arrow boards on a wooden signpost in the garden. Upright there is one post with the boards
 * under each other; in landscape each level has its own post, each one higher than the last.
 */
@Composable
fun ChallengeSignpost(levels: List<ChallengeLevel>) {
    if (isPortraitNow()) OnePost(levels) else PostsInARow(levels)
}

@Composable
private fun OnePost(levels: List<ChallengeLevel>) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val boardH = min(maxHeight / 5.2f, (maxWidth - 40.dp) / 2.5f)
        val boardW = min(maxWidth - 40.dp, boardH * 2.6f)
        val gap = boardH * 0.3f
        val group = boardH * 3f + gap * 2f
        val top = (maxHeight * 0.9f - group) * 0.12f
        val postTop = (top - boardH * 0.32f).coerceAtLeast(12.dp)
        Post(
            width = boardH * 0.17f,
            height = maxHeight * 0.93f - postTop,
            Modifier.align(Alignment.TopCenter).offset(y = postTop)
        )
        levels.forEachIndexed { i, level ->
            val right = i % 2 == 0
            Board(
                level, pointsRight = right, width = boardW, height = boardH,
                // each board leans towards the side its arrow points to
                Modifier.align(Alignment.TopCenter).offset(x = if (right) 7.dp else (-7).dp, y = top + (boardH + gap) * i.toFloat())
            )
        }
    }
}

@Composable
private fun PostsInARow(levels: List<ChallengeLevel>) {
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .padding(horizontal = maxOf(DeviceInfo.screenHorizontalPadding(), 16.dp))
    ) {
        val gap = 12.dp
        val boardW = (maxWidth - gap * 2f) / 3f
        val boardH = min(boardW / 2.3f, maxHeight * 0.36f)
        val fullH = maxHeight
        Row(horizontalArrangement = Arrangement.spacedBy(gap), modifier = Modifier.fillMaxSize()) {
            levels.forEachIndexed { i, level ->
                Box(Modifier.weight(1f).fillMaxSize()) {
                    // Beginner stands lowest, Advanced highest
                    val top = fullH * listOf(0.42f, 0.22f, 0.10f)[i]
                    val postTop = top - boardH * 0.2f
                    Post(
                        width = boardH * 0.17f,
                        height = fullH * 0.92f - postTop,
                        Modifier.align(Alignment.TopCenter).offset(y = postTop)
                    )
                    Board(level, pointsRight = true, width = boardW, height = boardH, Modifier.align(Alignment.TopCenter).offset(y = top))
                }
            }
        }
    }
}

/** A wooden pole with a gold knob on top and its shadow on the grass. */
@Composable
private fun Post(width: Dp, height: Dp, modifier: Modifier) {
    Canvas(modifier.size(width * 5f, height)) {
        val pole = width.toPx()
        val x = (size.width - pole) / 2f
        val round = CornerRadius(pole / 2f)
        drawOval(Color(0x40143C1E), Offset(0f, size.height - pole * 0.8f), Size(size.width, pole * 1.4f))
        drawRoundRect(Wood, Offset(x, 0f), Size(pole, size.height), round)
        drawRoundRect(WoodLight, Offset(x, 0f), Size(pole * 0.42f, size.height), round)
        drawCircle(Gold, pole * 0.75f, Offset(size.width / 2f, pole * 0.55f))
    }
}

/** An arrow-shaped board: picture at the blunt end, name, small line and stars beside it. Tapping it opens the level. */
@Composable
private fun Board(level: ChallengeLevel, pointsRight: Boolean, width: Dp, height: Dp, modifier: Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val tip = height * 0.3f
    val circle = height * 0.76f
    val textW = width - tip - circle - 20.dp
    // sizes follow the board, so the words fit on small and large screens alike
    val nameSize = min(height * 0.2f, textW * 0.18f)
    val density = LocalDensity.current
    Box(
        modifier
            .size(width, height)
            .scale(if (pressed) 0.95f else 1f)
            .drawBehind {
                val t = tip.toPx()
                val w = size.width
                val h = size.height
                val arrow = Path().apply {
                    if (pointsRight) {
                        moveTo(0f, 0f); lineTo(w - t, 0f); lineTo(w, h / 2); lineTo(w - t, h); lineTo(0f, h)
                    } else {
                        moveTo(w, 0f); lineTo(t, 0f); lineTo(0f, h / 2); lineTo(t, h); lineTo(w, h)
                    }
                    close()
                }
                translate(top = 7.dp.toPx()) {
                    drawPath(arrow, level.lip)
                    drawPath(arrow, level.lip, style = Stroke(8.dp.toPx(), join = StrokeJoin.Round))
                }
                drawPath(arrow, Color.White, style = Stroke(9.dp.toPx(), join = StrokeJoin.Round))
                drawPath(arrow, level.face)
            }
            .clickable(interactionSource = interaction, indication = null) {
                AudioPlayerManager.playSoundMenuClick()
                level.onClick()
            }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxSize().padding(start = if (pointsRight) 10.dp else tip, end = if (pointsRight) tip else 10.dp)
        ) {
            if (pointsRight) Picture(level, circle)
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                with(density) {
                    Text(
                        level.title, style = MaterialTheme.typography.headlineSmall.baloo(), color = Color.White, maxLines = 1,
                        fontSize = nameSize.toSp(), lineHeight = (nameSize * 1.25f).toSp()
                    )
                    Text(
                        level.subtitle, style = MaterialTheme.typography.bodyMedium, color = Color.White, maxLines = 1,
                        fontSize = (nameSize * 0.6f).toSp(), lineHeight = (nameSize * 0.85f).toSp()
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    repeat(3) { i ->
                        Icon(
                            Icons.Rounded.Star, null,
                            tint = if (i < level.stars) StarYellow else level.lip,
                            modifier = Modifier.size(height * 0.2f)
                        )
                    }
                }
            }
            if (!pointsRight) Picture(level, circle)
        }
    }
}

@Composable
private fun Picture(level: ChallengeLevel, size: Dp) {
    Box(
        Modifier.size(size).background(Color.White, CircleShape).padding(4.dp).background(level.pale, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Image(painterResource(level.picture), contentDescription = null, modifier = Modifier.fillMaxSize())
    }
}
