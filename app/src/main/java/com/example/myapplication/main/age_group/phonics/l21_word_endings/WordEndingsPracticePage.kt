package com.example.myapplication.main.age_group.phonics.l21_word_endings

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.l21_word_endings.view_model.WordEndingsPracticeViewModel
import com.example.myapplication.main.common.PhonicsFinishedCard
import com.example.myapplication.main.common.PhonicsPickGame
import com.example.myapplication.main.common.phonicsNoDash

/** Word Endings Practice: the candy pick-the-answer game (word with a blank slot, big answer tiles). Shared look: PhonicsPickGame. Same as iOS. */
@Composable
fun WordEndingsPracticePage(
    navController: NavController,
    viewModel: WordEndingsPracticeViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState
    val question = viewModel.currentQuestion
    val accent = Color(0xFFD99A00)
    val top = Color(0xFFFFF6CC)
    val bottom = Color(0xFFFFE49C)

    if (uiState.isFinished) {
        PhonicsFinishedCard(
            title = "Word Endings Practice",
            score = uiState.score,
            total = viewModel.totalQuestions,
            accent = accent,
            backdropTop = top,
            backdropBottom = bottom,
            onBack = { navController.popBackStack() },
            onRetry = { viewModel.restart() }
        )
    } else if (question != null) {
        val q = question
        PhonicsPickGame(
            title = "Word Endings Practice",
            accent = accent,
            backdropTop = top,
            backdropBottom = bottom,
            index = uiState.currentIndex,
            total = viewModel.totalQuestions,
            score = uiState.score,
            lead = "${q.base} + ${phonicsNoDash(q.suffix)} =",
            tail = "",
            showPicture = false,
            wordSize = 40,
            optionSize = 30,
            prompt = "Choose the correct spelling!",
            options = q.options,
            correct = q.correct,
            selected = uiState.selectedAnswer,
            isCorrect = uiState.isCorrect,
            shake = uiState.shakeWrong,
            onPick = { viewModel.onAnswerTap(it) },
            onHear = {},
            onBack = { navController.popBackStack() }
        )
    }
}
