package com.example.myapplication.main.common

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.example.myapplication.R
import com.example.myapplication.utils.AudioPlayerManager
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * The shared "playable" screen for tap-to-answer games. The whole screen is a themed scene
 * ([PlayTheme]); the game only supplies its question, its answer buttons and its state.
 *
 * For every question the vehicle runs in; a right answer rides on it (a wrong one makes it
 * wiggle); then it runs out and the countdown to the next question shows in the header.
 *
 * @param questionKey changes whenever a new question is loaded
 * @param answerText what rides on the vehicle after a right answer
 * @param lives hearts left (see [rememberPlayLives] for games that do not track them)
 * @param question the question itself, shown on a cream card above the vehicle
 * @param options the answer buttons, laid out in a row at the bottom with the size to use
 */
@Composable
fun PlayGameFrame(
    theme: PlayTheme,
    questionKey: Int,
    answered: Boolean,
    isCorrect: Boolean,
    answerText: String?,
    promptText: String,
    onPromptClick: (() -> Unit)?,
    done: Int,
    total: Int,
    countdown: Int,
    modifier: Modifier = Modifier,
    countdownLabel: String = stringResource(
        when (theme) {
            PlayTheme.TRAIN -> R.string.next_train_in
            PlayTheme.ROCKET -> R.string.next_rocket_in
            PlayTheme.SUBMARINE -> R.string.next_sub_in
            PlayTheme.BUS -> R.string.next_bus_in
            PlayTheme.PARACHUTE -> R.string.next_parachute_in
            PlayTheme.BOAT -> R.string.next_boat_in
        }
    ),
    lives: Int,
    onExit: () -> Unit,
    optionCount: Int,
    vehicleScale: Float = 1f,
    // For games that let the child try again: changes on every wrong tap, so the vehicle wiggles
    // without leaving
    wrongTick: Int = 0,
    question: (@Composable BoxScope.() -> Unit)? = null,
    options: @Composable RowScope.(width: Dp, height: Dp) -> Unit
) {
    val vehicleX = remember { Animatable(-1.3f) }
    val carPop = remember { Animatable(0f) }
    val flight = remember { Animatable(0f) }
    val anchor = remember { AnswerAnchor() }
    val portraitNow = isPortraitNow()
    val shake = remember { Animatable(0f) }

    // A new question: the vehicle runs in from the left and settles in the middle.
    LaunchedEffect(questionKey) {
        carPop.snapTo(0f)
        flight.snapTo(0f)
        anchor.flying = false
        shake.snapTo(0f)
        // After a wrong answer the vehicle never left, so the next question just keeps it where it is
        if (vehicleX.value == 0f) return@LaunchedEffect
        vehicleX.snapTo(-1.3f)
        AudioPlayerManager.stopSoundTrain() // the departure sound must be gone before the next one
        vehicleX.animateTo(0f, tween(1100, easing = FastOutSlowInEasing))
    }
    // An answer: right = it rides on the vehicle; wrong = the vehicle wiggles. Then it leaves early
    // enough that its sound (the train's is ~2.2 s) finishes before the next question starts.
    LaunchedEffect(questionKey, answered) {
        if (!answered) return@LaunchedEffect
        if (isCorrect) {
            if (theme == PlayTheme.TRAIN) {
                // the right tile flies up from the row onto the passenger car, lands with a squash
                delay(60) // lets the tile report where it is
                anchor.flying = true
                // the whistle and chuffs start with the take-off, so the whole 2.2 s sound is over before the next letter
                AudioPlayerManager.playSoundTrainOut()
                flight.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
                launch { carPop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium)) }
                delay(500)
            } else {
                launch { carPop.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMediumLow)) }
                delay(550)
            }
        } else {
            // wrong: it only wiggles, it does not drive off
            shake.animateTo(1f, tween(500))
            return@LaunchedEffect
        }
        when (theme) {
            PlayTheme.TRAIN -> Unit // already started with the take-off above
            PlayTheme.ROCKET -> AudioPlayerManager.playThemeSound("rocket_launch")
            PlayTheme.SUBMARINE -> AudioPlayerManager.playThemeSound("sub_ping")
            PlayTheme.BUS -> AudioPlayerManager.playThemeSound("bus_horn")
            PlayTheme.PARACHUTE -> AudioPlayerManager.playThemeSound("parachute_whoosh")
            PlayTheme.BOAT -> AudioPlayerManager.playThemeSound("boat_horn")
        }
        coroutineScope {
            launch { vehicleX.animateTo(1.4f, tween(1200, easing = FastOutLinearInEasing)) }
        }
    }
    LaunchedEffect(wrongTick) {
        if (wrongTick > 0 && !answered) {
            shake.snapTo(0f)
            shake.animateTo(1f, tween(500))
        }
    }
    DisposableEffect(Unit) {
        onDispose { AudioPlayerManager.stopSoundTrain() }
    }

    Box(modifier = modifier.fillMaxSize()) {
        PlayThemeScene(
            theme = theme,
            xFraction = vehicleX.value,
            cargo = if (answered && isCorrect) answerText else null,
            cargoPop = carPop.value,
            shake = shake.value,
            scale = vehicleScale,
            flight = flight.value,
            flightFrom = anchor.rect
        )

        // The question and answers stay inside the safe area (cutout, navigation bar); the scene behind
        // them still fills the whole screen
        BoxWithConstraints(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            val w = maxWidth
            val h = maxHeight

            val portrait = h > w
            val split = theme.isSplit() && !portrait
            if (question != null) {
                val slotW = if (portrait) w * 0.92f else if (split) w * 0.46f else w * 0.52f
                val centre = if (portrait) 0.5f else if (split) 0.26f else theme.restCenter()
                // A fixed slot; the card inside only takes the width it needs
                Box(
                    modifier = Modifier
                        .offset(x = w * centre - slotW / 2, y = h * (if (portrait) 0.15f else if (split) 0.2f else 0.15f))
                        .width(slotW),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .heightIn(max = h * (if (portrait) 0.24f else if (split) 0.36f else if (theme == PlayTheme.TRAIN) 0.21f else 0.3f))
                            .shadow(8.dp, RoundedCornerShape(20.dp))
                            .background(Color(0xFFFFF8E8), RoundedCornerShape(20.dp))
                            .border(3.dp, Color(0xFFE9B949), RoundedCornerShape(20.dp))
                            .padding(horizontal = 18.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                        content = question
                    )
                }
            }

            val n = optionCount.coerceAtLeast(1)
            // Split screen: the answers sit in the left half under the question
            val rowW = if (portrait) w * 0.94f else if (split) w * 0.5f else w * 0.82f
            // Upright with four or more answers: a 2 x 2 grid of wide, low tiles that all share one text size
            val grid = portrait && n >= 4
            val tileW = if (grid) minOf((rowW - w * 0.04f) / 2f, w * 0.44f)
                else minOf(rowW * 0.96f / (n + 0.2f * (n - 1)), if (portrait) w * 0.3f else w * 0.22f)
            val tileH = if (grid) minOf(h * 0.075f, tileW * 0.42f)
                else if (portrait) minOf(h * 0.12f, tileW * 0.8f) else h * 0.15f
            val choiceSync = remember(portrait) { ChoiceFontSync() }
            val place = Modifier
                .then(if (split) Modifier.align(Alignment.BottomStart).width(w * 0.52f) else Modifier.align(Alignment.BottomCenter))
                .padding(bottom = h * 0.07f)
            if (grid) {
                androidx.compose.foundation.layout.FlowRow(
                    maxItemsInEachRow = 2,
                    horizontalArrangement = Arrangement.spacedBy(w * 0.04f, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(h * 0.022f),
                    modifier = place.width(rowW)
                ) {
                    androidx.compose.runtime.CompositionLocalProvider(LocalAnswerAnchor provides anchor, LocalChoiceFont provides choiceSync) { options(tileW, tileH) }
                }
            } else Row(
                horizontalArrangement = Arrangement.spacedBy(tileW * 0.2f, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
                modifier = place
            ) {
                androidx.compose.runtime.CompositionLocalProvider(LocalAnswerAnchor provides anchor, LocalChoiceFont provides (if (portrait) choiceSync else null)) { options(tileW, tileH) }
            }
        }

        // Header: a small close button, the prompt (or the next-question countdown) in the centre,
        // and hearts + round progress on the right.
        if (isPortraitNow()) {
            // upright: close button and hearts on one line, the prompt (or the countdown) centred on the next
            androidx.compose.foundation.layout.Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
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
                    else PlayPromptPill(text = promptText, onClick = onPromptClick)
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
                else PlayPromptPill(text = promptText, onClick = onPromptClick)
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

/**
 * For games that do not track lives: 3 hearts, one lost per wrong answer, refilled when a new
 * round starts (question 0, not yet answered). Hearts never end a round.
 */
@Composable
fun rememberPlayLives(questionIndex: Int, answered: Boolean, isCorrect: Boolean, max: Int = 3): Int {
    var lives by remember { mutableIntStateOf(max) }
    LaunchedEffect(questionIndex, answered) {
        if (questionIndex == 0 && !answered) lives = max
        else if (answered && !isCorrect) lives = (lives - 1).coerceAtLeast(0)
    }
    return lives
}
