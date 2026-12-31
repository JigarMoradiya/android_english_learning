package com.example.myapplication.main.age_group.phonics.sound_groups

import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.Alignment
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.myapplication.R
import com.example.myapplication.main.common.rememberSceneTime
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

// Two rooms with something always moving. Story pages: a reading room, painted pale so the story's picture stands
// out, with sparkles drifting up. Sound Groups home: a playroom with soap bubbles. A paper plane crosses both now
// and then. Same as iOS StoryRoom.swift.

@Composable
internal fun StoryRoom(home: Boolean = false) {
    val time by rememberSceneTime()
    BoxWithConstraints(Modifier.fillMaxSize().background(if (home) Color(0xFFDFF0FD) else Color(0xFFFDF2E3))) {
        val upright = maxWidth < maxHeight
        val tablet = minOf(maxWidth, maxHeight) >= 600.dp
        val room = rememberPicture(
            when {
                upright && tablet -> if (home) R.drawable.home_room_port_tab else R.drawable.story_room_port_tab
                upright -> if (home) R.drawable.home_room_port else R.drawable.story_room_port
                tablet -> if (home) R.drawable.home_room_land_tab else R.drawable.story_room_land_tab
                else -> if (home) R.drawable.home_room_land else R.drawable.story_room_land
            }
        )
        if (room != null) Image(room, contentDescription = null, contentScale = ContentScale.Crop, alignment = Alignment.BottomCenter, modifier = Modifier.fillMaxSize())

        Canvas(Modifier.fillMaxSize()) {
            if (home) bubbles(time) else dust(time)
            plane(time)
        }
    }
}

/** A steady scatter: the same [i] always lands in the same place. */
private fun spot(i: Int): Float {
    val v = sin(i * 12.9898f) * 43758.547f
    return v - floor(v)
}

/** Little golden sparkles drifting up. */
private fun DrawScope.dust(time: Float) {
    for (i in 0 until 16) {
        val up = (time * (0.012f + 0.012f * spot(i + 40)) + spot(i)) % 1f
        val x = spot(i + 20) * size.width + sin(time * 0.5f + i) * 14.dp.toPx()
        val y = size.height * (1f - up)
        val r = (2.5f + 3f * spot(i + 60)).dp.toPx()
        val shine = 0.25f + 0.3f * (0.5f + 0.5f * sin(time * 1.7f + i * 2.1f))
        val star = Path().apply {
            moveTo(x, y - r)
            quadraticTo(x, y, x + r, y)
            quadraticTo(x, y, x, y + r)
            quadraticTo(x, y, x - r, y)
            quadraticTo(x, y, x, y - r)
        }
        drawPath(star, Color(0xFFF29A2E).copy(alpha = shine))
    }
}

/** Soap bubbles floating up, each in its own lane. */
private fun DrawScope.bubbles(time: Float) {
    val tints = listOf(Color(0xFF5BA8EE), Color(0xFF9B6BE8), Color(0xFFF4749A), Color(0xFF43BF6D))
    for (i in 0 until 7) {
        val up = (time * (0.03f + 0.012f * spot(i + 40)) + spot(i + 3)) % 1f
        val x = (i + 0.5f) / 7f * size.width + sin(time * 0.8f + i * 1.7f) * 12.dp.toPx()
        val r = (9f + 11f * spot(i + 60)).dp.toPx()
        val at = Offset(x, size.height + r - up * (size.height + 2 * r))
        drawCircle(tints[i % tints.size].copy(alpha = 0.14f), r, at)
        drawCircle(tints[i % tints.size].copy(alpha = 0.55f), r, at, style = Stroke(1.6.dp.toPx()))
        drawCircle(Color.White.copy(alpha = 0.9f), r * 0.18f, at + Offset(-r * 0.38f, -r * 0.4f))
    }
}

/** A paper plane crosses the room every now and then. */
private fun DrawScope.plane(time: Float) {
    val fly = (time % 17f) / 8f
    if (fly > 1f) return
    val s = 17.dp.toPx()
    val x = -2 * s + fly * (size.width + 4 * s)
    val y = size.height * 0.24f + sin(fly * 3 * PI.toFloat()) * size.height * 0.025f - fly * size.height * 0.05f
    val top = Path().apply { moveTo(x + s, y); lineTo(x - s, y - s * 0.65f); lineTo(x - s * 0.45f, y); close() }
    val under = Path().apply { moveTo(x + s, y); lineTo(x - s * 0.45f, y); lineTo(x - s * 0.85f, y + s * 0.5f); close() }
    drawPath(top, Color(0xFFA9CFF5))
    drawPath(under, Color(0xFF6FA8E6))
}
