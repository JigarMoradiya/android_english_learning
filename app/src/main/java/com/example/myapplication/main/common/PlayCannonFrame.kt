package com.example.myapplication.main.common

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.utils.AudioPlayerManager
import com.example.myapplication.utils.extensions.scaled
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

// "Pirate cannon" - the playable screen for picture-to-word questions. A picture card sits at the
// bottom left, the answer words float in barrels on the sea, and a cannon on the dock fires at the
// barrel the child taps. The right barrel bursts; a wrong one is knocked under (the child may try
// again). Same as iOS PlayCannonFrame.swift.

private val PillFace = Color(0xFFFFD9E6)
private val PillLip = Color(0xFFE9A3BF)
private val PillInk = Color(0xFF4A1B35)

// Layout as fractions of the safe area: barrel centres, the cannon's pivot and its length
private const val CANNON_X = 0.5f
// Phones are wide and short, so the dock is a thin strip and the cannon sits low; tablets have height to
// spare, so the cannon stands higher on a deeper dock
private fun isTabletShape(aspect: Float) = aspect < 1.75f
private fun cannonY(aspect: Float) = if (aspect < 1f) 0.875f else if (isTabletShape(aspect)) 0.78f else 0.88f
private fun dockDepth(aspect: Float) = if (isTabletShape(aspect)) 0.13f else 0.045f
private const val CANNON_LEN = 0.19f

// Held upright the barrels sit in one level row, spread wider so each word pill has room
private fun barrelX(i: Int, n: Int, portrait: Boolean = false) = 0.5f + (i - (n - 1) / 2f) * (if (!portrait) 0.25f else if (n <= 3) 0.31f else 0.23f)
private fun barrelY(i: Int, n: Int, portrait: Boolean = false) = if (portrait) 0.55f else if (n == 3 && i == 1) 0.47f else 0.55f
private fun cannonLen(w: Float, h: Float) = if (h > w) min(h * CANNON_LEN, w * 0.26f) else h * CANNON_LEN

/**
 * @param questionKey changes whenever a new question is loaded
 * @param options the answer words, one per barrel; [correct] is the right one
 * @param answered the right barrel has been hit (the next question is counting down)
 * @param onPick the cannon's ball reached the barrel the child tapped; the game decides right or wrong
 * @param onPictureClick tapping the picture card (e.g. to hear the word)
 */
@Composable
fun PlayCannonFrame(
    questionKey: Int,
    options: List<String>,
    correct: String,
    imageRes: Int?,
    display: (String) -> String,
    answered: Boolean,
    promptText: String,
    done: Int,
    total: Int,
    lives: Int,
    onPick: (String) -> Unit,
    onPictureClick: (() -> Unit)?,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val time by rememberSceneTime()
    val scope = rememberCoroutineScope()
    val sunk = remember(questionKey) { mutableStateListOf<String>() }
    var target by remember(questionKey) { mutableStateOf<String?>(null) }
    var bonked by remember(questionKey) { mutableStateOf<String?>(null) }
    var busy by remember(questionKey) { mutableStateOf(false) }
    val aim = remember { Animatable(0f) }
    val ball = remember { Animatable(0f) }
    val burst = remember { Animatable(0f) }
    val bonk = remember { Animatable(0f) }
    LaunchedEffect(questionKey) {
        aim.snapTo(0f); ball.snapTo(0f); burst.snapTo(0f); bonk.snapTo(0f)
    }

    Box(modifier = modifier.fillMaxSize()) {
        PiratesBackdrop(time)

        BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            val w = maxWidth
            val h = maxHeight
            val n = options.size.coerceAtLeast(1)
            val portrait = h > w
            val s = (if (portrait) min(h.value * 0.30f, w.value * (if (n <= 3) 0.24f else 0.19f)) else min(h.value * 0.30f, w.value * 0.15f)).dp // barrel size

            fun fire(i: Int) {
                val option = options[i]
                if (busy || answered || sunk.contains(option)) return
                busy = true
                target = option
                scope.launch {
                    val dx = (barrelX(i, n, portrait) - CANNON_X) * w.value
                    val dy = (cannonY(w.value / h.value) - barrelY(i, n, portrait)) * h.value
                    val angle = Math.toDegrees(atan2(dx.toDouble(), dy.toDouble())).toFloat()
                    aim.animateTo(angle, tween(180))
                    AudioPlayerManager.playThemeSound("cannon_boom")
                    ball.snapTo(0.001f)
                    ball.animateTo(1f, tween(340, easing = LinearEasing))
                    ball.snapTo(0f)
                    onPick(option)
                    if (option == correct) {
                        AudioPlayerManager.playThemeSound("barrel_blast")
                        burst.snapTo(0f)
                        launch {
                            delay(350)
                            AudioPlayerManager.playThemeSound("pond_splash", 0.5f)
                        }
                        burst.animateTo(1f, tween(1200))
                    } else {
                        AudioPlayerManager.playThemeSound("room_clack")
                        sunk.add(option)
                        bonked = option
                        bonk.snapTo(0f)
                        bonk.animateTo(1f, tween(450))
                    }
                    busy = false
                }
            }

            // Barrels with their word pills
            options.forEachIndexed { i, option ->
                val isRight = option == correct
                val isSunk = sunk.contains(option)
                val popped = answered && isRight && burst.value > 0.02f
                val cx = w * barrelX(i, n, portrait)
                val cy = h * barrelY(i, n, portrait) + h * 0.012f * sin(time * 1.4f + i * 2f)
                val tilt = sin(time * 1.1f + i * 1.7f) * 3f +
                    if (option == bonked) sin(bonk.value * 40f) * 10f * (1f - bonk.value) else 0f
                val pillH = if (portrait) h * 0.058f else h * 0.12f
                val shown = display(option)
                val pillMaxW = if (portrait) w * (if (n <= 3) 0.27f else 0.2f) else w * 0.23f
                val fontSp = min(if (portrait) 23f else 30f, (pillMaxW.value - 30f) / (shown.length.coerceAtLeast(1) * 0.68f))
                val pillGreen = answered && isRight
                val pillFace = if (pillGreen) PlayPalette.Green else if (isSunk) Color(0xFFFFC2BA) else PillFace
                val pillLip = if (pillGreen) Color(0xFF22A04D) else if (isSunk) Color(0xFFE88A7F) else PillLip
                val dim = if (isSunk) 0.45f else 1f

                // Barrel (hidden once it has burst)
                if (!popped) {
                    Box(
                        Modifier
                            .offset(x = cx - s / 2, y = cy - s * 0.55f)
                            .size(s, s * 1.1f)
                            .graphicsLayer {
                                rotationZ = tilt
                                alpha = dim
                                scaleX = if (isSunk) 0.88f else 1f
                                scaleY = if (isSunk) 0.88f else 1f
                                translationY = if (isSunk) s.toPx() * 0.12f else 0f
                            }
                            .clickable(
                                enabled = !answered && !isSunk,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { fire(i) },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(Modifier.fillMaxSize()) { drawBarrel() }
                        Text(
                            text = "${i + 1}",
                            style = MaterialTheme.typography.titleLarge.baloo(),
                            fontSize = (s.value * 0.22f).sp.scaled(),
                            color = Color(0xFF5A3A00),
                            modifier = Modifier.offset(y = s * 0.06f)
                        )
                    }
                }

                // Word pill above the barrel
                Box(
                    Modifier
                        .offset(x = cx - pillMaxW / 2, y = cy - s * 0.55f - pillH - 6.dp)
                        .size(pillMaxW, pillH),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        Modifier
                            .wrapContentSize(unbounded = true)
                            .graphicsLayer {
                                alpha = dim
                                val pop = if (pillGreen) 1f + 0.12f * sin(burst.value * PI.toFloat()) else 1f
                                scaleX = pop; scaleY = pop
                            }
                            // layer sits outside this padding so the faded lip isn't clipped
                            .padding(bottom = 4.dp)
                            .drawBehind {
                                drawRoundRect(pillLip, Offset(0f, 4.dp.toPx()), size, CornerRadius(size.height / 2))
                            }
                            .clip(RoundedCornerShape(50))
                            .background(pillFace)
                            .padding(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 12.dp), // room for descenders (g, y, p)
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = shown,
                            style = MaterialTheme.typography.titleLarge.baloo(),
                            fontSize = fontSp.sp.scaled(),
                            maxLines = 1,
                            color = if (pillGreen) Color.White else PillInk
                        )
                    }
                }
            }

            // Dock, cannon, ball and the burst of the barrel that was hit
            Canvas(Modifier.fillMaxSize()) {
                drawDock()
                val px = size.width * CANNON_X
                val py = size.height * cannonY(size.width / size.height)
                val len = cannonLen(size.width, size.height)
                val sinceFire = ball.value
                val recoil = if (sinceFire > 0f && sinceFire < 0.4f) sin(sinceFire / 0.4f * PI.toFloat()) * len * 0.12f else 0f
                drawCannon(px, py, len, aim.value, recoil)
                val up = size.height > size.width
                val ti = options.indexOf(target)
                if (ball.value > 0f && ti >= 0) {
                    val rad = (aim.value * PI / 180.0).toFloat()
                    val mx = px + sin(rad) * len
                    val my = py - cos(rad) * len
                    val tx = size.width * barrelX(ti, n, up)
                    val ty = size.height * barrelY(ti, n, up)
                    val t = ball.value
                    val bx = mx + (tx - mx) * t
                    val by = my + (ty - my) * t - size.height * 0.05f * sin(t * PI.toFloat())
                    // Muzzle flash, then smoke
                    if (t < 0.22f) {
                        val f = 1f - t / 0.22f
                        drawCircle(Color(0xFFFF9F1C).copy(alpha = f), len * 0.42f * (0.6f + f * 0.6f), Offset(mx, my))
                        drawCircle(Color(0xFFFFE27A).copy(alpha = f), len * 0.26f * (0.6f + f * 0.6f), Offset(mx, my))
                    }
                    if (t < 0.6f) {
                        val a = 1f - t / 0.6f
                        drawCircle(Color.White.copy(alpha = 0.7f * a), len * (0.25f + 0.5f * t), Offset(mx, my))
                        drawCircle(Color(0xFFDDE7EE).copy(alpha = 0.6f * a), len * (0.18f + 0.4f * t), Offset(mx + len * 0.2f * t, my - len * 0.15f))
                    }
                    drawCircle(Color(0xFF1B2433), size.height * 0.032f, Offset(bx, by))
                    drawCircle(Color(0x55FFFFFF), size.height * 0.012f, Offset(bx - size.height * 0.01f, by - size.height * 0.01f))
                }
                val ri = options.indexOf(correct)
                if (burst.value > 0f && answered && ri >= 0) {
                    drawBurst(Offset(size.width * barrelX(ri, n, up), size.height * barrelY(ri, n, up)), s.toPx() * 1.5f, burst.value)
                }
            }

            // The picture the words are about, bottom left
            if (imageRes != null) {
                val pic = (if (portrait) min(h.value * 0.2f, w.value * 0.42f) else min(h.value * 0.30f, w.value * 0.17f)).dp
                Box(
                    Modifier
                        .offset(x = if (portrait) (w - pic) / 2 else w * 0.02f, y = if (portrait) h * 0.15f else h * 0.97f - pic)
                        .size(pic)
                        .drawBehind {
                            drawRoundRect(Color(0xFFE9A3BF), Offset(0f, 6.dp.toPx()), size, CornerRadius(pic.toPx() * 0.14f))
                        }
                        .background(Color.White, RoundedCornerShape(pic * 0.14f))
                        .border(3.dp, Color(0xFFFFC9DA), RoundedCornerShape(pic * 0.14f))
                        .then(
                            if (onPictureClick != null) Modifier.clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onPictureClick
                            ) else Modifier
                        )
                        .padding(pic * 0.07f),
                    contentAlignment = Alignment.Center
                ) {
                    Image(painterResource(imageRes), contentDescription = null, modifier = Modifier.fillMaxSize())
                    if (onPictureClick != null) {
                        Text(
                            "🔊", fontSize = (pic.value * 0.18f).sp,
                            modifier = Modifier.align(Alignment.BottomEnd)
                        )
                    }
                }
            }
        }

        // Header: close button, prompt / countdown in the centre, hearts + round progress on the right
        if (isPortraitNow()) {
            androidx.compose.foundation.layout.Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Box(Modifier.fillMaxWidth()) {
                    PlayExitButton(onClick = onExit, modifier = Modifier.align(Alignment.CenterStart))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.align(Alignment.CenterEnd)
                    ) {
                        PlayHearts(lives = lives)
                        PlayRoundProgress(done = done, total = total)
                    }
                }
                Box(Modifier.padding(top = 6.dp)) { PlayPromptPill(text = promptText, onClick = null) }
            }
        } else
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            PlayExitButton(onClick = onExit, modifier = Modifier.align(Alignment.CenterStart))
            Box(Modifier.align(Alignment.Center)) {
                PlayPromptPill(text = promptText, onClick = null)
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                PlayHearts(lives = lives)
                PlayRoundProgress(done = done, total = total)
            }
        }
    }
}

/** Turquoise sea with drifting wave lines, light dots and a little palm island far away. */
@Composable
private fun PiratesBackdrop(time: Float) {
    Canvas(Modifier.fillMaxSize().clipToBounds()) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(Color(0xFF5EDAE3), Color(0xFF1AA6CC), Color(0xFF0E86B5)), 0f, h))
        // Sun glow
        drawCircle(Brush.radialGradient(listOf(Color(0x55FFF6C8), Color.Transparent), Offset(w * 0.12f, h * 0.05f), h * 0.5f), h * 0.5f, Offset(w * 0.12f, h * 0.05f))
        // Palm island, bottom right, beside the dock
        // Mirrors the picture card on the left: same distance from the edge, same bottom line
        val ix = if (h > w) w * 0.9f else w - (w * 0.02f + min(h * 0.30f, w * 0.17f) / 2f)
        val iy = h * 0.97f - h * 0.06f
        // Waves: short rolling crests in staggered rows, drifting slowly and bobbing, like a drawn sea
        for (r in 0 until 4) {
            val y0 = h * (0.2f + 0.2f * r)
            val spacing = h * (1.0f + 0.12f * (r % 3))
            val drift = (time * h * (0.018f + 0.004f * r) + r * spacing * 0.41f) % spacing
            var k = 0
            var x = -spacing
            while (x < w + spacing) {
                val cx = x + drift + hash(r * 13 + k) * spacing * 0.25f
                val size = 0.75f + hash(r * 7 + k * 3) * 0.5f
                val hw = h * 0.09f * size
                val ah = h * 0.012f * size
                val y = y0 + sin(time * 1.1f + r * 1.3f + k) * h * 0.006f
                val crest = Path().apply {
                    moveTo(cx - hw, y)
                    cubicTo(cx - hw * 0.55f, y - ah * 1.6f, cx - hw * 0.1f, y - ah * 1.6f, cx, y)
                    cubicTo(cx + hw * 0.1f, y + ah * 1.6f, cx + hw * 0.55f, y + ah * 1.6f, cx + hw, y)
                }
                drawPath(crest, Color.White.copy(alpha = 0.3f), style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
                x += spacing
                k++
            }
        }
        // The island is drawn over the waves so they roll behind it
        // upright the screen is tall, so the island and palms are sized from a landscape-like height, not the full one
        val hr = if (h > w) w * 0.56f else h
        // upright, the island sits in the bottom right corner, fully on screen and clear of the dock
        val iy2 = if (h > w) h - hr * 0.22f else iy
        drawIsland(ix, iy2, hr)
        drawPalm(ix - hr * 0.05f, iy2 + hr * 0.025f, ix + hr * 0.06f, iy2 - hr * 0.12f, hr, bow = hr * 0.025f)
        drawPalm(ix + hr * 0.05f, iy2 + hr * 0.025f, ix - hr * 0.06f, iy2 - hr * 0.15f, hr, bow = -hr * 0.025f)
        // Light dots
        for (k in 0 until 18) {
            val sx = hash(k * 5 + 1) * w
            val sy = h * 0.1f + hash(k * 7 + 3) * h * 0.8f
            drawCircle(Color.White.copy(alpha = 0.10f + 0.10f * sin(time * 1.2f + k)), h * 0.008f, Offset(sx, sy))
        }
    }
}

/** A little sandy island: foam and shallow water around it, a lit sand mound, a grassy patch, pebbles and speckles. */
private fun DrawScope.drawIsland(ix: Float, iy: Float, h: Float) {
    // Shallow water and foam ring
    drawOval(Color(0x667FE8EE), Offset(ix - h * 0.21f, iy - h * 0.018f), Size(h * 0.42f, h * 0.10f))
    drawOval(Color(0xAAFFFFFF), Offset(ix - h * 0.185f, iy - h * 0.008f), Size(h * 0.37f, h * 0.078f))
    // Wet sand rim, then the dry mound on top
    drawOval(Color(0xFFD2A867), Offset(ix - h * 0.17f, iy + h * 0.004f), Size(h * 0.34f, h * 0.064f))
    drawOval(Color(0xFFE9C98A), Offset(ix - h * 0.17f, iy), Size(h * 0.34f, h * 0.058f))
    drawOval(Brush.verticalGradient(listOf(Color(0xFFF7E3B2), Color(0xFFEBCB8E)), iy - h * 0.02f, iy + h * 0.04f), Offset(ix - h * 0.13f, iy - h * 0.014f), Size(h * 0.26f, h * 0.05f))
    // Grassy patch where the palms grow
    drawOval(Color(0xFF4FAE5A), Offset(ix - h * 0.095f, iy + h * 0.008f), Size(h * 0.19f, h * 0.03f))
    drawOval(Color(0xFF6CCB6E), Offset(ix - h * 0.085f, iy + h * 0.006f), Size(h * 0.17f, h * 0.02f))
    for (k in 0 until 9) {
        val gx = ix - h * 0.085f + k * h * 0.021f
        val gy = iy + h * 0.02f
        drawLine(Color(0xFF3E9A4C), Offset(gx, gy), Offset(gx - h * 0.006f, gy - h * 0.016f), h * 0.004f, StrokeCap.Round)
        drawLine(Color(0xFF3E9A4C), Offset(gx, gy), Offset(gx + h * 0.007f, gy - h * 0.013f), h * 0.004f, StrokeCap.Round)
    }
    // Pebbles and sand speckles
    drawOval(Color(0xFFA8A296), Offset(ix + h * 0.10f, iy + h * 0.022f), Size(h * 0.03f, h * 0.02f))
    drawOval(Color(0xFFC9C3B4), Offset(ix + h * 0.106f, iy + h * 0.022f), Size(h * 0.016f, h * 0.008f))
    drawOval(Color(0xFFA8A296), Offset(ix - h * 0.135f, iy + h * 0.026f), Size(h * 0.022f, h * 0.014f))
    for (k in 0 until 10) {
        drawCircle(Color(0x33A9783A), h * 0.002f, Offset(ix - h * 0.15f + hash(k * 3 + 1) * h * 0.30f, iy + h * 0.012f + hash(k * 5 + 2) * h * 0.04f))
    }
}

/** A coconut palm: a curved, ringed trunk that tapers upwards, drooping fronds and a cluster of coconuts. */
private fun DrawScope.drawPalm(bx: Float, by: Float, tx: Float, ty: Float, h: Float, bow: Float) {
    val cx = (bx + tx) / 2f + bow
    val cy = (by + ty) / 2f
    var px = bx
    var py = by
    val n = 16
    for (i in 1..n) {
        val t = i / n.toFloat()
        val x = (1 - t) * (1 - t) * bx + 2 * (1 - t) * t * cx + t * t * tx
        val y = (1 - t) * (1 - t) * by + 2 * (1 - t) * t * cy + t * t * ty
        drawLine(if (i % 2 == 0) Color(0xFF9A6634) else Color(0xFF7A4B22), Offset(px, py), Offset(x, y), h * (0.022f - 0.011f * t), StrokeCap.Butt)
        px = x; py = y
    }
    val len = h * 0.115f
    val angles = floatArrayOf(-170f, -140f, -112f, -68f, -40f, -10f)
    for ((k, deg) in angles.withIndex()) {
        val a = deg * PI.toFloat() / 180f
        val tipX = tx + cos(a) * len
        val tipY = ty + sin(a) * len * 0.55f + len * 0.5f
        val cX = tx + cos(a) * len * 0.55f
        val cY = ty + sin(a) * len * 0.9f
        val w = h * 0.022f
        val blade = Path().apply {
            moveTo(tx, ty)
            quadraticBezierTo(cX, cY - w, tipX, tipY)
            quadraticBezierTo(cX, cY + w, tx, ty)
            close()
        }
        drawPath(blade, if (k % 2 == 0) Color(0xFF2FA85A) else Color(0xFF3DBB6A))
        val rib = Path().apply { moveTo(tx, ty); quadraticBezierTo(cX, cY, tipX, tipY) }
        drawPath(rib, Color(0xFF1E7A42), style = Stroke(h * 0.004f, cap = StrokeCap.Round))
    }
    // Coconuts tucked under the crown
    for ((ox, oy) in listOf(-0.013f to 0.012f, 0.013f to 0.015f, 0f to 0.026f)) {
        drawCircle(Color(0xFF5A3A1E), h * 0.013f, Offset(tx + ox * h, ty + oy * h))
        drawCircle(Color(0x55FFFFFF), h * 0.004f, Offset(tx + ox * h - h * 0.004f, ty + oy * h - h * 0.004f))
    }
}

/** The dock the cannon stands on, drawn well past the bottom edge so no navigation bar gap shows. */
private fun DrawScope.drawDock() {
    val cx = size.width * CANNON_X
    val top = if (size.height > size.width)
        size.height * cannonY(size.width / size.height) + cannonLen(size.width, size.height) * 0.58f // wheels rest on the planks
    else size.height * (cannonY(size.width / size.height) + dockDepth(size.width / size.height))
    val portrait = size.height > size.width
    val half = if (portrait) size.width * 0.27f else size.height * 0.46f
    val bottom = size.height + 400f
    // Like landscape, the dock is a thin strip that runs off the bottom edge.
    val deck = bottom
    drawRect(Brush.verticalGradient(listOf(Color(0xFFD9985A), Color(0xFFA9662F)), top, size.height), Offset(cx - half, top), Size(half * 2, deck - top))
    drawRect(Color(0x55FFE9C4), Offset(cx - half, top), Size(half * 2, 4.dp.toPx()))
    var y = top + size.height * 0.07f
    while (y < size.height) {
        drawLine(Color(0x33502A0A), Offset(cx - half, y), Offset(cx + half, y), 2.dp.toPx())
        y += size.height * 0.07f
    }
    for (side in listOf(-1f, 1f)) {
        val x = cx + side * half
        val u = if (portrait) size.width * 0.55f else size.height // post sizes follow the narrow side upright
        val postEnd = bottom
        drawRoundRect(Color(0xFF7A4520), Offset(x - u * 0.03f, top - u * 0.07f), Size(u * 0.06f, postEnd - top + u * 0.07f), CornerRadius(u * 0.02f))
        drawRoundRect(Color(0xFF9A5E2E), Offset(x - u * 0.036f, top - u * 0.085f), Size(u * 0.072f, u * 0.03f), CornerRadius(u * 0.015f))
    }
}

/**
 * The cannon: a wooden carriage on spoked wheels and a glossy blue barrel with gold bands, a gold muzzle,
 * a star and a knob at the back, turned by [angle] degrees. [recoil] slides the barrel back a little.
 */
private fun DrawScope.drawCannon(px: Float, py: Float, len: Float, angle: Float, recoil: Float) {
    // Carriage: a wooden block with plank lines and a darker lip
    val cw = len * 1.5f
    drawRoundRect(Color(0xFF5E3414), Offset(px - cw / 2, py + len * 0.05f), Size(cw, len * 0.45f), CornerRadius(len * 0.14f))
    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFC98A4B), Color(0xFF9A5C2A)), py - len * 0.02f, py + len * 0.42f),
        Offset(px - cw / 2, py - len * 0.02f), Size(cw, len * 0.44f), CornerRadius(len * 0.14f))
    drawRoundRect(Color(0x55FFE6BE), Offset(px - cw / 2 + len * 0.1f, py + len * 0.01f), Size(cw - len * 0.2f, len * 0.035f), CornerRadius(len * 0.02f))
    for (k in 1..2) {
        val x = px - cw / 2 + cw * k / 3f
        drawLine(Color(0x44401F08), Offset(x, py + len * 0.04f), Offset(x, py + len * 0.4f), 2.dp.toPx())
    }
    // Spoked wheels with iron rims
    for (side in listOf(-1f, 1f)) {
        val c = Offset(px + side * len * 0.58f, py + len * 0.3f)
        val r = len * 0.31f
        drawCircle(Color(0x33000000), r, Offset(c.x, c.y + len * 0.03f))
        drawCircle(Color(0xFFD9954F), r, c)
        for (k in 0 until 6) {
            val a = k * 60f * PI.toFloat() / 180f
            drawLine(Color(0xFF7A4520), c, Offset(c.x + cos(a) * r, c.y + sin(a) * r), len * 0.045f, StrokeCap.Round)
        }
        drawCircle(Color(0xFF4A4F5C), r, c, style = Stroke(len * 0.07f))
        drawCircle(Color(0xFFFFC83D), len * 0.09f, c)
        drawCircle(Color(0xFFB8860B), len * 0.09f, c, style = Stroke(len * 0.02f))
    }
    // Barrel, turned about the pivot
    rotate(angle, Offset(px, py)) {
        val tw = len * 0.5f
        val x0 = px - tw / 2
        val back = recoil
        val top = py - len + back
        val bottom = py + len * 0.16f + back
        // Knob at the back
        drawCircle(Color(0xFF1E3A8A), len * 0.11f, Offset(px, bottom + len * 0.04f))
        drawCircle(Color(0x55FFFFFF), len * 0.035f, Offset(px - len * 0.03f, bottom + len * 0.01f))
        // Body, with a shine
        drawRoundRect(Brush.horizontalGradient(listOf(Color(0xFF1B3A9C), Color(0xFF4F7CFF), Color(0xFF2B50C0), Color(0xFF16307F)), x0, x0 + tw),
            Offset(x0, top), Size(tw, bottom - top), CornerRadius(len * 0.16f))
        drawRoundRect(Color(0x66FFFFFF), Offset(x0 + tw * 0.16f, top + len * 0.12f), Size(tw * 0.13f, bottom - top - len * 0.3f), CornerRadius(len * 0.05f))
        // Gold bands
        for (by in listOf(0.12f, 0.5f, 0.88f)) {
            val y = top + (bottom - top) * by - len * 0.04f
            drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFFFE27A), Color(0xFFE0A21B)), y, y + len * 0.09f),
                Offset(x0 - tw * 0.07f, y), Size(tw * 1.14f, len * 0.09f), CornerRadius(len * 0.04f))
        }
        // Flared muzzle with a dark mouth
        drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFFFE27A), Color(0xFFE0A21B)), top - len * 0.05f, top + len * 0.1f),
            Offset(x0 - tw * 0.16f, top - len * 0.05f), Size(tw * 1.32f, len * 0.15f), CornerRadius(len * 0.06f))
        drawOval(Color(0xFF0B1230), Offset(x0 + tw * 0.04f, top - len * 0.04f), Size(tw * 0.92f, len * 0.1f))
        // Star emblem with an outline
        val sc = Offset(px, top + (bottom - top) * 0.31f)
        val star = Path()
        for (k in 0 until 10) {
            val r = if (k % 2 == 0) len * 0.16f else len * 0.07f
            val a = (-90f + k * 36f) * PI.toFloat() / 180f
            val x = sc.x + cos(a) * r
            val y = sc.y + sin(a) * r
            if (k == 0) star.moveTo(x, y) else star.lineTo(x, y)
        }
        star.close()
        drawPath(star, Color(0xFF16307F), style = Stroke(len * 0.04f, join = androidx.compose.ui.graphics.StrokeJoin.Round))
        drawPath(star, Color(0xFFFFD84D))
    }
}

/** A barrel floating in the water: planks, two iron bands, a lid, and a ripple at the waterline. */
private fun DrawScope.drawBarrel() {
    val w = size.width
    val h = size.height
    val body = CornerRadius(w * 0.2f)
    drawRoundRect(Brush.horizontalGradient(listOf(Color(0xFF8E5128), Color(0xFFC57C46), Color(0xFF8E5128)), 0f, w),
        Offset(w * 0.05f, h * 0.1f), Size(w * 0.9f, h * 0.86f), body)
    for (k in 1..3) {
        drawLine(Color(0x33401F08), Offset(w * (0.05f + 0.9f * k / 4f), h * 0.14f), Offset(w * (0.05f + 0.9f * k / 4f), h * 0.92f), 2.dp.toPx())
    }
    for (by in listOf(0.27f, 0.74f)) {
        drawRoundRect(Color(0xFF5C6676), Offset(w * 0.03f, h * by), Size(w * 0.94f, h * 0.09f), CornerRadius(h * 0.04f))
        drawRoundRect(Color(0x55FFFFFF), Offset(w * 0.1f, h * by + h * 0.012f), Size(w * 0.8f, h * 0.02f), CornerRadius(h * 0.01f))
    }
    drawOval(Color(0xFFDDA06B), Offset(w * 0.08f, h * 0.02f), Size(w * 0.84f, h * 0.2f))
    drawOval(Color(0xFF8E5128), Offset(w * 0.08f, h * 0.02f), Size(w * 0.84f, h * 0.2f), style = Stroke(2.dp.toPx()))
    // Number plate
    drawCircle(Color(0xFFFFB300), w * 0.18f, Offset(w / 2, h * 0.52f))
    drawCircle(Color(0xFFC77F00), w * 0.18f, Offset(w / 2, h * 0.52f), style = Stroke(w * 0.025f))
    // The water the barrel floats in: a wavy surface over its lower part, with a foam line and ripples beside it
    val wy = h * 0.84f
    val water = Path().apply {
        moveTo(-w * 0.12f, wy)
        val humps = 5
        for (k in 0 until humps) {
            val x0 = -w * 0.12f + w * 1.24f * k / humps
            val x1 = -w * 0.12f + w * 1.24f * (k + 1) / humps
            cubicTo(x0 + (x1 - x0) * 0.33f, wy - h * 0.03f, x0 + (x1 - x0) * 0.66f, wy - h * 0.03f, x1, wy)
        }
        lineTo(w * 1.12f, h * 1.02f)
        lineTo(-w * 0.12f, h * 1.02f)
        close()
    }
    drawPath(water, Brush.verticalGradient(listOf(Color(0xCC4FC9E0), Color(0xE61A9CC4)), wy, h * 1.02f))
    val foam = Path().apply {
        moveTo(-w * 0.12f, wy)
        val humps = 5
        for (k in 0 until humps) {
            val x0 = -w * 0.12f + w * 1.24f * k / humps
            val x1 = -w * 0.12f + w * 1.24f * (k + 1) / humps
            cubicTo(x0 + (x1 - x0) * 0.33f, wy - h * 0.03f, x0 + (x1 - x0) * 0.66f, wy - h * 0.03f, x1, wy)
        }
    }
    drawPath(foam, Color.White.copy(alpha = 0.85f), style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
    for (side in listOf(-1f, 1f)) {
        val cx = w / 2 + side * w * 0.62f
        drawArc(Color.White.copy(alpha = 0.45f), 200f, 140f, false, Offset(cx - w * 0.16f, h * 0.9f), Size(w * 0.32f, h * 0.09f), style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
    }
}

/**
 * The barrel blowing up: a white flash, a fireball that cools from yellow to red, dark smoke, a shockwave,
 * planks and splinters thrown out and falling back, sparks, and a splash of water at the waterline.
 */
private fun DrawScope.drawBurst(c: Offset, s: Float, t: Float) {
    val fade = (1f - t).coerceIn(0f, 1f)
    // Shockwave
    drawCircle(Color.White.copy(alpha = 0.7f * fade), s * (0.2f + 1.3f * t), c, style = Stroke(4.dp.toPx() * fade + 1f))
    // Fireball
    val fb = (t / 0.45f).coerceIn(0f, 1f)
    val fireAlpha = if (t < 0.35f) 1f else (1f - (t - 0.35f) / 0.5f).coerceIn(0f, 1f)
    if (fireAlpha > 0f) {
        val r = s * (0.25f + 0.85f * fb)
        drawCircle(
            Brush.radialGradient(
                listOf(Color(0xFFFFF7C2).copy(alpha = fireAlpha), Color(0xFFFFB52E).copy(alpha = fireAlpha), Color(0xFFF2582B).copy(alpha = fireAlpha * 0.9f), Color.Transparent),
                c, r
            ), r, c
        )
    }
    // Flash
    if (t < 0.2f) drawCircle(Color.White.copy(alpha = 1f - t / 0.2f), s * (0.25f + 0.5f * t / 0.2f), c)
    // Smoke drifting up
    for (k in 0 until 6) {
        val a = (-120f + k * 48f + hash(k) * 20f) * PI.toFloat() / 180f
        val d = s * (0.2f + 0.7f * t) * (0.7f + hash(k + 9) * 0.6f)
        val p = Offset(c.x + cos(a) * d, c.y + sin(a) * d * 0.8f - s * 0.45f * t)
        drawCircle(Color(0xFF3A3F4A).copy(alpha = 0.7f * fade * (if (t < 0.1f) t / 0.1f else 1f)), s * (0.16f + 0.4f * t), p)
    }
    // Planks and splinters thrown out, falling back with gravity
    for (k in 0 until 11) {
        val a = (k * 33f + hash(k + 3) * 25f) * PI.toFloat() / 180f
        val speed = s * (0.8f + hash(k + 20) * 0.9f)
        val px = c.x + cos(a) * speed * t
        val py = c.y + sin(a) * speed * t - s * 0.5f * t + s * 1.5f * t * t
        val big = k % 3 != 0
        val pw = s * (if (big) 0.1f else 0.04f)
        val ph = s * (if (big) 0.3f else 0.16f)
        val alpha = if (t < 0.8f) 1f else (1f - (t - 0.8f) / 0.2f)
        rotate(k * 47f + t * (260f + k * 30f), Offset(px, py)) {
            drawRoundRect(Color(if (k % 2 == 0) 0xFFB36B35 else 0xFF8A4F22).copy(alpha = alpha), Offset(px - pw / 2, py - ph / 2), Size(pw, ph), CornerRadius(pw * 0.3f))
            if (big) drawRect(Color(0x55FFE2B8).copy(alpha = alpha * 0.33f), Offset(px - pw / 2, py - ph / 2), Size(pw * 0.3f, ph))
        }
    }
    // Sparks: short bright streaks flying out
    for (k in 0 until 12) {
        val a = (k * 30f + hash(k + 50) * 20f) * PI.toFloat() / 180f
        val d0 = s * (0.2f + 1.0f * t * (0.7f + hash(k + 60) * 0.5f))
        val d1 = d0 + s * 0.12f
        val sy = s * 0.4f * t * t
        drawLine(Color(0xFFFFD84D).copy(alpha = fade), Offset(c.x + cos(a) * d0, c.y + sin(a) * d0 + sy),
            Offset(c.x + cos(a) * d1, c.y + sin(a) * d1 + sy), 2.5.dp.toPx(), StrokeCap.Round)
    }
    // Water splash at the waterline: a foam ring and droplets thrown up
    val wy = c.y + s * 0.5f
    drawOval(Color.White.copy(alpha = 0.6f * fade), Offset(c.x - s * (0.5f + 0.6f * t), wy - s * 0.05f * (1f + t)), Size(s * (1f + 1.2f * t), s * 0.12f * (1f + t)), style = Stroke(3.dp.toPx()))
    for (k in 0 until 10) {
        val vx = (k - 4.5f) * 0.16f * s
        val vy = -s * (0.9f + hash(k + 70) * 0.7f)
        val x = c.x + vx * t * 1.4f
        val y = wy + vy * t + s * 1.7f * t * t
        if (y < wy + s * 0.05f) drawCircle(Color(0xFFD6F4FF).copy(alpha = 0.9f * fade), s * 0.035f, Offset(x, y))
    }
}
