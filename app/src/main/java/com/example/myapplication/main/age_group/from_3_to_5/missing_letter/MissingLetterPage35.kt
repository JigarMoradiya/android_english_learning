package com.example.myapplication.main.age_group.from_3_to_5.missing_letter

import com.example.myapplication.utils.AudioPlayerManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.main.age_group.from_3_to_5.missing_letter.components.MissingLetter35Party
import com.example.myapplication.main.age_group.from_3_to_5.missing_letter.view_model.DifficultyLevel
import com.example.myapplication.main.age_group.from_3_to_5.missing_letter.view_model.MissingLetterViewModel35
import com.example.myapplication.main.common.ActivityCompletePopup
import com.example.myapplication.main.common.PartyConfetti
import com.example.myapplication.main.common.PlayCountdownPill
import com.example.myapplication.main.common.PlayExitButton
import com.example.myapplication.main.common.PlayHearts
import com.example.myapplication.main.common.PlayPartyBackdrop
import com.example.myapplication.main.common.PlayPromptPill
import com.example.myapplication.main.common.PlayRoundProgress
import com.example.myapplication.main.common.isPortraitNow

// Missing Letter (3-5) as a balloon party: the word hangs as pennant flags, the letters are balloons
// you drag onto the empty flags. A wrong letter shakes its flag and costs a heart (hearts never end the
// game); a finished word sets off confetti and counts down to the next one.
@Composable
fun MissingLetterPage35(
    navController: NavController, difficultyLevel : DifficultyLevel,
    viewModel: MissingLetterViewModel35 = hiltViewModel()
) {
    LaunchedEffect(Unit) {
        viewModel.setDifficulty(difficultyLevel)
    }

    val uiState = viewModel.uiState

    // Hearts: one lost for every wrong try, refilled when a new game starts
    var lives by remember { mutableIntStateOf(3) }
    LaunchedEffect(uiState.showSuccess) {
        if (uiState.showSuccess) AudioPlayerManager.playThemeSound("party_pop")
    }
    LaunchedEffect(uiState.showError) {
        if (uiState.showError) lives = (lives - 1).coerceAtLeast(0)
    }
    LaunchedEffect(uiState.showResult) {
        if (!uiState.showResult && uiState.round == 1) lives = 3
    }

    Box(modifier = Modifier.fillMaxSize()) {
        PlayPartyBackdrop()

        // Content stays inside the safe area; only the backdrop fills the whole screen
        Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            MissingLetter35Party(viewModel, modifier = Modifier.fillMaxSize())

            @Composable
            fun PromptOrCountdown() {
                if (uiState.showSuccess) {
                    PlayCountdownPill(count = uiState.countdownValue, label = stringResource(R.string.next_word_in))
                } else {
                    PlayPromptPill(text = stringResource(R.string.drag_balloons_prompt), onClick = null)
                }
            }
            @Composable
            fun HeartsAndProgress() {
                PlayHearts(lives = lives)
                PlayRoundProgress(
                    done = (uiState.round - 1) + if (uiState.showSuccess) 1 else 0,
                    total = uiState.totalRounds
                )
            }
            if (isPortraitNow()) {
                // Upright: close button and hearts on one line, the prompt on its own line under them
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Box(Modifier.fillMaxWidth()) {
                        PlayExitButton(onClick = { navController.popBackStack() }, modifier = Modifier.align(Alignment.CenterStart))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.align(Alignment.CenterEnd)
                        ) { HeartsAndProgress() }
                    }
                    PromptOrCountdown()
                }
            } else {
                Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
                    PlayExitButton(onClick = { navController.popBackStack() }, modifier = Modifier.align(Alignment.CenterStart))
                    Box(Modifier.align(Alignment.Center)) { PromptOrCountdown() }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.align(Alignment.CenterEnd)
                    ) { HeartsAndProgress() }
                }
            }
        }

        PartyConfetti(play = uiState.showSuccess)

        AnimatedVisibility(
            visible = uiState.showResult,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            ActivityCompletePopup(
                stars = when {
                    uiState.correctCount.toFloat() / uiState.totalRounds >= 0.8f -> 3
                    uiState.correctCount.toFloat() / uiState.totalRounds >= 0.5f -> 2
                    else -> 1
                },
                score = uiState.correctCount,
                total = uiState.totalRounds,
                scoreLabel = if (uiState.correctCount == uiState.totalRounds) "perfect! 🎯" else "first try 🎯",
                feedbackTextRes = uiState.feedbackTextRes,
                feedbackSubTextRes = uiState.feedbackSubTextRes,
                onNext = { viewModel.restartGame() },
                onClose = { navController.popBackStack() }
            )
        }
    }
}
