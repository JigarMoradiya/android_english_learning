package com.example.myapplication.main.age_group.from_3_to_5.letter_recognition.speed_game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.data.model.DeviceInfo
import com.example.myapplication.main.age_group.from_3_to_5.letter_recognition.speed_game.view_model.LetterSpeedGameUiState
import com.example.myapplication.main.age_group.from_3_to_5.letter_recognition.speed_game.view_model.LetterSpeedGameViewModel
import com.example.myapplication.main.common.ActivityCompletePopup
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.CountdownBadge
import com.example.myapplication.main.common.PLAY_TRAIN_REST_CENTER
import com.example.myapplication.main.common.PlayHearts
import com.example.myapplication.main.common.PlayTrainScene
import com.example.myapplication.main.common.buttons.KidsLabel
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.ui.theme.PlayButtonLip
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.utils.AudioPlayerManager
import com.example.myapplication.utils.extensions.scaled
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// "Find the Letter Fast" — a 5-round batch, same shape as Article Choice /
// Missing Letter: one question on screen at a time, tap an answer, a 3-2-1
// countdown before the next one, then a result popup. Only 3 letters ever show
// at once (the target + 2 decoys) — a full alphabet grid buries the right
// answer in noise for this age group.
//
// It plays out as a running train: a steam locomotive pulls a wagon in under the
// question card, the right letter rides out on a red passenger car, and the world
// rolls past while the train runs.
@Composable
fun LetterSpeedGamePage(
    navController: NavController,
    viewModel: LetterSpeedGameViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState

    LaunchedEffect(Unit) { viewModel.loadNewBatch() }
    DisposableEffect(Unit) {
        onDispose {
            viewModel.stopTimer()
            AudioPlayerManager.stopSoundTrain()
        }
    }

    // Train state: position in screen widths (-1.3 = off left, 0 = resting, 1.4 = off right),
    // the car's pop-up and the wrong-answer wiggle.
    val trainX = remember { Animatable(-1.3f) }
    val carPop = remember { Animatable(0f) }
    val shake = remember { Animatable(0f) }

    // A new question: the train runs in from the left and slows to a stop under the card.
    LaunchedEffect(uiState.questionIndex) {
        carPop.snapTo(0f)
        shake.snapTo(0f)
        trainX.snapTo(-1.3f)
        AudioPlayerManager.stopSoundTrain() // the departure sound must be gone before the next train
        coroutineScope {
            launch { trainX.animateTo(0f, tween(1100, easing = FastOutSlowInEasing)) }
        }
    }
    // An answer: right = the red car pops up with the letter; wrong = the train wiggles.
    // Either way the train then speeds off to the right. It leaves early enough that its whole
    // sound (about 2.2 s) finishes before the next question starts, 3 s after the tap.
    LaunchedEffect(uiState.selectedAnswer) {
        if (uiState.selectedAnswer == null) return@LaunchedEffect
        if (uiState.isAnswerCorrect) {
            // Pop the car up without waiting for the spring to settle, so the train (and its
            // ~2.2 s sound) leaves early enough to finish before the next question
            launch { carPop.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMediumLow)) }
            delay(550)
        } else {
            shake.animateTo(1f, tween(500))
        }
        AudioPlayerManager.playSoundTrainOut()
        coroutineScope {
            launch { trainX.animateTo(1.4f, tween(1200, easing = FastOutLinearInEasing)) }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        PlayTrainScene(
            xFraction = trainX.value,
            cargo = if (uiState.isAnswerCorrect) uiState.targetLetter else null,
            cargoPop = carPop.value,
            shake = shake.value
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val w = maxWidth
            val h = maxHeight

            OptionsRow(
                uiState = uiState,
                tileWidth = w * 0.2f,
                tileHeight = h * 0.15f,
                onTap = { viewModel.onTapLetter(it) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = h * 0.07f)
            )
        }

        // Header: just a small exit button, the prompt (or the next-word countdown) in the
        // centre, and hearts + round progress on the right; the screen stays the scene.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            ExitButton(
                onClick = {
                    viewModel.stopTimer()
                    navController.popBackStack()
                },
                modifier = Modifier.align(Alignment.CenterStart)
            )
            Box(Modifier.align(Alignment.Center)) {
                if (uiState.selectedAnswer != null) {
                    CountdownPill(count = uiState.countdown)
                } else {
                    QuestionCard(onClick = { viewModel.replayTargetAudio() })
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                PlayHearts(lives = uiState.lives)
                RoundProgress(
                    done = uiState.questionIndex + if (uiState.selectedAnswer != null) 1 else 0,
                    total = uiState.totalQuestions
                )
            }
        }

        if (uiState.showBatchPopup) {
            ActivityCompletePopup(
                stars = when {
                    uiState.lastScore.toFloat() / uiState.totalQuestions >= 0.8f -> 3
                    uiState.lastScore.toFloat() / uiState.totalQuestions >= 0.5f -> 2
                    else -> 1
                },
                score = uiState.lastScore,
                total = uiState.totalQuestions,
                scoreLabel = stringResource(R.string.letters_found),
                feedbackText = stringResource(R.string.great_job),
                onNext = { viewModel.loadNewBatch() },
                nextLabel = stringResource(R.string.play_again),
                onClose = {
                    viewModel.stopTimer()
                    navController.popBackStack()
                }
            )
        }
    }
}

private fun Modifier.candyPill(): Modifier = this
    .shadow(4.dp, RoundedCornerShape(50), ambientColor = PlayPalette.Ink.copy(alpha = 0.2f))
    .background(Color.White, RoundedCornerShape(50))

/** Small round close button; the full back pill and title are hidden while the game runs. */
@Composable
private fun ExitButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(44.dp)
            .candyPill()
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Rounded.Close, contentDescription = null, tint = PlayPalette.Purple, modifier = Modifier.size(24.dp))
    }
}

/** The prompt, in the header centre. Tapping it replays the sound (this game is audio-first). */
@Composable
private fun QuestionCard(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .candyPill()
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(start = 6.dp, end = 18.dp, top = 6.dp, bottom = 6.dp)
    ) {
        Box(
            Modifier.size(32.dp).clip(CircleShape).background(Color(0xFFE67639)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Text(
            text = stringResource(R.string.tap_a_letter_you_hear),
            style = MaterialTheme.typography.titleSmall.scaled().baloo(),
            color = PlayPalette.Ink
        )
    }
}

/** Shown in the same centre slot after an answer: dark text on white, number in a coloured disc. */
@Composable
private fun CountdownPill(count: Int, modifier: Modifier = Modifier) {
    val disc = when (count) {
        3 -> PlayPalette.Green
        2 -> Color(0xFFFF9F1C)
        else -> PlayPalette.Coral
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .candyPill()
            .padding(start = 18.dp, end = 6.dp, top = 6.dp, bottom = 6.dp)
    ) {
        Text(
            text = stringResource(R.string.next_train_in),
            style = MaterialTheme.typography.titleSmall.scaled().baloo(),
            color = PlayPalette.Ink
        )
        Box(Modifier.size(32.dp).clip(CircleShape).background(disc), contentAlignment = Alignment.Center) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleSmall.baloo(),
                color = Color.White
            )
        }
    }
}

/** Five dots for the round: done ones are sun-yellow, the current one has a purple ring. */
@Composable
private fun RoundProgress(done: Int, total: Int, modifier: Modifier = Modifier) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.candyPill().padding(horizontal = 10.dp, vertical = 8.5.dp)
    ) {
        for (i in 0 until total) {
            val filled = i < done
            val current = i == done
            val pop by animateFloatAsState(if (filled) 1f else 0.85f, tween(250), label = "dotPop")
            Box(
                Modifier
                    .size(11.dp)
                    .scale(pop)
                    .clip(CircleShape)
                    .background(
                        when {
                            filled -> PlayPalette.Sun
                            current -> Color.White
                            else -> PlayPalette.Ink.copy(alpha = 0.12f)
                        }
                    )
                    .then(if (current) Modifier.border(2.5.dp, PlayPalette.Purple, CircleShape) else Modifier)
            )
        }
    }
}

@Composable
private fun OptionsRow(
    uiState: LetterSpeedGameUiState,
    tileWidth: Dp,
    tileHeight: Dp,
    onTap: (Char) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(tileWidth * 0.2f),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        uiState.displayOptions.forEach { letter ->
            val hasAnswered = uiState.selectedAnswer != null
            LetterTile(
                letter = letter,
                width = tileWidth,
                height = tileHeight,
                isWrongTap = hasAnswered && !uiState.isAnswerCorrect && letter == uiState.selectedAnswer,
                isRevealCorrect = hasAnswered && letter == uiState.targetLetter,
                enabled = !hasAnswered,
                onTap = { onTap(letter) }
            )
        }
    }
}

@Composable
private fun LetterTile(
    letter: Char,
    width: Dp,
    height: Dp,
    isWrongTap: Boolean,
    isRevealCorrect: Boolean,
    enabled: Boolean,
    onTap: () -> Unit
) {
    // Cream candy button with a gold lip; turns green / coral on reveal
    val faceColor = when {
        isRevealCorrect -> PlayPalette.Green
        isWrongTap -> PlayPalette.Coral
        else -> Color(0xFFFFF6E6)
    }
    val lipColor = when {
        isRevealCorrect -> Color(0xFF22A04D)
        isWrongTap -> Color(0xFFD44A3F)
        else -> Color(0xFFE0B04A)
    }
    val textColor = if (isRevealCorrect || isWrongTap) Color.White else Color(0xFF4A2E12)
    val scale by animateFloatAsState(
        targetValue = if (isRevealCorrect) 1.12f else 1f,
        animationSpec = tween(200),
        label = "tileScale"
    )

    Box(
        modifier = Modifier
            .size(width, height)
            .scale(scale)
            .drawBehind {
                drawRoundRect(lipColor, Offset(0f, PlayButtonLip.toPx()), size, CornerRadius(20.dp.toPx()))
            }
            .clip(RoundedCornerShape(20.dp))
            .background(faceColor)
            .clickable(enabled = enabled, onClick = onTap),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter.toString(),
            style = MaterialTheme.typography.titleLarge.baloo(),
            fontSize = (height.value * 0.62f).sp.scaled(),
            color = textColor
        )
    }
}
