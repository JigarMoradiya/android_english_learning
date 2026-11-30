package com.example.myapplication.main.age_group.phonics.l20_silent_letters

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.l20_silent_letters.view_model.SilentLettersPracticeViewModel
import com.example.myapplication.main.common.PhonicsFinishedCard
import com.example.myapplication.main.common.PhonicsTapLetterGame

/** "Spot the ghost": the word as big candy letter tiles, tap the one you do not hear. Same as iOS. */
@Composable
fun SilentLettersPracticePage(
    navController: NavController,
    viewModel: SilentLettersPracticeViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState
    val question = viewModel.currentQuestion
    val accent = Color(0xFF1FB5B8)
    val top = Color(0xFFDDF6F6)
    val bottom = Color(0xFFBDEBEE)

    DisposableEffect(Unit) { onDispose { viewModel.stop() } }

    if (uiState.isFinished) {
        PhonicsFinishedCard(
            title = "Silent Letters",
            score = uiState.score,
            total = viewModel.totalQuestions,
            accent = accent,
            backdropTop = top,
            backdropBottom = bottom,
            onBack = { navController.popBackStack() },
            onRetry = { viewModel.restart() }
        )
    } else if (question != null) {
        PhonicsTapLetterGame(
            title = "Silent Letters",
            accent = accent,
            backdropTop = top,
            backdropBottom = bottom,
            index = uiState.currentIndex,
            total = viewModel.totalQuestions,
            score = uiState.score,
            word = question.word,
            silentIndex = question.silentIndex,
            selectedIndex = uiState.selectedLetterIndex,
            isCorrect = uiState.isCorrect,
            shakeIndex = uiState.shakeIndex,
            prompt = "Tap the SILENT letter - the one you do not hear!",
            onTap = { viewModel.onLetterTap(it) },
            onHear = { viewModel.hearWord(question.word) },
            onBack = { navController.popBackStack() }
        )
    }
}
