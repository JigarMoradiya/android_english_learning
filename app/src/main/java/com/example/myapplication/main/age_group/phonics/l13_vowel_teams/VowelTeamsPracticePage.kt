package com.example.myapplication.main.age_group.phonics.l13_vowel_teams

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.l13_vowel_teams.view_model.VTQuestionKind
import com.example.myapplication.main.age_group.phonics.l13_vowel_teams.view_model.VowelTeamsPracticeViewModel
import com.example.myapplication.main.common.PhonicsFinishedCard
import com.example.myapplication.main.common.PhonicsPickGame

/**
 * Vowel Teams practice: three kinds of question in the same candy game. Fill the blank, find the odd one out,
 * or hear the word and pick the team by ear. Same as iOS.
 */
@Composable
fun VowelTeamsPracticePage(
    navController: NavController,
    viewModel: VowelTeamsPracticeViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState
    val question = viewModel.currentQuestion
    val accent = Color(0xFFFF8A3D)
    val top = Color(0xFFFFF1DE)
    val bottom = Color(0xFFFFD9B0)

    DisposableEffect(Unit) { onDispose { viewModel.stop() } }

    // "Ears first" questions hide the word, so the sound plays by itself
    LaunchedEffect(uiState.currentIndex, uiState.isFinished) {
        if (!uiState.isFinished && viewModel.currentQuestion?.kind == VTQuestionKind.EARS_FIRST) viewModel.playQuestionWord()
    }

    if (uiState.isFinished) {
        PhonicsFinishedCard(
            title = "Vowel Teams",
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
        val fill = q.kind == VTQuestionKind.FILL_BLANK
        val odd = q.kind == VTQuestionKind.ODD_ONE_OUT
        PhonicsPickGame(
            title = "Vowel Teams",
            accent = accent,
            backdropTop = top,
            backdropBottom = bottom,
            index = uiState.currentIndex,
            total = viewModel.totalQuestions,
            score = uiState.score,
            lead = if (fill) q.word.take(q.teamStart) else if (odd) "🕵️" else "",
            tail = if (fill) q.word.drop(q.teamStart + q.teamLength) else "",
            showPicture = !odd,
            wordSize = if (odd) 44 else 62,
            optionSize = if (odd) 34 else 44,
            prompt = if (fill) "What vowel team fits here?" else q.prompt,
            options = q.options,
            correct = q.correctTeam,
            selected = uiState.selectedAnswer,
            isCorrect = uiState.isCorrect,
            shake = uiState.shakeWrong,
            onPick = { viewModel.onAnswerTap(it) },
            onHear = { viewModel.playQuestionWord() },
            onBack = { navController.popBackStack() }
        )
    }
}
