package com.example.myapplication.main.age_group.from_5_to_7.article_choice

import com.example.myapplication.main.common.isPortraitNow
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.main.age_group.from_5_to_7.article_choice.view_model.ArticleChoiceViewModel
import com.example.myapplication.main.common.ActivityCompletePopup
import com.example.myapplication.main.common.PlayChoiceButton
import com.example.myapplication.main.common.PlayChoiceState
import com.example.myapplication.main.common.PlayGameFrame
import com.example.myapplication.main.common.PlayTheme
import com.example.myapplication.main.common.getImageResFromWord
import com.example.myapplication.main.common.rememberPlayLives
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo

// "a or an?" — a 5-round batch on the shared playable frame ([PlayGameFrame]), themed as a rocket
// flying through space: the picture and the sentence sit on a card above the rocket, the right
// article lights up on the rocket's window, and the rocket zooms off while the countdown shows.
@Composable
fun ArticleChoicePage(
    navController: NavController,
    viewModel: ArticleChoiceViewModel = hiltViewModel()
) {
    val state = viewModel.uiState
    val answered = state.selectedAnswer != null
    val correctArticle = viewModel.articleFor()
    val lives = rememberPlayLives(state.questionIndex, answered, state.isAnswerCorrect)

    Box(modifier = Modifier.fillMaxSize()) {
        PlayGameFrame(
            theme = PlayTheme.ROCKET,
            vehicleScale = 0.72f,
            questionKey = state.questionIndex,
            answered = answered,
            isCorrect = state.isAnswerCorrect,
            answerText = correctArticle,
            promptText = stringResource(R.string.pick_the_correct_option),
            onPromptClick = null,
            done = state.questionIndex + if (answered) 1 else 0,
            total = state.totalQuestions,
            countdown = state.countdown,
            lives = lives,
            onExit = { navController.popBackStack() },
            optionCount = 2,
            question = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val portrait = isPortraitNow()
                    // Upright: the picture sits ABOVE the sentence, and the sentence stays on ONE line (its size follows the word length)
                    val availDp = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp * 0.92f - 36f
                    val lineFont = if (portrait) minOf(36f, availDp / ((state.currentWord.length + 5) * 0.62f)) else 36f
                    val picture: @Composable () -> Unit = {
                        state.currentImageName?.let { rawName ->
                            getImageResFromWord(rawName.replace(" ", ""))?.let { res ->
                                Image(
                                    painter = painterResource(id = res),
                                    contentDescription = null,
                                    modifier = Modifier.height(if (portrait) 92.dp else 66.dp)
                                )
                            }
                        }
                    }
                    val sentence: @Composable () -> Unit = {
                        // The article the child picked fills the blank: green if right, red if not
                        Text(
                            text = state.selectedAnswer?.lowercase() ?: "___",
                            style = MaterialTheme.typography.titleLarge.baloo(),
                            fontSize = lineFont.sp,
                            maxLines = 1, softWrap = false,
                            color = when {
                                state.selectedAnswer == null -> PlayPalette.Ink.copy(alpha = 0.35f)
                                state.isAnswerCorrect -> Color(0xFF22A04D)
                                else -> Color(0xFFD44A3F)
                            }
                        )
                        Text(
                            text = state.currentWord.lowercase(),
                            style = MaterialTheme.typography.titleLarge.baloo(),
                            fontSize = lineFont.sp,
                            maxLines = 1, softWrap = false,
                            color = PlayPalette.Ink
                        )
                    }
                    if (portrait) {
                        picture()
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) { sentence() }
                    } else Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) { picture(); sentence() }
                    if (answered && state.answerExplanation != null) {
                        Text(
                            text = state.answerExplanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (state.isAnswerCorrect) Color(0xFF22A04D) else Color(0xFFB3261E),
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            modifier = Modifier.widthIn(max = 420.dp)
                        )
                    }
                }
            }
        ) { tileW, tileH ->
            listOf("a", "an").forEach { choice ->
                PlayChoiceButton(
                    text = choice,
                    width = tileW,
                    height = tileH,
                    state = when {
                        answered && choice == correctArticle -> PlayChoiceState.Correct
                        answered && !state.isAnswerCorrect && choice == state.selectedAnswer -> PlayChoiceState.Wrong
                        else -> PlayChoiceState.Normal
                    },
                    enabled = !answered,
                    onClick = { viewModel.checkAnswer(choice) }
                )
            }
        }

        if (state.showBatchPopup) {
            ActivityCompletePopup(
                stars = when {
                    state.lastScore.toFloat() / state.totalQuestions >= 0.8f -> 3
                    state.lastScore.toFloat() / state.totalQuestions >= 0.5f -> 2
                    else -> 1
                },
                score = state.lastScore,
                total = state.totalQuestions,
                scoreLabel = state.scoreLabel,
                feedbackTextRes = state.feedbackBatchTextRes,
                feedbackSubTextRes = state.feedbackBatchSubTextRes,
                onNext = { viewModel.loadNewBatch() },
                onClose = { navController.popBackStack() }
            )
        }
    }
}
