package com.example.myapplication.main.common

import com.example.myapplication.R
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.baloo
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// The "garden" look for letter-sequence games: a sunny garden with a caterpillar whose body
// segments carry the letters, and leaves with letters to feed it. Drawn in code, same as iOS
// PlayGardenScene.swift.

/** Sunny garden: sky, sun, drifting clouds, hills, swaying flowers and fluttering butterflies. */
@Composable
fun PlayGardenBackdrop(modifier: Modifier = Modifier, art: SceneArt? = null) {
    val time by rememberSceneTime()
    // upright, tall content in the middle hides the usual trees, so the trees sit further down
    val scene = art ?: if (isPortraitNow()) SceneArt.GARDEN_LOW else SceneArt.GARDEN
    SceneBackdrop(scene, modifier.fillMaxSize()) { drawGardenLife(time) }
}

private fun DrawScope.drawGardenLife(time: Float) {
    val w = size.width
    val h = size.height
    val hs = if (h > w) w * 0.9f else h // clouds follow a landscape-like height upright
    val span = w + hs * 0.9f
    fun cx(base: Float, speed: Float) = ((base * span + (time / 100f) * span * speed) % span) - hs * 0.45f
    cloud(cx(0.1f, 1f), h * 0.2f, hs * 0.07f)
    cloud(cx(0.6f, 0.8f), h * 0.12f, hs * 0.055f)
    val hu = hs
    // Butterflies
    for (b in 0 until 2) {
        val bx = ((hash(b * 7 + 1) + time * 0.02f * (1 + b * 0.4f)) % 1.2f - 0.1f) * w
        val by = h * (0.36f + 0.1f * b) + sin(time * 1.6f + b) * h * 0.03f
        val flap = 0.4f + 0.6f * kotlin.math.abs(sin(time * 9f + b))
        val col = if (b == 0) Color(0xFFFF7A9C) else Color(0xFFFFB23F)
        val s = hu * 0.022f
        drawOval(col, Offset(bx - s * 1.6f * flap, by - s), Size(s * 1.6f * flap, s * 1.4f))
        drawOval(col, Offset(bx, by - s), Size(s * 1.6f * flap, s * 1.4f))
        drawLine(Color(0xFF3B2A8F), Offset(bx, by - s * 0.6f), Offset(bx, by + s * 0.8f), s * 0.25f)
    }
}

enum class SegmentState { Empty, Filled, Fixed, Wrong, Right }

/** One body segment of the caterpillar: round and green, with a dashed pale circle when empty. */
@Composable
fun CaterpillarSegment(letter: String?, size: Dp, state: SegmentState, index: Int, modifier: Modifier = Modifier) {
    val ink = when (state) {
        SegmentState.Empty -> Color(0xFF6B7A8F)
        else -> Color.White
    }
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        if (state == SegmentState.Empty) {
            Canvas(Modifier.fillMaxSize()) {
                val w = this.size.width
                drawCircle(Color.White.copy(alpha = 0.55f), w * 0.48f, Offset(w / 2, w / 2))
                drawCircle(Color(0xFF6B7A8F).copy(alpha = 0.8f), w * 0.4f, Offset(w / 2, w / 2),
                    style = Stroke(w * 0.035f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(w * 0.09f, w * 0.06f))))
            }
        } else {
            val picture = when (state) {
                SegmentState.Wrong -> R.drawable.scene_veh_segment_wrong
                SegmentState.Right -> R.drawable.scene_veh_segment_right
                else -> if (index % 2 == 0) R.drawable.scene_veh_segment_pink else R.drawable.scene_veh_segment_violet
            }
            Image(painterResource(picture), contentDescription = null, modifier = Modifier.fillMaxSize())
        }
        if (letter != null) {
            Text(
                text = letter,
                style = MaterialTheme.typography.titleLarge.baloo(),
                fontSize = (size.value * 0.55f).sp,
                color = ink
            )
        }
    }
}

/** The caterpillar's head: friendly face, antennae, and a worried look after a wrong answer. */
@Composable
fun CaterpillarHead(size: Dp, mood: SegmentState, modifier: Modifier = Modifier) {
    val picture = if (mood == SegmentState.Wrong) R.drawable.scene_veh_head_worried else R.drawable.scene_veh_head
    Image(painterResource(picture), contentDescription = null, contentScale = ContentScale.FillBounds, modifier = modifier.size(size * 1.15f, size * 1.25f))
}

private val LeafPictures = listOf(
    R.drawable.scene_veh_leaf0, R.drawable.scene_veh_leaf1, R.drawable.scene_veh_leaf2, R.drawable.scene_veh_leaf3, R.drawable.scene_veh_leaf4
)

/** A leaf with a letter on it: tap it to feed the caterpillar. */
@Composable
fun LeafLetter(letter: String, size: Dp, colorIndex: Int, modifier: Modifier = Modifier) {
    Box(modifier.size(size, size * 1.05f), contentAlignment = Alignment.Center) {
        // Warm candy colours: green leaves would disappear into the green hills
        Image(painterResource(LeafPictures[colorIndex.mod(LeafPictures.size)]), contentDescription = null,
            contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize())
        Text(
            text = letter,
            style = MaterialTheme.typography.titleLarge.baloo(),
            fontSize = (size.value * 0.55f).sp,
            color = Color.White,
            modifier = Modifier.padding(top = size * 0.04f)
        )
    }
}


private val CelebrationColors = listOf(
    Color(0xFFFFC233), Color(0xFFFF5C8A), Color(0xFFFF8A3D), Color(0xFF9C5BD6), Color(0xFFFFFFFF)
)

/**
 * The garden celebrating a finished word: a rainbow grows across the sky ([rainbow], drawn behind the caterpillar)
 * and a burst of stars flies out from it ([stars], drawn in front). [t] is the seconds since the word was right.
 */
@Composable
fun GardenCelebration(t: Float, stars: Boolean, modifier: Modifier = Modifier) {
    if (t < 0f) return
    Canvas(modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (!stars) {
            // Rainbow: seven bands growing from the left to the right, fading out at the end
            val grow = (t / 0.55f).coerceIn(0f, 1f)
            val alpha = if (t < 1.3f) 1f else (1f - (t - 1.3f) / 0.4f).coerceIn(0f, 1f)
            if (alpha > 0f) {
                val cx = w / 2
                val cy = h * 0.78f
                val band = h * 0.028f
                val colors = listOf(0xFFFF5C5C, 0xFFFF9F43, 0xFFFFD84D, 0xFF5BD97B, 0xFF58B8FF, 0xFFB57BFF, 0xFFFF8AD0)
                for ((k, c) in colors.withIndex()) {
                    val r = h * 0.56f - k * band
                    drawArc(Color(c).copy(alpha = 0.85f * alpha), 180f, 180f * grow, false, Offset(cx - r, cy - r), Size(r * 2, r * 2), style = Stroke(band * 1.05f))
                }
            }
        } else {
            val c = Offset(w / 2, h * 0.37f)
            val p = (t / 1.4f).coerceIn(0f, 1f)
            if (p < 1f) {
                for (k in 0 until 18) {
                    val a = (k * 20f + hash(k) * 12f) * PI.toFloat() / 180f
                    val d = h * (0.1f + 0.5f * p) * (0.7f + 0.6f * hash(k + 7))
                    val pos = Offset(c.x + cos(a) * d * 1.5f, c.y + sin(a) * d - h * 0.05f * p)
                    drawSparkle(pos, h * 0.035f * (1f - 0.4f * p), CelebrationColors[k % CelebrationColors.size].copy(alpha = 1f - p), p * 120f)
                }
                drawCircle(Color.White.copy(alpha = 0.7f * (1f - p)), h * (0.1f + 0.5f * p), c, style = Stroke(4.dp.toPx() * (1f - p) + 1f))
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSparkle(c: Offset, r: Float, color: Color, rotation: Float) {
    rotate(rotation, c) {
        val path = Path()
        for (k in 0 until 8) {
            val rad = if (k % 2 == 0) r else r * 0.32f
            val a = (-90f + k * 45f) * PI.toFloat() / 180f
            val x = c.x + cos(a) * rad
            val y = c.y + sin(a) * rad
            if (k == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path, color)
    }
}
