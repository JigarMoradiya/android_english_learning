package com.example.myapplication.main.age_group.phonics.l9_digraphs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect

import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.l9_digraphs.view_model.DigraphsPracticeViewModel
import com.example.myapplication.main.common.PhonicsFinishedCard
import com.example.myapplication.main.common.PhonicsPickGame

/** Digraphs practice: a picture (or a sound to hear), the word with a blank slot, and big candy tiles to pick from. Same as iOS. */
@Composable
fun DigraphsPracticePage(
    navController: NavController,
    viewModel: DigraphsPracticeViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState
    val question = viewModel.currentQuestion
    val accent = Color(0xFF7B5CE6)
    val top = Color(0xFFF1EAFE)
    val bottom = Color(0xFFDDD0F8)

    DisposableEffect(Unit) { onDispose { viewModel.stop() } }

    if (uiState.isFinished) {
        PhonicsFinishedCard(
            title = "Digraphs",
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
            title = "Digraphs",
            accent = accent,
            backdropTop = top,
            backdropBottom = bottom,
            index = uiState.currentIndex,
            total = viewModel.totalQuestions,
            score = uiState.score,
            imageName = q.imageName,
            lead = "",
            tail = q.word.drop(2),
            prompt = "Which two letters make the sound?",
            options = q.options,
            correct = q.correctDigraph,
            selected = uiState.selectedAnswer,
            isCorrect = uiState.isCorrect,
            shake = uiState.shakeWrong,
            onPick = { viewModel.onAnswerTap(it) },
            onHear = { viewModel.hearWord(q.word) },
            onBack = { navController.popBackStack() }
        )
    }
}
