package com.example.myapplication.main.age_group.from_3_to_5.match_letter_with_image

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.main.age_group.from_3_to_5.match_letter_with_image.view_model.MatchLetterWithImageViewModel
import com.example.myapplication.main.common.ActivityCompletePopup
import com.example.myapplication.main.common.PartyConfetti
import com.example.myapplication.main.common.PlayExitButton
import com.example.myapplication.main.common.PlayHearts
import com.example.myapplication.main.common.PlayTableBackdrop
import com.example.myapplication.main.common.PlayPromptPill
import com.example.myapplication.main.common.PlayRoundProgress

// Match with Image (3-5): drag a line from each letter to its picture. Big letters, big pictures, and a
// quiet notebook page behind them. A wrong drop costs a heart (hearts never end the game).
@Composable
fun MatchLetterWithImagePage(
    navController: NavController,
    viewModel: MatchLetterWithImageViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState

    var lives by remember { mutableIntStateOf(3) }
    LaunchedEffect(uiState.wrongCount) {
        if (uiState.wrongCount > 0) lives = (lives - 1).coerceAtLeast(0)
    }
    LaunchedEffect(uiState.round) { lives = 3 }

    Box(modifier = Modifier.fillMaxSize()) {
        // Peach wall and a wooden table the picture cards stand on (same family as the Letter Recognition pages)
        PlayTableBackdrop(Modifier.fillMaxSize(), top = Color(0xFFFFF1EC), bottom = Color(0xFFFFDDD3), tableTop = 0.70f, garland = false)

        // Content stays inside the safe area; only the backdrop fills the whole screen
        Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            MatchContent(viewModel, modifier = Modifier.fillMaxSize())

            // Header: close button, prompt in the centre, hearts + progress on the right
            Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
                PlayExitButton(onClick = { navController.popBackStack() }, modifier = Modifier.align(Alignment.CenterStart))
                Box(Modifier.align(Alignment.Center)) {
                    PlayPromptPill(text = stringResource(R.string.match_picture_prompt), onClick = null)
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    PlayHearts(lives = lives)
                    PlayRoundProgress(done = uiState.matchedLetters.size, total = uiState.batchLetters.size.coerceAtLeast(1))
                }
            }
        }

        PartyConfetti(play = uiState.showPopup)

        AnimatedVisibility(
            visible = uiState.showPopup,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            ActivityCompletePopup(
                stars = uiState.earnedStars,
                score = uiState.batchScore,
                total = 5,
                scoreLabel = uiState.scoreLabel,
                feedbackTextRes = uiState.feedbackTextRes,
                feedbackSubTextRes = uiState.feedbackSubTextRes,
                accent = Color(0xFF1FA39A),
                accentLight = Color(0xFF5CC7BF),
                accentDark = Color(0xFF0E6F68),
                emoji = "🖼️",
                onNext = { viewModel.playAgain() },
                onClose = {
                    viewModel.closePopup()
                    navController.popBackStack()
                }
            )
        }
    }
}
