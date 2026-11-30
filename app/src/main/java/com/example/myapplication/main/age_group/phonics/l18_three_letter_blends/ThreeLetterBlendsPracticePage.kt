package com.example.myapplication.main.age_group.phonics.l18_three_letter_blends

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.l18_three_letter_blends.view_model.ThreeLetterBlendsPracticeViewModel
import com.example.myapplication.main.common.PhonicsFinishedCard
import com.example.myapplication.main.common.PhonicsPickGame

/** 3-Letter Blends Practice: the candy pick-the-answer game (word with a blank slot, big answer tiles). Shared look: PhonicsPickGame. Same as iOS. */
@Composable
fun ThreeLetterBlendsPracticePage(
    navController: NavController,
    viewModel: ThreeLetterBlendsPracticeViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState
    val question = viewModel.currentQuestion
    val accent = Color(0xFF1FB5B8)
    val top = Color(0xFFDDF6F6)
    val bottom = Color(0xFFBDEBEE)

    if (uiState.isFinished) {
        PhonicsFinishedCard(
            title = "3-Letter Blends Practice",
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
            title = "3-Letter Blends Practice",
            accent = accent,
            backdropTop = top,
            backdropBottom = bottom,
            index = uiState.currentIndex,
            total = viewModel.totalQuestions,
            score = uiState.score,
            lead = "",
            tail = q.word.drop(q.answer.length),
            showPicture = true,
            wordSize = 62,
            optionSize = 40,
            prompt = "Which 3-letter blend starts this word?",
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
