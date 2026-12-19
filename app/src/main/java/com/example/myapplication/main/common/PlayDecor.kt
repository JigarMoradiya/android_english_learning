package com.example.myapplication.main.common

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.theme.PlayPalette
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

// Carnival pieces from the Phonics Carnival prototype, shared by Home and the age menus.

/**
 * Coral/cream striped awning with one scallop centred under each stripe. The stripe
 * count is picked so the stripes fill the width exactly (the misaligned-scallop bug
 * from the first prototype can't happen). Optional bulbs twinkle underneath.
 */
@Composable
fun PlayAwning(
    modifier: Modifier = Modifier,
    stripeHeight: Dp = 16.dp,
    scallopHeight: Dp = 10.dp,
    bulbs: Boolean = false
) {
    val twinkle = rememberInfiniteTransition(label = "awningBulbs")
    val phase by twinkle.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing)),
        label = "bulbPhase"
    )
    val bulbSpace = if (bulbs) 16.dp else 0.dp
    Canvas(modifier.fillMaxWidth().height(stripeHeight + scallopHeight + 4.dp + bulbSpace)) {
        val sh = stripeHeight.toPx()
        val sc = scallopHeight.toPx()
        val count = max(8, (size.width / 44.dp.toPx()).roundToInt())
        val w = size.width / count
        val shadow = 3.dp.toPx()
        // Soft shadow under the scallops, then stripes + scallops on top
        for (i in 0 until count) {
            drawArc(PlayPalette.Ink.copy(alpha = 0.12f), 0f, 180f, true, Offset(i * w, sh - sc + shadow), Size(w, sc * 2))
        }
        for (i in 0 until count) {
            val color = if (i % 2 == 0) PlayPalette.Coral else PlayPalette.Cream
            drawRect(color, Offset(i * w, 0f), Size(w + 1f, sh))
            drawArc(color, 0f, 180f, true, Offset(i * w, sh - sc), Size(w, sc * 2))
        }
        if (bulbs) {
            val r = 4.dp.toPx()
            for (i in 0 until count) {
                val cx = i * w + w / 2
                val cy = sh + sc + 9.dp.toPx() + sin(i / (count - 1f) * PI).toFloat() * 3.dp.toPx()
                val glow = 0.55f + 0.45f * sin(((phase + i * 0.13f) * 2 * PI)).toFloat()
                drawCircle(PlayPalette.Sun.copy(alpha = 0.35f * glow), r * 2.4f, Offset(cx, cy))
                drawCircle(Color(0xFFFFF3B0), r, Offset(cx, cy))
            }
        }
    }
}

/** Sun-yellow stage the mascot stands on, with a darker lip for depth. */
@Composable
fun MascotStage(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val lip = 5.dp.toPx()
        val face = Size(size.width, size.height - lip)
        drawOval(Color(0xFFB97A00), Offset(0f, lip), face)
        drawOval(
            Brush.radialGradient(
                listOf(Color(0xFFFFE08A), PlayPalette.Sun, Color(0xFFE09B00)),
                center = Offset(size.width / 2, face.height * 0.35f),
                radius = size.width * 0.6f
            ),
            Offset.Zero,
            face
        )
    }
}

/** Menus whose cards have already popped in during this app run, so coming BACK to a menu shows it as it was. */
object MenuEntrance {
    private val shown = mutableSetOf<String>()
    fun played(key: String) = key in shown
    fun markPlayed(key: String) { shown.add(key) }
}

/**
 * Pops a card in with a little overshoot, staggered by [index], then lets it float
 * gently up and down so a grid never sits perfectly still.
 *
 * Pass [menuKey] on a menu's cards: the pop-in then plays only the FIRST time that menu opens in this app run, so
 * backing out of an activity does not make the whole menu load again.
 */
fun Modifier.playPopIn(index: Int, float: Boolean = true, menuKey: String? = null): Modifier = composed {
    val skip = remember { menuKey != null && MenuEntrance.played(menuKey) }
    val pop = remember { Animatable(if (skip) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (skip) return@LaunchedEffect
        delay(60L * index.coerceAtMost(10))
        pop.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow))
        if (menuKey != null) MenuEntrance.markPlayed(menuKey)
    }
    val bob = if (float) {
        val t = rememberInfiniteTransition(label = "cardFloat")
        t.animateFloat(
            initialValue = -1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1600 + (index % 3) * 260), RepeatMode.Reverse),
            label = "float"
        )
    } else null
    graphicsLayer {
        scaleX = pop.value
        scaleY = pop.value
        alpha = pop.value.coerceIn(0f, 1f)
        translationY = (bob?.value ?: 0f) * 3.dp.toPx()
        // A fading card is drawn in an off-screen layer that is clipped to its own bounds, which cut off anything
        // sticking out of the card (the number badge, the lip under it) until the fade finished. Modulating alpha
        // per draw call keeps the badge whole all the way through.
        compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.ModulateAlpha
    }
}
