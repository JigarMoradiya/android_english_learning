package com.example.myapplication.main.age_group.from_3_to_5.letter_recognition.speed_game

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.main.age_group.from_3_to_5.letter_recognition.speed_game.view_model.LetterSpeedGameViewModel
import com.example.myapplication.main.common.ActivityCompletePopup
import com.example.myapplication.main.common.PlayChoiceButton
import com.example.myapplication.main.common.PlayChoiceState
import com.example.myapplication.main.common.PlayGameFrame
import com.example.myapplication.main.common.PlayTheme
import com.example.myapplication.main.common.VolumeNudge

// "Find the Letter Fast" — a 5-round batch: one question on screen at a time, tap an answer, a
// 3-2-1 countdown before the next one, then a result popup. Only 3 letters ever show at once
// (the target + 2 decoys) — a full alphabet grid buries the right answer in noise for this age group.
//
// It plays out as a running train on the shared playable frame ([PlayGameFrame]): a steam
// locomotive pulls a wagon in, the right letter rides out on a red passenger car, and the train
// runs off with its sound while the countdown to the next letter shows in the header.
@Composable
fun LetterSpeedGamePage(
    navController: NavController,
    viewModel: LetterSpeedGameViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState

    LaunchedEffect(Unit) { viewModel.loadNewBatch() }
    DisposableEffect(Unit) {
        onDispose { viewModel.stopTimer() }
    }

    val answered = uiState.selectedAnswer != null

    Box(modifier = Modifier.fillMaxSize()) {
        PlayGameFrame(
            theme = PlayTheme.TRAIN,
            questionKey = uiState.questionIndex,
            answered = answered,
            isCorrect = uiState.isAnswerCorrect,
            answerText = uiState.targetLetter?.toString(),
            promptText = stringResource(R.string.tap_a_letter_you_hear),
            onPromptClick = { viewModel.replayTargetAudio() }, // audio-first: tap to hear it again
            done = uiState.questionIndex + if (answered) 1 else 0,
            total = uiState.totalQuestions,
            countdown = uiState.countdown,
            lives = uiState.lives,
            onExit = {
                viewModel.stopTimer()
                navController.popBackStack()
            },
            optionCount = uiState.displayOptions.size
        ) { tileW, tileH ->
            uiState.displayOptions.forEach { letter ->
                PlayChoiceButton(
                    text = letter.toString(),
                    width = tileW,
                    height = tileH,
                    state = when {
                        answered && letter == uiState.targetLetter -> PlayChoiceState.Correct
                        answered && !uiState.isAnswerCorrect && letter == uiState.selectedAnswer -> PlayChoiceState.Wrong
                        else -> PlayChoiceState.Normal
                    },
                    enabled = !answered,
                    wood = true,
                    onClick = { viewModel.onTapLetter(letter) }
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
                accent = Color(0xFFE67639),
                accentLight = Color(0xFFF2A070),
                accentDark = Color(0xFF9E4A1C),
                emoji = "⏱️",
                onClose = {
                    viewModel.stopTimer()
                    navController.popBackStack()
                }
            )
        }

        VolumeNudge()
    }
}
