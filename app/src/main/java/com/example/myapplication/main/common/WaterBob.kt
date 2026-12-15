package com.example.myapplication.main.common

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

/**
 * Makes a tile drift gently up and down with a little sway, as if floating on water. Each tile uses its own
 * [index] as a phase so a row of tiles ripples instead of moving in step. Draw-only (graphicsLayer), so layout and
 * hit-testing keep working; pass enabled = false (for example while the tile is dragged) to hold it still.
 */
@Composable
fun Modifier.waterBob(index: Int, enabled: Boolean = true, amplitudeDp: Float = 5f, swayDeg: Float = 3f): Modifier {
    if (!enabled) return this
    val t = rememberInfiniteTransition(label = "water")
    val shift = (index * 370) % 2600
    val y = t.animateFloat(
        initialValue = -1f, targetValue = 1f,
        animationSpec = InfiniteRepeatableSpec(tween(1300, easing = FastOutSlowInEasing), RepeatMode.Reverse, StartOffset(shift)),
        label = "bobY"
    )
    val r = t.animateFloat(
        initialValue = -1f, targetValue = 1f,
        animationSpec = InfiniteRepeatableSpec(tween(1700, easing = FastOutSlowInEasing), RepeatMode.Reverse, StartOffset((index * 530) % 3400)),
        label = "bobR"
    )
    return this.graphicsLayer {
        translationY = y.value * amplitudeDp * density
        rotationZ = r.value * swayDeg
    }
}
