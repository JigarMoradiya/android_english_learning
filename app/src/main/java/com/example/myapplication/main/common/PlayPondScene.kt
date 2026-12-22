package com.example.myapplication.main.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.res.painterResource
import com.example.myapplication.R
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.baloo
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// The "frog pond" look for put-in-order games: a sunny pond with banks on both sides, lily pads
// that carry the letters as a path across the water, and a frog that hops along it. Drawn in
// code, same as iOS PlayPondScene.swift.

/**
 * Sunny pond, rendered in Blender (eng/art/blender/pond.py): one picture per screen shape, with the
 * water starting at [waterTop]. Only the dragonfly is drawn on top, so the scene stays alive.
 */
@Composable
fun PlayPondBackdrop(modifier: Modifier = Modifier, waterTop: Float = POND_WATER_TOP) {
    val time by rememberSceneTime()
    BoxWithConstraints(modifier.fillMaxSize()) {
        val aspect = maxWidth / maxHeight
        val picture = when {
            aspect > 1.75f -> R.drawable.pond_bg_land
            aspect >= 1f -> R.drawable.pond_bg_land_tab
            aspect < 0.62f -> R.drawable.pond_bg_port
            else -> R.drawable.pond_bg_port_tab
        }
        // cropping around the water line keeps it at the same height on every screen
        Image(
            painter = painterResource(picture),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = BiasAlignment(0f, waterTop * 2f - 1f),
            modifier = Modifier.fillMaxSize()
        )
        Canvas(Modifier.fillMaxSize()) { drawDragonfly(time) }
    }
}

/** Where the water starts, as a fraction of the height. */
const val POND_WATER_TOP = 0.34f

/** Upright the screen is tall, so the water starts higher and the lily-pad path has room inside it. */
const val POND_WATER_TOP_PORTRAIT = 0.27f

private fun DrawScope.drawDragonfly(time: Float) {
    val w = size.width
    val h = size.height
    val dx = ((hash(4) + time * 0.03f) % 1.2f - 0.1f) * w
    val dy = h * 0.3f + sin(time * 2f) * h * 0.03f
    val flap = sin(time * 30f) * h * 0.006f
    drawLine(Color(0xFF3B6FE0), Offset(dx - h * 0.025f, dy), Offset(dx + h * 0.025f, dy), h * 0.006f, StrokeCap.Round)
    drawOval(Color(0x88FFFFFF), Offset(dx - h * 0.015f, dy - h * 0.018f - flap), Size(h * 0.03f, h * 0.012f))
    drawOval(Color(0x88FFFFFF), Offset(dx - h * 0.015f, dy + h * 0.006f + flap), Size(h * 0.03f, h * 0.012f))
}

enum class PadState { Empty, Filled, Right, Wrong }

private val PadPictures = listOf(R.drawable.pond_pad1, R.drawable.pond_pad2, R.drawable.pond_pad3)

/** A lily pad carrying a letter; an empty slot is just a ripple ring on the water. */
@Composable
fun LilyPad(letter: String?, size: Dp, state: PadState, colorIndex: Int, modifier: Modifier = Modifier) {
    Box(modifier.size(size, size * 0.8f), contentAlignment = Alignment.Center) {
        if (state == PadState.Empty) {
            Canvas(Modifier.fillMaxSize()) {
                val w = this.size.width
                val h = this.size.height
                drawOval(Color(0x33FFFFFF), Offset(w * 0.04f, h * 0.1f), Size(w * 0.92f, h * 0.8f))
                drawOval(Color(0xCCFFFFFF), Offset(w * 0.06f, h * 0.12f), Size(w * 0.88f, h * 0.76f),
                    style = Stroke(w * 0.03f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(w * 0.08f, w * 0.06f))))
            }
        } else {
            val picture = when (state) {
                PadState.Wrong -> R.drawable.pond_pad_wrong
                PadState.Right -> R.drawable.pond_pad_right
                else -> PadPictures[colorIndex.mod(PadPictures.size)]
            }
            Image(painterResource(picture), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
            if (letter != null) {
                Text(
                    text = letter,
                    style = MaterialTheme.typography.titleLarge.baloo().copy(
                        shadow = Shadow(Color(0x99104A20), Offset(0f, 5f), 6f)
                    ),
                    fontSize = (size.value * 0.5f).sp,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = size * 0.04f)
                )
            }
        }
    }
}

enum class FrogMood { Happy, Worried, Jumping }

/** A friendly 3D frog, sitting. [mood] changes the face and, mid-hop, the legs. */
@Composable
fun PondFrog(size: Dp, mood: FrogMood, modifier: Modifier = Modifier) {
    val picture = when (mood) {
        FrogMood.Happy -> R.drawable.pond_frog_happy
        FrogMood.Worried -> R.drawable.pond_frog_worried
        FrogMood.Jumping -> R.drawable.pond_frog_jump
    }
    Image(painterResource(picture), contentDescription = null, contentScale = ContentScale.Fit, modifier = modifier.size(size, size * 0.9f))
}

/** A small splash ring that expands and fades, shown where something drops into the water. */
@Composable
fun PondSplash(progress: Float, size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        if (progress <= 0f || progress >= 1f) return@Canvas
        val r = this.size.width * (0.2f + 0.45f * progress)
        val a = (1f - progress).coerceIn(0f, 1f)
        drawOval(Color.White.copy(alpha = a * 0.8f), Offset(this.size.width / 2 - r, this.size.height / 2 - r * 0.4f), Size(r * 2, r * 0.8f), style = Stroke(this.size.width * 0.03f))
        for (k in 0 until 6) {
            val ang = k * PI.toFloat() / 3f
            val d = r * 0.9f
            val up = abs(sin(progress * PI.toFloat())) * this.size.width * 0.25f
            drawCircle(Color.White.copy(alpha = a), this.size.width * 0.02f, Offset(this.size.width / 2 + cos(ang) * d, this.size.height / 2 - up + sin(ang) * d * 0.3f))
        }
    }
}

/** A small grassy bank the frog sits on at the start and the end of the path (upright, where the pond has no side banks). */
@Composable
fun PondMound(width: Dp, modifier: Modifier = Modifier) {
    Image(painterResource(R.drawable.pond_mound), contentDescription = null, contentScale = ContentScale.Fit, modifier = modifier.size(width, width * 3f / 7f))
}
