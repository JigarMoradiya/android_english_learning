package com.example.myapplication.main.age_group.phonics.l28_sight_words

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.l28_sight_words.view_model.SWPracticeViewModel
import com.example.myapplication.main.common.PhonicsFinishedCard
import com.example.myapplication.main.common.PhonicsPickGame

/** Sight Words practice: the candy pick game. Same as iOS. */
@Composable
fun StarWordsPracticePage(
    navController: NavController,
    viewModel: SWPracticeViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState
    val question = viewModel.currentQuestion
    val accent = Color(0xFFE85A82)
    val top = Color(0xFFFFE3EA)
    val bottom = Color(0xFFFFC6D4)

    DisposableEffect(Unit) { onDispose { viewModel.stop() } }

    if (uiState.isFinished) {
        PhonicsFinishedCard(
            title = "Sight Words",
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
            title = "Sight Words",
            accent = accent,
            backdropTop = top,
            backdropBottom = bottom,
            index = uiState.currentIndex,
            total = viewModel.totalQuestions,
            score = uiState.score,
            lead = "",
            tail = "",
            wordSize = 44,
            optionSize = 30,
            prompt = "Find the real star word! Only one is spelled right!",
            options = q.options,
            correct = q.correct,
            selected = uiState.selectedOption,
            isCorrect = uiState.isCorrect,
            shake = uiState.shakeWrong,
            onPick = { viewModel.onOptionTap(it) },
            onHear = { viewModel.hearWord(q.correct) },
            onBack = { navController.popBackStack() }
        )
    }
}
