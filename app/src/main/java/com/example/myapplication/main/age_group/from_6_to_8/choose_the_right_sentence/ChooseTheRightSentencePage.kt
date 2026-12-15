package com.example.myapplication.main.age_group.from_6_to_8.choose_the_right_sentence

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.unit.coerceAtLeast
import com.example.myapplication.main.common.isPortraitNow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.data.model.DeviceInfo
import com.example.myapplication.main.age_group.presentation.model.activities_age_6_8_right_sentence
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.flashCard
import com.example.myapplication.main.common.hash
import com.example.myapplication.main.common.rememberSceneTime
import com.example.myapplication.main.common.sheets.LocalAccessSheetViewModel
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.utils.AudioPlayerManager
import com.example.myapplication.utils.extensions.scaled
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * The "Choose the Right Sentence" hub: three quiz-station cards, each with a little animated scene and a
 * sample question (one right answer, one wrong) so the child sees what the game is before playing.
 * Everything is drawn in code, no image assets. Same as iOS ChooseRightSentenceView.swift.
 */
private class Station(
    val kind: Int,
    val titleRes: Int,
    val descRes: Int,
    val wrong: String,
    val right: String,
    val tint: Color
)

private val stations = listOf(
    Station(0, R.string.match_the_picture, R.string.match_the_picture_desc, "It is a ball.", "It is an apple.", Color(0xFFFF6F91)),
    Station(1, R.string.which_sentence_sounds_right, R.string.which_sentence_sounds_right_desc, "The sun is cold.", "The sun is hot.", Color(0xFF17B8A6)),
    Station(2, R.string.find_the_correct_writing, R.string.find_the_correct_writing_desc, "Birds makes a nest.", "Birds make a nest.", Color(0xFFFF9D00))
)

@Composable
fun ChooseTheRightSentencePage(
    navController: NavController
) {
    val accessVM = LocalAccessSheetViewModel.current
    val scope = rememberCoroutineScope()
    val time by rememberSceneTime()
    val portraitScroll = rememberScrollState()

    Box(modifier = Modifier.fillMaxSize()) {
        QuizStageBackdrop(time)
        Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            BackButtonWithText(
                title = stringResource(R.string.chooseTheRightSentence),
                onBackClick = { navController.popBackStack() },
                modifier = Modifier
            )
            if (isPortraitNow()) {
                // upright: the three stations stack, each one a wide card (scene on the left, text on the right);
                // they share the height evenly and scroll only if the screen is too short for that
                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                    // each card already carries its own 20dp strip for the hanging PLAY pill, so the gap can stay small
                    val gap = 8.dp
                    val cardH = ((maxHeight - 10.dp - 14.dp - gap * 2) / 3).coerceAtLeast(212.dp)
                    Column(
                        verticalArrangement = Arrangement.spacedBy(gap),
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(portraitScroll)
                            .padding(horizontal = 18.dp)
                            .padding(top = 10.dp, bottom = 14.dp)
                    ) {
                        stations.forEachIndexed { i, s ->
                            val activity = activities_age_6_8_right_sentence[i]
                            StationCard(
                                station = s,
                                t = time,
                                modifier = Modifier.fillMaxWidth().height(cardH),
                                onClick = {
                                    AudioPlayerManager.playSoundMenuClick()
                                    scope.launch {
                                        val allowed = if (activity.moduleId.isNotEmpty()) accessVM.checkAccess(activity.moduleId) else true
                                        if (allowed) navController.navigate(activity.destination)
                                    }
                                }
                            )
                        }
                    }
                }
            } else Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(start = maxOf(DeviceInfo.screenHorizontalPadding(), 16.dp) + 8.dp, end = maxOf(DeviceInfo.screenHorizontalPadding(), 16.dp) + 8.dp)
                    .padding(top = 10.dp, bottom = 14.dp)
            ) {
                stations.forEachIndexed { i, s ->
                    val activity = activities_age_6_8_right_sentence[i]
                    StationCard(
                        station = s,
                        t = time,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = {
                            AudioPlayerManager.playSoundMenuClick()
                            scope.launch {
                                val allowed = if (activity.moduleId.isNotEmpty()) accessVM.checkAccess(activity.moduleId) else true
                                if (allowed) navController.navigate(activity.destination)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun StationCard(station: Station, t: Float, modifier: Modifier, onClick: () -> Unit) {
    val phase = t * 1.4f + station.kind * 1.7f
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val press = if (pressed) 0.96f else 1f
    val ink = PlayPalette.Ink

    // The PLAY pill hangs 18dp below the card; the extra bottom padding keeps it inside the tap target
    val portrait = isPortraitNow()
    Box(modifier.scale(press).clickable(interactionSource = interaction, indication = null, onClick = onClick).padding(bottom = 20.dp)) {
        if (portrait) Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 8.dp)
                .flashCard(station.tint, corner = 24.dp, lipSize = 7.dp)
                .padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 24.dp)
        ) {
            // the little animated scene fills the left side
            Box(Modifier.weight(0.36f).fillMaxHeight().clip(RoundedCornerShape(14.dp))) {
                QuizScene(station.kind, t)
                if (station.kind == 1) {
                    Text("♪", color = Color(0xFFFF8A3D), fontSize = 22.sp, modifier = Modifier.align(Alignment.TopEnd).padding(top = 12.dp, end = 22.dp).offset(y = (sin(t * 1.5f) * 3f).dp))
                    Text("♫", color = Color(0xFFFF6F91), fontSize = 20.sp, modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 12.dp, end = 14.dp).offset(y = (-sin(t * 1.5f) * 3f).dp))
                }
            }
            // title, the two sample answers and the one-line description on the right
            Column(
                verticalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.weight(0.64f).fillMaxHeight()
            ) {
                Text(
                    text = stringResource(station.titleRes),
                    style = MaterialTheme.typography.labelLarge.scaled().baloo(),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(station.tint.copy(alpha = 0.85f), station.tint)), RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Chip(station.wrong, right = false, phase = phase)
                    Chip(station.right, right = true, phase = phase)
                }
                Text(
                    text = stringResource(station.descRes),
                    style = MaterialTheme.typography.labelSmall.scaled(),
                    color = ink.copy(alpha = 0.65f),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 8.dp)
                .flashCard(station.tint, corner = 24.dp, lipSize = 7.dp)
                .padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 26.dp)
        ) {
            Text(
                text = stringResource(station.titleRes),
                style = MaterialTheme.typography.labelLarge.scaled().baloo(),
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(station.tint.copy(alpha = 0.85f), station.tint)), CircleShape)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
            Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(14.dp))) {
                QuizScene(station.kind, t)
                if (station.kind == 1) {
                    Text("♪", color = Color(0xFFFF8A3D), fontSize = 22.sp, modifier = Modifier.align(Alignment.TopEnd).padding(top = 12.dp, end = 22.dp).offset(y = (sin(t * 1.5f) * 3f).dp))
                    Text("♫", color = Color(0xFFFF6F91), fontSize = 20.sp, modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 12.dp, end = 14.dp).offset(y = (-sin(t * 1.5f) * 3f).dp))
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Chip(station.wrong, right = false, phase = phase)
                Chip(station.right, right = true, phase = phase)
            }
            Text(
                text = stringResource(station.descRes),
                style = MaterialTheme.typography.labelSmall.scaled(),
                color = ink.copy(alpha = 0.65f),
                textAlign = TextAlign.Center,
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
        }
        // PLAY button hanging off the bottom edge, like START on the home screen
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (18f + sin(phase * 1.3f) * 2f).dp)
                .drawBehind { drawRoundRect(Color(0xFF2E9E5B), Offset(0f, 3.dp.toPx()), size, CornerRadius(size.height / 2f)) }
                .background(Brush.verticalGradient(listOf(Color(0xFF5BDB8A), Color(0xFF3CCF6E))), CircleShape)
                .padding(horizontal = 22.dp, vertical = 7.dp)
        ) {
            Text("▶", color = Color.White, fontSize = 11.sp)
            Text("PLAY", color = Color.White, style = MaterialTheme.typography.labelLarge.scaled().baloo())
        }
    }
}

/** A sample answer: green with a tick when right (pulsing), soft red with a cross when wrong (small shake). */
@Composable
private fun Chip(text: String, right: Boolean, phase: Float) {
    val pulse = if (right) 1f + 0.035f * max(0f, sin(phase)) else 1f
    val shake = if (right) 0f else sin(phase * 2f) * 1.2f
    val fill = if (right) Color(0xFFDDF7E7) else Color(0xFFFFE4E2)
    val stroke = if (right) Color(0xFF3CCF6E) else Color(0xFFFF9C94)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .scale(pulse)
            .rotate(shake)
            .background(fill, RoundedCornerShape(10.dp))
            .border(1.5.dp, stroke, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 5.dp)
    ) {
        Box(Modifier.size(16.dp).background(if (right) Color(0xFF2E9E5B) else Color(0xFFE5484D), CircleShape), contentAlignment = Alignment.Center) {
            Text(if (right) "✓" else "✕", color = Color.White, fontSize = 10.sp)
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.scaled().baloo(),
            color = PlayPalette.Ink,
            maxLines = 1,
            softWrap = false
        )
    }
}

/** A sunny quiz-show stage: warm cream with soft sun-rays fanning from the top and floating tick/cross confetti. */
@Composable
private fun QuizStageBackdrop(t: Float) {
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(Color(0xFFFFF1B8), Color(0xFFFFD9A0), Color(0xFFFFC6A8)), 0f, h))
        val c = Offset(w / 2f, -h * 0.1f)
        val n = 14
        for (i in 0 until n step 2) {
            val a0 = i / n.toFloat() * PI.toFloat() * 2f + t * 0.03f
            val a1 = a0 + PI.toFloat() * 2f / n
            val ray = Path().apply {
                moveTo(c.x, c.y)
                lineTo(c.x + cos(a0) * w * 1.4f, c.y + sin(a0) * w * 1.4f)
                lineTo(c.x + cos(a1) * w * 1.4f, c.y + sin(a1) * w * 1.4f)
                close()
            }
            drawPath(ray, Color.White.copy(alpha = 0.22f))
        }
        for (k in 0 until 14) {
            val x = hash(k * 5 + 1) * w
            val y = (hash(k * 7 + 3) * h + t * h * 0.02f * (0.5f + hash(k))) % h
            val r = h * 0.02f + hash(k * 3) * h * 0.012f
            val mark = Path()
            if (k % 2 == 0) {
                mark.moveTo(x - r, y); mark.lineTo(x - r * 0.3f, y + r * 0.7f); mark.lineTo(x + r, y - r * 0.8f)
                drawPath(mark, Color(0xFF3CCF6E).copy(alpha = 0.35f), style = Stroke(r * 0.45f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            } else {
                mark.moveTo(x - r * 0.8f, y - r * 0.8f); mark.lineTo(x + r * 0.8f, y + r * 0.8f)
                mark.moveTo(x + r * 0.8f, y - r * 0.8f); mark.lineTo(x - r * 0.8f, y + r * 0.8f)
                drawPath(mark, Color(0xFFFF6F91).copy(alpha = 0.3f), style = Stroke(r * 0.45f, cap = StrokeCap.Round))
            }
        }
    }
}

/** The little drawn scene on each card: a picture with an apple, a speaker with sound waves, or a pencil writing. */
@Composable
private fun QuizScene(kind: Int, t: Float) {
    Canvas(Modifier.fillMaxSize()) {
        when (kind) {
            0 -> pictureScene(t)
            1 -> soundScene(t)
            else -> writingScene(t)
        }
    }
}

private fun DrawScope.pictureScene(t: Float) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF8FD3FF), Color(0xFFE3F6FF)), 0f, h))
    val sun = Offset(w * 0.82f, h * 0.25f)
    drawCircle(Color(0x59FFE27A), h * 0.28f, sun)
    drawCircle(Color(0xFFFFD84D), h * 0.15f, sun)
    drawOval(Color(0xFF6CCB6E), Offset(-w * 0.2f, h * 0.62f), Size(w * 1.4f, h * 0.8f))
    drawOval(Color(0xFF4FAE5A), Offset(w * 0.3f, h * 0.72f), Size(w * 1.1f, h * 0.7f))
    val bob = sin(t * 2f) * h * 0.02f
    val r = min(w, h) * 0.26f
    val c = Offset(w * 0.4f, h * 0.55f + bob)
    drawOval(Color(0x1F000000), Offset(c.x - r * 0.85f, c.y + r * 0.85f), Size(r * 1.7f, r * 0.3f))
    drawOval(Color(0xFFE5484D), Offset(c.x - r, c.y - r * 0.9f), Size(r * 2f, r * 1.9f))
    drawOval(Color(0x73FFFFFF), Offset(c.x - r * 0.65f, c.y - r * 0.6f), Size(r * 0.5f, r * 0.35f))
    val stem = Path().apply { moveTo(c.x, c.y - r * 0.85f); quadraticBezierTo(c.x - r * 0.05f, c.y - r * 1.1f, c.x + r * 0.15f, c.y - r * 1.3f) }
    drawPath(stem, Color(0xFF6F4420), style = Stroke(r * 0.12f, cap = StrokeCap.Round))
    val leaf = Path().apply {
        moveTo(c.x + r * 0.1f, c.y - r * 1.1f)
        quadraticBezierTo(c.x + r * 0.35f, c.y - r * 1.55f, c.x + r * 0.7f, c.y - r * 1.15f)
        quadraticBezierTo(c.x + r * 0.4f, c.y - r * 0.95f, c.x + r * 0.1f, c.y - r * 1.1f)
    }
    drawPath(leaf, Color(0xFF3CCF6E))
}

private fun DrawScope.soundScene(t: Float) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFFCFF5EE), Color(0xFFEAFBF7)), 0f, h))
    val u = min(w, h) * 0.2f
    val cx = w * 0.34f
    val cy = h * 0.5f
    val cone = Path().apply {
        moveTo(cx - u * 1.1f, cy - u * 0.5f)
        lineTo(cx - u * 0.3f, cy - u * 0.5f)
        lineTo(cx + u * 0.5f, cy - u * 1.1f)
        lineTo(cx + u * 0.5f, cy + u * 1.1f)
        lineTo(cx - u * 0.3f, cy + u * 0.5f)
        lineTo(cx - u * 1.1f, cy + u * 0.5f)
        close()
    }
    drawPath(cone, Color(0xFF0E8F80))
    drawPath(cone, Color.White.copy(alpha = 0.7f), style = Stroke(u * 0.1f, join = StrokeJoin.Round))
    for (i in 0 until 3) {
        val p = (t * 0.9f + i / 3f) % 1f
        val rr = u * (1.2f + p * 2.6f)
        val center = Offset(cx + u * 0.5f, cy)
        val arc = Path().apply {
            arcTo(androidx.compose.ui.geometry.Rect(center.x - rr, center.y - rr, center.x + rr, center.y + rr), -42f, 84f, true)
        }
        drawPath(arc, Color(0xFF17B8A6).copy(alpha = (1f - p) * 0.9f), style = Stroke(u * 0.22f, cap = StrokeCap.Round))
    }
}

private fun DrawScope.writingScene(t: Float) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFFFDF4), Color(0xFFFFF1D6)), 0f, h))
    for (i in 1 until 5) {
        val y = h * i * 0.2f
        drawLine(Color(0x99A9CCEE), Offset(0f, y), Offset(w, y), 1.5.dp.toPx())
    }
    val p = min(1f, (t * 0.35f % 1.4f) / 1.0f)
    val y0 = h * 0.6f
    val x0 = w * 0.1f
    val x1 = w * 0.8f
    val steps = 26
    val scribble = Path()
    for (i in 0..(steps * p).toInt()) {
        val f = i / steps.toFloat()
        val x = x0 + (x1 - x0) * f
        val y = y0 + sin(f * PI.toFloat() * 6f) * h * 0.05f
        if (i == 0) scribble.moveTo(x, y) else scribble.lineTo(x, y)
    }
    drawPath(scribble, Color(0xCC3B2A5A), style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    val tip = Offset(x0 + (x1 - x0) * p, y0 + sin(p * PI.toFloat() * 6f) * h * 0.05f)
    translate(tip.x, tip.y) {
        rotate(-40f, Offset.Zero) {
            val len = min(w, h) * 0.9f
            val th = min(w, h) * 0.16f
            drawRect(Color(0xFF3B2A5A), Offset(0f, -th / 2), Size(len * 0.12f, th))
            val wood = Path().apply { moveTo(0f, 0f); lineTo(len * 0.2f, -th / 2); lineTo(len * 0.2f, th / 2); close() }
            drawPath(wood, Color(0xFFF2C18A))
            drawRect(Color(0xFFFFC233), Offset(len * 0.2f, -th / 2), Size(len * 0.62f, th))
            drawRect(Color.White.copy(alpha = 0.35f), Offset(len * 0.2f, -th / 2), Size(len * 0.62f, th * 0.3f))
            drawRect(Color(0xFFB8B8C8), Offset(len * 0.82f, -th / 2), Size(len * 0.06f, th))
            drawRoundRect(Color(0xFFFF6F91), Offset(len * 0.88f, -th / 2), Size(len * 0.12f, th), CornerRadius(th * 0.3f))
        }
    }
}
