package com.example.myapplication.main.age_group.from_3_to_5.drag_and_drop_word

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.main.age_group.from_3_to_5.drag_and_drop_word.components.DragDrop35Room
import com.example.myapplication.main.age_group.from_3_to_5.drag_and_drop_word.view_model.DragDropWordViewModel35
import com.example.myapplication.main.age_group.from_3_to_5.missing_letter.view_model.DifficultyLevel
import com.example.myapplication.main.common.ActivityCompletePopup
import com.example.myapplication.main.common.PartyConfetti
import com.example.myapplication.main.common.PlayCountdownPill
import com.example.myapplication.main.common.PlayExitButton
import com.example.myapplication.main.common.PlayHearts
import com.example.myapplication.main.common.PlayPromptPill
import com.example.myapplication.main.common.PlayTableBackdrop
import com.example.myapplication.main.common.PlayRoundProgress
import com.example.myapplication.main.common.isPortraitNow

// Drag & Drop Word (3-5) in a toy playroom: build the word in the cubby-holes of a wooden shelf by
// dragging chunky alphabet blocks into them. A wrong word makes the blocks shake and costs a heart
// (hearts never end the game); a right word sets off confetti and counts down to the next one.
@Composable
fun DragDropWordPage35(
    navController: NavController, difficultyLevel: DifficultyLevel,
    viewModel: DragDropWordViewModel35 = hiltViewModel()
) {
    LaunchedEffect(Unit) {
        viewModel.setDifficulty(difficultyLevel)
    }

    val uiState = viewModel.uiState

    var lives by remember { mutableIntStateOf(3) }
    LaunchedEffect(uiState.showError) {
        if (uiState.showError) lives = (lives - 1).coerceAtLeast(0)
    }
    LaunchedEffect(uiState.showResult) {
        if (!uiState.showResult && uiState.round == 1) lives = 3
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Rose wall and a wooden table, same family as the other Letter games but its own tint
        PlayTableBackdrop(top = Color(0xFFFFF0F4), bottom = Color(0xFFFFD6E2), tableTop = if (isPortraitNow()) 0.5f else 0.48f, garland = false)

        // Content stays inside the safe area; only the backdrop fills the whole screen
        Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            DragDrop35Room(viewModel, modifier = Modifier.fillMaxSize())

            @Composable
            fun PromptOrCountdown() {
                if (uiState.showSuccess) {
                    PlayCountdownPill(count = uiState.countdownValue, label = stringResource(R.string.next_word_in))
                } else {
                    PlayPromptPill(text = stringResource(R.string.build_word_blocks_prompt), onClick = null)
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
                feedbackTextRes = viewModel.uiState.feedbackTextRes,
                feedbackSubTextRes = viewModel.uiState.feedbackSubTextRes,
                onNext = { viewModel.restartGame() },
                accent = Color(0xFFE0568B),
                accentLight = Color(0xFFF58AB0),
                accentDark = Color(0xFFA8305E),
                emoji = "🧩",
                onClose = { navController.popBackStack() }
            )
        }
    }
}
