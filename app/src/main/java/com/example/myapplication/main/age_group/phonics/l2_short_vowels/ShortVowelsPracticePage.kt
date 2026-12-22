package com.example.myapplication.main.age_group.phonics.l2_short_vowels

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect

import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.l2_short_vowels.view_model.ShortVowelsPracticeViewModel
import com.example.myapplication.main.common.PhonicsFinishedCard
import com.example.myapplication.main.common.PhonicsPickGame

/** Short Vowels practice: a picture (or a sound to hear), the word with a blank slot, and big candy tiles to pick from. Same as iOS. */
@Composable
fun ShortVowelsPracticePage(
    navController: NavController,
    viewModel: ShortVowelsPracticeViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState
    val question = viewModel.currentQuestion
    val accent = Color(0xFF2FB35E)
    val top = Color(0xFFE4F7E9)
    val bottom = Color(0xFFC4EBCB)

    DisposableEffect(Unit) { onDispose { viewModel.stop() } }

    if (uiState.isFinished) {
        PhonicsFinishedCard(
            title = "Short Vowels",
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
            title = "Short Vowels",
            accent = accent,
            backdropTop = top,
            backdropBottom = bottom,
            index = uiState.currentIndex,
            total = viewModel.totalQuestions,
            score = uiState.score,
            imageName = q.imageName,
            lead = q.prefix,
            tail = q.suffix,
            prompt = "Which vowel is missing?",
            options = q.options,
            correct = q.correctVowel,
            selected = uiState.selectedAnswer,
            isCorrect = uiState.isCorrect,
            shake = uiState.shakeWrong,
            onPick = { viewModel.onAnswerTap(it) },
            onHear = { viewModel.hearWord(q.word) },
            onBack = { navController.popBackStack() },
            calm = true
        )
    }
}
