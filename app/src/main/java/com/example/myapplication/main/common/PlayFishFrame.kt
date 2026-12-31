package com.example.myapplication.main.common

import androidx.compose.ui.graphics.drawscope.rotate
import com.example.myapplication.R
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.graphics.ImageBitmap
import com.example.myapplication.utils.AudioPlayerManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.utils.extensions.scaled
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin

// "Catch the word" - the playable screen for fill-in-the-blank sentences. The sentence sits on a
// clean banner with one pulsing gap; the answer words swim across the whole sea as fish. Tap the
// right fish and it swims up into the gap. Same as iOS PlayFishFrame.swift.

/** 3D fish: body and tail apart, so the tail can wag. */
private class FishArt(val body: ImageBitmap, val tail: ImageBitmap)

@Composable
private fun rememberFish(body: Int, tail: Int): FishArt {
    val b = ImageBitmap.imageResource(body)
    val t = ImageBitmap.imageResource(tail)
    return remember(b, t) { FishArt(b, t) }
}

/**
 * @param questionKey changes whenever a new question is loaded
 * @param options the answer words (they swim as fish); [correct] is the right one
 * @param display how a word is shown (e.g. capitalised at the start of a sentence)
 * @param onPick the child tapped a fish
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayFishFrame(
    questionKey: Int,
    answered: Boolean,
    selected: String?,
    options: List<String>,
    correct: String,
    display: (String) -> String,
    sentencePrefix: String,
    sentenceSuffix: String,
    promptText: String,
    countdown: Int,
    countdownLabel: String,
    done: Int,
    total: Int,
    lives: Int,
    onPick: (String) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val time by rememberSceneTime()
    val timeNow = rememberUpdatedState(time)
    val fish = listOf(
        rememberFish(R.drawable.scene_veh_fish_orange, R.drawable.scene_veh_tail_orange),
        rememberFish(R.drawable.scene_veh_fish_pink, R.drawable.scene_veh_tail_pink),
        rememberFish(R.drawable.scene_veh_fish_violet, R.drawable.scene_veh_tail_violet),
        rememberFish(R.drawable.scene_veh_fish_green, R.drawable.scene_veh_tail_green)
    )
    val wrongFish = rememberFish(R.drawable.scene_veh_fish_coral, R.drawable.scene_veh_tail_coral)
    // Everything pauses in place the moment a fish is picked, so the right one can swim into the gap
    var frozenAt by remember(questionKey) { mutableStateOf<Float?>(null) }
    LaunchedEffect(questionKey, answered) {
        frozenAt = if (answered) timeNow.value else null
        if (answered) AudioPlayerManager.playThemeSound("fish_catch")
    }
    val settle = remember { Animatable(0f) }
    LaunchedEffect(questionKey) { settle.snapTo(0f) }
    LaunchedEffect(questionKey, answered) {
        if (answered) settle.animateTo(1f, spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessLow))
    }
    var slotCenter by remember { mutableStateOf(Offset.Zero) }
    var origin by remember { mutableStateOf(Offset.Zero) } // top-left of the safe area, in root coordinates
    val density = LocalDensity.current

    Box(modifier = modifier.fillMaxSize()) {
        PlaySeaBackdrop()

        // The sentence stays inside the safe area. The fish are not clipped to it: they swim in from the
        // real edge of the screen instead of vanishing at an invisible line beside the notch.
        BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)
            .onGloballyPositioned { origin = it.positionInRoot() }) {
            val w = maxWidth
            val h = maxHeight
            val fishW = (w * (if (h > w) 0.4f else 0.22f)).coerceIn(140.dp, 210.dp)
            val fishH = fishW * 0.55f
            val tEff = frozenAt ?: time
            val n = options.size

            options.forEachIndexed { i, option ->
                val isRight = option == correct
                // Sideways there is no room for three separate lanes: the fish swim the same way at the same
                // speed, evenly spaced, so one never covers another's word. Upright the lanes are far enough apart.
                val upright = h > w
                val place = if (n == 1) 0f else i / (n - 1f)
                val lane = if (upright) 0.46f + 0.34f * place else 0.56f + 0.2f * place
                val dir = if ((if (upright) i else questionKey) % 2 == 0) 1f else -1f
                val speed = if (upright) 0.045f + 0.012f * i else 0.055f
                val start = if (upright) hash(questionKey * 11 + i) else hash(questionKey * 11) + i / n.toFloat()
                val prog = (start + tEff * speed) % 1f
                val xFrac = if (dir > 0) -0.2f + prog * 1.4f else 1.2f - prog * 1.4f
                val bob = sin(tEff * 1.3f + i * 2f) * 0.02f
                var x = w * xFrac - fishW / 2
                var y = h * (lane + bob) - fishH / 2
                var scale = 1f
                var alpha = 1f
                if (answered) {
                    if (isRight) {
                        // The right fish swims up into the gap and disappears into it
                        val tx = with(density) { (slotCenter.x - origin.x).toDp() } - fishW / 2
                        val ty = with(density) { (slotCenter.y - origin.y).toDp() } - fishH / 2
                        val s = settle.value
                        x += (tx - x) * s
                        y += (ty - y) * s
                        scale = 1f - 0.5f * s
                        alpha = if (s > 0.85f) 1f - (s - 0.85f) / 0.15f else 1f
                    } else {
                        alpha = 1f - 0.9f * settle.value
                    }
                }
                val art = if (answered && option == selected && !isRight) wrongFish else fish[i % fish.size]
                Box(
                    Modifier
                        .offset(x = x, y = y)
                        .size(fishW, fishH)
                        .graphicsLayer { scaleX = scale; scaleY = scale; this.alpha = alpha }
                        .clickable(
                            enabled = !answered,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onPick(option) },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(Modifier.fillMaxSize().graphicsLayer { scaleX = if (dir > 0) 1f else -1f }) {
                        drawFish(art, tEff)
                    }
                    val shown = display(option)
                    Text(
                        text = shown,
                        style = MaterialTheme.typography.titleLarge.baloo(),
                        fontSize = (min(34f, 190f / shown.length.coerceAtLeast(1) * 1.6f)).sp.scaled(),
                        maxLines = 1,
                        color = Color.White,
                        modifier = Modifier.offset(x = fishW * 0.03f)
                    )
                }
            }

            // The sentence banner: plain words with one pulsing gap
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = h * (if (h > w) 0.17f else 0.17f))
                    .widthIn(max = w * (if (h > w) 0.92f else 0.84f))
                    .shadow(6.dp, RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.92f), RoundedCornerShape(24.dp))
                    .padding(horizontal = 18.dp, vertical = 8.dp)
            ) {
                val word = @Composable { t: String ->
                    Text(
                        text = t,
                        style = MaterialTheme.typography.titleLarge.baloo(),
                        fontSize = 34.sp.scaled(),
                        color = Color(0xFF0B3A6E)
                    )
                }
                sentencePrefix.trim().split(" ").filter { it.isNotEmpty() }.forEach { word(it) }
                GapSlot(
                    filled = if (answered) display(correct) else null,
                    modifier = Modifier.padding(end = 10.dp).onGloballyPositioned {
                        slotCenter = it.positionInRoot() + Offset(it.size.width / 2f, it.size.height / 2f)
                    }
                )
                sentenceSuffix.trim().split(" ").filter { it.isNotEmpty() }.forEach { word(it) }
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
                Box(Modifier.padding(top = 6.dp)) {
                    if (answered) PlayCountdownPill(count = countdown, label = countdownLabel)
                    else PlayPromptPill(text = promptText, onClick = null)
                }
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
                if (answered) PlayCountdownPill(count = countdown, label = countdownLabel)
                else PlayPromptPill(text = promptText, onClick = null)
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

/** The gap in the sentence: pulses softly until the right word arrives, then shows it in green. */
@Composable
private fun GapSlot(filled: String?, modifier: Modifier = Modifier) {
    val pulse by rememberInfiniteTransition(label = "gap").animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(800, easing = LinearEasing), RepeatMode.Reverse),
        label = "gapPulse"
    )
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 110.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (filled == null) Color(0xFFDFF3FF) else PlayPalette.Green)
            .then(if (filled == null) Modifier.border(3.dp, Color(0xFF2AA3DE).copy(alpha = pulse), RoundedCornerShape(12.dp)) else Modifier)
            .padding(horizontal = 14.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = filled ?: "?",
            style = MaterialTheme.typography.titleLarge.baloo(),
            fontSize = 34.sp.scaled(),
            color = if (filled == null) Color(0xFF2AA3DE).copy(alpha = pulse) else Color.White
        )
    }
}

/** A cartoon fish facing right: wagging tail, fins, belly shine and an eye. */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawFish(art: FishArt, time: Float) {
    val wag = sin(time * 9f) * 9f
    // the tail swings about the point where it joins the body
    rotate(wag, Offset(size.width * 0.22f, size.height * 0.5f)) { sprite(art.tail) }
    sprite(art.body)
}
