package com.example.myapplication.main.common

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.myapplication.R
import com.example.myapplication.main.common.buttons.KidsActionButton
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.utils.extensions.scaled

// Game-round pieces from the Phonics Carnival prototype: hearts that carry across a
// round, and a how-to-play card before it starts. Same as iOS PlayRound.swift.

/**
 * Hearts in a white pill. A lost heart pops bigger, then settles greyed out. Hearts are
 * only a score of stakes: for 3-5 year olds they never end the round.
 */
@Composable
fun PlayHearts(lives: Int, modifier: Modifier = Modifier, max: Int = 3) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .shadow(4.dp, RoundedCornerShape(50), ambientColor = PlayPalette.Ink.copy(alpha = 0.2f))
            .background(Color.White, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        for (i in 0 until max) PlayHeart(alive = i < lives)
    }
}

@Composable
private fun PlayHeart(alive: Boolean) {
    val pop = remember { Animatable(1f) }
    LaunchedEffect(alive) {
        if (!alive) {
            pop.snapTo(1.5f)
            pop.animateTo(1f, spring(dampingRatio = 0.35f, stiffness = Spring.StiffnessMedium))
        }
    }
    Canvas(
        Modifier
            .size(24.dp)
            .graphicsLayer { scaleX = pop.value; scaleY = pop.value }
    ) {
        val path = heartPath(size)
        drawPath(path, if (alive) PlayPalette.Coral else PlayPalette.Ink.copy(alpha = 0.14f))
        if (alive) {
            // Small shine
            drawCircle(Color.White.copy(alpha = 0.55f), size.width * 0.07f, center = androidx.compose.ui.geometry.Offset(size.width * 0.27f, size.height * 0.3f))
        }
    }
}

private fun heartPath(s: Size): Path = Path().apply {
    fun x(v: Float) = v * s.width
    fun y(v: Float) = v * s.height
    moveTo(x(0.5f), y(0.92f))
    cubicTo(x(0.1f), y(0.62f), x(0.0f), y(0.3f), x(0.2f), y(0.13f))
    cubicTo(x(0.35f), y(0.0f), x(0.5f), y(0.1f), x(0.5f), y(0.26f))
    cubicTo(x(0.5f), y(0.1f), x(0.65f), y(0.0f), x(0.8f), y(0.13f))
    cubicTo(x(1.0f), y(0.3f), x(0.9f), y(0.62f), x(0.5f), y(0.92f))
    close()
}

/**
 * "How to play" card shown before a round. The Start tap also makes sure audio is
 * allowed to play when the first question begins.
 */
@Composable
fun PlayIntroCard(
    title: String,
    howTo: String,
    buttonLabel: String,
    onStart: () -> Unit
) {
    val pop = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        pop.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow))
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PlayPalette.Ink.copy(alpha = 0.55f))
            // Swallow taps so the game underneath can't be hit through the dim
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .graphicsLayer { scaleX = pop.value; scaleY = pop.value; alpha = pop.value.coerceIn(0f, 1f) }
                .widthIn(max = 560.dp)
                .shadow(14.dp, RoundedCornerShape(28.dp))
                .background(PlayPalette.Cream, RoundedCornerShape(28.dp))
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Image(
                painter = painterResource(R.drawable._mascot_),
                contentDescription = null,
                modifier = Modifier.height(130.dp).widthIn(max = 110.dp)
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.scaled().baloo(),
                    color = PlayPalette.Purple,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = howTo,
                    style = MaterialTheme.typography.bodyMedium.scaled().baloo(),
                    color = PlayPalette.Ink,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                KidsActionButton(text = buttonLabel, type = ButtonType.GREEN, onClick = onStart)
            }
        }
    }
}
