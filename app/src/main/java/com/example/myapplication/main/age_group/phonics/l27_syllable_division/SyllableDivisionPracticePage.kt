package com.example.myapplication.main.age_group.phonics.l27_syllable_division

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.l27_syllable_division.view_model.SDPracticeViewModel
import com.example.myapplication.main.common.PhonicsFinishedCard
import com.example.myapplication.main.common.PhonicsPickGame

/** Syllable Division practice: the candy pick game. Same as iOS. */
@Composable
fun SyllableDivisionPracticePage(
    navController: NavController,
    viewModel: SDPracticeViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState
    val question = viewModel.currentQuestion
    val accent = Color(0xFFD99A00)
    val top = Color(0xFFFFF6CC)
    val bottom = Color(0xFFFFE49C)

    DisposableEffect(Unit) { onDispose { viewModel.stop() } }

    if (uiState.isFinished) {
        PhonicsFinishedCard(
            title = "Syllable Division",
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
            title = "Syllable Division",
            accent = accent,
            backdropTop = top,
            backdropBottom = bottom,
            index = uiState.currentIndex,
            total = viewModel.totalQuestions,
            score = uiState.score,
            emoji = q.emoji,
            lead = "${q.word} =",
            tail = "",
            wordSize = 46,
            optionSize = 34,
            prompt = "Where do we chop the word? ✂️",
            options = q.options,
            correct = q.correct,
            selected = uiState.selectedOption,
            isCorrect = uiState.isCorrect,
            shake = uiState.shakeWrong,
            onPick = { viewModel.onOptionTap(it) },
            onHear = { viewModel.hearWord(q.word) },
            onBack = { navController.popBackStack() }
        )
    }
}
