package com.example.myapplication.main.common

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.R
import com.example.myapplication.data.model.LearningActivityModel
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.utils.extensions.scaled
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

// The playable home menu for an age group. Same as iOS AgeWorldMap.swift: the activities sit along a winding road
// through a little world, only the road scrolls, and the bear hops along the road to the stop you tap.
//   Little Explorers (3-5): a sunny safari   Word Adventure (5-7): a sky with balloons   Sentence Builders (6-8): night over a library shelf

enum class AgeWorldKind { Safari, Sky, Library }

class AgeWorldTheme(
    val kind: AgeWorldKind,
    val skyTop: Color,
    val skyMid: Color,
    val skyBottom: Color,
    val hillBack: Color,
    val hillFront: Color,
    val lane: Color,
    val laneDash: Color,
    val greeting: String
) {
    companion object {
        val Explorers = AgeWorldTheme(
            AgeWorldKind.Safari, Color(0xFFFFC98A), Color(0xFFFFE3B8), Color(0xFFFFF6E4),
            Color(0xFFC9D98C), Color(0xFF9CCB6E), Color(0xFFEAC58A), Color(0xFFA9722F), "Let's learn\nletters! 🌈"
        )
        val Adventure = AgeWorldTheme(
            AgeWorldKind.Sky, Color(0xFF5BB8F5), Color(0xFFA6DBFF), Color(0xFFEAF7FF),
            Color.White, Color(0xFFE3F1FF), Color.White, Color(0xFF6EB7F2), "Let's build\nwords! ⭐"
        )
        val Sentences = AgeWorldTheme(
            AgeWorldKind.Library, Color(0xFF1D1A4F), Color(0xFF4B3A8C), Color(0xFFE59BC0),
            Color(0xFF3A2C73), Color(0xFF2B2160), Color(0xFFFFD36E), Color(0xFF8B5A12), "Sentences\nstart here! ✍️"
        )
    }
}

// ── Fixed scene (never scrolls) ───────────────────────────────────────────────

/** The full-screen world behind a menu, header included so there is no seam. It never scrolls. */
@Composable
fun AgeWorldBackground(theme: AgeWorldTheme) {
    val time by rememberSceneTime()
    Canvas(Modifier.fillMaxSize()) {
        drawSky(theme, time)
        when (theme.kind) {
            AgeWorldKind.Safari -> drawSafari(theme, time)
            AgeWorldKind.Sky -> drawSkyWorld(time)
            AgeWorldKind.Library -> drawLibrary()
        }
    }
}

private fun DrawScope.drawSky(theme: AgeWorldTheme, t: Float) {
    val w = size.width; val h = size.height
    drawRect(Brush.verticalGradient(listOf(theme.skyTop, theme.skyMid, theme.skyBottom)), size = size)
    if (theme.kind == AgeWorldKind.Library) {
        for (i in 0 until 70) {
            val x = hash(i * 3 + 1) * w; val y = hash(i * 5 + 2) * h * 0.62f
            val a = 0.35f + 0.65f * abs(sin(t * (0.8f + hash(i) * 1.4f) + i))
            drawCircle(Color.White.copy(alpha = a), h * (0.004f + 0.006f * hash(i * 7)), Offset(x, y))
        }
        val mr = h * 0.085f; val mc = Offset(w * 0.84f, h * 0.2f)
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF3C4).copy(alpha = 0.35f), Color.Transparent), mc, mr * 1.8f), mr * 1.8f, mc)
        drawCircle(Color(0xFFFFF3C4), mr, mc)
        drawCircle(theme.skyMid, mr, Offset(mc.x + mr * 0.45f, mc.y - mr * 0.1f))
    } else {
        val sc = Offset(w * 0.84f, h * 0.2f)
        drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.75f), Color.Transparent), sc, h * 0.4f), h * 0.4f, sc)
        if (theme.kind == AgeWorldKind.Safari) drawCircle(Color(0xFFFFF1B0), h * 0.07f, sc)
        for (k in 0 until 5) {
            val speed = 6f + k * 3f
            val x = ((t * speed + k * 260f) % (w + 260f)) - 130f
            val y = h * (0.10f + 0.07f * (k % 3))
            val sz = h * (0.06f + 0.012f * (k % 2))
            val a = if (theme.kind == AgeWorldKind.Sky) 0.9f else 0.8f
            for ((dx, dy, r) in listOf(Triple(0f, 0f, 1f), Triple(-0.9f, 0.25f, 0.75f), Triple(0.95f, 0.2f, 0.8f), Triple(0.1f, 0.35f, 0.85f))) {
                drawOval(Color.White.copy(alpha = a), Offset(x + dx * sz, y + dy * sz), Size(sz * 1.6f * r, sz * 1.1f * r))
            }
        }
    }
}

private fun DrawScope.wave(base: Float, amp: Float, freq: Float, phase: Float, color: Color) {
    val p = Path().apply {
        moveTo(0f, size.height)
        var x = 0f
        while (x <= size.width) { lineTo(x, base + sin(x * freq + phase) * amp); x += 6f }
        lineTo(size.width, size.height); close()
    }
    drawPath(p, color)
}

private fun DrawScope.drawSafari(theme: AgeWorldTheme, t: Float) {
    val w = size.width; val h = size.height
    wave(h * 0.70f, h * 0.045f, 0.0045f, 0.6f, theme.hillBack)
    for (k in 0 until 7) {
        val x = w * (0.05f + 0.15f * k) + hash(k) * 30f
        val ground = h * 0.70f + sin(x * 0.0045f + 0.6f) * h * 0.045f
        val th = h * (0.13f + 0.05f * hash(k * 3))
        val trunk = Path().apply { moveTo(x, ground); quadraticBezierTo(x - 6f, ground - th * 0.5f, x + 4f, ground - th) }
        drawPath(trunk, Color(0xFF7A4B22), style = Stroke(h * 0.012f, cap = StrokeCap.Round))
        val cw = h * 0.17f
        drawOval(Color(0xFF5E9B4A), Offset(x + 4f - cw / 2f, ground - th - cw * 0.16f), Size(cw, cw * 0.34f))
        drawOval(Color(0xFF76B25D), Offset(x + 4f - cw * 0.34f, ground - th - cw * 0.3f), Size(cw * 0.68f, cw * 0.26f))
    }
    wave(h * 0.80f, h * 0.04f, 0.0062f, 2.0f, theme.hillFront)
    val river = Path().apply {
        moveTo(0f, h * 0.93f)
        var x = 0f
        while (x <= w) { lineTo(x, h * 0.93f + sin(x * 0.01f + t * 0.8f) * h * 0.012f); x += 6f }
        lineTo(w, h); lineTo(0f, h); close()
    }
    drawPath(river, Color(0xFF6FC3E8))
    for (i in 0 until 90) {
        val gx = i / 90f * w + hash(i) * 12f
        val gy = h * 0.80f + sin(gx * 0.0062f + 2.0f) * h * 0.04f + h * 0.05f
        val bh = h * (0.035f + 0.03f * hash(i * 5)); val sway = sin(t * 1.6f + i) * 3f
        val blade = Path().apply { moveTo(gx, gy); quadraticBezierTo(gx + sway * 0.4f, gy - bh * 0.5f, gx + sway, gy - bh) }
        drawPath(blade, if (i % 2 == 0) Color(0xFF5E9B4A) else Color(0xFF78B85E), style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
    }
}

private fun DrawScope.drawSkyWorld(t: Float) {
    val w = size.width; val h = size.height
    val colors = listOf(Color(0xFFFF6F91), Color(0xFFFFC233), Color(0xFF3CCF6E), Color(0xFF9C5BD6), Color(0xFFFF8A3D))
    for (k in 0 until 5) {
        val x = w * (0.10f + 0.19f * k) + sin(t * 0.3f + k) * 14f
        val y = h * (0.66f + 0.04f * (k % 2)) + sin(t * 0.9f + k * 1.7f) * h * 0.02f
        val r = h * 0.052f
        val strings = Path().apply {
            moveTo(x - r * 0.6f, y + r); lineTo(x - r * 0.28f, y + r * 1.75f)
            moveTo(x + r * 0.6f, y + r); lineTo(x + r * 0.28f, y + r * 1.75f)
        }
        drawPath(strings, Color(0xFF7A5C3A), style = Stroke(1.2.dp.toPx()))
        drawRoundRect(Color(0xFFA9722F), Offset(x - r * 0.32f, y + r * 1.75f), Size(r * 0.64f, r * 0.4f), CornerRadius(3.dp.toPx()))
        drawOval(colors[k % colors.size], Offset(x - r, y - r * 1.15f), Size(r * 2f, r * 2.3f))
        drawOval(Color.White.copy(alpha = 0.4f), Offset(x - r * 0.35f, y - r * 1.15f), Size(r * 0.7f, r * 2.3f))
    }
    for (layer in 0 until 3) {
        val base = h * (0.86f + 0.045f * layer)
        val color = listOf(Color.White.copy(alpha = 0.75f), Color(0xFFEAF5FF), Color.White)[layer]
        var x = -20f; var i = layer * 50
        while (x < w + 40f) {
            val r = h * (0.06f + 0.035f * hash(i))
            val bob = sin(t * 0.7f + i) * h * 0.008f
            drawOval(color, Offset(x - r, base - r * 0.7f + bob), Size(r * 2f, r * 1.5f))
            x += r * 1.15f; i++
        }
        drawRect(color, Offset(0f, base + h * 0.04f), Size(w, h))
    }
}

private fun DrawScope.drawLibrary() {
    val w = size.width; val h = size.height
    val palette = listOf(Color(0xFFE5484D), Color(0xFFFFC233), Color(0xFF2FA3E6), Color(0xFF3CCF6E), Color(0xFFFF6F91), Color(0xFF9C5BD6), Color(0xFFFF8A3D))
    val shelfY = h * 0.93f
    var x = 4f; var i = 0
    while (x < w) {
        val bw = h * (0.035f + 0.03f * hash(i)); val bh = h * (0.09f + 0.1f * hash(i * 5))
        val lean = i % 11 == 0
        val c = palette[(hash(i * 3) * 100).toInt() % palette.size]
        if (lean) {
            rotate(10f, Offset(x + bw / 2f, shelfY)) {
                drawRoundRect(c, Offset(x + bw * 0.4f, shelfY - bh), Size(bw, bh), CornerRadius(3.dp.toPx()))
            }
        } else {
            drawRoundRect(c, Offset(x, shelfY - bh), Size(bw, bh), CornerRadius(3.dp.toPx()))
            drawRect(Color.White.copy(alpha = 0.7f), Offset(x + bw * 0.18f, shelfY - bh * 0.78f), Size(bw * 0.64f, 2.5.dp.toPx()))
            drawRect(Color.White.copy(alpha = 0.5f), Offset(x + bw * 0.18f, shelfY - bh * 0.30f), Size(bw * 0.64f, 2.5.dp.toPx()))
        }
        x += bw + 2f; i++
    }
    drawRect(Brush.verticalGradient(listOf(Color(0xFF8A5A2E), Color(0xFF5E3A1C)), shelfY, h), Offset(0f, shelfY), Size(w, h - shelfY))
    drawRect(Color(0xFFC48A4A), Offset(0f, shelfY), Size(w, 3.dp.toPx()))
}

// ── The playable road (only this scrolls) ─────────────────────────────────────

@Composable
fun AgeWorldMap(
    activities: List<LearningActivityModel>,
    theme: AgeWorldTheme,
    modifier: Modifier = Modifier,
    onSelect: (LearningActivityModel) -> Unit
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val H = maxHeight
        val W = maxWidth
        val tile = min(H.value * 0.34f, 124f).dp
        val step = max(tile.value * 1.9f, W.value * 0.26f).dp
        val contentW = max(W.value, tile.value * 2.4f + step.value * activities.size + tile.value * 1.4f).dp
        val scroll = rememberScrollState()
        val scope = rememberCoroutineScope()
        val time by rememberSceneTime()

        val points = with(density) {
            activities.indices.map { i ->
                Offset((tile * 2.1f + step * i).toPx(), (H * 0.46f).toPx() + sin(i * 1.15f) * H.toPx() * 0.10f)
            }
        }
        fun bearSpot(p: Offset) = with(density) { Offset(p.x - tile.toPx() * 1.2f, p.y + tile.toPx() * 0.16f) }

        var bearIndex by remember { mutableIntStateOf(0) }
        var traveling by remember { mutableStateOf(false) }
        var from by remember { mutableStateOf(Offset.Zero) }
        var to by remember { mutableStateOf(Offset.Zero) }
        val travel = remember { Animatable(1f) }
        val viewportPx = with(density) { W.toPx() }

        fun tapStop(i: Int) {
            if (traveling || i >= points.size) return
            traveling = true
            from = bearSpot(points[min(bearIndex, points.size - 1)]); to = bearSpot(points[i])
            val dur = if (i == bearIndex) 450 else min(1100, 550 + 120 * abs(i - bearIndex))
            scope.launch {
                launch { scroll.animateScrollTo((points[i].x - viewportPx / 2f).roundToInt().coerceIn(0, scroll.maxValue), tween(600)) }
                travel.snapTo(0f)
                travel.animateTo(1f, tween(dur, easing = LinearEasing))
                bearIndex = i; traveling = false
                onSelect(activities[i])
            }
        }

        Box(Modifier.fillMaxHeight().horizontalScroll(scroll).width(contentW)) {
            // road
            Canvas(Modifier.fillMaxSize()) {
                val lead = tile.toPx() * 1.4f
                val path = Path().apply {
                    moveTo(max(0f, points.first().x - lead), points.first().y)
                    lineTo(points.first().x, points.first().y)
                    for (i in 1 until points.size) {
                        val a = points[i - 1]; val b = points[i]; val mx = (a.x + b.x) / 2f
                        cubicTo(mx, a.y, mx, b.y, b.x, b.y)
                    }
                    lineTo(points.last().x + lead, points.last().y)
                }
                val tw = tile.toPx()
                drawPath(path, Color.Black.copy(alpha = 0.12f), style = Stroke(tw * 0.27f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawPath(path, theme.lane, style = Stroke(tw * 0.25f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawPath(path, theme.laneDash.copy(alpha = if (theme.kind == AgeWorldKind.Library) 0.9f else 0.7f),
                    style = Stroke(tw * 0.03f, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(tw * 0.12f, tw * 0.1f))))
            }

            // stops
            activities.forEachIndexed { i, activity ->
                val p = points[i]
                val tint = activity.txtColor
                val boxW = tile * 1.28f
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .offset { IntOffset((p.x - boxW.toPx() / 2f).roundToInt(), (p.y - tile.toPx() / 2f).roundToInt()) }
                        .width(boxW)
                        .playFloat(i)
                        .playPopIn(i)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { tapStop(i) }
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(tile)
                            .drawBehind { drawRoundRect(lerp(tint, Color.White, 0.35f), Offset(0f, 6.dp.toPx()), size, CornerRadius(tile.toPx() * 0.22f)) }
                            .background(Color.White, RoundedCornerShape(tile * 0.22f))
                    ) {
                        Image(painterResource(activity.img), null, contentScale = ContentScale.Fit, modifier = Modifier.size(tile * 0.84f))
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .offset(-(tile * 0.08f), -(tile * 0.08f))
                                .size(tile * 0.3f)
                                .background(tint, CircleShape)
                                .drawBehind { drawCircle(Color.White, size.minDimension / 2f, style = Stroke(2.5.dp.toPx())) }
                        ) {
                            Text("${i + 1}", color = Color.White, fontSize = (tile.value * 0.15f).sp, style = MaterialTheme.typography.labelLarge.baloo())
                        }
                    }
                    Text(
                        text = stringResource(activity.titleRes),
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        style = MaterialTheme.typography.labelLarge.scaled().baloo(),
                        modifier = Modifier
                            .width(boxW)
                            .drawBehind { drawRoundRect(lerp(tint, Color.Black, 0.2f), Offset(0f, 3.dp.toPx()), size, CornerRadius(size.height / 2f)) }
                            .background(Brush.verticalGradient(listOf(tint.copy(alpha = 0.85f), tint)), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // the bear
            val size = tile * 0.8f
            val spot = bearSpot(points[min(bearIndex, points.size - 1)])
            val pr = travel.value
            val e = pr * pr * (3f - 2f * pr)
            val pos = if (traveling) Offset(from.x + (to.x - from.x) * e, from.y + (to.y - from.y) * e) else spot
            val hop = if (traveling) -abs(sin(pr * PI.toFloat() * 3f)) * tile.value * 0.22f * (1f - pr * 0.3f) else sin(time * 2.2f) * 3f
            Box(
                Modifier
                    .offset { IntOffset((pos.x - size.toPx() / 2f).roundToInt(), (pos.y - size.toPx() / 2f + hop * density.density).roundToInt()) }
                    .size(size)
            ) {
                Image(painterResource(R.drawable._mascot_), null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
                if (!traveling && bearIndex == 0) {
                    Text(
                        text = theme.greeting,
                        color = PlayPalette.Ink,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelLarge.scaled().baloo(),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(-(tile * 0.05f), -size)
                            .padding(bottom = 4.dp)
                            .flashCard(Color(0xFFFF8A3D), corner = 16.dp, lipSize = 4.dp)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}
