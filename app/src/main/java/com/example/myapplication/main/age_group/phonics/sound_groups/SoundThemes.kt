package com.example.myapplication.main.age_group.phonics.sound_groups

import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.BoxWithConstraints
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
import com.example.myapplication.data.generation.letter.ImageWordMapper

// How each sound group looks: its scene, its frames and what flies in "Pop it". Same as iOS SoundThemes.swift.

/** The sky behind each theme, top to bottom; it shows at once while the scenery loads. */
private fun skyColors(art: SoundArt): List<Color> = when (art) {
    SoundArt.GARDEN -> listOf(Color(0xFF8CC6F4), Color(0xFFE2F4FF))
    SoundArt.SEA -> listOf(Color(0xFF84D0F0), Color(0xFF1674BA))
    SoundArt.SPACE -> listOf(Color(0xFF261664), Color(0xFF623CB0))
    SoundArt.PARTY -> listOf(Color(0xFF88BEF4), Color(0xFFFFECE6))
    SoundArt.HARBOR -> listOf(Color(0xFF74B8EE), Color(0xFFDEF2FF))
    SoundArt.PIRATES -> listOf(Color(0xFF56B6E8), Color(0xFFC6F0FA))
    SoundArt.SKY -> listOf(Color(0xFF549CEC), Color(0xFFD6EEFF))
    SoundArt.JUNGLE -> listOf(Color(0xFF8FD6C4), Color(0xFFE4F8D8))
    SoundArt.SNOW -> listOf(Color(0xFF8FBCEC), Color(0xFFEAF6FF))
    SoundArt.CASTLE -> listOf(Color(0xFF9C9CE8), Color(0xFFFFE0D0))
    SoundArt.FARM -> listOf(Color(0xFF7EC2F4), Color(0xFFFFF0D0))
    SoundArt.DESERT -> listOf(Color(0xFF7CC4EC), Color(0xFFFFE6B8))
    SoundArt.STATION -> listOf(Color(0xFF86C4F0), Color(0xFFEAF8FF))
    SoundArt.CANDY -> listOf(Color(0xFFFFB3DA), Color(0xFFFFF0D8))
    SoundArt.DINO -> listOf(Color(0xFFF4B07A), Color(0xFFFFE8B0))
}

/** One theme's scenery, see-through above the ground: for upright and for sideways. */
private data class Strip(val port: Int, val wide: Int)

private fun strip(art: SoundArt): Strip = when (art) {
    SoundArt.GARDEN -> Strip(R.drawable.sound_strip_garden, R.drawable.sound_strip_garden_wide)
    SoundArt.SEA -> Strip(R.drawable.sound_strip_sea, R.drawable.sound_strip_sea_wide)
    SoundArt.SPACE -> Strip(R.drawable.sound_strip_space, R.drawable.sound_strip_space_wide)
    SoundArt.PARTY -> Strip(R.drawable.sound_strip_party, R.drawable.sound_strip_party_wide)
    SoundArt.HARBOR -> Strip(R.drawable.sound_strip_harbor, R.drawable.sound_strip_harbor_wide)
    SoundArt.PIRATES -> Strip(R.drawable.sound_strip_pirates, R.drawable.sound_strip_pirates_wide)
    SoundArt.SKY -> Strip(R.drawable.sound_strip_sky, R.drawable.sound_strip_sky_wide)
    SoundArt.JUNGLE -> Strip(R.drawable.sound_strip_jungle, R.drawable.sound_strip_jungle_wide)
    SoundArt.SNOW -> Strip(R.drawable.sound_strip_snow, R.drawable.sound_strip_snow_wide)
    SoundArt.CASTLE -> Strip(R.drawable.sound_strip_castle, R.drawable.sound_strip_castle_wide)
    SoundArt.FARM -> Strip(R.drawable.sound_strip_farm, R.drawable.sound_strip_farm_wide)
    SoundArt.DESERT -> Strip(R.drawable.sound_strip_desert, R.drawable.sound_strip_desert_wide)
    SoundArt.STATION -> Strip(R.drawable.sound_strip_station, R.drawable.sound_strip_station_wide)
    SoundArt.CANDY -> Strip(R.drawable.sound_strip_candy, R.drawable.sound_strip_candy_wide)
    SoundArt.DINO -> Strip(R.drawable.sound_strip_dino, R.drawable.sound_strip_dino_wide)
}

/** A world in layers: the sky, what flies behind the scenery, the scenery itself, then what moves in front. */
@Composable
internal fun SoundWorld(art: SoundArt, upright: Boolean, banner: Boolean, modifier: Modifier) {
    val pictures = strip(art)
    val picture = rememberPicture(if (upright) pictures.port else pictures.wide)
    Box(modifier.background(Brush.verticalGradient(skyColors(art)))) {
        SoundLife(art, LifeLayer.SKY, Modifier.fillMaxSize(), banner)
        if (picture != null) {
            Image(picture, contentDescription = null, contentScale = ContentScale.FillWidth, alignment = Alignment.BottomCenter, modifier = Modifier.fillMaxSize())
        }
        SoundLife(art, LifeLayer.FRONT, Modifier.fillMaxSize(), banner)
    }
}

/** The board's world behind a whole page. */
@Composable
internal fun SoundBackdrop(theme: SoundTheme = SoundGroupsData.groups.first().theme) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        SoundWorld(theme.art, upright = maxWidth < maxHeight, banner = false, modifier = Modifier.fillMaxSize())
    }
}

/** The board's window into its world. */
@Composable
internal fun SoundBanner(art: SoundArt, portrait: Boolean, modifier: Modifier = Modifier) {
    SoundWorld(art, portrait, banner = true, modifier = modifier.fillMaxWidth().aspectRatio(if (portrait) 1080f / 390f else 2160f / 300f))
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
            val picture = rememberPicture(soundPictureRes(name))
            if (picture != null) Image(picture, contentDescription = name, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
        }
    }
}

/** Two pictures are not in the shared word list. */
internal fun soundPictureRes(name: String): Int = when (name) {
    "snail" -> R.drawable.snail
    "tent" -> R.drawable.tent
    "glue" -> R.drawable.glue
    "shell" -> R.drawable.shell
    "vest" -> R.drawable.vest
    "shark" -> R.drawable.shark
    "yogurt" -> R.drawable.yogurt
    else -> ImageWordMapper.get(name) ?: R.drawable.drum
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
            val fit = if (letters.length == 1) 0.48f else minOf(0.4f, 1.2f / letters.length)
            val fontSize = with(LocalDensity.current) { (width * fit).toSp() }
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
