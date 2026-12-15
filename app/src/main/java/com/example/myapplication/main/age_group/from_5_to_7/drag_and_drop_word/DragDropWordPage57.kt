package com.example.myapplication.main.age_group.from_5_to_7.drag_and_drop_word

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.unit.dp
import com.example.myapplication.main.common.isPortraitNow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.data.model.DeviceInfo
import com.example.myapplication.main.age_group.from_5_to_7.drag_and_drop_word.components.DragDropScreen57
import com.example.myapplication.main.age_group.from_5_to_7.drag_and_drop_word.view_model.DragDropWordViewModel57
import com.example.myapplication.main.age_group.from_5_to_7.missing_letter.view_model.DifficultyLevel
import com.example.myapplication.main.common.ActivityCompletePopup
import com.example.myapplication.main.common.animations.ConfettiRainEffect
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.CountdownBadge
import com.example.myapplication.main.common.FeedbackText
import com.example.myapplication.main.common.InstructionBadge
import com.example.myapplication.main.common.buttons.KidsLabel
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.main.common.KidsGradient

@Composable
fun DragDropWordPage57(
    navController: NavController,
    difficultyLevel: DifficultyLevel,
    viewModel: DragDropWordViewModel57 = hiltViewModel()
) {
    LaunchedEffect(Unit) { viewModel.setDifficulty(difficultyLevel) }

    val uiState = viewModel.uiState

    Box(modifier = Modifier.fillMaxSize()) {
        // A puzzle mat
        JigsawBackdrop()
        Box(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            if (isPortraitNow()) {
                // Upright: header (title + round, then the hint or countdown) above the board
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BackButtonWithText(
                            modifier = Modifier.weight(1f),
                            title = if (difficultyLevel == DifficultyLevel.EASY) stringResource(R.string.drag_drop_words) else stringResource(R.string.word_jigsaw),
                            onBackClick = { navController.popBackStack() }
                        )
                        KidsLabel("${uiState.round}/${uiState.totalRounds}")
                    }
                    Box(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp).padding(horizontal = Dimens16),
                        contentAlignment = Alignment.Center
                    ) {
                        if (uiState.showSuccess) {
                            CountdownBadge(
                                count = uiState.countdownValue,
                                text = stringResource(R.string.next_word_in)
                            )
                        } else {
                            InstructionBadge(text = stringResource(R.string.drag_to_build_word))
                        }
                    }
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        DragDropScreen57(viewModel, modifier = Modifier.fillMaxSize())
                    }
                }
            } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BackButtonWithText(
                    modifier = Modifier.weight(1f),
                    title = if (difficultyLevel == DifficultyLevel.EASY) stringResource(R.string.drag_drop_words) else stringResource(R.string.word_jigsaw),
                    onBackClick = { navController.popBackStack() }
                )
                if (uiState.showSuccess) {
                    KidsLabel("${uiState.round}/${uiState.totalRounds}")
                    CountdownBadge(
                        count = uiState.countdownValue,
                        modifier = Modifier.padding(end = Dimens16, top = DeviceInfo.screenTopPadding()),
                        text = stringResource(R.string.next_word_in)
                    )
                } else {
                    InstructionBadge(
                        text = stringResource(R.string.drag_to_build_word),
                        modifier = Modifier.padding(end = Dimens16).padding(top = DeviceInfo.screenTopPadding())
                    )
                    KidsLabel("${uiState.round}/${uiState.totalRounds}")
                }
            }
            DragDropScreen57(viewModel, modifier = Modifier.fillMaxSize())
            }
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                FeedbackText(
                    title = stringResource(viewModel.uiState.feedbackTextRes),
                    subtitle = stringResource(viewModel.uiState.feedbackSubTextRes),
                    isSuccess = viewModel.uiState.showSuccess,
                    isVisible = viewModel.uiState.showError || viewModel.uiState.showSuccess
                )
            }
        }
        // Per-word celebration — confetti bursts when the last letter lands
        if (uiState.showSuccess && !uiState.showResult) {
            ConfettiRainEffect()
        }

        if (uiState.showResult) {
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
