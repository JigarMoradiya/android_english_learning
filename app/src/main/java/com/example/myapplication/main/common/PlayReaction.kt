package com.example.myapplication.main.common

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.rotate as rotateScope
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.utils.extensions.scaled
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * A little game-style reaction for question screens: a right answer sets off confetti and a "Great!" badge,
 * a wrong one shakes a "Try again" badge. Put it in the screen's root Box; it never takes taps.
 * Same as iOS PlayReaction.swift.
 */
@Composable
fun PlayReactionLayer(isCorrect: Boolean?, token: String, modifier: Modifier = Modifier, badgeTop: androidx.compose.ui.unit.Dp = 70.dp) {
    val progress = remember { Animatable(1f) }
    var good by remember { mutableStateOf(true) }
    var first by remember { mutableStateOf(true) }

    LaunchedEffect(token) {
        if (first) { first = false; return@LaunchedEffect }
        if (isCorrect == null) return@LaunchedEffect
        good = isCorrect
        progress.snapTo(0f)
        progress.animateTo(1f, tween(1500, easing = LinearEasing))
    }
    val p = progress.value
    if (p >= 1f) return

    Box(modifier.fillMaxSize().zIndex(50f)) {
        if (good) {
            Canvas(Modifier.fillMaxSize()) {
                val colors = listOf(Color(0xFFFF6F91), Color(0xFFFFC233), Color(0xFF3CCF6E), Color(0xFF2FA3E6), Color(0xFFFF8A3D))
                for (i in 0 until 34) {
                    val h1 = hash(i * 3 + 1); val h2 = hash(i * 5 + 2); val h3 = hash(i * 7 + 3)
                    val x = size.width * (0.5f + (h1 - 0.5f) * 0.9f) + sin(p * 6f + i) * 14.dp.toPx()
                    val y = -20f + (size.height + 40f) * p * (0.55f + h2 * 0.6f)
                    val r = (4 + h3 * 5).dp.toPx()
                    val alpha = 1f - max(0f, (p - 0.75f) / 0.25f)
                    rotateScope(degrees = (p * 9f + i) * 57.3f, pivot = Offset(x, y)) {
                        drawRoundRect(colors[i % colors.size].copy(alpha = alpha), Offset(x - r, y - r * 0.6f), Size(r * 2, r * 1.2f), CornerRadius(2.dp.toPx()))
                    }
                }
            }
        }
        val pop = min(1f, p / 0.18f)
        val fade = 1f - max(0f, (p - 0.7f) / 0.3f)
        val lip = if (good) Color(0xFF2E9E5B) else Color(0xFFCC6A1F)
        val face = if (good) listOf(Color(0xFF5BDB8A), Color(0xFF3CCF6E)) else listOf(Color(0xFFFFB020), Color(0xFFFF8A3D))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .align(Alignment.TopCenter)
                // clear of the status bar and camera; upright also below the header, so it never covers the title
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
                .padding(top = if (isPortraitNow()) maxOf(badgeTop, 76.dp) else badgeTop)
                .scale(0.4f + 0.6f * pop + (if (good) 0.06f * sin(p * 18f) else 0f))
                .rotate(if (good) 0f else sin(p * 40f) * 3f * (1f - p))
                .drawBehind { drawRoundRect(lip.copy(alpha = fade), Offset(0f, 4.dp.toPx()), size, CornerRadius(size.height / 2f)) }
                .background(Brush.verticalGradient(face.map { it.copy(alpha = fade) }), CircleShape)
                .padding(horizontal = 22.dp, vertical = 10.dp)
        ) {
            Text(if (good) "⭐" else "💪", fontSize = 24.sp)
            Text(if (good) "Great!" else "Try again!", color = Color.White.copy(alpha = fade), style = MaterialTheme.typography.titleMedium.scaled().baloo())
        }
    }
}

/** A gentle up-and-down bob with a tiny sway, so a mascot never sits dead still. Same as iOS playBob(). */
@Composable
fun Modifier.playBob(amplitude: androidx.compose.ui.unit.Dp = 6.dp, periodMs: Int = 2800): Modifier {
    val t = rememberInfiniteTransition(label = "bob")
    val phase by t.animateFloat(
        0f, (2 * Math.PI).toFloat(),
        androidx.compose.animation.core.infiniteRepeatable(tween(periodMs, easing = LinearEasing)),
        label = "bobPhase"
    )
    return this.graphicsLayer {
        translationY = sin(phase.toDouble()).toFloat() * amplitude.toPx()
        rotationZ = sin(phase.toDouble() * 0.5).toFloat() * 2.2f
    }
}

/** A slow, small float so a menu tile feels alive; each tile has its own phase from its index. Same as iOS playFloat(). */
@Composable
fun Modifier.playFloat(index: Int, amplitude: androidx.compose.ui.unit.Dp = 3.dp): Modifier {
    val t = rememberInfiniteTransition(label = "float")
    val phase by t.animateFloat(
        0f, (2 * Math.PI).toFloat(),
        infiniteRepeatable(tween(4200, easing = LinearEasing)),
        label = "floatPhase"
    )
    return this.graphicsLayer {
        val a = phase.toDouble() + index * 0.9
        translationY = sin(a).toFloat() * amplitude.toPx()
        rotationZ = (sin(a * 0.8) * 0.9).toFloat()
    }
}
