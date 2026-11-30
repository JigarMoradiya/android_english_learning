package com.example.myapplication.main.age_group.phonics.l3_blending

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.l3_blending.view_model.BlendingPracticeViewModel
import com.example.myapplication.main.common.PhonicsFinishedCard
import com.example.myapplication.main.common.PhonicsPickGame

/** 2-Sound Blending practice: a picture (or a sound to hear), the word with a blank slot, and big candy tiles to pick from. Same as iOS. */
@Composable
fun BlendingPracticePage(
    navController: NavController,
    viewModel: BlendingPracticeViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState
    val question = viewModel.currentQuestion
    val accent = Color(0xFF2FA3E6)
    val top = Color(0xFFE3F3FF)
    val bottom = Color(0xFFBFE3FA)

    DisposableEffect(Unit) { onDispose { viewModel.stop() } }

    LaunchedEffect(uiState.currentIndex, uiState.isFinished) { if (!uiState.isFinished) viewModel.playCurrent() }

    if (uiState.isFinished) {
        PhonicsFinishedCard(
            title = "2-Sound Blending",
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
            title = "2-Sound Blending",
            accent = accent,
            backdropTop = top,
            backdropBottom = bottom,
            index = uiState.currentIndex,
            total = viewModel.totalQuestions,
            score = uiState.score,
            imageName = null,
            lead = q.prefix,
            tail = q.suffix,
            prompt = "Listen, then pick the missing letter",
            options = q.options,
            correct = q.correct,
            selected = uiState.selectedAnswer,
            isCorrect = uiState.isCorrect,
            shake = uiState.shakeWrong,
            onPick = { viewModel.onAnswerTap(it) },
            onHear = { viewModel.playCurrent() },
            onBack = { navController.popBackStack() }
        )
    }
}
