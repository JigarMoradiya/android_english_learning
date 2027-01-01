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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.example.myapplication.R
import com.example.myapplication.main.common.candyCard
import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.utils.AudioPlayerManager
import com.example.myapplication.utils.extensions.scaled
import com.example.myapplication.data.model.DeviceInfo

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
private val Dots = Color(0xFFC99B4E)

/** The three levels joined by a dotted path: stacked when upright, side by side in landscape. */
@Composable
fun ChallengeLevelCards(levels: List<ChallengeLevel>) {
    if (isPortraitNow()) {
        Box(Modifier.fillMaxSize(), contentAlignment = BiasAlignment(0f, -0.2f)) {
            Column(
                Modifier.fillMaxWidth().fillMaxHeight().heightIn(max = 560.dp).padding(horizontal = 20.dp).padding(top = 4.dp, bottom = 22.dp)
            ) {
                levels.forEachIndexed { i, level ->
                    LevelCard(level, upright = true, Modifier.fillMaxWidth().weight(1f))
                    if (i < levels.lastIndex) DottedStep(down = true, mirrored = i % 2 == 1, Modifier.fillMaxWidth().height(28.dp))
                }
            }
        }
    } else {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = maxOf(DeviceInfo.screenHorizontalPadding(), 16.dp) + 8.dp)
                .padding(top = 8.dp, bottom = 18.dp)
        ) {
            levels.forEachIndexed { i, level ->
                LevelCard(level, upright = false, Modifier.weight(1f).fillMaxHeight())
                if (i < levels.lastIndex) DottedStep(down = false, mirrored = i % 2 == 1, Modifier.width(24.dp).height(60.dp))
            }
        }
    }
}

@Composable
private fun LevelCard(level: ChallengeLevel, upright: Boolean, modifier: Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    BoxWithConstraints(
        modifier
            .scale(if (pressed) 0.96f else 1f)
            .candyCard(level.lip, face = level.face, corner = 28.dp, lipSize = 8.dp)
            .clickable(interactionSource = interaction, indication = null) {
                AudioPlayerManager.playSoundMenuClick()
                level.onClick()
            }
    ) {
        if (upright) {
            val picture = min(92.dp, maxHeight * 0.68f)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)
            ) {
                LevelPicture(level, picture)
                Column(Modifier.weight(1f)) {
                    LevelTexts(level, TextAlign.Start)
                    Spacer(Modifier.height(6.dp))
                    LevelStars(level)
                }
                PlayCircle(level.lip, 56.dp)
            }
        } else {
            // short screens shrink the picture and the button instead of cutting the card
            val picture = min(104.dp, maxHeight * 0.34f)
            val play = min(56.dp, maxHeight * 0.19f)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(min(12.dp, maxHeight * 0.03f), Alignment.CenterVertically),
                modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp)
            ) {
                LevelPicture(level, picture)
                LevelTexts(level, TextAlign.Center)
                LevelStars(level)
                PlayCircle(level.lip, play)
            }
        }
    }
}

@Composable
private fun LevelPicture(level: ChallengeLevel, size: Dp) {
    Box(Modifier.size(size).background(level.pale, CircleShape), contentAlignment = Alignment.Center) {
        Image(painterResource(level.picture), contentDescription = null, modifier = Modifier.size(size))
    }
}

@Composable
private fun LevelTexts(level: ChallengeLevel, align: TextAlign) {
    Column(horizontalAlignment = if (align == TextAlign.Start) Alignment.Start else Alignment.CenterHorizontally) {
        Text(level.title, style = MaterialTheme.typography.headlineSmall.scaled().baloo(), color = Color.White, textAlign = align)
        Text(level.subtitle, style = MaterialTheme.typography.bodyMedium.scaled(), color = Color.White.copy(alpha = 0.92f), textAlign = align)
    }
}

@Composable
private fun LevelStars(level: ChallengeLevel) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(3) { i ->
            Icon(Icons.Rounded.Star, null, tint = if (i < level.stars) StarYellow else level.lip, modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
private fun PlayCircle(color: Color, size: Dp) {
    Box(
        Modifier.size(size).candyCard(color, face = Color.White, corner = size, lipSize = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = color, modifier = Modifier.size(size * 0.66f))
    }
}

/** A short dotted bend between two cards. */
@Composable
private fun DottedStep(down: Boolean, mirrored: Boolean, modifier: Modifier) {
    Canvas(modifier) {
        val stroke = 5.dp.toPx()
        val path = Path().apply {
            if (down) {
                val x = size.width * if (mirrored) 0.25f else 0.75f
                val bend = if (mirrored) -30.dp.toPx() else 30.dp.toPx()
                moveTo(x, 2.dp.toPx()); quadraticTo(x + bend, size.height / 2, x, size.height - 2.dp.toPx())
            } else {
                val y = size.height / 2
                val bend = if (mirrored) -16.dp.toPx() else 16.dp.toPx()
                moveTo(4.dp.toPx(), y); quadraticTo(size.width / 2, y + bend, size.width - 4.dp.toPx(), y)
            }
        }
        drawPath(path, Dots, style = Stroke(stroke, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(1f, 10.dp.toPx()), 0f)))
    }
}
