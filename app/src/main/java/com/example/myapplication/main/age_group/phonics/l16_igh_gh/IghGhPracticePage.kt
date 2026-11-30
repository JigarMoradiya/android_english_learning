package com.example.myapplication.main.age_group.phonics.l16_igh_gh

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.l16_igh_gh.view_model.IghGhPracticeViewModel
import com.example.myapplication.main.common.PhonicsFinishedCard
import com.example.myapplication.main.common.PhonicsPickGame
import com.example.myapplication.main.common.phonicsSplit

/** igh & gh Practice: the candy pick-the-answer game (word with a blank slot, big answer tiles). Shared look: PhonicsPickGame. Same as iOS. */
@Composable
fun IghGhPracticePage(
    navController: NavController,
    viewModel: IghGhPracticeViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState
    val question = viewModel.currentQuestion
    val accent = Color(0xFFFF8A3D)
    val top = Color(0xFFFFF1DE)
    val bottom = Color(0xFFFFD9B0)

    if (uiState.isFinished) {
        PhonicsFinishedCard(
            title = "igh & gh Practice",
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
            title = "igh & gh Practice",
            accent = accent,
            backdropTop = top,
            backdropBottom = bottom,
            index = uiState.currentIndex,
            total = viewModel.totalQuestions,
            score = uiState.score,
            lead = phonicsSplit(q.word, q.answer).first,
            tail = phonicsSplit(q.word, q.answer).second,
            showPicture = true,
            wordSize = 62,
            optionSize = 40,
            prompt = "Which letters complete the word?",
            options = q.options,
            correct = q.answer,
            selected = uiState.selectedAnswer,
            isCorrect = uiState.isCorrect,
            shake = uiState.shakeWrong,
            onPick = { viewModel.onAnswerTap(it) },
            onHear = { viewModel.hearWord(q.word) },
            onBack = { navController.popBackStack() }
        )
    }
}
