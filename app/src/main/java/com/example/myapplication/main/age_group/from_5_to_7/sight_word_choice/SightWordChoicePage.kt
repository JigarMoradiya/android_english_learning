package com.example.myapplication.main.age_group.from_5_to_7.sight_word_choice

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.main.age_group.from_5_to_7.sight_word_choice.view_model.SightWordChoiceViewModel
import com.example.myapplication.main.common.ActivityCompletePopup
import com.example.myapplication.main.common.PlayFishFrame
import com.example.myapplication.main.common.rememberPlayLives

// Sight words: finish the sentence with the right word. "Catch the word" - a 5-round batch on the
// shared fish frame ([PlayFishFrame]): the sentence sits on a banner with one gap, the answer words
// swim across the sea as fish, and the right fish swims up into the gap.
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
        PlayFishFrame(
            questionKey = uiState.questionIndex,
            answered = answered,
            selected = uiState.selectedAnswer,
            options = uiState.options,
            correct = uiState.currentWord.word,
            display = ::shown,
            sentencePrefix = uiState.sentencePrefix,
            sentenceSuffix = uiState.sentenceSuffix,
            promptText = stringResource(R.string.catch_the_word),
            countdown = uiState.countdown,
            countdownLabel = stringResource(R.string.next_catch_in),
            done = uiState.questionIndex + if (answered) 1 else 0,
            total = uiState.totalQuestions,
            lives = lives,
            onPick = { viewModel.checkAnswer(it) },
            onExit = { navController.popBackStack() }
        )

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
