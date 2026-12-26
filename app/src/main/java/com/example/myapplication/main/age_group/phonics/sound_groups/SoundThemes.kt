package com.example.myapplication.main.age_group.phonics.sound_groups

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.myapplication.R
import com.example.myapplication.main.common.PlayGardenBackdrop
import com.example.myapplication.main.common.SceneArt
import com.example.myapplication.main.common.SceneBackdrop
import com.example.myapplication.main.common.getImageResFromWord

// How each sound group looks: its scene, its frames and what flies in "Pop it". Same as iOS SoundThemes.swift.

/** The group's scene, softened so the play things in front of it are what the eye goes to. */
@Composable
internal fun SoundBackdrop(theme: SoundTheme = SoundGroupsData.groups.first().theme, still: Boolean = false) {
    Box(Modifier.fillMaxSize()) {
        // nothing moves behind a list that scrolls
        if (theme.art == SceneArt.GARDEN && !still) PlayGardenBackdrop() else SceneBackdrop(theme.art, Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(Color.White.copy(alpha = theme.wash)))
    }
}

/** The small strip of the group's world shown on its board; a full scene would stall the scrolling. */
internal fun bannerArt(art: SceneArt): Int = when (art) {
    SceneArt.SEA -> R.drawable.sound_banner_sea
    SceneArt.SPACE -> R.drawable.sound_banner_space
    SceneArt.PARTY -> R.drawable.sound_banner_party
    SceneArt.HARBOR -> R.drawable.sound_banner_harbor
    SceneArt.PIRATES -> R.drawable.sound_banner_pirates
    SceneArt.SKY -> R.drawable.sound_banner_sky
    else -> R.drawable.sound_banner_garden
}

/** A picture from the app, or an emoji where there is none. */
@Composable
internal fun SoundPicture(name: String, size: Dp, modifier: Modifier = Modifier) {
    val emoji = SoundGroupsData.standIns[name]
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        if (emoji != null) {
            val fontSize = with(LocalDensity.current) { (size * 0.7f).toSp() }
            Text(emoji, fontSize = fontSize, maxLines = 1, softWrap = false)
        } else {
            // two pictures are not in the shared word list
            val res = when (name) {
                "snail" -> R.drawable.snail
                "tent" -> R.drawable.tent
                else -> getImageResFromWord(name) ?: R.drawable.drum
            }
            Image(painterResource(res), contentDescription = name, modifier = Modifier.fillMaxSize())
        }
    }
}

private val popColors = listOf(
    Color(0xFFE8545C), Color(0xFF3E97E0), Color(0xFFF2B63D), Color(0xFF43BF6D), Color(0xFF9B6BE8), Color(0xFFF4749A)
)
private val balloonArt = listOf(
    R.drawable.scene_veh_balloon0, R.drawable.scene_veh_balloon1, R.drawable.scene_veh_balloon2,
    R.drawable.scene_veh_balloon3, R.drawable.scene_veh_balloon4, R.drawable.scene_veh_balloon5
)

/** One flying thing with its letters, drawn in the group's own style, in a box of width x width * 1.3. */
@Composable
internal fun SoundPopPiece(style: SoundPopStyle, index: Int, letters: String, width: Dp) {
    val color = popColors[index % popColors.size]
    val textColor = when (style) {
        SoundPopStyle.COIN -> Color(0xFF7A4A0C)
        SoundPopStyle.RING -> Color(0xFF1D4F8C)
        SoundPopStyle.CLOUD -> color
        else -> Color.White
    }
    Box(Modifier.size(width, width * 1.3f), contentAlignment = Alignment.Center) {
        if (style == SoundPopStyle.BALLOON) {
            // the string hangs from the knot
            Canvas(Modifier.fillMaxSize()) {
                val w = size.width
                val x = w / 2
                val top = w * 1.24f
                val string = Path().apply {
                    moveTo(x, top)
                    cubicTo(x + w * 0.16f, top + w * 0.14f, x - w * 0.16f, top + w * 0.3f, x, top + w * 0.46f)
                }
                drawPath(string, Color(0xFF7A6A5A), style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
            }
            Image(painterResource(balloonArt[index % balloonArt.size]), contentDescription = null, modifier = Modifier.fillMaxSize())
        } else {
            Canvas(Modifier.size(width)) { drawPopShape(style, color) }
        }
        if (letters.isNotEmpty()) {
            val fontSize = with(LocalDensity.current) { (width * if (letters.length > 1) 0.4f else 0.48f).toSp() }
            val shadow = if (textColor == Color.White) Shadow(Color.Black.copy(alpha = 0.35f), blurRadius = 4f) else null
            Text(
                letters,
                style = soundText(fontSize, textColor, FontWeight.ExtraBold).copy(shadow = shadow),
                modifier = Modifier.offset(y = if (style == SoundPopStyle.BALLOON) -width * 0.14f else 0.dp),
                maxLines = 1, softWrap = false
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawPopShape(style: SoundPopStyle, color: Color) {
    val w = size.width
    val c = Offset(w / 2, w / 2)
    when (style) {
        SoundPopStyle.BUBBLE -> {
            drawCircle(Brush.radialGradient(listOf(color.copy(alpha = 0.55f), color.copy(alpha = 0.95f)), c, w * 0.52f), w / 2, c)
            drawCircle(Color.White.copy(alpha = 0.9f), w / 2, c, style = Stroke(3.dp.toPx()))
            rotate(-35f, Offset(w * 0.28f, w * 0.26f)) {
                drawOval(Color.White.copy(alpha = 0.75f), Offset(w * 0.16f, w * 0.19f), Size(w * 0.24f, w * 0.14f))
            }
        }
        SoundPopStyle.PLANET -> {
            drawCircle(Brush.linearGradient(listOf(color.copy(alpha = 0.85f), color), Offset.Zero, Offset(w, w)), w * 0.43f, c)
            drawCircle(Color.White.copy(alpha = 0.22f), w * 0.1f, Offset(w * 0.3f, w * 0.3f))
            rotate(-16f, Offset(w / 2, w * 0.74f)) {
                drawOval(Color(0xFFFFE08A), Offset(-w * 0.06f, w * 0.59f), Size(w * 1.12f, w * 0.3f), style = Stroke(w * 0.055f))
            }
        }
        SoundPopStyle.RING -> {
            drawCircle(Color(0xFFFFF4DC), w / 2, c)
            val band = w * 0.17f
            drawCircle(Color.White, w / 2 - band / 2, c, style = Stroke(band))
            drawCircle(
                Color(0xFFE8545C), w / 2 - band / 2, c,
                style = Stroke(band, pathEffect = PathEffect.dashPathEffect(floatArrayOf(w * 0.32f, w * 0.33f)))
            )
            drawCircle(Color(0xFFB93B43), w / 2 - 1.dp.toPx(), c, style = Stroke(2.dp.toPx()))
        }
        SoundPopStyle.COIN -> {
            drawCircle(Color(0xFFB77B12), w / 2, c + Offset(0f, 5.dp.toPx()))
            drawCircle(Brush.linearGradient(listOf(Color(0xFFFFE27A), Color(0xFFF2B11F)), Offset.Zero, Offset(w, w)), w / 2, c)
            drawCircle(Color(0xFFD99716), w * 0.39f, c, style = Stroke(w * 0.08f))
        }
        SoundPopStyle.CLOUD -> {
            val puffs = listOf(Triple(-0.26f, 0.08f, 0.52f), Triple(0.26f, 0.08f, 0.52f), Triple(0f, -0.14f, 0.66f), Triple(0f, 0.12f, 0.6f))
            puffs.forEach { (x, y, d) -> drawCircle(Color(0xFFB9D9F2), w * d / 2, c + Offset(w * x, w * y + 5.dp.toPx())) }
            puffs.forEach { (x, y, d) -> drawCircle(Color.White, w * d / 2, c + Offset(w * x, w * y)) }
        }
        SoundPopStyle.BALLOON -> Unit
    }
}
