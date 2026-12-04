package com.example.myapplication.main.age_group.from_5_to_7.singular_plural.spot_wrong

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.main.age_group.from_5_to_7.singular_plural.spot_wrong.view_model.SpotWrongPluralViewModel
import com.example.myapplication.main.common.ActivityCompletePopup
import com.example.myapplication.main.common.PlayChoiceButton
import com.example.myapplication.main.common.PlayChoiceState
import com.example.myapplication.main.common.PlayGameFrame
import com.example.myapplication.main.common.PlayTheme
import com.example.myapplication.main.common.rememberPlayLives
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo

// Spot the wrong plural: one of four plurals is fake. A 5-round batch on the shared playable frame
// ([PlayGameFrame]), themed as a submarine under the sea: the instruction is on a card above the
// submarine, the fake word shows in its window, and the submarine swims off during the countdown.
@Composable
fun SpotWrongPluralPage(
    navController: NavController,
    viewModel: SpotWrongPluralViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val answered = uiState.selectedAnswer != null
    // questionIndex counts answered questions here, so the options identify the question
    val lives = rememberPlayLives(uiState.questionIndex, answered, uiState.isAnswerCorrect)

    Box(Modifier.fillMaxSize()) {
        PlayGameFrame(
            theme = PlayTheme.SUBMARINE,
            vehicleScale = 0.72f,
            questionKey = uiState.options.joinToString("|").hashCode(),
            answered = answered,
            isCorrect = uiState.isAnswerCorrect,
            answerText = uiState.wrongOption,
            promptText = stringResource(R.string.spot_wrong_plural_),
            onPromptClick = null,
            done = minOf(uiState.questionIndex, uiState.totalQuestions),
            total = uiState.totalQuestions,
            countdown = uiState.countdown ?: 3,
            lives = lives,
            onExit = { navController.popBackStack() },
            optionCount = uiState.options.size,
            question = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.spot_wrong_plural_prompt),
                        style = MaterialTheme.typography.titleLarge.baloo(),
                        fontSize = 20.sp,
                        color = PlayPalette.Ink,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.widthIn(max = 560.dp)
                    )
                    if (answered && uiState.ruleHint.isNotEmpty()) {
                        Text(
                            text = uiState.ruleHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (uiState.isAnswerCorrect) Color(0xFF22A04D) else Color(0xFFB3261E),
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            modifier = Modifier.widthIn(max = 520.dp)
                        )
                    }
                }
            }
        ) { tileW, tileH ->
            uiState.options.forEach { option ->
                PlayChoiceButton(
                    text = option,
                    width = tileW,
                    height = tileH,
                    state = when {
                        answered && option == uiState.wrongOption -> PlayChoiceState.Correct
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
