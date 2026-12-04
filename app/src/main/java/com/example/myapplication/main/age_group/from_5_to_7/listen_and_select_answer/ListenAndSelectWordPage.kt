package com.example.myapplication.main.age_group.from_5_to_7.listen_and_select_answer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.main.age_group.from_5_to_7.listen_and_select_answer.view_model.ListenAndSelectWordViewModel
import com.example.myapplication.main.common.ActivityCompletePopup
import com.example.myapplication.main.common.PlayChoiceButton
import com.example.myapplication.main.common.PlayChoiceState
import com.example.myapplication.main.common.PlayGameFrame
import com.example.myapplication.main.common.PlayTheme
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo

// Listen and pick the word: a 5-round batch on the shared playable frame ([PlayGameFrame]), themed
// as a sailboat on the sea. It is audio-first, so the prompt in the header replays the sound. A
// wrong tap makes the boat rock and costs a heart, and the child tries again; the right word
// appears on the sail and the boat sails off while the countdown shows.
@Composable
fun ListenAndSelectWordPage(
    navController: NavController,
    viewModel: ListenAndSelectWordViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState

    // Count wrong taps (the child may retry), and keep hearts for the round
    var wrongTick by remember { mutableIntStateOf(0) }
    var lives by remember { mutableIntStateOf(3) }
    LaunchedEffect(uiState.showError, uiState.selectedAnswer) {
        if (uiState.showError && uiState.selectedAnswer != null) {
            wrongTick++
            lives = (lives - 1).coerceAtLeast(0)
        }
    }
    LaunchedEffect(uiState.showBatchPopup) {
        if (!uiState.showBatchPopup) lives = 3
    }

    fun shown(word: String) = word.replaceFirstChar { it.uppercase() }

    Box(modifier = Modifier.fillMaxSize()) {
        PlayGameFrame(
            theme = PlayTheme.BOAT,
            vehicleScale = 0.8f,
            questionKey = uiState.questionIndex,
            answered = uiState.showSuccess,
            isCorrect = uiState.showSuccess,
            answerText = shown(uiState.currentWord),
            promptText = stringResource(R.string.listen_tap_the_word_),
            onPromptClick = { viewModel.speakWord() },
            done = uiState.questionIndex + if (uiState.showSuccess) 1 else 0,
            total = uiState.totalQuestions,
            countdown = uiState.countdown,
            lives = lives,
            onExit = { navController.popBackStack() },
            optionCount = uiState.optionsWord.size,
            wrongTick = wrongTick,
            question = if (uiState.isHomophone) {
                {
                    Text(
                        text = stringResource(R.string.homophone_hint),
                        style = MaterialTheme.typography.titleLarge.baloo(),
                        fontSize = 18.sp,
                        color = PlayPalette.Ink,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.widthIn(max = 520.dp)
                    )
                }
            } else null
        ) { tileW, tileH ->
            uiState.optionsWord.forEach { word ->
                PlayChoiceButton(
                    text = shown(word),
                    width = tileW,
                    height = tileH,
                    state = when {
                        uiState.selectedAnswer == word && uiState.showSuccess -> PlayChoiceState.Correct
                        uiState.selectedAnswer == word && uiState.showError -> PlayChoiceState.Wrong
                        else -> PlayChoiceState.Normal
                    },
                    enabled = !uiState.showSuccess,
                    onClick = { viewModel.checkCorrectOrWrong(word) }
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
                scoreLabel = uiState.scoreLabel,
                feedbackTextRes = uiState.feedbackBatchTextRes,
                feedbackSubTextRes = uiState.feedbackBatchSubTextRes,
                onNext = { viewModel.loadNewBatch() },
                onClose = { navController.popBackStack() }
            )
        }
    }
}
