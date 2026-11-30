package com.example.myapplication.main.age_group.phonics.l8_ending_blends

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect

import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.l8_ending_blends.view_model.EndingBlendsPracticeViewModel
import com.example.myapplication.main.common.PhonicsFinishedCard
import com.example.myapplication.main.common.PhonicsPickGame

/** Ending Blends practice: a picture (or a sound to hear), the word with a blank slot, and big candy tiles to pick from. Same as iOS. */
@Composable
fun EndingBlendsPracticePage(
    navController: NavController,
    viewModel: EndingBlendsPracticeViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState
    val question = viewModel.currentQuestion
    val accent = Color(0xFF7B5CE6)
    val top = Color(0xFFF1EAFE)
    val bottom = Color(0xFFDDD0F8)

    DisposableEffect(Unit) { onDispose { viewModel.stop() } }

    if (uiState.isFinished) {
        PhonicsFinishedCard(
            title = "Ending Blends",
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
            title = "Ending Blends",
            accent = accent,
            backdropTop = top,
            backdropBottom = bottom,
            index = uiState.currentIndex,
            total = viewModel.totalQuestions,
            score = uiState.score,
            imageName = q.imageName,
            lead = q.word.dropLast(q.blendLength),
            tail = "",
            prompt = "Which two letters END this word?",
            options = q.options,
            correct = q.correctBlend,
            selected = uiState.selectedAnswer,
            isCorrect = uiState.isCorrect,
            shake = uiState.shakeWrong,
            onPick = { viewModel.onAnswerTap(it) },
            onHear = { viewModel.hearWord(q.word) },
            onBack = { navController.popBackStack() }
        )
    }
}
