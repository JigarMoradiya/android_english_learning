package com.example.myapplication.main.age_group.phonics.l22_prefixes

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.l22_prefixes.view_model.PrefixesPracticeViewModel
import com.example.myapplication.main.common.PhonicsFinishedCard
import com.example.myapplication.main.common.PhonicsPickGame

/** Prefixes: the candy pick-the-answer game (word with a blank slot, big answer tiles). Shared look: PhonicsPickGame. Same as iOS. */
@Composable
fun PrefixesPracticePage(
    navController: NavController,
    viewModel: PrefixesPracticeViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState
    val question = viewModel.currentQuestion
    val accent = Color(0xFFD99A00)
    val top = Color(0xFFFFF6CC)
    val bottom = Color(0xFFFFE49C)

    if (uiState.isFinished) {
        PhonicsFinishedCard(
            title = "Prefixes",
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
            title = "Prefixes",
            accent = accent,
            backdropTop = top,
            backdropBottom = bottom,
            index = uiState.currentIndex,
            total = viewModel.totalQuestions,
            score = uiState.score,
            lead = "${q.prefix} + ${q.base} =",
            tail = "",
            showPicture = false,
            wordSize = 40,
            optionSize = 30,
            prompt = "Pick the word with the right prefix!",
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
