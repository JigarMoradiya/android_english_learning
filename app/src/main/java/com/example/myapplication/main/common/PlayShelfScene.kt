package com.example.myapplication.main.common

import com.example.myapplication.main.age_group.phonics.sound_groups.LifeLayer
import com.example.myapplication.main.age_group.phonics.sound_groups.SoundArt
import com.example.myapplication.main.age_group.phonics.sound_groups.SoundLife
import androidx.compose.ui.graphics.toArgb
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.runtime.remember
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.unit.dp

// A calm indoor "display shelf" look for menu pages: a warm wall with a faint dot pattern, and a
// wooden shelf the cards stand on. Same as iOS PlayShelfScene.swift.

/** Warm cream wall with soft polka dots. */
@Composable
fun PlayWallBackdrop(
    modifier: Modifier = Modifier,
    top: Color = Color(0xFFFFF4E0),
    bottom: Color = Color(0xFFFFE2BC)
) {
    // remember the wall colour so cards drawn on it can pick a matching face (see wallFace)
    remember(bottom) { WallTint.bottom = bottom }
    // the page's own colour washes over a 3D world picked to go with it, so text stays easy to read
    Box(modifier.fillMaxSize()) {
        SceneBackdrop(sceneForWall(bottom), Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(top.copy(alpha = 0.86f), bottom.copy(alpha = 0.74f)))))
        // over the wash, faint enough that the page's words stay first
        val life = lifeForWall(sceneForWall(bottom))
        SoundLife(life, if (life == SoundArt.SPACE) LifeLayer.SKY else LifeLayer.FRONT, Modifier.fillMaxSize(), strength = 0.55f)
    }
}

/** Which world goes with a wall colour, by its hue. Same as iOS PlayWallBackdrop.scene. */
private fun sceneForWall(color: Color): SceneArt {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(color.toArgb(), hsv)
    if (hsv[1] < 0.08f) return SceneArt.SKY
    return when (hsv[0].toInt()) {
        in 18 until 65 -> SceneArt.GARDEN
        in 65 until 165 -> SceneArt.TRAIN
        in 165 until 200 -> SceneArt.SEA
        in 200 until 225 -> SceneArt.HARBOR
        in 225 until 250 -> SceneArt.SKY
        in 250 until 325 -> SceneArt.SPACE
        else -> SceneArt.PARTY
    }
}

/** What moves on a wall. The wall picture is one piece, so no clouds: they would pass in front of its trees. */
private fun lifeForWall(scene: SceneArt): SoundArt = when (scene) {
    SceneArt.SEA -> SoundArt.SEA
    SceneArt.SPACE -> SoundArt.SPACE
    SceneArt.PARTY -> SoundArt.PARTY
    else -> SoundArt.GARDEN
}

/** A chunky wooden shelf plank. Put it behind the cards, aligned to their bottom edge. */
@Composable
fun PlayShelf(modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxWidth().height(34.dp)) {
        val w = size.width
        val h = size.height
        val top = h * 0.42f // the lit top surface; below it the plank's front face
        val r = CornerRadius(8.dp.toPx())
        // Drop shadow on the wall
        drawRoundRect(Color(0x22000000), Offset(6.dp.toPx(), 6.dp.toPx()), Size(w - 12.dp.toPx(), h), r)
        // Front face
        drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFC98B4B), Color(0xFFA9692F)), top, h), Offset(0f, top - 4.dp.toPx()), Size(w, h - top + 4.dp.toPx()), r)
        // Top surface
        drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFF1C991), Color(0xFFE2A866)), 0f, top), Offset(0f, 0f), Size(w, top + 2.dp.toPx()), r)
        // Wood grain
        for (k in 1..5) {
            val gx = w * k / 6f
            drawLine(Color(0x22703A12), Offset(gx - 24.dp.toPx(), top + 6.dp.toPx()), Offset(gx + 24.dp.toPx(), top + 6.dp.toPx()), 2.dp.toPx())
        }
    }
}

/**
 * Cream wall with a garland of little flags across the top, and a wooden table across the bottom
 * (from [tableTop] of the height down) that the cards stand on.
 */
@Composable
fun PlayTableBackdrop(
    modifier: Modifier = Modifier,
    top: Color = Color(0xFFFFF4E0),
    bottom: Color = Color(0xFFFFE2BC),
    tableTop: Float = 0.70f,
    garland: Boolean = true,
    planks: Boolean = false, // vertical wooden planks on the wall instead of dots (barn)
    floorTop: Color = Color(0xFFEDC48F),
    floorBottom: Color = Color(0xFFD39B5C)
) {
    Canvas(modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val ty = h * tableTop
        // Wall
        drawRect(Brush.verticalGradient(listOf(top, bottom), 0f, ty), size = Size(w, ty + 2f))
        val step = h / 7f
        var row = 0
        var y = step * 0.5f
        if (planks) {
            // Barn wall: vertical plank seams with a few knots
            var px = 0f
            var k = 0
            while (px < w) {
                drawLine(Color(0x1F8A5A2B), Offset(px, 0f), Offset(px, ty), 2.dp.toPx())
                drawCircle(Color(0x168A5A2B), 3.dp.toPx(), Offset(px + w * 0.02f, ty * (0.25f + 0.5f * ((k * 37) % 5) / 5f)))
                px += h * 0.34f; k++
            }
            y = ty + step // no dots on a barn wall
        }
        while (y < ty) {
            var x = if (row % 2 == 0) step * 0.5f else step
            while (x < w + step) {
                drawCircle(Color(0x33FFFFFF), step * 0.16f, Offset(x, y))
                x += step
            }
            y += step * 0.75f
            row++
        }
        // Garland across the top: two swags of little flags
        val flagColors = listOf(Color(0xFFFF6F91), Color(0xFFFFC233), Color(0xFF3CCF6E), Color(0xFF4DA3FF), Color(0xFFE67639), Color(0xFF9C5BD6))
        // Upright the screen is tall: size the flags from a landscape-like height, and hang the garland in the
        // status-bar strip across the full width, clear of the header row
        val upright = h > w
        val hh = if (upright) w * 0.46f else h
        val y0 = if (upright) 0f else h * 0.02f
        val sag = hh * (if (upright) 0.05f else 0.06f)
        // starts to the right of the back button, so the top-left corner stays clean
        val gx0 = if (upright) 0f else w * 0.32f
        // upright it runs the whole way across but stops ~100dp short of the right edge, leaving that corner clear
        val gx1 = w
        // Upright: ONE long swag from the top-left corner that slopes down and ends on the right edge, ~100dp below
        // the top. The control point stays high so the string is still clear of the header pill on the left.
        val endY = if (upright) 100.dp.toPx() else y0
        val swags = if (!garland) 0 else if (upright) 1 else 2
        for (sw in 0 until swags) {
            val x0 = if (upright) 0f else gx0 + (gx1 - gx0) * sw / 2f
            val x1 = if (upright) w else gx0 + (gx1 - gx0) * (sw + 1) / 2f
            val cx = if (upright) w * 0.72f else (x0 + x1) / 2f
            val cy = if (upright) y0 + sag else y0 + sag * 2f
            val y1 = if (upright) endY else y0
            val string = Path().apply { moveTo(x0, y0); quadraticBezierTo(cx, cy, x1, y1) }
            drawPath(string, Color(0x99785A3C), style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
            val n = if (upright) 17 else 9
            for (i in 0 until n) {
                val t = (i + 0.5f) / n
                val px = (1 - t) * (1 - t) * x0 + 2 * (1 - t) * t * cx + t * t * x1
                val py = (1 - t) * (1 - t) * y0 + 2 * (1 - t) * t * cy + t * t * y1
                val fw = hh * 0.034f
                val fh = hh * 0.07f
                val flag = Path().apply {
                    moveTo(px - fw, py); lineTo(px + fw, py); lineTo(px, py + fh); close()
                }
                drawPath(flag, flagColors[(sw * n + i) % flagColors.size])
            }
        }
        // Where the wall meets the table
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color(0x26000000)), ty - 14.dp.toPx(), ty), Offset(0f, ty - 14.dp.toPx()), Size(w, 14.dp.toPx()))
        // The table top: warm wood with plank seams and a lit front edge
        drawRect(Brush.verticalGradient(listOf(floorTop, floorBottom), ty, h), Offset(0f, ty), Size(w, h - ty))
        drawRect(Color(0xFFF8DDB4), Offset(0f, ty), Size(w, 5.dp.toPx()))
        val seams = listOf(0.28f, 0.62f)
        for ((k, f) in seams.withIndex()) {
            val sy = ty + (h - ty) * f
            drawLine(Color(0x2B703A12), Offset(0f, sy), Offset(w, sy), 2.dp.toPx())
            // butt joints between the seams, staggered
            val nextY = if (k + 1 < seams.size) ty + (h - ty) * seams[k + 1] else h
            var jx = w * (0.18f + 0.3f * k)
            while (jx < w) {
                drawLine(Color(0x22703A12), Offset(jx, sy), Offset(jx, nextY), 2.dp.toPx())
                jx += w * 0.42f
            }
        }
        // Wood grain
        for (k in 0 until 14) {
            val gy = ty + (h - ty) * (0.08f + 0.9f * ((k * 37) % 14) / 14f)
            val gx = w * ((k * 53) % 100) / 100f
            drawLine(Color(0x14703A12), Offset(gx, gy), Offset(gx + w * 0.12f, gy), 2.dp.toPx(), StrokeCap.Round)
        }
    }
}

/** A soft blurred shadow hugging the bottom of a card, so it looks like it stands on the table. Put it before the card's own drawing. */
fun Modifier.contactShadow(): Modifier = this.drawBehind {
    val r = size.width * 0.5f
    val center = Offset(size.width / 2f, size.height + 6.dp.toPx())
    scale(scaleX = 1f, scaleY = 9.dp.toPx() / r, pivot = center) {
        drawCircle(Brush.radialGradient(listOf(Color(0x4D000000), Color(0x1A000000), Color.Transparent), center, r), r, center)
    }
}
