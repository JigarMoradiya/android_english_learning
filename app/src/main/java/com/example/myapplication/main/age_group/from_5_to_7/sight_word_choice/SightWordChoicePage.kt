package com.example.myapplication.main.age_group.from_5_to_7.sight_word_choice

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.main.age_group.from_5_to_7.sight_word_choice.view_model.SightWordChoiceViewModel
import com.example.myapplication.main.common.ActivityCompletePopup
import com.example.myapplication.main.common.PlayChoiceButton
import com.example.myapplication.main.common.PlayChoiceState
import com.example.myapplication.main.common.PlayGameFrame
import com.example.myapplication.main.common.PlayTheme
import com.example.myapplication.main.common.rememberPlayLives
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo

// Sight words: finish the sentence with the right word. A 5-round batch on the shared playable
// frame ([PlayGameFrame]), themed as a submarine under the sea: the sentence sits on a card above
// the submarine, the right word shows in its window, and the submarine swims off while the
// countdown shows.
@Composable
fun SightWordChoicePage(
    navController: NavController,
    viewModel: SightWordChoiceViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState
    val answered = uiState.selectedAnswer != null
    val lives = rememberPlayLives(uiState.questionIndex, answered, uiState.isAnswerCorrect)

    // At the start of a sentence the word is capitalised, otherwise it stays lower case
    fun shown(word: String) =
        if (uiState.sentencePrefix.isEmpty()) word.replaceFirstChar { it.uppercase() } else word.lowercase()

    Box(modifier = Modifier.fillMaxSize()) {
        PlayGameFrame(
            theme = PlayTheme.SUBMARINE,
            vehicleScale = 0.72f,
            questionKey = uiState.questionIndex,
            answered = answered,
            isCorrect = uiState.isAnswerCorrect,
            answerText = shown(uiState.currentWord.word),
            promptText = stringResource(R.string.pick_the_correct_option),
            onPromptClick = null,
            done = uiState.questionIndex + if (answered) 1 else 0,
            total = uiState.totalQuestions,
            countdown = uiState.countdown,
            lives = lives,
            onExit = { navController.popBackStack() },
            optionCount = uiState.options.size,
            question = {
                // The word the child picked fills the blank: green if right, red if not
                val sentence = buildAnnotatedString {
                    append(uiState.sentencePrefix)
                    append(" ")
                    val picked = uiState.selectedAnswer
                    if (picked == null) {
                        withStyle(SpanStyle(color = PlayPalette.Ink.copy(alpha = 0.35f))) { append("______") }
                    } else {
                        withStyle(SpanStyle(color = if (uiState.isAnswerCorrect) Color(0xFF22A04D) else Color(0xFFD44A3F))) {
                            append(shown(picked))
                        }
                    }
                    append(" ")
                    append(uiState.sentenceSuffix)
                }
                Text(
                    text = sentence,
                    style = MaterialTheme.typography.titleLarge.baloo(),
                    fontSize = 26.sp,
                    color = PlayPalette.Ink,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
            }
        ) { tileW, tileH ->
            uiState.options.forEach { option ->
                PlayChoiceButton(
                    text = shown(option),
                    width = tileW,
                    height = tileH,
                    state = when {
                        answered && option == uiState.currentWord.word -> PlayChoiceState.Correct
                        answered && !uiState.isAnswerCorrect && option == uiState.selectedAnswer -> PlayChoiceState.Wrong
                        else -> PlayChoiceState.Normal
                    },
                    enabled = !answered,
                    onClick = { viewModel.checkAnswer(option) }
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
