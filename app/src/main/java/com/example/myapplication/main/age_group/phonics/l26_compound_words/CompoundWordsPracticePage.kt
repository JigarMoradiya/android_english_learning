package com.example.myapplication.main.age_group.phonics.l26_compound_words

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.l26_compound_words.view_model.CWPracticeViewModel
import com.example.myapplication.main.common.PhonicsFinishedCard
import com.example.myapplication.main.common.PhonicsPickGame

/** Compound Words practice: the candy pick game. Same as iOS. */
@Composable
fun CompoundWordsPracticePage(
    navController: NavController,
    viewModel: CWPracticeViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState
    val question = viewModel.currentQuestion
    val accent = Color(0xFFD99A00)
    val top = Color(0xFFFFF6CC)
    val bottom = Color(0xFFFFE49C)

    DisposableEffect(Unit) { onDispose { viewModel.stop() } }

    if (uiState.isFinished) {
        PhonicsFinishedCard(
            title = "Compound Words",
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
            title = "Compound Words",
            accent = accent,
            backdropTop = top,
            backdropBottom = bottom,
            index = uiState.currentIndex,
            total = viewModel.totalQuestions,
            score = uiState.score,
            emoji = q.emoji,
            lead = "${q.part1} +",
            tail = "",
            wordSize = 52,
            optionSize = 36,
            prompt = "Pick the missing part!",
            options = q.options,
            correct = q.correctPart2,
            selected = uiState.selectedOption,
            isCorrect = uiState.isCorrect,
            shake = uiState.shakeWrong,
            onPick = { viewModel.onOptionTap(it) },
            onHear = { viewModel.hearWord(q.answer) },
            onBack = { navController.popBackStack() }
        )
    }
}
