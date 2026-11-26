package com.example.myapplication.main.age_group.from_5_to_7.opposite_words.choose_opposite

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.data.generation.loader.OppositeDifficulty
import com.example.myapplication.main.age_group.from_5_to_7.opposite_words.choose_opposite.view_model.ChooseCorrectOppositeViewModel
import com.example.myapplication.main.common.ActivityCompletePopup
import com.example.myapplication.main.common.PlayChoiceButton
import com.example.myapplication.main.common.PlayChoiceState
import com.example.myapplication.main.common.PlayGameFrame
import com.example.myapplication.main.common.PlayTheme
import com.example.myapplication.main.common.rememberPlayLives
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo

// Opposite words: a 5-round batch on the shared playable frame ([PlayGameFrame]), themed as a
// school bus on a road. The word is on a card above the bus, the right opposite shows on the bus's
// side panel, and the bus drives off while the countdown shows.
@Composable
fun ChooseCorrectOppositePage(
    difficulty: OppositeDifficulty,
    navController: NavController,
    viewModel: ChooseCorrectOppositeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(difficulty) {
        viewModel.loadDifficulty(difficulty)
    }

    val answered = uiState.selectedAnswer != null
    // questionIndex counts answered questions here, so the word itself identifies the question
    val lives = rememberPlayLives(uiState.questionIndex, answered, uiState.isAnswerCorrect)

    Box(modifier = Modifier.fillMaxSize()) {
        PlayGameFrame(
            theme = PlayTheme.BUS,
            vehicleScale = 0.72f,
            questionKey = uiState.currentWord.hashCode(),
            answered = answered,
            isCorrect = uiState.isAnswerCorrect,
            answerText = uiState.correctAnswer,
            promptText = stringResource(R.string.find_the_opposite),
            onPromptClick = null,
            done = minOf(uiState.questionIndex, uiState.totalQuestions),
            total = uiState.totalQuestions,
            countdown = uiState.countdown ?: 3,
            lives = lives,
            onExit = { navController.popBackStack() },
            optionCount = uiState.options.size,
            question = {
                Text(
                    text = uiState.currentWord,
                    style = MaterialTheme.typography.titleLarge.baloo(),
                    fontSize = 44.sp,
                    color = PlayPalette.Ink
                )
            }
        ) { tileW, tileH ->
            uiState.options.forEach { option ->
                PlayChoiceButton(
                    text = option,
                    width = tileW,
                    height = tileH,
                    state = when {
                        answered && option == uiState.correctAnswer -> PlayChoiceState.Correct
                        answered && !uiState.isAnswerCorrect && option == uiState.selectedAnswer -> PlayChoiceState.Wrong
                        else -> PlayChoiceState.Normal
                    },
                    enabled = !answered,
                    onClick = { viewModel.checkAnswer(option) }
                )
            }
        }

        if (uiState.showCompletePopup) {
            ActivityCompletePopup(
                stars = when {
                    uiState.score.toFloat() / uiState.totalQuestions >= 0.8f -> 3
                    uiState.score.toFloat() / uiState.totalQuestions >= 0.5f -> 2
                    else -> 1
                },
                score = uiState.score,
                total = uiState.totalQuestions,
                scoreLabel = if (uiState.score == uiState.totalQuestions) "perfect! 🎯" else "first try 🎯",
                feedbackText = stringResource(R.string.your_result),
                onNext = { viewModel.startNewRound() },
                onClose = { navController.popBackStack() }
            )
        }
    }
}
