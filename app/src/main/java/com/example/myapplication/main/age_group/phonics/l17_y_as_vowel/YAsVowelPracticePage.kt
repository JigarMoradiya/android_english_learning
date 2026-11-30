package com.example.myapplication.main.age_group.phonics.l17_y_as_vowel

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.l17_y_as_vowel.view_model.YAsVowelPracticeViewModel
import com.example.myapplication.main.common.PhonicsFinishedCard
import com.example.myapplication.main.common.PhonicsPickGame

/** Y as a Vowel Practice: the candy pick-the-answer game (word with a blank slot, big answer tiles). Shared look: PhonicsPickGame. Same as iOS. */
@Composable
fun YAsVowelPracticePage(
    navController: NavController,
    viewModel: YAsVowelPracticeViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState
    val question = viewModel.currentQuestion
    val accent = Color(0xFF1FB5B8)
    val top = Color(0xFFDDF6F6)
    val bottom = Color(0xFFBDEBEE)

    if (uiState.isFinished) {
        PhonicsFinishedCard(
            title = "Y as a Vowel Practice",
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
            title = "Y as a Vowel Practice",
            accent = accent,
            backdropTop = top,
            backdropBottom = bottom,
            index = uiState.currentIndex,
            total = viewModel.totalQuestions,
            score = uiState.score,
            lead = q.word,
            tail = "",
            showPicture = true,
            wordSize = 62,
            optionSize = 44,
            prompt = "What sound does Y make?",
            options = listOf("/ī/", "/ē/"),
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
