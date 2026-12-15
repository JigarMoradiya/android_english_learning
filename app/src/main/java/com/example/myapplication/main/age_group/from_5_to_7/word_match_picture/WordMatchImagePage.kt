package com.example.myapplication.main.age_group.from_5_to_7.word_match_picture

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.main.age_group.from_5_to_7.word_match_picture.view_model.WordMatchImageViewModel
import com.example.myapplication.main.common.ActivityCompletePopup
import com.example.myapplication.main.common.PlayCannonFrame
import com.example.myapplication.main.common.getImageResFromWord

// Word Match Picture (5-7) on the pirate sea: a picture card, three barrels with words, and a cannon.
// Tap the barrel whose word matches the picture and the cannon fires at it. A wrong barrel is knocked
// under and costs a heart (hearts never end the game); the right one bursts and the next picture comes.
@Composable
fun WordMatchImagePage(
    navController: NavController,
    viewModel: WordMatchImageViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState

    var lives by remember { mutableIntStateOf(3) }
    LaunchedEffect(uiState.wrongCount) {
        if (uiState.wrongCount > 0) lives = (lives - 1).coerceAtLeast(0)
    }
    LaunchedEffect(uiState.showPopup, uiState.round) {
        if (!uiState.showPopup) lives = 3
    }

    // Each new picture says its word out loud once it has settled (the first one too, once the voice is ready)
    LaunchedEffect(uiState.round, uiState.questionIndex) {
        if (!uiState.showPopup) {
            kotlinx.coroutines.delay(900)
            viewModel.speakWord()
        }
    }

    fun shown(word: String) = word.replaceFirstChar { it.uppercase() }

    Box(modifier = Modifier.fillMaxSize()) {
        PlayCannonFrame(
            questionKey = uiState.round * 100 + uiState.questionIndex,
            options = uiState.options,
            correct = uiState.currentWord,
            imageRes = getImageResFromWord(uiState.currentWord),
            display = ::shown,
            answered = uiState.showSuccess,
            promptText = stringResource(R.string.shoot_right_word),
            done = uiState.questionIndex + if (uiState.showSuccess) 1 else 0,
            total = uiState.totalQuestions,
            lives = lives,
            onPick = { viewModel.checkAnswer(it) },
            onPictureClick = { viewModel.speakWord() },
            onExit = { navController.popBackStack() }
        )

        AnimatedVisibility(
            visible = uiState.showPopup,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            ActivityCompletePopup(
                stars = uiState.earnedStars,
                score = uiState.batchScore,
                total = uiState.totalQuestions,
                scoreLabel = uiState.scoreLabel,
                feedbackTextRes = uiState.feedbackTextRes,
                feedbackSubTextRes = uiState.feedbackSubTextRes,
                onNext = { viewModel.playAgain() },
                accent = Color(0xFF1AA6CC),
                accentLight = Color(0xFF5EDAE3),
                accentDark = Color(0xFF0E6E92),
                emoji = "⚓",
                onClose = {
                    viewModel.closePopup()
                    navController.popBackStack()
                }
            )
        }
    }
}
