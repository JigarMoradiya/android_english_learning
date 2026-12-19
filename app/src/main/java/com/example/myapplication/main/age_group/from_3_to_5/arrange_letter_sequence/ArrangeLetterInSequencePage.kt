package com.example.myapplication.main.age_group.from_3_to_5.arrange_letter_sequence

import com.example.myapplication.utils.AudioPlayerManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.main.age_group.from_3_to_5.alphabet_tracing.view_model.LetterMode
import com.example.myapplication.main.age_group.from_3_to_5.arrange_letter_sequence.view_model.ArrangeLetterInSequenceViewModel
import com.example.myapplication.main.common.ActivityCompletePopup
import com.example.myapplication.main.common.FrogMood
import com.example.myapplication.main.common.LilyPad
import com.example.myapplication.main.common.PadState
import com.example.myapplication.main.common.PartyConfetti
import com.example.myapplication.main.common.PlayCountdownPill
import com.example.myapplication.main.common.PlayExitButton
import com.example.myapplication.main.common.PlayHearts
import com.example.myapplication.main.common.POND_WATER_TOP
import com.example.myapplication.main.common.POND_WATER_TOP_PORTRAIT
import com.example.myapplication.main.common.PlayPondBackdrop
import com.example.myapplication.main.common.PondMound
import com.example.myapplication.main.common.PlayPromptPill
import com.example.myapplication.main.common.PlayRoundProgress
import com.example.myapplication.main.common.PondFrog
import com.example.myapplication.main.common.PondSplash
import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.main.common.rememberSceneTime
import kotlin.math.floor
import kotlin.math.sin

// Arrange in Sequence (3-5) at a frog pond: the empty ripples are a path across the pond. Tap the
// lily pads at the bottom to put the letters in order. When the order is right the frog hops pad to
// pad across the pond to the far bank (and the next frog starts on the near bank). A wrong order
// makes the frog look worried and costs a heart; hearts never end the game.
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ArrangeLetterInSequencePage(
    navController: NavController,
    mode: LetterMode,
    viewModel: ArrangeLetterInSequenceViewModel = hiltViewModel()
) {
    LaunchedEffect(Unit) {
        viewModel.setMode(mode)
    }

    val ui = viewModel.uiState
    val time by rememberSceneTime()

    // 0 = on the near (left) bank, k = on pad k, n + 1 = on the far (right) bank
    val hop = remember { Animatable(0f) }
    val splash = remember { Animatable(0f) }
    val n = ui.topSlots.size
    LaunchedEffect(ui.round, n) { hop.snapTo(0f) }
    LaunchedEffect(ui.showSuccess, ui.round) {
        if (ui.showSuccess && n > 0) {
            AudioPlayerManager.playThemeSound("pond_ribbit")
            hop.animateTo((n + 1).toFloat(), tween((n + 1) * 420, easing = LinearEasing))
        }
    }
    LaunchedEffect(ui.showError) {
        if (ui.showError) {
            AudioPlayerManager.playThemeSound("pond_splash")
            splash.snapTo(0f)
            splash.animateTo(1f, tween(700))
        }
    }

    var lives by remember { mutableIntStateOf(3) }
    LaunchedEffect(ui.showError) {
        if (ui.showError) lives = (lives - 1).coerceAtLeast(0)
    }
    LaunchedEffect(ui.showResult) {
        if (!ui.showResult && ui.round == 1) lives = 3
    }

    Box(Modifier.fillMaxSize()) {
        PlayPondBackdrop(waterTop = if (isPortraitNow()) POND_WATER_TOP_PORTRAIT else POND_WATER_TOP)

        // Content stays inside the safe area; only the backdrop fills the whole screen
        BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            val h = maxHeight
            val w = maxWidth
            val portrait = isPortraitNow()
            val count = n.coerceAtLeast(1)
            // Upright: the path is a zig-zag down the pond (bank at the top, far bank at the bottom) and the
            // letters to pick wrap into rows of three at the bottom. Landscape keeps the original left-to-right path.
            // The tray keeps its starting slots as letters are picked (optionOrder, not bottomOptions), so nothing in
            // the scene ever resizes or moves while a round is played.
            val headerH = 118.dp
            val optPad = if (portrait) minOf(w * 0.27f, h * 0.15f) else minOf(h * 0.2f, w * 0.1f)
            val optRows = if (portrait) ((ui.optionOrder.size + 2) / 3).coerceAtLeast(1) else 1
            val optGap = optPad * 0.2f
            val optBottom = if (portrait) h * 0.03f else h * 0.07f
            val optZone = optPad * 0.8f * optRows + optGap * (optRows - 1) + optBottom
            // Upright the whole path (and the frog's bank) has to sit inside the water, which starts at POND_WATER_TOP_PORTRAIT
            // of the full screen height (the content is inside the safe area, so take its insets off).
            val safe = WindowInsets.safeDrawing.asPaddingValues()
            val topInset = safe.calculateTopPadding()
            val fullH = h + topInset + safe.calculateBottomPadding()
            val waterY = fullH * POND_WATER_TOP_PORTRAIT - topInset
            val pathTop = if (portrait) maxOf(headerH + 20.dp, waterY + w * 0.27f * 0.95f * 0.55f) else headerH + 60.dp
            val pathBottom = h - optZone - 18.dp
            val stepY = (pathBottom - pathTop) / (count + 1)
            val pad = if (portrait) minOf(w * 0.27f, stepY * 2.1f) else minOf(h * 0.22f, w * 0.78f / (count + 0.1f * count))
            val stepX = (w * 0.66f - pad) / (count - 1).coerceAtLeast(1)
            val startX = w * 0.17f
            val rowY = h * 0.46f

            // left edge / top edge of the pad, i = 0..n-1
            fun padX(i: Int) = if (portrait) (if (i % 2 == 0) w * 0.30f else w * 0.70f) - pad / 2 else startX + stepX * i
            fun padY(i: Int) = if (portrait) pathTop + stepY * (i + 1) - pad * 0.4f else rowY
            fun padCenter(i: Int): Pair<androidx.compose.ui.unit.Dp, androidx.compose.ui.unit.Dp> =
                Pair(padX(i) + pad / 2, padY(i) + pad * 0.4f)

            // Frog position: bank -> pads -> bank, hopping in an arc between each
            val frogSize = pad * 0.95f
            val p = hop.value
            val seg = floor(p).toInt().coerceIn(0, n)
            val t = p - seg
            fun spot(k: Int): Pair<androidx.compose.ui.unit.Dp, androidx.compose.ui.unit.Dp> = when {
                k <= 0 -> if (portrait) Pair(w * 0.5f, pathTop) else Pair(w * 0.07f + pad * 0.1f, h * 0.6f)
                k > n -> if (portrait) Pair(w * 0.5f, pathTop + stepY * (n + 1)) else Pair(w * 0.93f - pad * 0.7f, h * 0.6f)
                else -> padCenter(k - 1)
            }
            val from = spot(seg)
            val to = spot((seg + 1).coerceAtMost(n + 1))
            val arc = if (t > 0f && t < 1f) pad * (sin(t * Math.PI.toFloat()) * 0.9f) else 0.dp
            val fx = from.first + (to.first - from.first) * t
            val fy = from.second + (to.second - from.second) * t - arc
            val idleBob = if (t == 0f) (sin(time * 2.4f) * 2f).dp else 0.dp

            // Upright: a small grassy bank for the frog at each end of the path
            if (portrait) {
                val bankW = frogSize * 1.7f
                for (k in listOf(0, n + 1)) {
                    val c = spot(k)
                    Box(Modifier.offset(x = c.first - bankW / 2, y = c.second - bankW * 0.34f * 0.35f)) { PondMound(bankW) }
                }
            }

            // Pads for the slots, forming the path across the pond
            ui.topSlots.forEachIndexed { index, letter ->
                val state = when {
                    letter == null -> PadState.Empty
                    ui.showSuccess -> PadState.Right
                    ui.showError -> PadState.Wrong
                    else -> PadState.Filled
                }
                Box(
                    Modifier
                        .offset(x = padX(index), y = padY(index) + (sin(time * 1.5f + index) * 3f).dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { viewModel.onTopLetterClick(index) }
                ) {
                    LilyPad(letter, pad, state, colorIndex = index)
                }
            }

            // The frog
            Box(Modifier.offset(x = fx - frogSize / 2, y = fy - frogSize * 0.8f + idleBob)) {
                PondFrog(frogSize, if (ui.showError) FrogMood.Worried else if (t > 0f) FrogMood.Jumping else FrogMood.Happy)
            }
            // Splash where the wrong path would have started
            Box(Modifier.offset(x = padX(0) - pad * 0.2f, y = padY(0) - pad * 0.1f)) {
                PondSplash(splash.value, pad * 1.4f)
            }

            // Lily pads with the letters to pick from, floating in the foreground
            @Composable
            fun OptionPads() {
                ui.optionOrder.forEachIndexed { index, letter ->
                    if (!ui.bottomOptions.contains(letter)) {
                        // This letter is on the path: keep its slot in the tray empty so the others stay put
                        Spacer(Modifier.size(optPad, optPad * 0.8f))
                        return@forEachIndexed
                    }
                    Box(
                        Modifier
                            .offset(y = (sin(time * 1.7f + index * 1.2f) * 4f).dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                enabled = !ui.showNext
                            ) { viewModel.onBottomLetterClick(letter) }
                    ) {
                        LilyPad(letter, optPad, PadState.Filled, colorIndex = letter.firstOrNull()?.code ?: index)
                    }
                }
            }
            if (portrait) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(optGap, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(optGap),
                    maxItemsInEachRow = 3,
                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(bottom = optBottom)
                ) { OptionPads() }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(optPad * 0.2f),
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = h * 0.07f)
                ) { OptionPads() }
            }

            // Header: close button, prompt / countdown in the centre, hearts + round progress on the right
            // (upright: close + hearts on one line, the prompt on its own line below)
            @Composable
            fun PromptOrCountdown() {
                if (ui.showNext && !ui.showResult) {
                    PlayCountdownPill(count = ui.countdown, label = stringResource(R.string.next_letter_in))
                } else {
                    PlayPromptPill(text = stringResource(R.string.arrange_frog_prompt), onClick = null)
                }
            }
            @Composable
            fun HeartsAndProgress() {
                PlayHearts(lives = lives)
                PlayRoundProgress(done = (ui.round - 1) + if (ui.showSuccess) 1 else 0, total = ui.totalRounds)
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

        PartyConfetti(play = ui.showSuccess)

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
