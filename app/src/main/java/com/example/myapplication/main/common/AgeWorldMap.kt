package com.example.myapplication.main.common

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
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
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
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
//   Little Explorers (3-5): under the sea   Word Adventure (5-7): sky with parachutes   Sentence Builders (6-8): night over a library shelf

enum class AgeWorldKind { Ocean, Sky, Library }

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
            AgeWorldKind.Ocean, Color(0xFF6FE0F2), Color(0xFF2FB4DC), Color(0xFF1573B5),
            Color(0xFF1F8DB8), Color(0xFFF3D79E), Color(0xFFFFEFC2), Color(0xFFC99B4E), "Let's learn\nletters! 🌈"
        )
        val Adventure = AgeWorldTheme(
            AgeWorldKind.Sky, Color(0xFF5BB8F5), Color(0xFFA6DBFF), Color(0xFFEAF7FF),
            Color.White, Color(0xFFE3F1FF), Color.White, Color(0xFF6EB7F2), "Let's build\nwords! ⭐"
        )
        val Sentences = AgeWorldTheme(
            AgeWorldKind.Library, Color(0xFF4A4596), Color(0xFF8C78CC), Color(0xFFF7BDD6),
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
            AgeWorldKind.Ocean -> drawOcean(theme, time)
            AgeWorldKind.Sky -> drawSkyWorld(time)
            AgeWorldKind.Library -> drawLibrary()
        }
        // upright the world is only a calm backdrop: washed light so the road and the stops are what the eye goes to
        if (size.height > size.width) {
            drawRect(Color.White.copy(alpha = 0.74f))
            when (theme.kind) {
                AgeWorldKind.Sky -> drawFliers(time)
                AgeWorldKind.Ocean -> drawSwimmers(time)
                else -> {}
            }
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
    } else if (theme.kind == AgeWorldKind.Ocean) {
        for (k in 0 until 6) {
            val x0 = w * (0.05f + 0.18f * k) + sin(t * 0.25f + k * 1.7f) * 26f
            val wTop = w * 0.05f; val wBot = w * 0.11f
            val ray = Path().apply {
                moveTo(x0 - wTop, 0f); lineTo(x0 + wTop, 0f)
                lineTo(x0 + wBot + w * 0.08f, h * 0.85f); lineTo(x0 - wBot + w * 0.08f, h * 0.85f); close()
            }
            drawPath(ray, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0f)), 0f, h * 0.85f))
        }
        for (i in 0 until 22) {
            val speed = 0.04f + 0.05f * hash(i * 3)
            val phase = (t * speed + hash(i * 5)) % 1f
            val y = h * (1.02f - phase * 1.1f)
            val x = w * hash(i * 7 + 1) + sin(t * 0.9f + i) * 8f
            val r = h * (0.008f + 0.014f * hash(i * 11))
            drawCircle(Color.White.copy(alpha = 0.18f), r, Offset(x, y))
            drawCircle(Color.White.copy(alpha = 0.65f), r, Offset(x, y), style = Stroke(1.4.dp.toPx()))
            drawOval(Color.White.copy(alpha = 0.8f), Offset(x - r * 0.45f, y - r * 0.55f), Size(r * 0.45f, r * 0.35f))
        }
    } else {
        // a few clouds parked in the gaps between the parachutes and clear of the header and the bear
        if (h > w) {
            // upright the sky is kept clean: the road and the bear scroll over it
        } else {
            val spots = listOf(Triple(0.20f, 0.24f, 0.20f), Triple(0.42f, 0.33f, 0.26f), Triple(0.635f, 0.25f, 0.22f), Triple(0.835f, 0.31f, 0.24f))
            spots.forEachIndexed { k, sp ->
                val dx = sin(t * 0.25f + k * 1.7f) * 8f
                puffyCloud(w * sp.first + dx, h * sp.second, h * sp.third, 1f)
            }
        }
    }
}

/** One round puff, shaded like a ball of cotton: bright upper left, soft blue-grey rim at the bottom. */
private fun DrawScope.puff(c: Offset, r: Float, alpha: Float) {
    val brush = Brush.radialGradient(
        0f to Color.White.copy(alpha = alpha), 0.5f to Color.White.copy(alpha = alpha), 1f to Color(0xFFCFE0F3).copy(alpha = alpha),
        center = Offset(c.x - r * 0.2f, c.y - r * 0.38f), radius = r * 1.4f
    )
    drawCircle(brush, r, c)
}

/** A proper cumulus: a low, wide cloud - soft rounded underside with a few shaded billows on top. */
private fun DrawScope.puffyCloud(cx: Float, base: Float, w: Float, alpha: Float) {
    val bh = w * 0.15f
    val top = listOf(Triple(-0.27f, -0.13f, 0.12f), Triple(-0.09f, -0.19f, 0.165f), Triple(0.12f, -0.21f, 0.15f), Triple(0.31f, -0.12f, 0.11f))
    for ((dx, dy, r) in top) puff(Offset(cx + dx * w, base + dy * w), r * w, alpha)
    drawRoundRect(
        Brush.verticalGradient(listOf(Color.White.copy(alpha = alpha), Color(0xFFD6E5F5).copy(alpha = alpha)), base - bh, base),
        Offset(cx - w * 0.47f, base - bh), Size(w * 0.94f, bh), CornerRadius(bh / 2f)
    )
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

private fun DrawScope.drawOcean(theme: AgeWorldTheme, t: Float) {
    val w = size.width; val h = size.height
    wave(h * 0.76f, h * 0.04f, 0.0042f, 0.8f, theme.hillBack)
    val fishCols = listOf(
        Color(0xFFFF8A3D) to Color(0xFFFFC27A), Color(0xFFFFD23F) to Color(0xFFFFF08A), Color(0xFFFF6F91) to Color(0xFFFFB0C4),
        Color(0xFF9C6BFF) to Color(0xFFC9B0FF), Color(0xFF3CD39F) to Color(0xFF9AF0CE)
    )
    for (k in 0 until 5) {
        val dir = if (k % 2 == 0) 1f else -1f
        val speed = 14f + k * 5f
        var x = ((t * speed + k * 190f) % (w + 240f)) - 120f
        if (dir < 0f) x = w - x
        val y = h * (0.20f + 0.11f * k) + sin(t * 1.1f + k) * h * 0.012f
        val len = h * (0.075f + 0.012f * (k % 3))
        val wag = sin(t * 6f + k) * len * 0.07f
        withTransform({ translate(x, y); scale(dir, 1f, Offset.Zero) }) {
            val tail = Path().apply {
                moveTo(-len * 0.38f, 0f); lineTo(-len * 0.78f, -len * 0.28f + wag); lineTo(-len * 0.78f, len * 0.28f + wag); close()
            }
            drawPath(tail, fishCols[k].first)
            drawOval(Brush.verticalGradient(listOf(fishCols[k].second, fishCols[k].first), -len * 0.3f, len * 0.3f), Offset(-len * 0.52f, -len * 0.3f), Size(len * 1.04f, len * 0.6f))
            drawOval(Color.White.copy(alpha = 0.4f), Offset(-len * 0.1f, -len * 0.28f), Size(len * 0.1f, len * 0.56f))
            drawOval(Color.White, Offset(len * 0.22f, -len * 0.1f), Size(len * 0.13f, len * 0.13f))
            drawOval(Color(0xFF1F2A44), Offset(len * 0.26f, -len * 0.07f), Size(len * 0.07f, len * 0.07f))
        }
    }
    for (i in 0 until 9) {
        val bx = w * (0.04f + 0.115f * i) + hash(i * 5) * 18f
        val by = h * 0.80f + sin(bx * 0.0042f + 0.8f) * h * 0.03f + h * 0.05f
        val kh = h * (0.2f + 0.14f * hash(i * 3))
        val kelp = Path().apply {
            moveTo(bx, by)
            var y = 0f
            while (y <= kh) {
                val u = y / kh
                lineTo(bx + sin(t * 1.3f + i + u * 3.2f) * (6f + 16f * u), by - y); y += 4f
            }
        }
        drawPath(kelp, Color(if (i % 2 == 0) 0xFF2FA86B else 0xFF45C37F), style = Stroke(h * 0.022f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
    wave(h * 0.86f, h * 0.03f, 0.0058f, 2.1f, theme.hillFront)
    drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color(0xFFE6BE78).copy(alpha = 0.7f)), h * 0.95f, h), Offset(0f, h * 0.95f), Size(w, h))
    val coralCols = listOf(Color(0xFFFF6F91), Color(0xFFFF8A3D), Color(0xFFB07CFF), Color(0xFFFF5C7A))
    for (i in 0 until 7) {
        val cx = w * (0.07f + 0.145f * i) + hash(i * 9) * 20f
        val cy = h * 0.86f + sin(cx * 0.0058f + 2.1f) * h * 0.03f + h * 0.045f
        val col = coralCols[i % coralCols.size]
        val c = Path()
        for (b in 0 until 4) {
            val dx = (b - 1.5f) * h * 0.028f
            c.moveTo(cx, cy)
            c.quadraticBezierTo(cx + dx * 0.4f, cy - h * 0.03f, cx + dx * 1.5f, cy - h * (0.06f + 0.02f * hash(i * 4 + b)))
        }
        drawPath(c, col, style = Stroke(h * 0.016f, cap = StrokeCap.Round))
        for (b in 0 until 4) {
            val dx = (b - 1.5f) * h * 0.028f
            val ty = cy - h * (0.06f + 0.02f * hash(i * 4 + b))
            drawCircle(col, h * 0.012f, Offset(cx + dx * 1.5f, ty))
        }
    }
    for (i in 0 until 3) {
        val sx = w * (0.2f + 0.31f * i); val sy = h * 0.935f + sin(sx * 0.0058f + 2.1f) * h * 0.02f
        val r = h * 0.03f
        val star = Path()
        for (p in 0 until 10) {
            val rad = if (p % 2 == 0) r else r * 0.45f
            val ang = -PI.toFloat() / 2f + p * PI.toFloat() / 5f
            val x = sx + cos(ang) * rad; val y = sy + sin(ang) * rad
            if (p == 0) star.moveTo(x, y) else star.lineTo(x, y)
        }
        star.close()
        drawPath(star, Color(0xFFFF8A5C))
        drawCircle(Color(0xFFFFC9A8), r * 0.18f, Offset(sx, sy))
    }
}

/** A round parachute from the front: gored dome, scalloped skirt, bowed lines and a little skydiver swinging below. */
private fun DrawScope.parachute(x: Float, y: Float, r: Float, a: Color, b: Color, sway: Float, t: Float) {
    val n = 6; val domeH = r * 0.88f
    val riderY = r * 1.7f
    fun bx(i: Int) = -r + 2f * r * i / n
    withTransform({ translate(x, y); rotate(sway, Offset.Zero) }) {
        val lines = Path().apply {
            for (i in 0..n) { moveTo(bx(i), 0f); quadraticBezierTo(bx(i) * 0.62f, riderY * 0.5f, bx(i) * 0.1f, riderY) }
        }
        drawPath(lines, Color(0xFF4A3A28).copy(alpha = 0.7f), style = Stroke(1.dp.toPx()))

        val u = r * 0.1f
        val skin = Color(0xFFFFC9A0)
        withTransform({ translate(0f, riderY); rotate(sin(t * 2.2f) * 0.18f * 57.2958f, Offset.Zero) }) {
            for (dx in listOf(-0.9f, 0.9f)) {
                drawRoundRect(Color(0xFF2F4A8A), Offset(dx * u - u * 0.55f, u * 3.6f), Size(u * 1.1f, u * 2.6f), CornerRadius(u * 0.5f))
                drawOval(Color.White, Offset(dx * u - u * 0.75f, u * 5.8f), Size(u * 1.5f, u * 0.9f))
            }
            for (dx in listOf(-1f, 1f)) {
                drawLine(skin, Offset(dx * u * 1.5f, u * 1.4f), Offset(dx * u, -u * 0.2f), u * 0.8f, StrokeCap.Round)
            }
            drawRoundRect(a, Offset(-u * 1.7f, u * 0.9f), Size(u * 3.4f, u * 3.1f), CornerRadius(u * 1.1f))
            drawOval(skin, Offset(-u * 1.25f, -u * 0.8f), Size(u * 2.5f, u * 2.5f))
            drawArc(if (b == Color.White) Color(0xFFFFC233) else b, 180f, 180f, true, Offset(-u * 1.35f, u * 0.45f - u * 1.35f), Size(u * 2.7f, u * 2.7f))
            drawCircle(Color(0xFF1F2A44), u * 0.15f, Offset(-u * 0.47f, u * 0.5f))
            drawCircle(Color(0xFF1F2A44), u * 0.15f, Offset(u * 0.49f, u * 0.5f))
        }

        for (i in 0 until n) {
            val p = Path().apply {
                moveTo(bx(i), 0f)
                for (k in 0..10) { val sa = PI.toFloat() / 2f * k / 10f; lineTo(bx(i) * cos(sa), -domeH * sin(sa)) }
                for (k in 10 downTo 0) { val sa = PI.toFloat() / 2f * k / 10f; lineTo(bx(i + 1) * cos(sa), -domeH * sin(sa)) }
                quadraticBezierTo((bx(i) + bx(i + 1)) / 2f, -r * 0.2f, bx(i), 0f)
            }
            drawPath(p, if (i % 2 == 0) a else b)
            drawPath(p, Brush.horizontalGradient(listOf(Color.Black.copy(alpha = 0.2f), Color.White.copy(alpha = 0.18f), Color.Black.copy(alpha = 0.2f)), bx(i), bx(i + 1)))
            drawPath(p, Color.Black.copy(alpha = 0.22f), style = Stroke(0.8.dp.toPx()))
        }
        drawOval(Color.White.copy(alpha = 0.35f), Offset(-r * 0.55f, -domeH * 0.82f), Size(r * 0.5f, r * 0.22f))
        val rim = Path().apply {
            moveTo(-r, 0f)
            for (i in 0 until n) quadraticBezierTo((bx(i) + bx(i + 1)) / 2f, -r * 0.2f, bx(i + 1), 0f)
        }
        drawPath(rim, Color.Black.copy(alpha = 0.3f), style = Stroke(1.6.dp.toPx()))
    }
}

private fun DrawScope.drawSkyWorld(t: Float) {
    val w = size.width; val h = size.height
    val pairs = listOf(Color(0xFFFF5C7A) to Color.White, Color(0xFFFFC233) to Color(0xFFFF7A3D), Color(0xFF3CC26E) to Color.White, Color(0xFFFF8A3D) to Color(0xFFFFD54A))
    val xs = listOf(0.30f, 0.52f, 0.75f, 0.93f); val ys = listOf(0.15f, 0.13f, 0.20f, 0.14f)
    val upright = h > w
    for (k in 0 until 4) {
        // upright only two small ones drift in the sky to the right of the header; the road below is left clear
        if (upright) continue
        val x = if (upright) w * (if (k == 2) 0.66f else 0.88f) + sin(t * 0.35f + k * 1.3f) * 10f else w * xs[k] + sin(t * 0.35f + k * 1.3f) * 14f
        val y = if (upright) h * 0.045f + sin(t * 0.8f + k * 1.9f) * h * 0.006f else h * ys[k] + sin(t * 0.8f + k * 1.9f) * h * 0.015f
        parachute(x, y, h * (if (upright) 0.03f else 0.07f - 0.006f * (k % 2)), pairs[k].first, pairs[k].second, sin(t * 0.9f + k) * 0.09f * 57.2958f, t + k)
    }
    val fills = listOf(Color(0xFFEAF3FC), Color(0xFFE4EFFA), Color(0xFFDCEAF8))
    for (layer in 0 until 3) {
        val base = h * (0.86f + 0.045f * layer)
        val alpha = listOf(0.85f, 0.94f, 1f)[layer]
        drawRect(fills[layer].copy(alpha = alpha), Offset(0f, base), Size(w, h))
        var x = -30f; var i = layer * 50
        while (x < w + 60f) {
            val r = h * (0.055f + 0.035f * hash(i))
            val bob = sin(t * 0.7f + i) * h * 0.008f
            puff(Offset(x, base - r * 0.35f + bob), r, alpha)
            x += r * 1.05f; i++
        }
    }
}

private fun DrawScope.drawLibrary() {
    val w = size.width; val h = size.height
    val palette = listOf(Color(0xFFF4A6A8), Color(0xFFF7D68A), Color(0xFF9CCBF0), Color(0xFF9EDDB0), Color(0xFFF6A9C6), Color(0xFFC5A8EC), Color(0xFFF8BE95))
    val shelfY = h * 0.955f
    var x = 4f; var i = 0
    while (x < w) {
        val bw = h * (0.03f + 0.025f * hash(i)); val bh = h * (0.04f + 0.06f * hash(i * 5))
        val lean = i % 11 == 0
        val c = palette[(hash(i * 3) * 100).toInt() % palette.size]
        if (lean) {
            rotate(10f, Offset(x + bw / 2f, shelfY)) {
                drawRoundRect(c, Offset(x + bw * 0.4f, shelfY - bh), Size(bw, bh), CornerRadius(3.dp.toPx()))
            }
        } else {
            drawRoundRect(c, Offset(x, shelfY - bh), Size(bw, bh), CornerRadius(3.dp.toPx()))
            drawRect(Color.White.copy(alpha = 0.7f), Offset(x + bw * 0.18f, shelfY - bh * 0.62f), Size(bw * 0.64f, 2.dp.toPx()))
        }
        x += bw + 2f; i++
    }
    drawRect(Brush.verticalGradient(listOf(Color(0xFFC99560), Color(0xFF9C6A3A)), shelfY, h), Offset(0f, shelfY), Size(w, h - shelfY))
    drawRect(Color(0xFFE3B882), Offset(0f, shelfY), Size(w, 3.dp.toPx()))
}

// ── The playable road (only this scrolls) ─────────────────────────────────────

@Composable
fun AgeWorldMap(
    activities: List<LearningActivityModel>,
    theme: AgeWorldTheme,
    modifier: Modifier = Modifier,
    /** Premium activities get a small padlock for free users, so the child (and parent) can see there is more. */
    isLocked: (LearningActivityModel) -> Boolean = { false },
    onSelect: (LearningActivityModel) -> Unit
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val H = maxHeight
        val W = maxWidth
        // Held upright the road runs DOWN the screen (it scrolls vertically); held sideways it runs across as before.
        val portrait = H > W
        if (portrait) {
            // Held upright the world is a board of big cards, not a winding road: every activity is in reach at once.
            PortraitWorldBoard(activities, theme, isLocked, onSelect)
            return@BoxWithConstraints
        }
        val tile = if (portrait) min(W.value * 0.33f, 124f).dp else min(H.value * 0.34f, 124f).dp
        val step = if (portrait) (tile.value * 1.75f).dp else max(tile.value * 1.9f, W.value * 0.26f).dp
        val contentW = if (portrait) W else max(W.value, tile.value * 2.6f + step.value * activities.size + tile.value * 1.4f).dp
        val contentH = if (portrait) max(H.value, tile.value * 2.2f + step.value * activities.size + tile.value * 1.2f).dp else H
        val scroll = rememberScrollState()
        val scope = rememberCoroutineScope()
        val time by rememberSceneTime()

        val points = with(density) {
            activities.indices.map { i ->
                if (portrait) Offset(W.toPx() * (0.5f + 0.2f * sin(i * 1.15f)), (tile * 1.35f + step * i).toPx())
                else Offset((tile * 2.3f + step * i).toPx(), (H * 0.46f).toPx() + sin(i * 1.15f) * H.toPx() * 0.10f)
            }
        }
        // the bear waits beside the stop, on whichever side of the road has room
        fun bearSpot(p: Offset) = with(density) {
            if (portrait) {
                val side = if (p.x < W.toPx() / 2f) 1f else -1f
                val half = tile.toPx() / 2f + 6.dp.toPx()
                // keep the bear (and the bubble over its head) fully on screen
                Offset((p.x + side * tile.toPx() * 1.3f).coerceIn(half * 1.35f, W.toPx() - half * 1.35f), p.y + tile.toPx() * 0.16f)
            } else Offset(p.x - tile.toPx() * 1.45f, p.y + tile.toPx() * 0.16f)
        }

        var bearIndex by androidx.compose.runtime.saveable.rememberSaveable { mutableIntStateOf(0) }
        var traveling by remember { mutableStateOf(false) }
        var from by remember { mutableStateOf(Offset.Zero) }
        var to by remember { mutableStateOf(Offset.Zero) }
        val travel = remember { Animatable(1f) }
        val viewportPx = with(density) { (if (portrait) H else W).toPx() }

        fun tapStop(i: Int) {
            if (traveling || i >= points.size) return
            traveling = true
            from = bearSpot(points[min(bearIndex, points.size - 1)]); to = bearSpot(points[i])
            val dur = if (i == bearIndex) 450 else min(1100, 550 + 120 * abs(i - bearIndex))
            scope.launch {
                launch { scroll.animateScrollTo(((if (portrait) points[i].y else points[i].x) - viewportPx / 2f).roundToInt().coerceIn(0, scroll.maxValue), tween(600)) }
                travel.snapTo(0f)
                travel.animateTo(1f, tween(dur, easing = LinearEasing))
                bearIndex = i; traveling = false
                onSelect(activities[i])
            }
        }

        // upright the nodes fade out under the cloud bank at the top instead of being cut by a hard edge
        val fadeTop = if (portrait) Modifier.graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                drawRect(Brush.verticalGradient(0f to Color.Transparent, 1f to Color.Black, endY = 56.dp.toPx()), blendMode = androidx.compose.ui.graphics.BlendMode.DstIn)
            } else Modifier
        Box(Modifier.fillMaxSize().then(fadeTop)) {
        Box(if (portrait) Modifier.fillMaxWidth().fillMaxHeight().verticalScroll(scroll).height(contentH) else Modifier.fillMaxHeight().horizontalScroll(scroll).width(contentW)) {
            // road
            Canvas(Modifier.fillMaxSize()) {
                val lead = tile.toPx() * 1.4f
                val path = Path().apply {
                    if (portrait) {
                        moveTo(points.first().x, max(0f, points.first().y - lead))
                        lineTo(points.first().x, points.first().y)
                        for (i in 1 until points.size) {
                            val a = points[i - 1]; val b = points[i]; val my = (a.y + b.y) / 2f
                            cubicTo(a.x, my, b.x, my, b.x, b.y)
                        }
                        lineTo(points.last().x, points.last().y + lead)
                    } else {
                        moveTo(max(0f, points.first().x - lead), points.first().y)
                        lineTo(points.first().x, points.first().y)
                        for (i in 1 until points.size) {
                            val a = points[i - 1]; val b = points[i]; val mx = (a.x + b.x) / 2f
                            cubicTo(mx, a.y, mx, b.y, b.x, b.y)
                        }
                        lineTo(points.last().x + lead, points.last().y)
                    }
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
                        .playPopIn(i, menuKey = theme.kind.name)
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
                        if (isLocked(activity)) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(tile * 0.08f, -(tile * 0.08f))
                                    .size(tile * 0.3f)
                                    .background(Color(0xFF5532D2), CircleShape)
                                    .drawBehind { drawCircle(Color.White, size.minDimension / 2f, style = Stroke(2.5.dp.toPx())) }
                            ) {
                                Icon(Icons.Filled.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(tile * 0.16f))
                            }
                        }
                    }
                    Text(
                        text = stringResource(activity.titleRes),
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        // a long title ("Letter Recognition", "Arrange in Sequence") wraps to a second line instead of being cut
                        maxLines = 2,
                        style = MaterialTheme.typography.labelLarge.scaled().baloo().copy(lineHeight = 17.sp),
                        modifier = Modifier
                            .width(boxW)
                            .drawBehind { drawRoundRect(lerp(tint, Color.Black, 0.2f), Offset(0f, 3.dp.toPx()), size, CornerRadius(size.height / 2f)) }
                            .background(Brush.verticalGradient(listOf(tint.copy(alpha = 0.85f), tint)), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // the bear
            val size = tile * 1.0f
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
                            // Sits right on the bear's head: its bottom edge is 6dp below the top of the bear box,
                            // whatever height the text wraps to, so it never drifts up into the header
                            .layout { m, c ->
                                val p = m.measure(c.copy(minWidth = 0, minHeight = 0))
                                layout(p.width, 0) { p.place((tile.toPx() * 0.1f).roundToInt(), -p.height - 10.dp.roundToPx()) }
                            }
                            .padding(bottom = 5.dp)
                            .flashCard(Color(0xFFFF8A3D), corner = 18.dp, lipSize = 5.dp)
                            .padding(horizontal = 14.dp, vertical = 9.dp)
                    )
                }
            }
        }
        }
    }
}


// ── Upright menu: a zig-zag road down the screen, stops alternate left and right with their names beside them ──────

@Composable
private fun PortraitWorldBoard(
    activities: List<LearningActivityModel>,
    theme: AgeWorldTheme,
    isLocked: (LearningActivityModel) -> Boolean,
    onSelect: (LearningActivityModel) -> Unit
) {
    val fadeTop = Modifier
        .graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
        .drawWithContent {
            drawContent()
            drawRect(Brush.verticalGradient(0f to Color.Transparent, 1f to Color.Black, endY = 22.dp.toPx()), blendMode = androidx.compose.ui.graphics.BlendMode.DstIn)
        }
    BoxWithConstraints(Modifier.fillMaxSize().then(fadeTop)) {
        val W = maxWidth
        val tile = 152.dp
        val step = 190.dp
        val heroH = 132.dp
        val firstY = heroH + 90.dp
        val contentH = firstY + step * (activities.size - 1) + tile + 70.dp
        val xs = activities.indices.map { i -> if (i % 2 == 0) W * 0.27f else W * 0.73f }
        val density = LocalDensity.current
        val scroll = rememberScrollState()

        Box(Modifier.fillMaxWidth().verticalScroll(scroll).height(contentH)) {
            // the road
            Canvas(Modifier.fillMaxSize()) {
                val pts = activities.indices.map { Offset(xs[it].toPx(), (firstY + step * it).toPx()) }
                val path = Path().apply {
                    moveTo(pts.first().x, (heroH - 6.dp).toPx())
                    lineTo(pts.first().x, pts.first().y)
                    for (i in 1 until pts.size) {
                        val a = pts[i - 1]; val b = pts[i]; val my = (a.y + b.y) / 2f
                        cubicTo(a.x, my, b.x, my, b.x, b.y)
                    }
                    lineTo(pts.last().x, pts.last().y + 60.dp.toPx())
                }
                val tw = 78.dp.toPx()
                drawPath(path, Color.Black.copy(alpha = 0.12f), style = Stroke(tw * 0.27f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawPath(path, theme.lane, style = Stroke(tw * 0.25f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawPath(path, theme.laneDash.copy(alpha = if (theme.kind == AgeWorldKind.Library) 0.9f else 0.7f),
                    style = Stroke(tw * 0.03f, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(tw * 0.12f, tw * 0.1f))))
            }

            // the bear and his greeting scroll away with the road, so they are never cut by anything
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(0.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(heroH).padding(top = 4.dp)
            ) {
                Image(painterResource(R.drawable._mascot_), null, contentScale = ContentScale.Fit, modifier = Modifier.size(104.dp))
                // the greeting: a funky comic bubble that wraps its text, wobbles a little and has a curly tail joined to the card
                val accent = when (theme.kind) { AgeWorldKind.Ocean -> Color(0xFF1FA8D6); AgeWorldKind.Sky -> Color(0xFFFF8A3D); else -> Color(0xFF8C5BE0) }
                val inf = androidx.compose.animation.core.rememberInfiniteTransition(label = "greet")
                val wobble by inf.animateFloat(-1.8f, 1.8f, androidx.compose.animation.core.infiniteRepeatable(tween(1500, easing = androidx.compose.animation.core.FastOutSlowInEasing), androidx.compose.animation.core.RepeatMode.Reverse), label = "wobble")
                val pulse by inf.animateFloat(0.98f, 1.03f, androidx.compose.animation.core.infiniteRepeatable(tween(1100), androidx.compose.animation.core.RepeatMode.Reverse), label = "pulse")
                // card and tail are ONE outline (a union of the two shapes), so the stroke runs around both and
                // never cuts across the join
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .offset(x = (-8).dp)
                        .graphicsLayer { rotationZ = wobble; scaleX = pulse; scaleY = pulse; transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f) }
                        .drawBehind {
                            val tw = 22.dp.toPx(); val lip = 6.dp.toPx()
                            val ch = size.height - lip
                            val card = Path().apply { addRoundRect(androidx.compose.ui.geometry.RoundRect(tw, 0f, size.width, ch, CornerRadius(26.dp.toPx()))) }
                            val tail = Path().apply {
                                val bx = tw + 10.dp.toPx()   // the base reaches well inside the card, so the two shapes overlap
                                moveTo(bx, ch * 0.34f)
                                cubicTo(tw * 0.62f, ch * 0.38f, tw * 0.28f, ch * 0.50f, 0f, ch * 0.62f)
                                cubicTo(tw * 0.62f, ch * 0.66f, tw * 0.86f, ch * 0.72f, bx, ch * 0.76f)
                                close()
                            }
                            val outline = Path.combine(androidx.compose.ui.graphics.PathOperation.Union, card, tail)
                            translate(0f, lip) { drawPath(outline, lerp(accent, Color.Black, 0.25f)) }
                            drawPath(outline, Brush.verticalGradient(listOf(Color.White, lerp(Color.White, accent, 0.2f)), endY = ch))
                            drawPath(outline, accent, style = Stroke(3.dp.toPx(), join = StrokeJoin.Round, cap = StrokeCap.Round))
                            // confetti dots
                            drawCircle(accent.copy(alpha = 0.55f), 3.dp.toPx(), Offset(size.width - 14.dp.toPx(), 12.dp.toPx()))
                            drawCircle(Color(0xFFFFC233), 2.5.dp.toPx(), Offset(size.width - 24.dp.toPx(), ch - 12.dp.toPx()))
                            drawCircle(Color(0xFFFF6FA5), 2.5.dp.toPx(), Offset(tw + 14.dp.toPx(), ch - 11.dp.toPx()))
                        }
                        .padding(start = 22.dp + 18.dp, end = 18.dp, top = 12.dp, bottom = 12.dp + 6.dp)
                ) {
                    Text(text = theme.greeting, color = PlayPalette.Ink, textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleMedium.scaled().baloo().copy(fontWeight = FontWeight.ExtraBold))
                }
            }

            activities.forEachIndexed { i, activity ->
                val tint = activity.txtColor
                val left = i % 2 == 0
                val cx = xs[i]; val cy = firstY + step * i
                // the stop itself: the icon is already a rounded square with its own stroke, so no card behind it
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .offset(cx - tile / 2, cy - tile / 2)
                        .size(tile)
                        .playPopIn(i, menuKey = theme.kind.name)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onSelect(activity) }
                ) {
                    Image(painterResource(activity.img), null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(-(tile * 0.08f), -(tile * 0.08f))
                            .size(tile * 0.32f)
                            .background(tint, CircleShape)
                            .drawBehind { drawCircle(Color.White, size.minDimension / 2f, style = Stroke(2.5.dp.toPx())) }
                    ) {
                        Text("${i + 1}", color = Color.White, fontSize = (tile.value * 0.16f).sp, style = MaterialTheme.typography.labelLarge.baloo())
                    }
                    if (isLocked(activity)) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(tile * 0.08f, -(tile * 0.08f))
                                .size(tile * 0.32f)
                                .background(Color(0xFF5532D2), CircleShape)
                                .drawBehind { drawCircle(Color.White, size.minDimension / 2f, style = Stroke(2.5.dp.toPx())) }
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(tile * 0.17f))
                        }
                    }
                }
                // its name: a pill that wraps its text, snug against the icon, on the side with room
                val labelW = W * 0.5f - 12.dp
                val gap = 2.dp   // the icon art has its own margin, so the pill can sit this close
                Box(
                    contentAlignment = if (left) Alignment.CenterStart else Alignment.CenterEnd,
                    modifier = Modifier
                        .offset(if (left) cx + tile / 2 + gap else cx - tile / 2 - gap - labelW, cy - 24.dp)
                        .width(labelW)
                        .height(48.dp)
                ) {
                    Text(
                        text = stringResource(activity.titleRes),
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        style = MaterialTheme.typography.labelLarge.scaled().baloo().copy(lineHeight = 17.sp),
                        modifier = Modifier
                            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onSelect(activity) }
                            .drawBehind { drawRoundRect(lerp(tint, Color.Black, 0.2f), Offset(0f, 3.dp.toPx()), size, CornerRadius(size.height / 2f)) }
                            .background(Brush.verticalGradient(listOf(tint.copy(alpha = 0.85f), tint)), RoundedCornerShape(50))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}


/** Upright backdrop life: a few pale birds glide across and butterflies wander, all light so they never compete with the road. */
private fun DrawScope.drawFliers(t: Float) {
    val w = size.width; val h = size.height
    // birds: slow left-to-right glide, each on its own lane and speed, wings flapping
    val birdLanes = listOf(0.20f, 0.42f, 0.63f, 0.80f)
    birdLanes.forEachIndexed { k, lane ->
        val speed = 0.018f + 0.006f * k
        val prog = (t * speed + k * 0.27f) % 1f
        val x = -w * 0.1f + prog * w * 1.2f
        val y = h * lane + sin(t * 0.6f + k * 2f) * h * 0.012f
        val span = w * (0.034f + 0.006f * (k % 2))
        val flap = sin(t * 5f + k * 1.7f) * span * 0.32f
        val path = Path().apply {
            moveTo(x - span, y - flap)
            quadraticBezierTo(x - span * 0.45f, y - span * 0.45f - flap * 0.4f, x, y)
            quadraticBezierTo(x + span * 0.45f, y - span * 0.45f - flap * 0.4f, x + span, y - flap)
        }
        drawPath(path, Color(0xFF9FB6D8).copy(alpha = 0.85f), style = Stroke(w * 0.0065f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
    // butterflies: lazy loops around their own spot
    val wings = listOf(Color(0xFFFFB3CC), Color(0xFFFFD66B), Color(0xFFC3B1FF), Color(0xFF9BE3C4))
    for (k in 0 until 4) {
        val cx = w * (0.18f + 0.22f * k); val cy = h * (0.30f + 0.17f * ((k * 3) % 4) / 3f * 2f)
        val x = cx + sin(t * (0.22f + 0.05f * k) + k) * w * 0.12f
        val y = cy + sin(t * (0.31f + 0.04f * k) + k * 2f) * h * 0.04f
        val r = w * 0.022f
        val open = abs(sin(t * 6f + k * 1.3f)).coerceAtLeast(0.25f)
        val c = wings[k]
        for (side in listOf(-1f, 1f)) {
            drawOval(c.copy(alpha = 0.9f), Offset(x + (if (side < 0) -r * open * 1.7f else 0f), y - r * 1.15f), Size(r * open * 1.7f, r * 1.2f))
            drawOval(c.copy(alpha = 0.75f), Offset(x + (if (side < 0) -r * open * 1.3f else 0f), y + r * 0.05f), Size(r * open * 1.3f, r * 0.95f))
        }
        drawLine(Color(0xFF7C6F9E).copy(alpha = 0.8f), Offset(x, y - r * 0.9f), Offset(x, y + r * 0.9f), r * 0.28f, StrokeCap.Round)
    }
}


/** Upright ocean backdrop life: a few small pale fish cruise across, tails wagging. */
private fun DrawScope.drawSwimmers(t: Float) {
    val w = size.width; val h = size.height
    val colors = listOf(Color(0xFFFFC4A8), Color(0xFFFFE08A), Color(0xFFB7E3FF), Color(0xFFC9F0D2), Color(0xFFE2C8FF))
    for (k in 0 until 5) {
        val dir = if (k % 2 == 0) 1f else -1f
        val speed = 0.02f + 0.007f * k
        val prog = (t * speed + k * 0.23f) % 1f
        val x = if (dir > 0) -w * 0.1f + prog * w * 1.2f else w * 1.1f - prog * w * 1.2f
        val y = h * (0.17f + 0.15f * k) + sin(t * 0.7f + k * 1.9f) * h * 0.012f
        val L = w * (0.05f + 0.008f * (k % 3))
        val wag = sin(t * 6f + k) * L * 0.18f
        val c = colors[k].copy(alpha = 0.9f)
        drawOval(c, Offset(x - L * 0.55f, y - L * 0.3f), Size(L * 1.1f, L * 0.6f))
        val tail = Path().apply {
            moveTo(x - dir * L * 0.45f, y)
            lineTo(x - dir * L * 0.95f, y - L * 0.32f + wag)
            lineTo(x - dir * L * 0.95f, y + L * 0.32f + wag)
            close()
        }
        drawPath(tail, c)
        drawCircle(Color(0xFF6B7A99), L * 0.05f, Offset(x + dir * L * 0.28f, y - L * 0.06f))
    }
}
