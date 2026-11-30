package com.example.myapplication.main.age_group.phonics.l15_r_controlled

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.l15_r_controlled.view_model.RControlledPracticeViewModel
import com.example.myapplication.main.common.PhonicsFinishedCard
import com.example.myapplication.main.common.PhonicsPickGame
import com.example.myapplication.main.common.phonicsSplit

/** R-Controlled Practice: the candy pick-the-answer game (word with a blank slot, big answer tiles). Shared look: PhonicsPickGame. Same as iOS. */
@Composable
fun RControlledPracticePage(
    navController: NavController,
    viewModel: RControlledPracticeViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState
    val question = viewModel.currentQuestion
    val accent = Color(0xFFFF8A3D)
    val top = Color(0xFFFFF1DE)
    val bottom = Color(0xFFFFD9B0)

    DisposableEffect(Unit) { onDispose { viewModel.stop() } }

    if (uiState.isFinished) {
        PhonicsFinishedCard(
            title = "R-Controlled Practice",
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
            title = "R-Controlled Practice",
            accent = accent,
            backdropTop = top,
            backdropBottom = bottom,
            index = uiState.currentIndex,
            total = viewModel.totalQuestions,
            score = uiState.score,
            lead = phonicsSplit(q.word, q.rTeam).first,
            tail = phonicsSplit(q.word, q.rTeam).second,
            showPicture = true,
            wordSize = 62,
            optionSize = 44,
            prompt = "Which r-team fills the blank?",
            options = q.options,
            correct = q.rTeam,
            selected = uiState.selectedAnswer,
            isCorrect = uiState.isCorrect,
            shake = uiState.shakeWrong,
            onPick = { viewModel.onAnswerTap(it) },
            onHear = { viewModel.hearWord(q.word) },
            onBack = { navController.popBackStack() }
        )
    }
}
