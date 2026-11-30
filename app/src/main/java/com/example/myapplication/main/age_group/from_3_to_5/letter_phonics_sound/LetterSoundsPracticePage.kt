package com.example.myapplication.main.age_group.from_3_to_5.letter_phonics_sound

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.from_3_to_5.letter_phonics_sound.view_model.LetterSoundsPracticeViewModel
import com.example.myapplication.main.common.PhonicsFinishedCard
import com.example.myapplication.main.common.PhonicsPickGame

/** Letter Sounds: the candy pick-the-answer game (word with a blank slot, big answer tiles). Shared look: PhonicsPickGame. Same as iOS. */
@Composable
fun LetterSoundsPracticePage(
    navController: NavController,
    viewModel: LetterSoundsPracticeViewModel = hiltViewModel()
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
            title = "Letter Sounds",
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
            title = "Letter Sounds",
            accent = accent,
            backdropTop = top,
            backdropBottom = bottom,
            index = uiState.currentIndex,
            total = viewModel.totalQuestions,
            score = uiState.score,
            lead = "",
            tail = "",
            showPicture = true,
            wordSize = 62,
            optionSize = 44,
            prompt = "Listen, then tap the letter you hear",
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
