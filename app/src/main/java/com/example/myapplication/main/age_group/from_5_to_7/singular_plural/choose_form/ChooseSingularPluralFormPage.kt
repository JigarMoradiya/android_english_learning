package com.example.myapplication.main.age_group.from_5_to_7.singular_plural.choose_form

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.main.age_group.from_5_to_7.singular_plural.choose_form.view_model.ChooseSingularPluralFormViewModel
import com.example.myapplication.main.common.ActivityCompletePopup
import com.example.myapplication.main.common.PlayChoiceButton
import com.example.myapplication.main.common.PlayChoiceState
import com.example.myapplication.main.common.PlayGameFrame
import com.example.myapplication.main.common.PlayTheme
import com.example.myapplication.main.common.getImageResFromWord
import com.example.myapplication.main.common.rememberPlayLives
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo

// Singular or plural: a 5-round batch on the shared playable frame ([PlayGameFrame]), themed as a
// parachute floating over the countryside. The picture (one, or several) is on a card above the
// balloon, the right word shows on the balloon's banner, and the balloon floats away while the
// countdown shows.
@Composable
fun ChooseSingularPluralFormPage(
    navController: NavController,
    viewModel: ChooseSingularPluralFormViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val answered = uiState.selectedAnswer != null
    // questionIndex counts answered questions here, so the picture and count identify the question
    val lives = rememberPlayLives(uiState.questionIndex, answered, uiState.isAnswerCorrect)

    Box(Modifier.fillMaxSize()) {
        PlayGameFrame(
            theme = PlayTheme.PARACHUTE,
            vehicleScale = 1f,
            questionKey = (uiState.currentImageName + "|" + uiState.currentCount).hashCode(),
            answered = answered,
            isCorrect = uiState.isAnswerCorrect,
            answerText = uiState.correctAnswer,
            promptText = if (uiState.currentCount == 1) stringResource(R.string.what_is_this_called) else stringResource(R.string.what_are_these_called),
            onPromptClick = null,
            done = minOf(uiState.questionIndex, uiState.totalQuestions),
            total = uiState.totalQuestions,
            countdown = uiState.countdown ?: 3,
            lives = lives,
            onExit = { navController.popBackStack() },
            optionCount = uiState.options.size,
            question = {
                val emoji = uiState.currentEmoji
                val imageRes = if (emoji == null) getImageResFromWord(uiState.currentImageName) else null
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(uiState.currentCount) {
                        when {
                            // Tricky-plural words have no image assets yet, so they are shown as emoji
                            emoji != null -> Text(text = emoji, fontSize = 52.sp)
                            imageRes != null && imageRes != 0 -> Image(
                                painter = painterResource(imageRes),
                                contentDescription = uiState.currentImageName,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.height(72.dp).aspectRatio(1f)
                            )
                            else -> Box(
                                Modifier.size(64.dp).background(Color(0xFFF3F0FF), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = uiState.currentImageName.take(1).uppercase(),
                                    style = MaterialTheme.typography.titleLarge.baloo(),
                                    color = PlayPalette.Purple
                                )
                            }
                        }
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
