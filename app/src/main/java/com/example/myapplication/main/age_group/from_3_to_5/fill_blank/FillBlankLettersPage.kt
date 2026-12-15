package com.example.myapplication.main.age_group.from_3_to_5.fill_blank

import com.example.myapplication.utils.AudioPlayerManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.graphics.graphicsLayer
import com.example.myapplication.main.common.GardenCelebration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.main.age_group.from_3_to_5.alphabet_tracing.view_model.LetterMode
import com.example.myapplication.main.age_group.from_3_to_5.fill_blank.view_model.FillBlankLettersViewModel
import com.example.myapplication.main.common.ActivityCompletePopup
import com.example.myapplication.main.common.CaterpillarHead
import com.example.myapplication.main.common.CaterpillarSegment
import com.example.myapplication.main.common.LeafLetter
import com.example.myapplication.main.common.PartyConfetti
import com.example.myapplication.main.common.PlayCountdownPill
import com.example.myapplication.main.common.PlayExitButton
import com.example.myapplication.main.common.PlayGardenBackdrop
import com.example.myapplication.main.common.PlayHearts
import com.example.myapplication.main.common.PlayPromptPill
import com.example.myapplication.main.common.PlayRoundProgress
import com.example.myapplication.main.common.SegmentState
import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.main.common.rememberSceneTime
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.sin

// Fill the Blank (3-5) in a sunny garden: the letter sequence is a caterpillar whose body segments
// carry the letters. The empty segments wait for the missing letters, which you tap on the leaves
// below. When the sequence is complete the caterpillar celebrates (or looks worried) and crawls off,
// and the next one crawls in. A wrong sequence costs a heart; hearts never end the game.
@Composable
fun FillBlankLettersPage(
    navController: NavController,
    position: BlankPosition = BlankPosition.RANDOM,
    mode: LetterMode = LetterMode.UPPERCASE,
    viewModel: FillBlankLettersViewModel = hiltViewModel()
) {
    LaunchedEffect(position, mode) {
        viewModel.setConfig(position, mode)
    }
    val ui = viewModel.uiState
    val time by rememberSceneTime()

    // The caterpillar crawls in from the left for every round and crawls off to the right when done
    val crawl = remember { Animatable(-1.3f) }
    LaunchedEffect(ui.round, ui.topSlots.size) {
        crawl.snapTo(-1.3f)
        crawl.animateTo(0f, tween(1300, easing = FastOutSlowInEasing))
    }
    // When the word is right: the segments hop in a wave, a rainbow grows and stars burst out
    var celebrateAt by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(ui.showNext, ui.round) {
        if (ui.showNext && ui.isAnswerCorrect) celebrateAt = time
    }
    LaunchedEffect(ui.showNext, ui.round) {
        if (ui.showNext) {
            delay(1700) // a good moment to celebrate first
            crawl.animateTo(1.4f, tween(1300, easing = FastOutLinearInEasing))
        }
    }

    LaunchedEffect(ui.showNext) {
        if (ui.showNext && ui.isAnswerCorrect) AudioPlayerManager.playThemeSound("garden_chirp")
    }

    var lives by remember { mutableIntStateOf(3) }
    LaunchedEffect(ui.showNext) {
        if (ui.showNext && !ui.isAnswerCorrect) lives = (lives - 1).coerceAtLeast(0)
    }
    LaunchedEffect(ui.showResult) {
        if (!ui.showResult && ui.round == 1) lives = 3
    }

    Box(Modifier.fillMaxSize()) {
        PlayGardenBackdrop()

        // Content stays inside the safe area; only the backdrop fills the whole screen
        BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            val h = maxHeight
            val w = maxWidth
            val n = ui.topSlots.size.coerceAtLeast(1)
            val portrait = isPortraitNow()
            // Upright the caterpillar and the leaves are sized from the width, so they are as big as the screen allows
            val seg = if (portrait) minOf(h * 0.16f, w * 0.94f / (n * 0.84f + 1.2f)) else minOf(h * 0.2f, w * 0.92f / (n + 1.4f))
            val leaf = if (portrait) minOf(h * 0.17f, w * 0.26f) else minOf(h * 0.2f, w * 0.12f)

            // Caterpillar: segments in order, head on the right, since it is crawling that way
            val moving = minOf(1f, abs(crawl.value) * 3f)
            val celebrate = ui.showNext && ui.isAnswerCorrect
            val cel = if (celebrate) time - celebrateAt else -1f
            GardenCelebration(cel, stars = false)
            Row(
                horizontalArrangement = Arrangement.spacedBy(-seg * 0.16f), // overlapping, so the caterpillar is one connected body
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = if (portrait) h * 0.33f else h * 0.26f)
                    .offset { IntOffset((crawl.value * w.toPx()).toInt(), 0) }
            ) {
                ui.topSlots.forEachIndexed { index, letter ->
                    val fixed = ui.fixedIndices.contains(index)
                    val state = when {
                        letter == null -> SegmentState.Empty
                        fixed -> SegmentState.Fixed
                        ui.showNext && ui.isAnswerCorrect -> SegmentState.Right
                        ui.showNext -> SegmentState.Wrong
                        else -> SegmentState.Filled
                    }
                    // A wave runs down the body: gentle at rest, bigger while crawling; when the word is right every
                    // segment hops in turn, popping a little as it lands
                    val amp = 2.5f + 4f * moving
                    val hop = if (cel >= 0f) abs(sin(cel * 7f - index * 0.7f)) * maxOf(0f, 1f - cel / 1.5f) else 0f
                    Box(
                        Modifier
                            .graphicsLayer { scaleX = 1f + 0.18f * hop; scaleY = 1f + 0.18f * hop }
                            .offset {
                                val y = if (cel >= 0f) -hop * seg.toPx() * 0.5f else sin(time * 4f - index * 0.9f) * amp * density
                                IntOffset(0, y.toInt())
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { viewModel.onTopLetterClick(index) }
                    ) {
                        CaterpillarSegment(letter, seg, state, index)
                    }
                }
                CaterpillarHead(seg, if (ui.showNext && !ui.isAnswerCorrect) SegmentState.Wrong else SegmentState.Filled)
            }

            // Leaves with the letters to pick from
            Row(
                horizontalArrangement = Arrangement.spacedBy(leaf * 0.3f),
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = if (portrait) h * 0.13f else h * 0.07f)
            ) {
                ui.bottomOptions.forEachIndexed { index, letter ->
                    Box(
                        Modifier
                            .offset { IntOffset(0, (sin(time * 1.6f + index * 1.1f) * 4.dp.toPx()).toInt()) }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                enabled = !ui.showNext
                            ) { viewModel.onBottomLetterClick(letter) }
                    ) {
                        LeafLetter(letter, leaf, colorIndex = letter.firstOrNull()?.code ?: index)
                    }
                }
            }

            GardenCelebration(cel, stars = true)

            // Header: close button, prompt / countdown in the centre, hearts + round progress on the right
            // (upright: close + hearts on one line, the prompt on its own line below)
            @Composable
            fun PromptOrCountdown() {
                if (ui.showNext && !ui.showResult) {
                    PlayCountdownPill(count = ui.countdown, label = stringResource(R.string.next_letter_in))
                } else {
                    PlayPromptPill(text = stringResource(R.string.fill_blank_garden_prompt), onClick = null)
                }
            }
            @Composable
            fun HeartsAndProgress() {
                PlayHearts(lives = lives)
                PlayRoundProgress(done = (ui.round - 1) + if (ui.showNext) 1 else 0, total = ui.totalRounds)
            }
            if (portrait) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Box(Modifier.fillMaxWidth()) {
                        PlayExitButton(onClick = { navController.popBackStack() }, modifier = Modifier.align(Alignment.CenterStart))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.align(Alignment.CenterEnd)
                        ) { HeartsAndProgress() }
                    }
                    PromptOrCountdown()
                }
            } else {
                Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
                    PlayExitButton(onClick = { navController.popBackStack() }, modifier = Modifier.align(Alignment.CenterStart))
                    Box(Modifier.align(Alignment.Center)) { PromptOrCountdown() }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.align(Alignment.CenterEnd)
                    ) { HeartsAndProgress() }
                }
            }
        }

        AnimatedVisibility(
            visible = ui.showResult,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            ActivityCompletePopup(
                stars = when {
                    ui.correctCount.toFloat() / ui.totalRounds >= 0.8f -> 3
                    ui.correctCount.toFloat() / ui.totalRounds >= 0.5f -> 2
                    else -> 1
                },
                score = ui.correctCount,
                total = ui.totalRounds,
                scoreLabel = if (ui.correctCount == ui.totalRounds) "perfect! 🎯" else "first try 🎯",
                feedbackTextRes = ui.feedbackTextRes,
                feedbackSubTextRes = ui.feedbackSubTextRes,
                onNext = { viewModel.restartGame() },
                onClose = { navController.popBackStack() }
            )
        }
    }
}
